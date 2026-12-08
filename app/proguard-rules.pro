# TvKidsEduGame R8 / ProGuard rules

# Preserve enum values used for SharedPreferences & JSON parsing (valueOf / entries)
-keepclassmembers enum com.example.tvgame.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep Compose / AndroidX runtime internals safely
-dontwarn android.os.OutcomeReceiver

# sherpa-onnx JNI (Piper offline TTS)
-keep class com.k2fsa.sherpa.onnx.** { *; }
-keepclasseswithmembernames class * {
    native <methods>;
}
