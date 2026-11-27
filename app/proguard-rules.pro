# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Preserve app data models and enums for JSON/DataStore serialization
-keep class com.example.model.** { *; }

# Keep Firebase AI & App Check annotations/reflection classes safe in release builds
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.appcheck.** { *; }
-dontwarn org.json.**
