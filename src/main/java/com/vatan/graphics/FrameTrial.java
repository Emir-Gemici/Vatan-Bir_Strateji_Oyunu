package com.vatan.graphics;

import com.vatan.ui.model.GraphicsSettings;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.Arrays;

import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL33.GL_TIME_ELAPSED;
import static org.lwjgl.opengl.GL33.glGetQueryObjectui64;

/** Full-duration timings for the opt-in benchmark. All GL handles stay on the render thread. */
public final class FrameTrial {
    public record Samples(int frames, int intervals, double fps, double p95Ms, double p99Ms,
                          double slowestPercentFps, int over50Ms, double longestMs) {}
    public record Result(double elapsedSec, Samples render, Samples fxBufferUpdates,
                         int renderWidth, int renderHeight, int effectiveMsaa, int shadowSize, boolean hdr,
                         GraphicsSettings settings, int gpuSamples, double gpuMeanMs, double renderCpuMeanMs) {}

    static final class Series {
        private long last;
        private int frames, size;
        private double[] intervals = new double[4096];

        void record(long ns) {
            if (frames > 0 && ns > last) {
                if (size == intervals.length) intervals = Arrays.copyOf(intervals, size * 2);
                intervals[size++] = (ns - last) / 1_000_000d;
            }
            last = ns;
            frames++;
        }

        Samples summarize(double seconds) {
            double fps = seconds > 0 ? frames / seconds : 0;
            if (size == 0) return new Samples(frames, 0, fps, 0, 0, 0, 0, 0);
            double[] sorted = Arrays.copyOf(intervals, size);
            Arrays.sort(sorted);
            int tail = (size + 99) / 100;
            int over50 = 0;
            double sum = 0;
            for (int i = size - 1; i >= 0; i--) {
                if (sorted[i] > 50) over50++;
                if (i >= size - tail) sum += sorted[i];
            }
            return new Samples(frames, size, fps, sorted[(int) Math.ceil(size * .95) - 1],
                    sorted[(int) Math.ceil(size * .99) - 1], 1000d * tail / sum, over50, sorted[size - 1]);
        }
    }

    private final Series render = new Series();
    private final Series fx = new Series();
    private final ThreadMXBean threads = ManagementFactory.getThreadMXBean();
    private final boolean cpuAvailable = threads.isCurrentThreadCpuTimeSupported() && threads.isThreadCpuTimeEnabled();
    private final long start = System.nanoTime();
    private boolean finished;
    private int width, height, samples, shadow;
    private boolean hdr;
    private GraphicsSettings settings;
    private long gpuNs, cpuNs;
    private int gpuSamples, cpuSamples;

    long cpuNow() {
        return cpuAvailable ? threads.getCurrentThreadCpuTime() : -1;
    }

    synchronized void rendered(long now, long cpuStart, long gpuElapsed, GraphicsSettings gs,
                               int width, int height, int samples, int shadow, boolean hdr) {
        if (finished) return;
        render.record(now);
        this.width = width;
        this.height = height;
        this.samples = samples;
        this.shadow = shadow;
        this.hdr = hdr;
        settings = gs;
        long cpuEnd = cpuNow();
        if (cpuStart >= 0 && cpuEnd >= cpuStart) {
            cpuNs += cpuEnd - cpuStart;
            cpuSamples++;
        }
        if (gpuElapsed > 0) {
            gpuNs += gpuElapsed;
            gpuSamples++;
        }
    }

    synchronized void uploaded(long now) {
        if (!finished) fx.record(now);
    }

    synchronized Result finish() {
        finished = true;
        double duration = (System.nanoTime() - start) / 1_000_000_000d;
        return new Result(duration, render.summarize(duration), fx.summarize(duration),
                width, height, samples, shadow, hdr, settings, gpuSamples,
                gpuSamples == 0 ? -1 : gpuNs / 1e6 / gpuSamples,
                cpuSamples == 0 ? -1 : cpuNs / 1e6 / cpuSamples);
    }

    /** Query results are polled, never awaited. A busy queue leaves the frame untimed. */
    static final class Timer {
        private final int[] queries = new int[8];
        private final boolean[] pending = new boolean[queries.length];
        private FrameTrial owner;
        private int cursor;
        private boolean active;

        long begin(FrameTrial trial) {
            if (trial != owner) {
                dispose();
                owner = trial;
            }
            if (trial == null) return -1;
            if (queries[cursor] == 0) queries[cursor] = glGenQueries();
            int query = queries[cursor];
            long result = -1;
            if (pending[cursor]) {
                if (glGetQueryObjecti(query, GL_QUERY_RESULT_AVAILABLE) == 0) return -1;
                result = glGetQueryObjectui64(query, GL_QUERY_RESULT);
                pending[cursor] = false;
            }
            glBeginQuery(GL_TIME_ELAPSED, query);
            active = true;
            return result;
        }

        void end() {
            if (!active) return;
            glEndQuery(GL_TIME_ELAPSED);
            active = false;
            pending[cursor] = true;
            cursor = (cursor + 1) % queries.length;
        }

        void dispose() {
            end();
            for (int i = 0; i < queries.length; i++) {
                if (queries[i] != 0) glDeleteQueries(queries[i]);
                queries[i] = 0;
                pending[i] = false;
            }
            owner = null;
            cursor = 0;
        }
    }
}
