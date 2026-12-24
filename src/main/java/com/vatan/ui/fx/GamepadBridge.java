package com.vatan.ui.fx;

import javafx.application.Platform;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWGamepadState;

import java.util.Arrays;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Güvenli GLFW oyun kolu (Gamepad / Xbox / DualSense / Steam Input) köprüsü.
 *
 * <p>Thread-safety (FAZ 1 KRİTİK düzeltmesi): GLFW joystick API'leri yalnızca GLFW
 * bağlamına sahip iş parçacığından ({@code LwjglOffscreenRenderer.glLoop})
 * {@link #pollOnGlThread()} aracılığıyla çağrılır. Arka plan thread'i açılmaz ve
 * {@code glfwTerminate()} ile yarış (SIGSEGV) riski sıfırlanır.</p>
 */
public final class GamepadBridge {

    public enum GamepadEvent {
        DPAD_UP, DPAD_DOWN, DPAD_LEFT, DPAD_RIGHT,
        BUTTON_A, BUTTON_B, BUTTON_X, BUTTON_Y,
        START, LEFT_BUMPER, RIGHT_BUMPER
    }

    @FunctionalInterface
    public interface Listener {
        void onGamepadEvent(GamepadEvent event);
    }

    private static final AtomicBoolean GLFW_READY = new AtomicBoolean(false);
    private static final CopyOnWriteArrayList<GamepadBridge> ACTIVE_BRIDGES = new CopyOnWriteArrayList<>();
    private static long lastPollNs = 0L;
    private static final long POLL_INTERVAL_NS = 40_000_000L; // 25 Hz

    private final Listener listener;
    private final AtomicBoolean active = new AtomicBoolean(false);
    private volatile boolean connected = false;
    private volatile String controllerName = "";
    private final byte[] prevButtons = new byte[15];

    public GamepadBridge(Listener listener) {
        this.listener = listener;
    }

    public static void setGlfwActive(boolean ready) {
        GLFW_READY.set(ready);
        if (!ready) {
            for (GamepadBridge b : ACTIVE_BRIDGES) {
                b.connected = false;
                b.controllerName = "";
                synchronized (b.prevButtons) {
                    Arrays.fill(b.prevButtons, (byte) 0);
                }
            }
        }
    }

    /**
     * Yalnızca GLFW ana/render iş parçacığından ({@code glLoop}) çağrılmalıdır.
     */
    public static void pollOnGlThread() {
        if (!GLFW_READY.get() || ACTIVE_BRIDGES.isEmpty()) return;
        long now = System.nanoTime();
        if (now - lastPollNs < POLL_INTERVAL_NS) return;
        lastPollNs = now;
        for (GamepadBridge bridge : ACTIVE_BRIDGES) {
            bridge.pollOnceInternal();
        }
    }

    public boolean isConnected() {
        return connected;
    }

    public String getControllerName() {
        return connected ? controllerName : "";
    }

    public synchronized void start() {
        if (!active.compareAndSet(false, true)) return;
        ACTIVE_BRIDGES.addIfAbsent(this);
    }

    private void pollOnceInternal() {
        if (!active.get() || !GLFW_READY.get()) {
            connected = false;
            return;
        }
        try {
            int jid = GLFW.GLFW_JOYSTICK_1;
            if (!GLFW.glfwJoystickPresent(jid) || !GLFW.glfwJoystickIsGamepad(jid)) {
                connected = false;
                controllerName = "";
                synchronized (prevButtons) {
                    Arrays.fill(prevButtons, (byte) 0);
                }
                return;
            }
            if (!connected) {
                String name = GLFW.glfwGetGamepadName(jid);
                controllerName = (name == null || name.isBlank()) ? "Gamepad" : name;
                connected = true;
            }
            try (GLFWGamepadState state = GLFWGamepadState.calloc()) {
                if (!GLFW.glfwGetGamepadState(jid, state)) return;
                checkBtn(state, GLFW.GLFW_GAMEPAD_BUTTON_A, GamepadEvent.BUTTON_A);
                checkBtn(state, GLFW.GLFW_GAMEPAD_BUTTON_B, GamepadEvent.BUTTON_B);
                checkBtn(state, GLFW.GLFW_GAMEPAD_BUTTON_X, GamepadEvent.BUTTON_X);
                checkBtn(state, GLFW.GLFW_GAMEPAD_BUTTON_Y, GamepadEvent.BUTTON_Y);
                checkBtn(state, GLFW.GLFW_GAMEPAD_BUTTON_START, GamepadEvent.START);
                checkBtn(state, GLFW.GLFW_GAMEPAD_BUTTON_LEFT_BUMPER, GamepadEvent.LEFT_BUMPER);
                checkBtn(state, GLFW.GLFW_GAMEPAD_BUTTON_RIGHT_BUMPER, GamepadEvent.RIGHT_BUMPER);
                checkBtn(state, GLFW.GLFW_GAMEPAD_BUTTON_DPAD_UP, GamepadEvent.DPAD_UP);
                checkBtn(state, GLFW.GLFW_GAMEPAD_BUTTON_DPAD_DOWN, GamepadEvent.DPAD_DOWN);
                checkBtn(state, GLFW.GLFW_GAMEPAD_BUTTON_DPAD_LEFT, GamepadEvent.DPAD_LEFT);
                checkBtn(state, GLFW.GLFW_GAMEPAD_BUTTON_DPAD_RIGHT, GamepadEvent.DPAD_RIGHT);
            }
        } catch (Throwable ignored) {
            connected = false;
        }
    }

    private void checkBtn(GLFWGamepadState state, int btn, GamepadEvent ev) {
        if (btn < 0 || btn >= prevButtons.length) return;
        byte now = state.buttons(btn);
        boolean pressed;
        synchronized (prevButtons) {
            pressed = now == GLFW.GLFW_PRESS && prevButtons[btn] != GLFW.GLFW_PRESS;
            prevButtons[btn] = now;
        }
        if (pressed && listener != null) {
            Platform.runLater(() -> listener.onGamepadEvent(ev));
        }
    }

    public synchronized void stop() {
        active.set(false);
        ACTIVE_BRIDGES.remove(this);
        connected = false;
        controllerName = "";
        synchronized (prevButtons) {
            Arrays.fill(prevButtons, (byte) 0);
        }
    }
}
