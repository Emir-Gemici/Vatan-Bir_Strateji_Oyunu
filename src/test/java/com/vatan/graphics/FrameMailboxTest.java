package com.vatan.graphics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FrameMailboxTest {
    @Test void onlyLatestCompletedFrameIsDeliveredIfFxIsLate() {
        var queue = new FrameMailbox<>("A", "B");
        assertTrue(queue.publish(queue.acquire()));
        assertFalse(queue.publish(queue.acquire()));
        assertEquals("B", queue.take());
        assertEquals("A", queue.acquire());
        assertNull(queue.acquire());
        assertFalse(queue.consumed("B"));
        assertTrue(queue.publish("A"));
    }

    @Test void copyingFrameStaysOwnedByFxUntilCallbackCompletes() {
        var queue = new FrameMailbox<>(1, 2);
        assertTrue(queue.publish(queue.acquire()));
        var copying = queue.take();
        assertEquals(1, copying);
        assertFalse(queue.publish(queue.acquire()));
        assertNull(queue.acquire());
        assertTrue(queue.consumed(copying));
        assertEquals(2, queue.take());
        assertEquals(1, queue.acquire());
        assertFalse(queue.consumed(2));
    }
}
