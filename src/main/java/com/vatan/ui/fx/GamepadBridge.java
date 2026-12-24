package com.vatan.ui.fx;

import javafx.application.Platform;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWGamepadState;

import java.util.Arrays;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Güvenli GLFW oyun kolu (Gamepad / Xbox / DualSense / Steam Input) köprüsü.
 * Yalnızca GLFW yaşam döngüsü aktifken yoklama yapar; kapanışta güvenli biçimde durur.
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
    private final Listener listener;
    private final AtomicBoolean active = new AtomicBoolean(false);
    private volatile boolean connected = false;
    private volatile String controllerName = "";
    private volatile ScheduledExecutorService poller;
    private final byte[] prevButtons = new byte[15];

    public GamepadBridge(Listener listener) {
        this.listener = listener;
    }

    public static void setGlfwActive(boolean ready) {
        GLFW_READY.set(ready);
    }

    public boolean isConnected() {
        return connected;
    }

    public String getControllerName() {
        return connected ? controllerName : "";
    }

    public synchronized void start() {
        if (!active.compareAndSet(false, true)) return;
        ScheduledExecutorService exec = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "vatan-gamepad-poller");
            t.setDaemon(true);
            return t;
        });
        poller = exec;
        exec.scheduleAtFixedRate(this::pollOnce, 600, 40, TimeUnit.MILLISECONDS);
    }

    private void pollOnce() {
        if (!active.get() || !GLFW_READY.get()) {
            connected = false;
            return;
        }
        try {
            int jid = GLFW.GLFW_JOYSTICK_1;
            if (!GLFW.glfwJoystickPresent(jid) || !GLFW.glfwJoystickIsGamepad(jid)) {
                connected = false;
                controllerName = "";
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
        if (now == GLFW.GLFW_PRESS && prevButtons[btn] != GLFW.GLFW_PRESS) {
            if (listener != null) {
                Platform.runLater(() -> listener.onGamepadEvent(ev));
            }
        }
        prevButtons[btn] = now;
    }

    public synchronized void stop() {
        active.set(false);
        connected = false;
        Arrays.fill(prevButtons, (byte) 0);
        ScheduledExecutorService exec = poller;
        poller = null;
        if (exec != null) {
            exec.shutdownNow();
            try {
                exec.awaitTermination(300, TimeUnit.MILLISECONDS);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
