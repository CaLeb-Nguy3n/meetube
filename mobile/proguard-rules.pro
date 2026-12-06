# Audited R8 rules for MeeTube (-dontobfuscate prevents reflection field-name breakage while
# allowing full dead-code elimination and resource shrinking).

-dontobfuscate

-keepattributes SourceFile,LineNumberTable
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes InnerClasses,EnclosingMethod,Exceptions
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations

# Reflection-accessed Media3 DASH manifest fields (LiveDashManifestParser -> Helpers.getField/setField)
-keep class androidx.media3.exoplayer.dash.manifest.** { *; }
-keep class androidx.media3.decoder.ffmpeg.** { *; }
-keep class com.newtube.sabr.** { *; }

# Reflection-accessed SwipeRefreshLayout internals (HapticSwipeRefreshLayout)
-keepclassmembers class androidx.swiperefreshlayout.widget.SwipeRefreshLayout {
    <fields>;
}

# JsonPath / Retrofit / Gson models & converters parsed via ReflectionHelper.getDeclaredFields()
-keep class com.liskovsoft.youtubeapi.** { *; }
-keep class com.liskovsoft.googlecommon.** { *; }
-keep class com.liskovsoft.mediaserviceinterfaces.** { *; }
-keep class com.liskovsoft.sharedutils.** { *; }
-keep class com.liskovsoft.smartyoutubetv2.common.app.models.** { *; }
-keep class com.jayway.jsonpath.** { *; }
-keep class com.google.gson.** { *; }
-keep class retrofit2.** { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# WebView PoToken JavaScript bridge methods (PoTokenWebView / PoTokenWebView2)
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Native / JNI bridges (J2V8, Cronet + jni_zero + J.N, Conscrypt, Brotli, optional QuickJS)
-keep class com.eclipsesource.v8.** { *; }
-keep class com.whl.quickjs.** { *; }
-keep class org.chromium.** { *; }
-keep class org.jni_zero.** { *; }
-keep class J.N { *; }
-keep class org.conscrypt.** { *; }
-keep class org.brotli.dec.** { *; }
-keepclasseswithmembers class * {
    native <methods>;
}

# Glide generated module & WebP decoder
-keep class com.newtube.mobile.NewTubeGlideModule { *; }
-keep class com.bumptech.glide.integration.webp.** { *; }

-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn com.jayway.jsonpath.**
-dontwarn retrofit2.**
-dontwarn org.slf4j.**
-dontwarn org.conscrypt.**
-dontwarn org.chromium.**
-dontwarn org.jni_zero.**
-dontwarn com.eclipsesource.v8.**
-dontwarn com.whl.quickjs.**
-dontwarn java.lang.invoke.**
-dontwarn javax.annotation.**
-dontwarn com.sun.jna.**
-dontwarn javax.naming.**
-dontwarn lombok.**
