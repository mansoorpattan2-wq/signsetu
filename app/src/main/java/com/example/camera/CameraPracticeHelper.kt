package com.example.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.YuvImage
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.example.BuildConfig
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LiveFramingStatus(
    val avgLuminance: Double = 120.0,
    val lumaStdDev: Double = 35.0,
    val isLowLight: Boolean = false,
    val isOverexposed: Boolean = false,
    val isLowContrast: Boolean = false,
    val tipText: String = "Good lighting. Keep head & hands inside the outline.",
    val cameraInterrupted: Boolean = false
)

/**
 * Privacy-first in-memory CameraX frame sampler.
 * - Never requests RECORD_AUDIO (Scenario 10: alarms/audio interruptions don't affect video-only capture).
 * - Never writes user video or frames to disk/storage (PDF Privacy Rule).
 * - Extracts 6–8 compressed JPEG frames in RAM only and clears buffers immediately after use.
 */
class InMemorySignCameraController(private val context: Context) {
    private val executor = Executors.newSingleThreadExecutor()
    private val isCapturing = AtomicBoolean(false)
    private val capturedFrames = mutableListOf<ByteArray>()
    private var lastCaptureMs = 0L
    private var targetFrameCount = 7
    private var jpegQuality = 65
    private var onCaptureFinished: ((List<ByteArray>, Double, Double) -> Unit)? = null

    private val _framingStatus = MutableStateFlow(LiveFramingStatus())
    val framingStatus: StateFlow<LiveFramingStatus> = _framingStatus.asStateFlow()
    private var lastFramingEmitMs = 0L
    private var lastEmittedStatus: LiveFramingStatus? = null

    private val _capturedCount = MutableStateFlow(0)
    val capturedCount: StateFlow<Int> = _capturedCount.asStateFlow()

    private var cameraProvider: ProcessCameraProvider? = null
    private var lastBoundConfig: Triple<LifecycleOwner, PreviewView, Pair<Boolean, Boolean>>? = null

    fun bindCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        useFrontCamera: Boolean = true,
        lowPowerMode: Boolean = false,
        onError: (String) -> Unit
    ) {
        val nextConfig = Triple(lifecycleOwner, previewView, useFrontCamera to lowPowerMode)
        if (lastBoundConfig == nextConfig && cameraProvider != null) {
            return
        }
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            try {
                val provider = future.get()
                cameraProvider = provider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                analysis.setAnalyzer(executor) { imageProxy ->
                    processFrame(imageProxy, lowPowerMode)
                }

                val selector = if (useFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }

                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
                lastBoundConfig = nextConfig
                lastEmittedStatus = null
                lastFramingEmitMs = 0L
                _framingStatus.value = _framingStatus.value.copy(cameraInterrupted = false)
            } catch (e: Exception) {
                lastBoundConfig = null
                if (BuildConfig.DEBUG) {
                    Log.e("SignCamera", "Failed to bind CameraX", e)
                }
                onError(e.localizedMessage ?: "Camera unavailable")
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun startInMemoryCapture(
        lowPowerMode: Boolean,
        onDone: (frames: List<ByteArray>, avgLuminance: Double, lumaStdDev: Double) -> Unit
    ) {
        synchronized(capturedFrames) {
            capturedFrames.clear()
        }
        targetFrameCount = if (lowPowerMode) 6 else 7
        jpegQuality = if (lowPowerMode) 50 else 65
        lastCaptureMs = 0L
        _capturedCount.value = 0
        onCaptureFinished = onDone
        isCapturing.set(true)
    }

    /**
     * Scenario 10: Alarm / lifecycle interruption while recording.
     * Immediately discards partial frames and never sends incomplete clip to AI.
     */
    fun abortCaptureOnInterruption() {
        val wasRecording = isCapturing.getAndSet(false)
        synchronized(capturedFrames) {
            capturedFrames.clear()
        }
        _capturedCount.value = 0
        onCaptureFinished = null
        if (wasRecording) {
            lastEmittedStatus = null
            lastFramingEmitMs = 0L
            _framingStatus.value = _framingStatus.value.copy(
                cameraInterrupted = true,
                tipText = "Recording stopped by an interruption. Partial clip discarded. Try again."
            )
        }
    }

    fun clearBuffers() {
        isCapturing.set(false)
        synchronized(capturedFrames) {
            capturedFrames.clear()
        }
        _capturedCount.value = 0
    }

    fun release() {
        clearBuffers()
        lastBoundConfig = null
        cameraProvider?.unbindAll()
        executor.shutdown()
    }

    private fun processFrame(imageProxy: ImageProxy, lowPowerMode: Boolean) {
        try {
            val (luma, stdDev) = computeFrameLightingAndContrast(imageProxy)
            val lowLight = luma < 45.0
            val overexposed = luma > 235.0
            val lowContrast = stdDev < 8.0
            val liveTip = when {
                lowContrast -> "Lens blocked or scene too uniform — keep head & hands visible."
                lowLight -> "More light needed — face a light source."
                overexposed -> "Move back 1–2m & reduce bright glare."
                else -> "Lighting looks good. Keep head & hands inside frame."
            }
            val nextStatus = LiveFramingStatus(
                avgLuminance = luma,
                lumaStdDev = stdDev,
                isLowLight = lowLight,
                isOverexposed = overexposed,
                isLowContrast = lowContrast,
                tipText = liveTip,
                cameraInterrupted = false
            )
            val nowMs = System.currentTimeMillis()
            val prevStatus = lastEmittedStatus
            val stateChanged = prevStatus == null ||
                prevStatus.isLowLight != nextStatus.isLowLight ||
                prevStatus.isOverexposed != nextStatus.isOverexposed ||
                prevStatus.isLowContrast != nextStatus.isLowContrast ||
                prevStatus.cameraInterrupted != nextStatus.cameraInterrupted ||
                prevStatus.tipText != nextStatus.tipText
            if (stateChanged || (nowMs - lastFramingEmitMs) >= 250L) {
                lastEmittedStatus = nextStatus
                lastFramingEmitMs = nowMs
                _framingStatus.value = nextStatus
            }

            if (isCapturing.get()) {
                val now = nowMs
                val intervalMs = 340L // ~7 frames over ~2.4 seconds
                if (now - lastCaptureMs >= intervalMs) {
                    lastCaptureMs = now
                    val jpeg = imageProxyToCompressedJpeg(
                        imageProxy = imageProxy,
                        maxDim = if (lowPowerMode) 360 else 480,
                        quality = jpegQuality
                    )
                    if (jpeg != null) {
                        var doneSnapshot: List<ByteArray>? = null
                        synchronized(capturedFrames) {
                            if (capturedFrames.size < targetFrameCount) {
                                capturedFrames.add(jpeg)
                                _capturedCount.value = capturedFrames.size
                                if (capturedFrames.size >= targetFrameCount) {
                                    isCapturing.set(false)
                                    doneSnapshot = capturedFrames.toList()
                                    capturedFrames.clear()
                                }
                            }
                        }
                        val snapshot = doneSnapshot
                        if (snapshot != null) {
                            val cb = onCaptureFinished
                            onCaptureFinished = null
                            ContextCompat.getMainExecutor(context).execute {
                                cb?.invoke(snapshot, luma, stdDev)
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) {
                Log.w("SignCamera", "Frame analysis error", e)
            }
        } finally {
            imageProxy.close()
        }
    }

    private fun computeFrameLightingAndContrast(image: ImageProxy): Pair<Double, Double> {
        val plane = image.planes.firstOrNull() ?: return 120.0 to 35.0
        val buffer = plane.buffer
        buffer.rewind()
        var sum = 0.0
        var sumSq = 0.0
        var count = 0
        val step = 16
        while (buffer.remaining() > 0) {
            val y = (buffer.get().toInt() and 0xFF).toDouble()
            sum += y
            sumSq += y * y
            count++
            val nextPos = buffer.position() + step
            if (nextPos < buffer.limit()) buffer.position(nextPos) else break
        }
        if (count == 0) return 120.0 to 35.0
        val mean = sum / count
        val variance = (sumSq / count) - (mean * mean)
        val stdDev = kotlin.math.sqrt(variance.coerceAtLeast(0.0))
        return mean to stdDev
    }

    private fun imageProxyToCompressedJpeg(
        imageProxy: ImageProxy,
        maxDim: Int,
        quality: Int
    ): ByteArray? {
        if (imageProxy.format != ImageFormat.YUV_420_888 || imageProxy.planes.size < 3) return null
        val yBuffer = imageProxy.planes[0].buffer
        val uBuffer = imageProxy.planes[1].buffer
        val vBuffer = imageProxy.planes[2].buffer
        val ySize = yBuffer.remaining()
        val uSize = uBuffer.remaining()
        val vSize = vBuffer.remaining()
        val nv21 = ByteArray(ySize + uSize + vSize)
        yBuffer.get(nv21, 0, ySize)
        vBuffer.get(nv21, ySize, vSize)
        uBuffer.get(nv21, ySize + vSize, uSize)

        val yuv = YuvImage(nv21, ImageFormat.NV21, imageProxy.width, imageProxy.height, null)
        val rawOut = ByteArrayOutputStream()
        yuv.compressToJpeg(Rect(0, 0, imageProxy.width, imageProxy.height), 75, rawOut)
        val rawBytes = rawOut.toByteArray()
        val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size) ?: return null

        val rotation = imageProxy.imageInfo.rotationDegrees.toFloat()
        val scale = maxDim.toFloat() / maxOf(decoded.width, decoded.height).coerceAtLeast(1)
        val matrix = Matrix().apply {
            if (rotation != 0f) postRotate(rotation)
            if (scale < 1f) postScale(scale, scale)
        }
        val resized = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        if (resized != decoded) decoded.recycle()

        val finalOut = ByteArrayOutputStream()
        resized.compress(Bitmap.CompressFormat.JPEG, quality, finalOut)
        if (finalOut.size() > 220 * 1024 && quality > 40) {
            finalOut.reset()
            resized.compress(Bitmap.CompressFormat.JPEG, 40, finalOut)
        }
        resized.recycle()
        return finalOut.toByteArray()
    }
}
