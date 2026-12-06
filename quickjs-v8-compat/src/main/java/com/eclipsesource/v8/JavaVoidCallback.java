package com.eclipsesource.v8;

/** Host callback interface matching J2V8's JavaVoidCallback. */
public interface JavaVoidCallback {
    void invoke(V8Object receiver, V8Array parameters);
}
