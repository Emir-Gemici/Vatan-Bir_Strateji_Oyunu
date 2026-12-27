package com.vatan.graphics;

/**
 * Two buffers, one producer (GL) and one consumer (FX). The newest completed
 * image supersedes any queued image, never an image currently being copied.
 * Only ownership transfers are synchronized, not the pixel copies.
 */
final class FrameMailbox<T> {
    private T first, second, next;
    private boolean scheduled;

    FrameMailbox(T first, T second) {
        this.first = first;
        this.second = second;
    }

    synchronized T acquire() {
        T free = first;
        first = second;
        second = null;
        return free;
    }

    synchronized void release(T item) {
        if (first == null) first = item;
        else second = item;
    }

    /** True if the caller must schedule the first FX callback. */
    synchronized boolean publish(T item) {
        if (next != null) release(next);
        next = item;
        if (scheduled) return false;
        scheduled = true;
        return true;
    }

    synchronized T take() {
        T item = next;
        next = null;
        return item;
    }

    /** True if another frame arrived while FX was copying. */
    synchronized boolean consumed(T item) {
        release(item);
        scheduled = next != null;
        return scheduled;
    }
}
