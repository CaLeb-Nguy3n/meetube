package com.eclipsesource.v8;

import androidx.annotation.Nullable;

/** Lightweight argument array wrapper passed into JavaVoidCallback. */
public class V8Array extends V8Object {
    private final Object[] mItems;

    V8Array(@Nullable Object[] items) {
        mItems = items != null ? items : new Object[0];
    }

    public int length() {
        return mItems.length;
    }

    @Nullable
    public Object get(int index) {
        if (index < 0 || index >= mItems.length) {
            return null;
        }
        return mItems[index];
    }

    @Nullable
    public String getString(int index) {
        Object v = get(index);
        return v == null ? null : String.valueOf(v);
    }

    public int getInteger(int index) {
        Object v = get(index);
        if (v instanceof Number) {
            return ((Number) v).intValue();
        }
        if (v instanceof String) {
            return Integer.parseInt((String) v);
        }
        return 0;
    }

    public double getDouble(int index) {
        Object v = get(index);
        if (v instanceof Number) {
            return ((Number) v).doubleValue();
        }
        if (v instanceof String) {
            return Double.parseDouble((String) v);
        }
        return 0d;
    }

    public boolean getBoolean(int index) {
        Object v = get(index);
        if (v instanceof Boolean) {
            return (Boolean) v;
        }
        return Boolean.parseBoolean(String.valueOf(v));
    }
}
