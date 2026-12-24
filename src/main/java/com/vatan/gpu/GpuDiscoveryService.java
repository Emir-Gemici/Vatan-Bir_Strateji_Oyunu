package com.vatan.gpu;

import org.lwjgl.PointerBuffer;
import org.lwjgl.system.Configuration;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VK10;
import org.lwjgl.vulkan.VkApplicationInfo;
import org.lwjgl.vulkan.VkInstance;
import org.lwjgl.vulkan.VkInstanceCreateInfo;
import org.lwjgl.vulkan.VkMemoryHeap;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.lwjgl.vulkan.VkPhysicalDeviceMemoryProperties;
import org.lwjgl.vulkan.VkPhysicalDeviceProperties;

import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * Platformlar arası (Windows / Linux) fiziksel GPU keşif ve 4 kademeli seçim politikası servisi.
 * Öncelikle LWJGL Vulkan üzerinden hızlı (&lt;15 ms) donanım taraması yapar; Vulkan yükleyicisi
 * yoksa Linux sysfs veya güvenli asgari adaptör listesine düşer.
 */
public final class GpuDiscoveryService {

    public record GpuSelectionPlan(
            GpuAdapterInfo targetAdapter,
            GpuPreference preference,
            String nativeHostMode,
            String manualPinLimitationNote,
            String fallbackReason
    ) {
        public boolean prefersPowerSaveHost() {
            return "POWERSAVE".equals(nativeHostMode);
        }
    }

    private static volatile List<GpuAdapterInfo> cachedAdapters;

    private GpuDiscoveryService() {
    }

    public static List<GpuAdapterInfo> enumerateAdapters() {
        List<GpuAdapterInfo> existing = cachedAdapters;
        if (existing != null) {
            return existing;
        }
        List<GpuAdapterInfo> found = enumerateViaVulkan();
        if (found.isEmpty()) {
            found = enumerateViaLinuxSysfs();
        }
        if (found.isEmpty()) {
            found = List.of(new GpuAdapterInfo(
                    "default:0", "System Default Graphics Adapter", "Unknown",
                    GpuAdapterInfo.AdapterKind.UNKNOWN, 0, "Unknown", "", true
            ));
        }
        List<GpuAdapterInfo> immutable = List.copyOf(found);
        cachedAdapters = immutable;
        return immutable;
    }

    public static void clearCache() {
        cachedAdapters = null;
    }

    private static List<GpuAdapterInfo> enumerateViaVulkan() {
        List<GpuAdapterInfo> result = new ArrayList<>();
        VkInstance instance = null;
        VkApplicationInfo appInfo = null;
        VkInstanceCreateInfo ci = null;
        java.nio.ByteBuffer appNameBuf = null;
        java.nio.ByteBuffer engNameBuf = null;
        try {
            // Blackwell (RTX 5080) & modern drivers expose 250+ extensions, overflowing default 64 KB MemoryStack.
            Integer curSize = Configuration.STACK_SIZE.get();
            if (curSize == null || curSize < 512) {
                Configuration.STACK_SIZE.set(512);
            }
            appNameBuf = org.lwjgl.system.MemoryUtil.memUTF8("VATAN-GpuProbe");
            engNameBuf = org.lwjgl.system.MemoryUtil.memUTF8("VATAN-Engine");
            appInfo = VkApplicationInfo.calloc()
                    .sType(VK10.VK_STRUCTURE_TYPE_APPLICATION_INFO)
                    .pApplicationName(appNameBuf)
                    .applicationVersion(VK10.VK_MAKE_VERSION(6, 0, 0))
                    .pEngineName(engNameBuf)
                    .engineVersion(VK10.VK_MAKE_VERSION(6, 0, 0))
                    .apiVersion(VK10.VK_API_VERSION_1_0);
            ci = VkInstanceCreateInfo.calloc()
                    .sType(VK10.VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO)
                    .pApplicationInfo(appInfo);

            try (MemoryStack stack = MemoryStack.create(1024 * 1024).push()) {
                PointerBuffer pInst = stack.mallocPointer(1);
                int rc = VK10.vkCreateInstance(ci, null, pInst);
                if (rc != VK10.VK_SUCCESS || pInst.get(0) == 0L) {
                    return List.of();
                }
                instance = new VkInstance(pInst.get(0), ci);

                IntBuffer countBuf = stack.mallocInt(1);
                rc = VK10.vkEnumeratePhysicalDevices(instance, countBuf, null);
                int count = (rc == VK10.VK_SUCCESS) ? countBuf.get(0) : 0;
                if (count <= 0) {
                    return List.of();
                }
                PointerBuffer devices = stack.mallocPointer(count);
                rc = VK10.vkEnumeratePhysicalDevices(instance, countBuf, devices);
                if (rc != VK10.VK_SUCCESS) {
                    return List.of();
                }

                VkPhysicalDeviceProperties props = VkPhysicalDeviceProperties.calloc(stack);
                VkPhysicalDeviceMemoryProperties memProps = VkPhysicalDeviceMemoryProperties.calloc(stack);
                for (int i = 0; i < count; i++) {
                    VkPhysicalDevice dev = new VkPhysicalDevice(devices.get(i), instance);
                    VK10.vkGetPhysicalDeviceProperties(dev, props);
                    VK10.vkGetPhysicalDeviceMemoryProperties(dev, memProps);

                    String name = props.deviceNameString();
                    int vendorId = props.vendorID();
                    String vendor = GpuAdapterInfo.vendorFromPciId(vendorId);
                    GpuAdapterInfo.AdapterKind kind = switch (props.deviceType()) {
                        case VK10.VK_PHYSICAL_DEVICE_TYPE_DISCRETE_GPU -> GpuAdapterInfo.AdapterKind.DISCRETE;
                        case VK10.VK_PHYSICAL_DEVICE_TYPE_INTEGRATED_GPU -> GpuAdapterInfo.AdapterKind.INTEGRATED;
                        case VK10.VK_PHYSICAL_DEVICE_TYPE_VIRTUAL_GPU -> GpuAdapterInfo.AdapterKind.VIRTUAL;
                        case VK10.VK_PHYSICAL_DEVICE_TYPE_CPU -> GpuAdapterInfo.AdapterKind.SOFTWARE;
                        default -> GpuAdapterInfo.AdapterKind.UNKNOWN;
                    };

                    long vramBytes = 0L;
                    int heapCount = memProps.memoryHeapCount();
                    for (int h = 0; h < heapCount; h++) {
                        VkMemoryHeap heap = memProps.memoryHeaps(h);
                        if ((heap.flags() & VK10.VK_MEMORY_HEAP_DEVICE_LOCAL_BIT) != 0) {
                            vramBytes += heap.size();
                        }
                    }
                    long vramMb = vramBytes / (1024L * 1024L);
                    String drv = formatVulkanDriverVersion(vendorId, props.driverVersion());
                    String id = String.format(Locale.ROOT, "vk:%04x:%04x:%d", vendorId, props.deviceID(), i);
                    result.add(new GpuAdapterInfo(id, name, vendor, kind, vramMb, drv, "", i == 0));
                }
            }
        } catch (Throwable ignored) {
            return List.of();
        } finally {
            if (instance != null) {
                try {
                    VK10.vkDestroyInstance(instance, null);
                } catch (Throwable ignored) { }
            }
            if (ci != null) ci.free();
            if (appInfo != null) appInfo.free();
            if (appNameBuf != null) org.lwjgl.system.MemoryUtil.memFree(appNameBuf);
            if (engNameBuf != null) org.lwjgl.system.MemoryUtil.memFree(engNameBuf);
        }
        return result;
    }

    private static String formatVulkanDriverVersion(int vendorId, int raw) {
        if (vendorId == 0x10DE) {
            int major = (raw >>> 22) & 0x3FF;
            int minor = (raw >>> 14) & 0xFF;
            int sec = (raw >>> 6) & 0xFF;
            int tert = raw & 0x3F;
            return String.format(Locale.ROOT, "%d.%02d.%d.%d", major, minor, sec, tert);
        }
        return VK10.VK_VERSION_MAJOR(raw) + "." + VK10.VK_VERSION_MINOR(raw) + "." + VK10.VK_VERSION_PATCH(raw);
    }

    private static List<GpuAdapterInfo> enumerateViaLinuxSysfs() {
        Path drm = Path.of("/sys/class/drm");
        if (!Files.isDirectory(drm)) {
            return List.of();
        }
        List<GpuAdapterInfo> list = new ArrayList<>();
        try (Stream<Path> stream = Files.list(drm)) {
            List<Path> cards = stream
                    .filter(p -> p.getFileName().toString().matches("card\\d+"))
                    .sorted()
                    .toList();
            for (int i = 0; i < cards.size(); i++) {
                try {
                    Path card = cards.get(i);
                    Path vendorFile = card.resolve("device/vendor");
                    if (!Files.exists(vendorFile)) continue;
                    String vHex = Files.readString(vendorFile).trim().toLowerCase(Locale.ROOT);
                    int vid = vHex.startsWith("0x") ? Integer.parseInt(vHex.substring(2), 16) : 0;
                    String vendor = GpuAdapterInfo.vendorFromPciId(vid);
                    GpuAdapterInfo.AdapterKind kind = (vid == 0x10DE || vid == 0x1002)
                            ? GpuAdapterInfo.AdapterKind.DISCRETE
                            : GpuAdapterInfo.AdapterKind.INTEGRATED;
                    list.add(new GpuAdapterInfo("drm:" + card.getFileName(), vendor + " (" + card.getFileName() + ")",
                            vendor, kind, 0, "DRM/Mesa", "", i == 0));
                } catch (Throwable ignoredCard) {
                    // Skip unreadable card safely so other GPUs remain visible
                }
            }
        } catch (Throwable ignored) {
            return List.of();
        }
        return list;
    }

    /**
     * Katı 4 kademeli GPU seçim politikası:
     * 1. Kullanıcının açıkça seçtiği adaptör (MANUAL ve mevcut/uyumlu ise).
     * 2. En yüksek VRAM'li uyumlu harici GPU.
     * 3. Entegre GPU.
     * 4. Güvenli yazılımsal grafik modu.
     */
    public static GpuSelectionPlan selectTargetAdapter(List<GpuAdapterInfo> adapters,
                                                       GpuPreference preference,
                                                       String manualGpuId) {
        GpuPreference pref = preference == null ? GpuPreference.AUTO_DGPU : preference;
        if (adapters == null || adapters.isEmpty()) {
            GpuAdapterInfo fallback = new GpuAdapterInfo("sw:0", "Software Fallback", "Software",
                    GpuAdapterInfo.AdapterKind.SOFTWARE, 0, "N/A", "", false);
            return new GpuSelectionPlan(fallback, pref, "POWERSAVE", "", "No hardware GPU detected");
        }

        List<GpuAdapterInfo> discretes = adapters.stream()
                .filter(GpuAdapterInfo::isDiscrete)
                .sorted(Comparator.comparingLong(GpuAdapterInfo::dedicatedVramMb).reversed())
                .toList();
        List<GpuAdapterInfo> integrateds = adapters.stream()
                .filter(GpuAdapterInfo::isIntegrated)
                .toList();
        List<GpuAdapterInfo> softwares = adapters.stream()
                .filter(GpuAdapterInfo::isSoftware)
                .toList();

        // 1) Explicit MANUAL selection
        if (pref == GpuPreference.MANUAL && manualGpuId != null && !manualGpuId.isBlank()) {
            for (GpuAdapterInfo a : adapters) {
                if (a.id().equalsIgnoreCase(manualGpuId.trim()) || a.name().equalsIgnoreCase(manualGpuId.trim())) {
                    String host = a.isIntegrated() || a.isSoftware() ? "POWERSAVE" : "DISCRETE";
                    String limitNote = "";
                    if (discretes.size() > 1 && a.isDiscrete()) {
                        limitNote = "Birden fazla harici GPU algılandı: standart OpenGL sürücüsü (WGL_NV_gpu_affinity olmadan) "
                                + "tekil adaptör sabitlemeyi garanti edemez; Windows Grafik Ayarları üzerinden de seçilebilir.";
                    }
                    return new GpuSelectionPlan(a, pref, host, limitNote, "");
                }
            }
            // Requested manual GPU missing -> honest fallback to tier 2/3/4
            GpuSelectionPlan auto = selectAutoDiscreteOrFallback(discretes, integrateds, softwares, adapters, pref);
            return new GpuSelectionPlan(auto.targetAdapter(), pref, auto.nativeHostMode(), auto.manualPinLimitationNote(),
                    "Seçilen manuel GPU bulunamadı (" + manualGpuId + "); otomatik önceliğe düşüldü.");
        }

        // Power saving explicitly prefers integrated GPU
        if (pref == GpuPreference.POWER_SAVING) {
            if (!integrateds.isEmpty()) {
                return new GpuSelectionPlan(integrateds.get(0), pref, "POWERSAVE", "", "");
            }
            if (!discretes.isEmpty()) {
                return new GpuSelectionPlan(discretes.get(0), pref, "POWERSAVE", "",
                        "Entegre GPU bulunamadı; mevcut harici GPU düşük güç profiliyle kullanılıyor.");
            }
            return new GpuSelectionPlan(adapters.get(0), pref, "POWERSAVE", "",
                    "Entegre GPU bulunamadı; varsayılan adaptör kullanılıyor.");
        }

        // 2-4) AUTO_DGPU / HIGH_PERFORMANCE
        return selectAutoDiscreteOrFallback(discretes, integrateds, softwares, adapters, pref);
    }

    private static GpuSelectionPlan selectAutoDiscreteOrFallback(List<GpuAdapterInfo> discretes,
                                                                 List<GpuAdapterInfo> integrateds,
                                                                 List<GpuAdapterInfo> softwares,
                                                                 List<GpuAdapterInfo> all,
                                                                 GpuPreference pref) {
        if (!discretes.isEmpty()) {
            return new GpuSelectionPlan(discretes.get(0), pref, "DISCRETE", "", "");
        }
        if (!integrateds.isEmpty()) {
            return new GpuSelectionPlan(integrateds.get(0), pref, "POWERSAVE", "",
                    "Harici GPU bulunamadı; entegre GPU kullanılıyor.");
        }
        if (!softwares.isEmpty()) {
            return new GpuSelectionPlan(softwares.get(0), pref, "POWERSAVE", "",
                    "Donanım GPU bulunamadı; güvenli yazılımsal grafik modu kullanılıyor.");
        }
        return new GpuSelectionPlan(all.get(0), pref, "DISCRETE", "", "");
    }
}
