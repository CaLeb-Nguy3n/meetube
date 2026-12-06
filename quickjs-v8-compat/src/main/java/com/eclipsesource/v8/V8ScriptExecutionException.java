package com.eclipsesource.v8;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Script execution exception matching J2V8, with message normalization for MediaServiceCore callers. */
public class V8ScriptExecutionException extends V8RuntimeException {
    // QuickJS formats ReferenceError as "'foo' is not defined"; V8 omits quotes ("foo is not defined").
    // SigExtractor matches /([\w$]+) is not defined$/ against error.message.
    private static final Pattern QUICKJS_REF_ERR =
            Pattern.compile("'([\\w$]+)'\\s+is not defined");

    public V8ScriptExecutionException(String message) {
        super(normalizeErrorMessage(message));
    }

    public V8ScriptExecutionException(String message, Throwable cause) {
        super(normalizeErrorMessage(message), cause);
    }

    static String normalizeErrorMessage(String raw) {
        if (raw == null) {
            return "JS execution error";
        }
        String firstLine = raw.split("\\r?\\n", 2)[0].trim();
        Matcher ref = QUICKJS_REF_ERR.matcher(firstLine);
        if (ref.find()) {
            return "ReferenceError: " + ref.group(1) + " is not defined";
        }
        String lower = firstLine.toLowerCase();
        if (lower.contains("unexpected token") && !firstLine.contains("Invalid or unexpected token")) {
            return "SyntaxError: Invalid or unexpected token (" + firstLine + ")";
        }
        return firstLine;
    }
}
