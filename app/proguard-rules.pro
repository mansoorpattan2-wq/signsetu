# SignSetu ProGuard / R8 release hardening rules
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations

# Strip verbose debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# Room entities and DAOs
-keep class com.example.data.local.*Entity { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Moshi & Domain models
-keepclassmembers class * {
    @com.squareup.moshi.Json <fields>;
}
-keep class com.example.domain.model.** { *; }
-keep class com.example.security.** { *; }

# CameraX & Lifecycle
-keepclassmembers class androidx.camera.** { *; }
-dontwarn org.codehaus.mojo.**
-dontwarn javax.annotation.**
