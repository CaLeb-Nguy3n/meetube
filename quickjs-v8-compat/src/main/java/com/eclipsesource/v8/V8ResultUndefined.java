package com.eclipsesource.v8;

/** Thrown when executeStringScript evaluates to undefined/null (matches J2V8). */
public class V8ResultUndefined extends V8RuntimeException {
    public V8ResultUndefined() {
        super();
    }

    public V8ResultUndefined(String message) {
        super(message);
    }
}
