# Convex mobile uses JNA + UniFFI bindings to a Rust core.
-keep class dev.convex.android.** { *; }
-keep class com.sun.jna.** { *; }
-keepclassmembers class * extends com.sun.jna.** { public *; }
-dontwarn java.awt.**

# kotlinx.serialization models
-keepattributes *Annotation*, InnerClasses
-keep,includedescriptorclasses class com.echolabs.linkclick.data.**$$serializer { *; }
-keepclassmembers class com.echolabs.linkclick.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.echolabs.linkclick.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
