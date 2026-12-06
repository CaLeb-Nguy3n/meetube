package com.eclipsesource.v8;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Verifies J2V8-compatible exception normalization, argument bridging, and locking semantics. */
public class QuickJsV8CompatTest {

    @Test
    public void normalizesQuickJsReferenceErrorForSigExtractorRegex() {
        String normalized = V8ScriptExecutionException.normalizeErrorMessage(
                "ReferenceError: 'myGlobal$1' is not defined\n    at <eval>:1");
        assertEquals("ReferenceError: myGlobal$1 is not defined", normalized);

        // Exact regex used by MediaServiceCore SigExtractor.kt
        Pattern sigPattern = Pattern.compile("([\\w$]+) is not defined$");
        Matcher m = sigPattern.matcher(normalized);
        assertTrue(m.find());
        assertEquals("myGlobal$1", m.group(1));
    }

    @Test
    public void normalizesQuickJsSyntaxErrorForCacheInvalidationCheck() {
        String normalized = V8ScriptExecutionException.normalizeErrorMessage(
                "SyntaxError: unexpected token in expression: ')'");
        assertTrue(normalized.contains("Invalid or unexpected token"));
    }

    @Test
    public void v8ArraySafelyBridgesJsNumbersStringsAndBooleans() {
        V8Array args = new V8Array(new Object[] { "token", 42.0, true, null });
        assertEquals(4, args.length());
        assertEquals("token", args.getString(0));
        assertEquals(42, args.getInteger(1));
        assertEquals(42.0, args.getDouble(1), 0.001);
        assertTrue(args.getBoolean(2));
        assertNull(args.getString(3));
        assertEquals(0, args.getInteger(3));
        assertFalse(args.getBoolean(3));
        assertNull(args.get(99));
    }

    @Test
    public void v8LockerSupportsAcquireReleaseAndSafeDoubleRelease() {
        V8Locker locker = new V8Locker();
        locker.acquire();
        locker.release();
        locker.release(); // must not throw IllegalMonitorStateException
    }
}
