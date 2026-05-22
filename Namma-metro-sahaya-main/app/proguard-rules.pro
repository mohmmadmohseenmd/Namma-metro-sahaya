# Add project-wide ProGuard settings here.
-keep class com.nammametro.sahaya.data.** { *; }
-keep class com.nammametro.sahaya.domain.** { *; }
-keepattributes *Annotation*
-dontwarn okhttp3.**
-dontwarn retrofit2.**
