# TvKidsEduGame R8 / ProGuard rules

# Preserve enum values used for SharedPreferences & JSON serialization
-keepclassmembers enum com.example.tvgame.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Preserve data models loaded from JSON content packs
-keep class com.example.tvgame.game.** { *; }
-keep class com.example.tvgame.plugin.** { *; }

# Keep Android TV Leanback & Compose runtime internals safely
-dontwarn android.os.OutcomeReceiver
-dontwarn androidx.tv.**

# sherpa-onnx JNI (Piper offline TTS)
-keep class com.k2fsa.sherpa.onnx.** { *; }
-keepclasseswithmembernames class * {
    native <methods>;
}
