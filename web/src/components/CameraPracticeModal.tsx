import { useEffect, useRef, useState } from 'react';
import { Camera, CheckCircle2, ShieldCheck, VideoOff, X } from 'lucide-react';
import type { Locale, SignItem } from '../types';

interface Props {
  sign: SignItem | null;
  locale: Locale;
  onClose: () => void;
  onCompletePractice: (sign: SignItem) => void;
}

export function CameraPracticeModal({
  sign,
  locale,
  onClose,
  onCompletePractice,
}: Props) {
  const videoRef = useRef<HTMLVideoElement | null>(null);
  const streamRef = useRef<MediaStream | null>(null);
  const [cameraError, setCameraError] = useState<string | null>(null);
  const [cameraActive, setCameraActive] = useState(false);
  const [checks, setChecks] = useState<Record<string, boolean>>({
    handshape: false,
    location: false,
    movement: false,
    expression: false,
  });

  const stopStream = () => {
    if (streamRef.current) {
      streamRef.current.getTracks().forEach((t) => t.stop());
      streamRef.current = null;
    }
    setCameraActive(false);
  };

  useEffect(() => {
    if (!sign) return;
    setChecks({
      handshape: false,
      location: false,
      movement: false,
      expression: false,
    });
    setCameraError(null);

    let cancelled = false;
    async function startCam() {
      if (!navigator.mediaDevices?.getUserMedia) {
        setCameraError(
          'Webcam access is unavailable in this browser context. Use the guided motion checklist below.'
        );
        return;
      }
      try {
        const stream = await navigator.mediaDevices.getUserMedia({
          video: { facingMode: 'user' },
          audio: false,
        });
        if (cancelled) {
          stream.getTracks().forEach((t) => t.stop());
          return;
        }
        streamRef.current = stream;
        if (videoRef.current) {
          videoRef.current.srcObject = stream;
        }
        setCameraActive(true);
      } catch {
        setCameraError(
          'Camera permission was denied or no webcam was found. You can still practice with the motion steps below.'
        );
      }
    }
    startCam();

    return () => {
      cancelled = true;
      stopStream();
    };
  }, [sign]);

  if (!sign) return null;

  const checkedCount = Object.values(checks).filter(Boolean).length;

  return (
    <div
      className="modal-backdrop"
      role="dialog"
      aria-modal="true"
      onClick={() => {
        stopStream();
        onClose();
      }}
    >
      <div className="modal-panel" onClick={(e) => e.stopPropagation()}>
        <div
          style={{
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            marginBottom: 12,
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <Camera size={20} color="var(--teal)" />
            <h3 style={{ margin: 0 }}>
              {sign.language}: {sign.word} ({sign.wordHindi})
            </h3>
          </div>
          <button
            className="btn btn-sm"
            onClick={() => {
              stopStream();
              onClose();
            }}
            aria-label="Close camera"
          >
            <X size={16} />
          </button>
        </div>

        <div className="camera-stage" style={{ marginBottom: 12 }}>
          {cameraError ? (
            <div style={{ color: '#e2e8f0', textAlign: 'center', padding: 20 }}>
              <VideoOff size={32} style={{ marginBottom: 8 }} />
              <p style={{ margin: 0, fontSize: '0.9rem' }}>{cameraError}</p>
            </div>
          ) : (
            <>
              <video
                ref={videoRef}
                autoPlay
                playsInline
                muted
                className="camera-video"
              />
              <div className="camera-guide-box" />
            </>
          )}
        </div>

        <div
          className="card-subtle"
          style={{
            display: 'flex',
            alignItems: 'center',
            gap: 8,
            marginBottom: 14,
            background: 'var(--teal-soft)',
            fontSize: '0.84rem',
          }}
        >
          <ShieldCheck size={18} color="var(--teal-text)" />
          <span>
            {cameraActive
              ? 'Local-only camera mirror active. Video frames stay in your browser and stop immediately when closed.'
              : 'Privacy-first local practice mode: no video is stored or uploaded.'}
          </span>
        </div>

        <div className="card-subtle" style={{ marginBottom: 14 }}>
          <strong style={{ display: 'block', marginBottom: 8 }}>
            {locale === 'hi' ? 'स्व-जाँच चेकलिस्ट' : '5-Part Self-Check Mirror'}
          </strong>
          <div style={{ display: 'grid', gap: 8, fontSize: '0.88rem' }}>
            <label style={{ display: 'flex', gap: 8, alignItems: 'flex-start', cursor: 'pointer' }}>
              <input
                type="checkbox"
                checked={checks.handshape}
                onChange={(e) =>
                  setChecks((c) => ({ ...c, handshape: e.target.checked }))
                }
              />
              <span>
                <strong>Handshape:</strong> {sign.handshape}
              </span>
            </label>
            <label style={{ display: 'flex', gap: 8, alignItems: 'flex-start', cursor: 'pointer' }}>
              <input
                type="checkbox"
                checked={checks.location}
                onChange={(e) =>
                  setChecks((c) => ({ ...c, location: e.target.checked }))
                }
              />
              <span>
                <strong>Location:</strong> {sign.location}
              </span>
            </label>
            <label style={{ display: 'flex', gap: 8, alignItems: 'flex-start', cursor: 'pointer' }}>
              <input
                type="checkbox"
                checked={checks.movement}
                onChange={(e) =>
                  setChecks((c) => ({ ...c, movement: e.target.checked }))
                }
              />
              <span>
                <strong>Movement:</strong> {sign.movement}
              </span>
            </label>
            <label style={{ display: 'flex', gap: 8, alignItems: 'flex-start', cursor: 'pointer' }}>
              <input
                type="checkbox"
                checked={checks.expression}
                onChange={(e) =>
                  setChecks((c) => ({ ...c, expression: e.target.checked }))
                }
              />
              <span>
                <strong>Facial Expression:</strong> {sign.facialExpression}
              </span>
            </label>
          </div>
        </div>

        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 10 }}>
          <span className="muted" style={{ fontSize: '0.85rem' }}>
            {checkedCount}/4 checkpoints verified
          </span>
          <button
            className="btn btn-teal"
            onClick={() => {
              onCompletePractice(sign);
              stopStream();
              onClose();
            }}
          >
            <CheckCircle2 size={16} />
            Finish &amp; Claim +25 XP
          </button>
        </div>
      </div>
    </div>
  );
}
