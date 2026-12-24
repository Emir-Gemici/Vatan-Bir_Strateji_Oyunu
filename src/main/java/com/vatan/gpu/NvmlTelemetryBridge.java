package com.vatan.gpu;

import org.lwjgl.PointerBuffer;
import org.lwjgl.system.JNI;
import org.lwjgl.system.Library;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.Platform;
import org.lwjgl.system.SharedLibrary;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;

/**
 * NVIDIA Management Library ({@code nvml.dll} / {@code libnvidia-ml.so.1}) için
 * LWJGL dinamik yükleme köprüsü. NVIDIA sürücüsü veya NVML bulunmadığında
 * sessizce no-op moda geçer ve sıfır hata üretir.
 */
public final class NvmlTelemetryBridge {

    public record NvmlSample(
            String name,
            String driverVersion,
            long vramUsedMb,
            long vramTotalMb,
            int gpuUtilPct,
            int memUtilPct,
            double powerWatts,
            int tempCelsius
    ) {
        public NvmlSample(String name, String driverVersion, long vramUsedMb, long vramTotalMb,
                          int gpuUtilPct, int memUtilPct, double powerWatts) {
            this(name, driverVersion, vramUsedMb, vramTotalMb, gpuUtilPct, memUtilPct, powerWatts, -1);
        }
    }

    private static volatile SharedLibrary lib;
    private static volatile boolean initAttempted = false;
    private static volatile boolean available = false;
    private static volatile long deviceHandle = 0L;

    private static long fnShutdown;
    private static long fnGetName;
    private static long fnGetDriver;
    private static long fnGetMemInfo;
    private static long fnGetUtil;
    private static long fnGetPower;
    private static long fnGetTemp;
    private static volatile String cachedName = "NVIDIA GPU";
    private static volatile String cachedDriver = "Unknown";

    private NvmlTelemetryBridge() {
    }

    public static synchronized boolean ensureInitialized() {
        if (initAttempted) {
            return available;
        }
        initAttempted = true;
        try {
            String libName = Platform.get() == Platform.WINDOWS ? "nvml" : "nvidia-ml";
            SharedLibrary loaded = Library.loadNative(NvmlTelemetryBridge.class, "com.vatan.gpu", libName, false);
            long fnInit = loaded.getFunctionAddress("nvmlInit_v2");
            long fnCount = loaded.getFunctionAddress("nvmlDeviceGetCount_v2");
            long fnHandle = loaded.getFunctionAddress("nvmlDeviceGetHandleByIndex_v2");
            fnShutdown = loaded.getFunctionAddress("nvmlShutdown");
            fnGetName = loaded.getFunctionAddress("nvmlDeviceGetName");
            fnGetDriver = loaded.getFunctionAddress("nvmlSystemGetDriverVersion");
            fnGetMemInfo = loaded.getFunctionAddress("nvmlDeviceGetMemoryInfo");
            fnGetUtil = loaded.getFunctionAddress("nvmlDeviceGetUtilizationRates");
            fnGetPower = loaded.getFunctionAddress("nvmlDeviceGetPowerUsage");
            fnGetTemp = loaded.getFunctionAddress("nvmlDeviceGetTemperature");

            if (fnInit == 0 || fnCount == 0 || fnHandle == 0 || fnGetMemInfo == 0) {
                loaded.free();
                return false;
            }
            if (JNI.callI(fnInit) != 0) {
                loaded.free();
                return false;
            }
            try (MemoryStack stack = MemoryStack.stackPush()) {
                IntBuffer countBuf = stack.callocInt(1);
                if (JNI.callPI(MemoryUtil.memAddress(countBuf), fnCount) != 0 || countBuf.get(0) <= 0) {
                    if (fnShutdown != 0) JNI.callI(fnShutdown);
                    loaded.free();
                    return false;
                }
                PointerBuffer handleBuf = stack.callocPointer(1);
                if (JNI.callPI(0, MemoryUtil.memAddress(handleBuf), fnHandle) != 0 || handleBuf.get(0) == 0L) {
                    if (fnShutdown != 0) JNI.callI(fnShutdown);
                    loaded.free();
                    return false;
                }
                deviceHandle = handleBuf.get(0);
                // Cache static device name & driver version once (avoids redundant GL-thread calls)
                if (fnGetName != 0) {
                    ByteBuffer buf = stack.calloc(96);
                    if (JNI.callPPI(deviceHandle, MemoryUtil.memAddress(buf), 96, fnGetName) == 0) {
                        String s = MemoryUtil.memASCIISafe(MemoryUtil.memAddress(buf));
                        if (s != null && !s.isBlank()) cachedName = s.trim();
                    }
                }
                if (fnGetDriver != 0) {
                    ByteBuffer buf = stack.calloc(80);
                    if (JNI.callPI(MemoryUtil.memAddress(buf), 80, fnGetDriver) == 0) {
                        String s = MemoryUtil.memASCIISafe(MemoryUtil.memAddress(buf));
                        if (s != null && !s.isBlank()) cachedDriver = s.trim();
                    }
                }
            }
            lib = loaded;
            available = true;
            return true;
        } catch (Throwable ignored) {
            available = false;
            return false;
        }
    }

    public static boolean isAvailable() {
        return ensureInitialized();
    }

    public static synchronized NvmlSample poll() {
        if (!ensureInitialized() || deviceHandle == 0L) {
            return null;
        }
        try (MemoryStack stack = MemoryStack.stackPush()) {
            String name = cachedName;
            String driver = cachedDriver;
            long totalMb = -1;
            long usedMb = -1;
            if (fnGetMemInfo != 0) {
                // struct nvmlMemory_t { unsigned long long total, free, used; } = 24 bytes
                LongBuffer mem = stack.callocLong(3);
                if (JNI.callPPI(deviceHandle, MemoryUtil.memAddress(mem), fnGetMemInfo) == 0) {
                    totalMb = mem.get(0) / (1024L * 1024L);
                    usedMb = mem.get(2) / (1024L * 1024L);
                }
            }
            int gpuUtil = -1;
            int memUtil = -1;
            if (fnGetUtil != 0) {
                // struct nvmlUtilization_t { unsigned int gpu, memory; } = 8 bytes
                IntBuffer util = stack.callocInt(2);
                if (JNI.callPPI(deviceHandle, MemoryUtil.memAddress(util), fnGetUtil) == 0) {
                    gpuUtil = util.get(0);
                    memUtil = util.get(1);
                }
            }
            double powerW = -1.0;
            if (fnGetPower != 0) {
                IntBuffer mw = stack.callocInt(1);
                if (JNI.callPPI(deviceHandle, MemoryUtil.memAddress(mw), fnGetPower) == 0) {
                    powerW = mw.get(0) / 1000.0;
                }
            }
            int tempC = -1;
            if (fnGetTemp != 0) {
                // NVML_TEMPERATURE_GPU = 0
                IntBuffer tb = stack.callocInt(1);
                if (JNI.callPPI(deviceHandle, 0, MemoryUtil.memAddress(tb), fnGetTemp) == 0) {
                    tempC = tb.get(0);
                }
            }
            return new NvmlSample(name, driver, usedMb, totalMb, gpuUtil, memUtil, powerW, tempC);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static synchronized void shutdown() {
        if (available && fnShutdown != 0) {
            try {
                JNI.callI(fnShutdown);
            } catch (Throwable ignored) { }
        }
        available = false;
        deviceHandle = 0L;
        if (lib != null) {
            try {
                lib.free();
            } catch (Throwable ignored) { }
            lib = null;
        }
        initAttempted = false;
    }
}
