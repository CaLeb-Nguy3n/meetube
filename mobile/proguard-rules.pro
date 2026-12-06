# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /usr/local/google/home/cartland/android-sdk/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Add any project specific keep options here:

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Begin Enable minification

-dontobfuscate

-keepattributes SourceFile,LineNumberTable
-keepattributes Signature
-keepattributes *Annotation*

# Reflection-accessed Media3 DASH manifest fields (LiveDashManifestParser -> Helpers.getField/setField)
-keep class androidx.media3.exoplayer.dash.manifest.** { *; }

# Reflection-accessed SwipeRefreshLayout internals (HapticSwipeRefreshLayout)
-keepclassmembers class androidx.swiperefreshlayout.widget.SwipeRefreshLayout {
    <fields>;
}

# JsonPath / Retrofit / Gson models parsed via ReflectionHelper.getDeclaredFields()
-keep class com.liskovsoft.youtubeapi.** { *; }
-keep class com.liskovsoft.googlecommon.** { *; }
-keep class com.liskovsoft.mediaserviceinterfaces.** { *; }

# Native / JNI bridges
-keep class com.eclipsesource.v8.** { *; }
-keep class com.whl.quickjs.** { *; }
-keep class org.chromium.net.** { *; }
-keep class org.conscrypt.** { *; }
-keep class org.brotli.dec.** { *; }

# Glide generated module & WebP decoder
-keep class com.newtube.mobile.NewTubeGlideModule { *; }
-keep class com.bumptech.glide.integration.webp.** { *; }

-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn com.jayway.jsonpath.**
-dontwarn retrofit2.**
-dontwarn org.slf4j.**
-dontwarn org.conscrypt.**
-dontwarn org.chromium.net.**
-dontwarn com.eclipsesource.v8.**
-dontwarn java.lang.invoke.**
-dontwarn javax.annotation.**
-dontwarn com.sun.jna.**
-dontwarn javax.naming.**
-dontwarn lombok.**

# End Enable minification
