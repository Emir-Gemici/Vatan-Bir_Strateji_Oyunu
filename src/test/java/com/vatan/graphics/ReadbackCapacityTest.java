package com.vatan.graphics;

import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicInteger;

import static com.vatan.graphics.LwjglOffscreenRenderer.readbackAvailable;
import static org.junit.jupiter.api.Assertions.*;
import static org.lwjgl.opengl.GL32.*;

class ReadbackCapacityTest {
    @Test void unusedSlotNeverWaitsIncludingAfterResize() {
        for (int slot = 0; slot < 4; slot++) {
            long[] fences = {5, 6, 7, 8};
            fences[slot] = 0;
            assertTrue(readbackAvailable(fences, 2, f -> fail("spare slot")));
        }
    }

    @Test void saturatedRingDefersDrawUntilOldestReadCompletes() {
        long[] fences = {7, 8, 5, 6};
        var waits = new AtomicInteger();
        for (int i = 0; i < 50; i++) {
            assertFalse(readbackAvailable(fences, 2, f -> {
                assertEquals(5, f);
                waits.incrementAndGet();
                return GL_TIMEOUT_EXPIRED;
            }));
        }
        assertEquals(50, waits.get());
        assertTrue(readbackAvailable(fences, 2, f -> GL_CONDITION_SATISFIED));
        assertTrue(readbackAvailable(fences, 2, f -> GL_ALREADY_SIGNALED));
        assertArrayEquals(new long[]{7, 8, 5, 6}, fences);
        assertThrows(IllegalStateException.class, () -> readbackAvailable(fences, 2, f -> GL_WAIT_FAILED));
    }
}
