package com.eclipsesource.v8;

import java.util.concurrent.locks.ReentrantLock;

/** Thread-synchronization lock matching J2V8's V8Locker API. */
public class V8Locker {
    private final ReentrantLock mLock = new ReentrantLock();

    public void acquire() {
        mLock.lock();
    }

    public void release() {
        if (mLock.isHeldByCurrentThread()) {
            mLock.unlock();
        }
    }
}
