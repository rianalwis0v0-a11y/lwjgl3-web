package org.lwjgl.glfw;

import java.nio.DoubleBuffer;
import java.nio.IntBuffer;
import java.nio.FloatBuffer;

import org.lwjglx.browser.glfw.BrowserGLFW;

/**
 * A deliberately small, TeaVM-compatible GLFW facade for browser builds.
 *
 * <p>This class is not a complete replacement for LWJGL's generated GLFW
 * bindings. It implements only the single-canvas window and polling subset
 * listed in browser-teavm/GLFW_COMPATIBILITY.md. A browser window handle is
 * the opaque value {@code 1}; native monitor, shared-context and multi-window
 * behavior are not available.</p>
 */
public final class GLFW {
    public static final int GLFW_RELEASE = BrowserGLFW.RELEASE;
    public static final int GLFW_PRESS = BrowserGLFW.PRESS;
    public static final int GLFW_REPEAT = BrowserGLFW.REPEAT;
    public static final int GLFW_TRUE = 1;
    public static final int GLFW_FALSE = 0;

    // Window attributes with browser-native equivalents.
    public static final int GLFW_FOCUSED = 0x00020001;
    public static final int GLFW_ICONIFIED = 0x00020002;
    public static final int GLFW_VISIBLE = 0x00020004;

    // The browser supports the GLFW cursor input mode on its single canvas.
    public static final int GLFW_CURSOR = 0x00033001;
    public static final int GLFW_CURSOR_NORMAL = 0x00034001;
    public static final int GLFW_CURSOR_HIDDEN = 0x00034002;
    public static final int GLFW_CURSOR_DISABLED = 0x00034003;

    public static final int GLFW_KEY_UNKNOWN = BrowserGLFW.KEY_UNKNOWN;
    public static final int GLFW_KEY_SPACE = BrowserGLFW.KEY_SPACE;
    public static final int GLFW_KEY_ESCAPE = BrowserGLFW.KEY_ESCAPE;
    public static final int GLFW_KEY_ENTER = BrowserGLFW.KEY_ENTER;
    public static final int GLFW_KEY_TAB = BrowserGLFW.KEY_TAB;
    public static final int GLFW_KEY_BACKSPACE = BrowserGLFW.KEY_BACKSPACE;
    public static final int GLFW_KEY_RIGHT = BrowserGLFW.KEY_RIGHT;
    public static final int GLFW_KEY_LEFT = BrowserGLFW.KEY_LEFT;
    public static final int GLFW_KEY_DOWN = BrowserGLFW.KEY_DOWN;
    public static final int GLFW_KEY_UP = BrowserGLFW.KEY_UP;
    public static final int GLFW_KEY_A = BrowserGLFW.KEY_A;
    public static final int GLFW_KEY_D = BrowserGLFW.KEY_D;
    public static final int GLFW_KEY_S = BrowserGLFW.KEY_S;
    public static final int GLFW_KEY_W = BrowserGLFW.KEY_W;
    public static final int GLFW_KEY_APOSTROPHE = 39;
    public static final int GLFW_KEY_COMMA = 44;
    public static final int GLFW_KEY_MINUS = 45;
    public static final int GLFW_KEY_PERIOD = 46;
    public static final int GLFW_KEY_SLASH = 47;
    public static final int GLFW_KEY_0 = 48;
    public static final int GLFW_KEY_1 = 49;
    public static final int GLFW_KEY_2 = 50;
    public static final int GLFW_KEY_3 = 51;
    public static final int GLFW_KEY_4 = 52;
    public static final int GLFW_KEY_5 = 53;
    public static final int GLFW_KEY_6 = 54;
    public static final int GLFW_KEY_7 = 55;
    public static final int GLFW_KEY_8 = 56;
    public static final int GLFW_KEY_9 = 57;
    public static final int GLFW_KEY_SEMICOLON = 59;
    public static final int GLFW_KEY_EQUAL = 61;
    public static final int GLFW_KEY_B = 66;
    public static final int GLFW_KEY_C = 67;
    public static final int GLFW_KEY_E = 69;
    public static final int GLFW_KEY_F = 70;
    public static final int GLFW_KEY_G = 71;
    public static final int GLFW_KEY_H = 72;
    public static final int GLFW_KEY_I = 73;
    public static final int GLFW_KEY_J = 74;
    public static final int GLFW_KEY_K = 75;
    public static final int GLFW_KEY_L = 76;
    public static final int GLFW_KEY_M = 77;
    public static final int GLFW_KEY_N = 78;
    public static final int GLFW_KEY_O = 79;
    public static final int GLFW_KEY_P = 80;
    public static final int GLFW_KEY_Q = 81;
    public static final int GLFW_KEY_R = 82;
    public static final int GLFW_KEY_T = 84;
    public static final int GLFW_KEY_U = 85;
    public static final int GLFW_KEY_V = 86;
    public static final int GLFW_KEY_X = 88;
    public static final int GLFW_KEY_Y = 89;
    public static final int GLFW_KEY_Z = 90;
    public static final int GLFW_KEY_LEFT_BRACKET = 91;
    public static final int GLFW_KEY_BACKSLASH = 92;
    public static final int GLFW_KEY_RIGHT_BRACKET = 93;
    public static final int GLFW_KEY_GRAVE_ACCENT = 96;
    public static final int GLFW_KEY_DELETE = 261;
    public static final int GLFW_KEY_HOME = 268;
    public static final int GLFW_KEY_END = 269;
    public static final int GLFW_KEY_PAGE_UP = 266;
    public static final int GLFW_KEY_PAGE_DOWN = 267;
    public static final int GLFW_KEY_LEFT_SHIFT = BrowserGLFW.KEY_LEFT_SHIFT;
    public static final int GLFW_KEY_LEFT_CONTROL = BrowserGLFW.KEY_LEFT_CONTROL;
    public static final int GLFW_KEY_LEFT_ALT = BrowserGLFW.KEY_LEFT_ALT;
    public static final int GLFW_KEY_RIGHT_SHIFT = BrowserGLFW.KEY_RIGHT_SHIFT;
    public static final int GLFW_KEY_RIGHT_CONTROL = BrowserGLFW.KEY_RIGHT_CONTROL;
    public static final int GLFW_KEY_RIGHT_ALT = BrowserGLFW.KEY_RIGHT_ALT;
    public static final int GLFW_KEY_LEFT_SUPER = BrowserGLFW.KEY_LEFT_SUPER;
    public static final int GLFW_KEY_RIGHT_SUPER = BrowserGLFW.KEY_RIGHT_SUPER;

    // BrowserGLFW already translates these physical keys to KeyboardEvent.code.
    // Expose the matching upstream GLFW constants rather than leaving the
    // working adapter inaccessible through the public compatibility facade.
    public static final int GLFW_KEY_CAPS_LOCK = BrowserGLFW.KEY_CAPS_LOCK;
    public static final int GLFW_KEY_PRINT_SCREEN = BrowserGLFW.KEY_PRINT_SCREEN;
    public static final int GLFW_KEY_SCROLL_LOCK = BrowserGLFW.KEY_SCROLL_LOCK;
    public static final int GLFW_KEY_NUM_LOCK = BrowserGLFW.KEY_NUM_LOCK;
    public static final int GLFW_KEY_PAUSE = BrowserGLFW.KEY_PAUSE;
    public static final int GLFW_KEY_INSERT = BrowserGLFW.KEY_INSERT;
    public static final int GLFW_KEY_KP_0 = BrowserGLFW.KEY_KP_0;
    public static final int GLFW_KEY_KP_1 = BrowserGLFW.KEY_KP_1;
    public static final int GLFW_KEY_KP_2 = BrowserGLFW.KEY_KP_2;
    public static final int GLFW_KEY_KP_3 = BrowserGLFW.KEY_KP_3;
    public static final int GLFW_KEY_KP_4 = BrowserGLFW.KEY_KP_4;
    public static final int GLFW_KEY_KP_5 = BrowserGLFW.KEY_KP_5;
    public static final int GLFW_KEY_KP_6 = BrowserGLFW.KEY_KP_6;
    public static final int GLFW_KEY_KP_7 = BrowserGLFW.KEY_KP_7;
    public static final int GLFW_KEY_KP_8 = BrowserGLFW.KEY_KP_8;
    public static final int GLFW_KEY_KP_9 = BrowserGLFW.KEY_KP_9;
    public static final int GLFW_KEY_KP_DECIMAL = BrowserGLFW.KEY_KP_DECIMAL;
    public static final int GLFW_KEY_KP_DIVIDE = BrowserGLFW.KEY_KP_DIVIDE;
    public static final int GLFW_KEY_KP_MULTIPLY = BrowserGLFW.KEY_KP_MULTIPLY;
    public static final int GLFW_KEY_KP_SUBTRACT = BrowserGLFW.KEY_KP_SUBTRACT;
    public static final int GLFW_KEY_KP_ADD = BrowserGLFW.KEY_KP_ADD;
    public static final int GLFW_KEY_KP_ENTER = BrowserGLFW.KEY_KP_ENTER;
    public static final int GLFW_KEY_KP_EQUAL = BrowserGLFW.KEY_KP_EQUAL;

    public static final int GLFW_KEY_F1 = BrowserGLFW.KEY_F1;
    public static final int GLFW_KEY_F2 = BrowserGLFW.KEY_F2;
    public static final int GLFW_KEY_F3 = BrowserGLFW.KEY_F3;
    public static final int GLFW_KEY_F4 = BrowserGLFW.KEY_F4;
    public static final int GLFW_KEY_F5 = BrowserGLFW.KEY_F5;
    public static final int GLFW_KEY_F6 = BrowserGLFW.KEY_F6;
    public static final int GLFW_KEY_F7 = BrowserGLFW.KEY_F7;
    public static final int GLFW_KEY_F8 = BrowserGLFW.KEY_F8;
    public static final int GLFW_KEY_F9 = BrowserGLFW.KEY_F9;
    public static final int GLFW_KEY_F10 = BrowserGLFW.KEY_F10;
    public static final int GLFW_KEY_F11 = BrowserGLFW.KEY_F11;
    public static final int GLFW_KEY_F12 = BrowserGLFW.KEY_F12;
    public static final int GLFW_KEY_F13 = BrowserGLFW.KEY_F13;
    public static final int GLFW_KEY_F14 = BrowserGLFW.KEY_F14;
    public static final int GLFW_KEY_F15 = BrowserGLFW.KEY_F15;
    public static final int GLFW_KEY_F16 = BrowserGLFW.KEY_F16;
    public static final int GLFW_KEY_F17 = BrowserGLFW.KEY_F17;
    public static final int GLFW_KEY_F18 = BrowserGLFW.KEY_F18;
    public static final int GLFW_KEY_F19 = BrowserGLFW.KEY_F19;
    public static final int GLFW_KEY_F20 = BrowserGLFW.KEY_F20;
    public static final int GLFW_KEY_F21 = BrowserGLFW.KEY_F21;
    public static final int GLFW_KEY_F22 = BrowserGLFW.KEY_F22;
    public static final int GLFW_KEY_F23 = BrowserGLFW.KEY_F23;
    public static final int GLFW_KEY_F24 = BrowserGLFW.KEY_F24;
    public static final int GLFW_KEY_F25 = BrowserGLFW.KEY_F25;
    public static final int GLFW_KEY_MENU = 348;

    public static final int GLFW_MOUSE_BUTTON_1 = BrowserGLFW.MOUSE_BUTTON_1;
    public static final int GLFW_MOUSE_BUTTON_2 = BrowserGLFW.MOUSE_BUTTON_2;
    public static final int GLFW_MOUSE_BUTTON_3 = BrowserGLFW.MOUSE_BUTTON_3;
    public static final int GLFW_MOUSE_BUTTON_4 = 3;
    public static final int GLFW_MOUSE_BUTTON_5 = 4;

    private static final long BROWSER_WINDOW = 1L;
    private static final String CANVAS_ID = "lwjgl-canvas";
    private static final BrowserWindowLifecycle WINDOW = new BrowserWindowLifecycle();
    private static boolean initialized;

    private GLFW() {
    }

    /** Initializes the one canvas-backed browser window. */
    public static boolean glfwInit() {
        initialized = BrowserGLFW.init(CANVAS_ID, "Minecraft");
        return initialized;
    }

    /** Creates the single browser window; monitor and share must be zero. */
    public static long glfwCreateWindow(int width, int height, CharSequence title,
            long monitor, long share) {
        if (monitor != 0L || share != 0L) {
            throw new UnsupportedOperationException(
                    "Browser GLFW supports one canvas window and no monitor/share contexts");
        }
        if (!initialized && !glfwInit()) {
            return 0L;
        }
        // GLFW's initial dimensions are part of window creation, not a later
        // CSS/layout concern. Validate and apply them before exposing the handle.
        org.lwjglx.browser.glfw.BrowserCanvasMetrics.resize(width, height);
        BrowserGLFW.setWindowTitle(title == null ? "Minecraft" : title.toString());
        long window = WINDOW.create();
        org.lwjglx.browser.glfw.BrowserCursorMode.reset();
        return window;
    }

    public static void glfwDestroyWindow(long window) {
        requireWindow(window);
        BrowserGLFW.requestClose();
        org.lwjglx.browser.glfw.BrowserCursorMode.reset();
        WINDOW.destroy(window);
    }

    public static boolean glfwWindowShouldClose(long window) {
        requireWindow(window);
        return BrowserGLFW.windowShouldClose();
    }

    /**
     * Returns browser-backed window state for the supported GLFW attributes.
     * Unsupported attributes fail instead of returning fabricated native state.
     */
    public static int glfwGetWindowAttrib(long window, int attrib) {
        requireWindow(window);
        return BrowserWindowAttributes.get(attrib);
    }

    public static void glfwSetWindowShouldClose(long window, boolean value) {
        requireWindow(window);
        BrowserGLFW.setWindowShouldClose(value);
    }

    public static void glfwSetWindowTitle(long window, CharSequence title) {
        requireWindow(window);
        BrowserGLFW.setWindowTitle(title == null ? "" : title.toString());
    }

    /** Returns monotonic elapsed time in seconds, matching GLFW's clock contract. */
    public static double glfwGetTime() {
        requireInitialized();
        return org.lwjglx.browser.glfw.BrowserClock.getTime();
    }

    /** Resets the browser-backed GLFW clock to the supplied non-negative seconds. */
    public static void glfwSetTime(double time) {
        requireInitialized();
        org.lwjglx.browser.glfw.BrowserClock.setTime(time);
    }

    public static void glfwPollEvents() {
        requireInitialized();
        BrowserGLFW.pollEvents();
    }

    public static void glfwSwapBuffers(long window) {
        requireWindow(window);
        BrowserGLFW.swapBuffers();
    }

    public static int glfwGetKey(long window, int key) {
        requireWindow(window);
        return BrowserGLFW.getKey(key);
    }

    public static int glfwGetMouseButton(long window, int button) {
        requireWindow(window);
        return BrowserGLFW.getMouseButton(button);
    }

    public static void glfwGetWindowSize(long window, IntBuffer width, IntBuffer height) {
        requireWindow(window);
        if (width != null) {
            width.put(width.position(), BrowserGLFW.getWindowWidth());
        }
        if (height != null) {
            height.put(height.position(), BrowserGLFW.getWindowHeight());
        }
    }

    /**
     * Sets the single canvas window's logical CSS dimensions. The browser
     * backing store is resized separately using devicePixelRatio.
     */
    public static void glfwSetWindowSize(long window, int width, int height) {
        requireWindow(window);
        org.lwjglx.browser.glfw.BrowserCanvasMetrics.resize(width, height);
    }

    /** Writes the browser device-pixel ratio for both window axes. */
    public static void glfwGetWindowContentScale(long window, FloatBuffer xscale, FloatBuffer yscale) {
        requireWindow(window);
        float scale = org.lwjglx.browser.glfw.BrowserCanvasMetrics.contentScale();
        if (xscale != null) {
            xscale.put(xscale.position(), scale);
        }
        if (yscale != null) {
            yscale.put(yscale.position(), scale);
        }
    }

    /** Writes physical drawing-buffer dimensions, not CSS window dimensions. */
    public static void glfwGetFramebufferSize(long window, IntBuffer width, IntBuffer height) {
        requireWindow(window);
        if (width != null) {
            width.put(width.position(), org.lwjglx.browser.glfw.BrowserCanvasMetrics.framebufferWidth());
        }
        if (height != null) {
            height.put(height.position(), org.lwjglx.browser.glfw.BrowserCanvasMetrics.framebufferHeight());
        }
    }

    public static void glfwGetCursorPos(long window, DoubleBuffer x, DoubleBuffer y) {
        requireWindow(window);
        if (x != null) {
            x.put(x.position(), BrowserGLFW.getCursorX());
        }
        if (y != null) {
            y.put(y.position(), BrowserGLFW.getCursorY());
        }
    }

    /**
     * Sets the browser canvas cursor mode. Only GLFW_CURSOR is supported;
     * other input modes are rejected rather than silently ignored.
     */
    public static void glfwSetInputMode(long window, int mode, int value) {
        requireWindow(window);
        if (mode != GLFW_CURSOR) {
            throw new UnsupportedOperationException(
                    "Browser GLFW currently supports only GLFW_CURSOR input mode");
        }
        org.lwjglx.browser.glfw.BrowserCursorMode.set(value);
    }

    /** Returns the requested browser cursor mode for GLFW_CURSOR. */
    public static int glfwGetInputMode(long window, int mode) {
        requireWindow(window);
        if (mode != GLFW_CURSOR) {
            throw new UnsupportedOperationException(
                    "Browser GLFW currently supports only GLFW_CURSOR input mode");
        }
        return org.lwjglx.browser.glfw.BrowserCursorMode.get();
    }

    /** Requests Pointer Lock; browsers require this to follow a user gesture. */
    public static void glfwRequestPointerLock(long window) {
        requireWindow(window);
        BrowserGLFW.requestPointerLock();
    }

    private static void requireInitialized() {
        if (!initialized) {
            throw new IllegalStateException("Call glfwInit() before using browser GLFW");
        }
    }

    private static void requireWindow(long window) {
        requireInitialized();
        WINDOW.require(window);
    }
}
