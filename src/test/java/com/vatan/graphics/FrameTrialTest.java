package com.vatan.graphics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FrameTrialTest {
    @Test void includesEarlyStallsAfterThousandsOfFrames() {
        var series = new FrameTrial.Series();
        long time = 0;
        series.record(time);
        for (int i = 0; i < 5000; i++) {
            time += (i < 55 ? 100L : i < 255 ? 50L : 10L) * 1_000_000L;
            series.record(time);
        }
        var run = series.summarize(60);
        assertEquals(5001, run.frames());
        assertEquals(5000, run.intervals());
        assertEquals(5001d / 60, run.fps());
        assertEquals(50, run.p95Ms());
        assertEquals(100, run.p99Ms());
        assertEquals(55, run.over50Ms());
        assertEquals(10, run.slowestPercentFps());
    }

    @Test void slowestPercentUsesAverageIntervalRatherThanP99() {
        var series = new FrameTrial.Series();
        assertEquals(0, series.summarize(0).fps());
        series.record(0);
        assertEquals(0, series.summarize(1).intervals());
        series.record(90_000_000L);
        for (int i = 1; i <= 199; i++) series.record(90_000_000L + i * 10_000_000L);
        var run = series.summarize(2.08);
        assertEquals(10, run.p99Ms());
        assertEquals(20, run.slowestPercentFps());
        assertEquals(90, run.longestMs());
    }

    @Test void countsBufferUpdatesIndependentlyAndIgnoresLateFrames() {
        var trial = new FrameTrial();
        trial.uploaded(1);
        trial.rendered(1, -1, 2_000_000, null, 1920, 1080, 0, 2048, true);
        trial.rendered(2, -1, -1, null, 1920, 1080, 0, 2048, true);
        var run = trial.finish();
        trial.uploaded(2);
        assertEquals(2, run.render().frames());
        assertEquals(1, run.fxBufferUpdates().frames());
        assertEquals(1, run.gpuSamples());
        assertEquals(2.0, run.gpuMeanMs());
        assertEquals(-1, run.renderCpuMeanMs());
        assertEquals(1, trial.finish().fxBufferUpdates().frames());
    }
}
