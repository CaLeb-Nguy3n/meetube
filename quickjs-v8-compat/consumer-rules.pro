# Keep QuickJS JNI bridge and J2V8-compatible facade
-keep class com.whl.quickjs.** { *; }
-keep class com.eclipsesource.v8.** { *; }
-dontwarn com.whl.quickjs.**
