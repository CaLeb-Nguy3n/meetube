package com.eclipsesource.v8;

/** Base runtime exception matching J2V8's hierarchy. */
public class V8RuntimeException extends RuntimeException {
    public V8RuntimeException() {
        super();
    }

    public V8RuntimeException(String message) {
        super(message);
    }

    public V8RuntimeException(String message, Throwable cause) {
        super(message, cause);
    }
}
