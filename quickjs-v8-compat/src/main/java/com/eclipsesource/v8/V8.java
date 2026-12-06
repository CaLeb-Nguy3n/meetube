package com.eclipsesource.v8;

import androidx.annotation.Nullable;

import com.whl.quickjs.android.QuickJSLoader;
import com.whl.quickjs.wrapper.JSCallFunction;
import com.whl.quickjs.wrapper.JSFunction;
import com.whl.quickjs.wrapper.JSObject;
import com.whl.quickjs.wrapper.QuickJSContext;
import com.whl.quickjs.wrapper.QuickJSException;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Drop-in J2V8 runtime facade backed by QuickJS (~1.3 MB arm64 vs 32 MB J2V8).
 *
 * <p>QuickJS enforces single-thread affinity and defaults to a small 256 KB stack. Each V8
 * instance therefore owns a single daemon worker thread with a 4 MB OS stack (2 MB JS stack cap
 * + 64 MB native heap ceiling), transparently serving callers from any thread (warmup, playback,
 * onTrimMemory) without cross-thread crashes or AST-parser stack overflows.</p>
 */
public class V8 extends V8Object {
    private static final long WORKER_OS_STACK_BYTES = 4L * 1024 * 1024;
    private static final int QUICKJS_MAX_STACK_BYTES = 2 * 1024 * 1024;
    private static final int QUICKJS_MEMORY_LIMIT_BYTES = 64 * 1024 * 1024;

    private static final AtomicInteger THREAD_COUNTER = new AtomicInteger(1);
    private static volatile boolean sNativeLoaded = false;

    private final V8Locker mLocker = new V8Locker();
    private final AtomicBoolean mReleased = new AtomicBoolean(false);
    private final ExecutorService mExecutor;
    private volatile Thread mWorkerThread;
    private QuickJSContext mContext;
    private JSObject mGlobal;

    private V8() {
        ensureNativeLoaded();
        mExecutor = Executors.newSingleThreadExecutor(runnable -> {
            Thread t = new Thread(null, runnable,
                    "QuickJS-Worker-" + THREAD_COUNTER.getAndIncrement(),
                    WORKER_OS_STACK_BYTES);
            t.setDaemon(true);
            mWorkerThread = t;
            return t;
        });
        runOnWorker(() -> {
            mContext = QuickJSContext.create();
            mContext.setMaxStackSize(QUICKJS_MAX_STACK_BYTES);
            mContext.setMemoryLimit(QUICKJS_MEMORY_LIMIT_BYTES);
            mGlobal = mContext.getGlobalObject();
            return null;
        });
    }

    private static void ensureNativeLoaded() {
        if (!sNativeLoaded) {
            synchronized (V8.class) {
                if (!sNativeLoaded) {
                    QuickJSLoader.init();
                    sNativeLoaded = true;
                }
            }
        }
    }

    public static V8 createV8Runtime() {
        return new V8();
    }

    public V8Locker getLocker() {
        return mLocker;
    }

    @Nullable
    public String executeStringScript(String script) {
        return runOnWorker(() -> {
            ensureActive();
            Object res = evalRaw(script);
            if (res == null) {
                throw new V8ResultUndefined("Script returned undefined/null");
            }
            if (res instanceof String) {
                return (String) res;
            }
            if (res instanceof JSObject) {
                ((JSObject) res).release();
                throw new V8ResultUndefined("Script returned non-string JSObject");
            }
            return String.valueOf(res);
        });
    }

    public void executeVoidScript(String script) {
        runOnWorker(() -> {
            ensureActive();
            Object res = evalRaw(script);
            if (res instanceof JSObject) {
                ((JSObject) res).release();
            }
            return null;
        });
    }

    public V8 registerJavaMethod(final JavaVoidCallback callback, final String jsFunctionName) {
        runOnWorker(() -> {
            ensureActive();
            mGlobal.setProperty(jsFunctionName, (JSCallFunction) args -> {
                callback.invoke(V8.this, new V8Array(args));
                return null;
            });
            return null;
        });
        return this;
    }

    @Nullable
    public Object executeJSFunction(final String name) {
        return runOnWorker(() -> {
            ensureActive();
            JSFunction fn = null;
            try {
                fn = mGlobal.getJSFunction(name);
                if (fn == null) {
                    throw new V8ScriptExecutionException("TypeError: " + name + " is not a function");
                }
                Object res = fn.call();
                if (res instanceof JSObject) {
                    String s = ((JSObject) res).stringify();
                    ((JSObject) res).release();
                    return s;
                }
                return res;
            } catch (QuickJSException e) {
                throw new V8ScriptExecutionException(e.getMessage(), e);
            } finally {
                if (fn != null) {
                    fn.release();
                }
            }
        });
    }

    public void release() {
        release(false);
    }

    public void release(boolean reportMemoryLeaks) {
        if (!mReleased.compareAndSet(false, true)) {
            return;
        }
        try {
            runOnWorker(() -> {
                if (mGlobal != null) {
                    try {
                        mGlobal.release();
                    } catch (Throwable ignored) {
                    }
                    mGlobal = null;
                }
                if (mContext != null) {
                    try {
                        mContext.destroy();
                    } catch (Throwable ignored) {
                    }
                    mContext = null;
                }
                return null;
            });
        } finally {
            mExecutor.shutdownNow();
        }
    }

    @Nullable
    private Object evalRaw(String script) {
        try {
            return mContext.evaluate(script);
        } catch (QuickJSException e) {
            throw new V8ScriptExecutionException(e.getMessage(), e);
        }
    }

    private void ensureActive() {
        if (mContext == null) {
            throw new V8RuntimeException("QuickJS runtime already released");
        }
    }

    private <T> T runOnWorker(Callable<T> task) {
        if (Thread.currentThread() == mWorkerThread) {
            try {
                return task.call();
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new V8RuntimeException(e.getMessage(), e);
            }
        }
        try {
            return mExecutor.submit(task).get();
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            if (cause instanceof Error) {
                throw (Error) cause;
            }
            throw new V8RuntimeException(cause != null ? cause.getMessage() : e.getMessage(), cause);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new V8RuntimeException("Interrupted while running QuickJS task", e);
        }
    }
}
