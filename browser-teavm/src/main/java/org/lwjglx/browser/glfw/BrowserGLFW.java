package org.lwjglx.browser.glfw;

import org.teavm.jso.JSBody;

/**
 * Browser-hosted window and input primitives for the LWJGL browser backend.
 *
 * This is intentionally a Java API owned by this project, not a drop-in
 * implementation of org.lwjgl.glfw.GLFW yet. It maps the single browser
 * canvas/window to DOM, Pointer Lock and Gamepad APIs without JNI.
 */
public final class BrowserGLFW {
    public static final int RELEASE = 0;
    public static final int PRESS = 1;
    public static final int REPEAT = 2;

    public static final int KEY_UNKNOWN = -1;
    public static final int KEY_SPACE = 32;
    public static final int KEY_ESCAPE = 256;
    public static final int KEY_ENTER = 257;
    public static final int KEY_TAB = 258;
    public static final int KEY_BACKSPACE = 259;
    public static final int KEY_RIGHT = 262;
    public static final int KEY_LEFT = 263;
    public static final int KEY_DOWN = 264;
    public static final int KEY_UP = 265;
    public static final int KEY_A = 65;
    public static final int KEY_D = 68;
    public static final int KEY_S = 83;
    public static final int KEY_W = 87;
    public static final int KEY_LEFT_SHIFT = 340;
    public static final int KEY_LEFT_CONTROL = 341;
    public static final int KEY_LEFT_ALT = 342;
    public static final int KEY_RIGHT_SHIFT = 344;
    public static final int KEY_RIGHT_CONTROL = 345;
    public static final int KEY_RIGHT_ALT = 346;
    public static final int KEY_CAPS_LOCK = 280;
    public static final int KEY_F1 = 290;
    public static final int KEY_F2 = 291;
    public static final int KEY_F3 = 292;
    public static final int KEY_F4 = 293;
    public static final int KEY_F5 = 294;
    public static final int KEY_F6 = 295;
    public static final int KEY_F7 = 296;
    public static final int KEY_F8 = 297;
    public static final int KEY_F9 = 298;
    public static final int KEY_F10 = 299;
    public static final int KEY_F11 = 300;
    public static final int KEY_F12 = 301;
    public static final int KEY_PRINT_SCREEN = 283;
    public static final int KEY_SCROLL_LOCK = 281;
    public static final int KEY_NUM_LOCK = 282;
    public static final int KEY_PAUSE = 284;
    public static final int KEY_INSERT = 260;
    public static final int KEY_KP_0 = 320;
    public static final int KEY_KP_1 = 321;
    public static final int KEY_KP_2 = 322;
    public static final int KEY_KP_3 = 323;
    public static final int KEY_KP_4 = 324;
    public static final int KEY_KP_5 = 325;
    public static final int KEY_KP_6 = 326;
    public static final int KEY_KP_7 = 327;
    public static final int KEY_KP_8 = 328;
    public static final int KEY_KP_9 = 329;
    public static final int KEY_KP_DECIMAL = 330;
    public static final int KEY_KP_DIVIDE = 331;
    public static final int KEY_KP_MULTIPLY = 332;
    public static final int KEY_KP_SUBTRACT = 333;
    public static final int KEY_KP_ADD = 334;
    public static final int KEY_KP_ENTER = 335;
    public static final int KEY_KP_EQUAL = 336;

    public static final int MOUSE_BUTTON_1 = 0;
    public static final int MOUSE_BUTTON_2 = 1;
    public static final int MOUSE_BUTTON_3 = 2;

    private static String canvasId;
    private static boolean initialized;

    private BrowserGLFW() {
    }

    /** Initializes the browser's single canvas-backed window. */
    public static boolean init(String targetCanvasId, String windowTitle) {
        if (targetCanvasId == null || targetCanvasId.isEmpty()) {
            throw new IllegalArgumentException("canvas id must not be empty");
        }
        if (initialized) {
            if (!canvasId.equals(targetCanvasId)) {
                throw new IllegalStateException("Browser GLFW is already bound to canvas: " + canvasId);
            }
            return true;
        }
        canvasId = targetCanvasId;
        initialized = initializeHost(canvasId, windowTitle == null ? "LWJGL Browser" : windowTitle);
        return initialized;
    }

    /** Pumps browser events. DOM events are delivered asynchronously by the browser. */
    public static void pollEvents() {
        requireInitialized();
        pumpHostEvents();
    }

    /** Browser rendering is immediate; this method is a compatibility-shaped no-op. */
    public static void swapBuffers() {
        requireInitialized();
        presentHostFrame();
    }

    public static boolean windowShouldClose() {
        requireInitialized();
        return hostShouldClose();
    }

    public static void requestClose() {
        requireInitialized();
        setWindowShouldClose(true);
        hostDestroyWindow();
    }

    /** Sets the browser window close flag, including clearing a prior request. */
    public static void setWindowShouldClose(boolean value) {
        requireInitialized();
        setHostShouldClose(value);
    }

    /** Sets both the canvas backing-store and displayed CSS dimensions. */
    public static void setWindowSize(int width, int height) {
        requireInitialized();
        validateWindowSize(width, height);
        float scale = hostDevicePixelRatio();
        hostSetWindowSize(width, height,
                scaleDimension(width, scale), scaleDimension(height, scale));
    }

    static void validateWindowSize(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("window dimensions must be positive");
        }
    }

    static int scaleDimension(int logicalSize, float scale) {
        if (logicalSize <= 0) {
            throw new IllegalArgumentException("window dimensions must be positive");
        }
        if (!(scale > 0f) || Float.isInfinite(scale) || Float.isNaN(scale)) {
            throw new IllegalArgumentException("content scale must be finite and positive");
        }
        return Math.max(1, Math.round(logicalSize * scale));
    }

    public static void setWindowTitle(String title) {
        requireInitialized();
        setHostTitle(title == null ? "" : title);
    }

    public static int getWindowWidth() {
        requireInitialized();
        return hostWindowWidth();
    }

    public static int getWindowHeight() {
        requireInitialized();
        return hostWindowHeight();
    }

    /** Returns the canvas backing-store width in physical pixels. */
    public static int getFramebufferWidth() {
        requireInitialized();
        return hostFramebufferWidth();
    }

    /** Returns the canvas backing-store height in physical pixels. */
    public static int getFramebufferHeight() {
        requireInitialized();
        return hostFramebufferHeight();
    }

    /** Returns the browser device-pixel ratio used for canvas backing-store sizing. */
    public static float getContentScale() {
        requireInitialized();
        return hostDevicePixelRatio();
    }

    /** Returns PRESS while the DOM key corresponding to a GLFW key is held. */
    public static int getKey(int key) {
        requireInitialized();
        String code = keyCode(key);
        return code != null && hostKeyDown(code) ? PRESS : RELEASE;
    }

    public static int getMouseButton(int button) {
        requireInitialized();
        return button >= 0 && button <= 4 && hostMouseDown(button) ? PRESS : RELEASE;
    }

    public static double getCursorX() {
        requireInitialized();
        return hostCursorX();
    }

    public static double getCursorY() {
        requireInitialized();
        return hostCursorY();
    }

    /**
     * Returns pointer movement since the previous call. Under Pointer Lock this
     * is movementX/movementY; otherwise it is the change in canvas coordinates.
     * Each axis is consumed independently.
     */
    public static double getCursorDeltaX() {
        requireInitialized();
        return hostCursorDeltaX();
    }

    public static double getCursorDeltaY() {
        requireInitialized();
        return hostCursorDeltaY();
    }

    public static double getScrollX() {
        requireInitialized();
        return hostScrollX();
    }

    public static double getScrollY() {
        requireInitialized();
        return hostScrollY();
    }

    /** Must normally be called in response to a user gesture. */
    public static void requestPointerLock() {
        requireInitialized();
        hostRequestPointerLock();
    }

    public static boolean isPointerLocked() {
        requireInitialized();
        return hostPointerLocked();
    }

    public static int getGamepadCount() {
        requireInitialized();
        return hostGamepadCount();
    }

    public static float getGamepadAxis(int gamepad, int axis) {
        requireInitialized();
        return hostGamepadAxis(gamepad, axis);
    }

    public static boolean isGamepadButtonPressed(int gamepad, int button) {
        requireInitialized();
        return hostGamepadButton(gamepad, button);
    }

    private static void requireInitialized() {
        if (!initialized) {
            throw new IllegalStateException("BrowserGLFW.init(canvasId, title) must be called first");
        }
    }

    private static String keyCode(int key) {
        switch (key) {
            case KEY_SPACE: return "Space";
            case KEY_ESCAPE: return "Escape";
            case KEY_ENTER: return "Enter";
            case KEY_TAB: return "Tab";
            case KEY_BACKSPACE: return "Backspace";
            case KEY_RIGHT: return "ArrowRight";
            case KEY_LEFT: return "ArrowLeft";
            case KEY_DOWN: return "ArrowDown";
            case KEY_UP: return "ArrowUp";
            case KEY_LEFT_SHIFT: return "ShiftLeft";
            case KEY_RIGHT_SHIFT: return "ShiftRight";
            case KEY_LEFT_CONTROL: return "ControlLeft";
            case KEY_RIGHT_CONTROL: return "ControlRight";
            case KEY_LEFT_ALT: return "AltLeft";
            case KEY_RIGHT_ALT: return "AltRight";
            case KEY_CAPS_LOCK: return "CapsLock";
            case KEY_F1: return "F1";
            case KEY_F2: return "F2";
            case KEY_F3: return "F3";
            case KEY_F4: return "F4";
            case KEY_F5: return "F5";
            case KEY_F6: return "F6";
            case KEY_F7: return "F7";
            case KEY_F8: return "F8";
            case KEY_F9: return "F9";
            case KEY_F10: return "F10";
            case KEY_F11: return "F11";
            case KEY_F12: return "F12";
            case KEY_PRINT_SCREEN: return "PrintScreen";
            case KEY_SCROLL_LOCK: return "ScrollLock";
            case KEY_NUM_LOCK: return "NumLock";
            case KEY_PAUSE: return "Pause";
            case KEY_INSERT: return "Insert";
            case KEY_KP_0: return "Numpad0";
            case KEY_KP_1: return "Numpad1";
            case KEY_KP_2: return "Numpad2";
            case KEY_KP_3: return "Numpad3";
            case KEY_KP_4: return "Numpad4";
            case KEY_KP_5: return "Numpad5";
            case KEY_KP_6: return "Numpad6";
            case KEY_KP_7: return "Numpad7";
            case KEY_KP_8: return "Numpad8";
            case KEY_KP_9: return "Numpad9";
            case KEY_KP_DECIMAL: return "NumpadDecimal";
            case KEY_KP_DIVIDE: return "NumpadDivide";
            case KEY_KP_MULTIPLY: return "NumpadMultiply";
            case KEY_KP_SUBTRACT: return "NumpadSubtract";
            case KEY_KP_ADD: return "NumpadAdd";
            case KEY_KP_ENTER: return "NumpadEnter";
            case KEY_KP_EQUAL: return "NumpadEqual";
            case 39: return "Quote";
            case 44: return "Comma";
            case 45: return "Minus";
            case 46: return "Period";
            case 47: return "Slash";
            case 59: return "Semicolon";
            case 61: return "Equal";
            case 91: return "BracketLeft";
            case 92: return "Backslash";
            case 93: return "BracketRight";
            case 96: return "Backquote";
            case 261: return "Delete";
            case 268: return "Home";
            case 269: return "End";
            case 266: return "PageUp";
            case 267: return "PageDown";
            case KEY_A: return "KeyA";
            case KEY_D: return "KeyD";
            case KEY_S: return "KeyS";
            case KEY_W: return "KeyW";
            default:
                if (key >= 48 && key <= 57) return "Digit" + (char) key;
                if (key >= 65 && key <= 90) return "Key" + (char) key;
                return null;
        }
    }

    @JSBody(params = { "canvasId", "title" }, script = """
            const canvas = document.getElementById(canvasId);
            if (!(canvas instanceof HTMLCanvasElement)) return false;
            document.title = title;
            canvas.tabIndex = 0;
            canvas.style.touchAction = 'none';
            canvas.style.outline = 'none';
            window.__lwjglBrowser = window.__lwjglBrowser || {};
            const state = window.__lwjglBrowser;
            state.canvas = canvas;
            state.close = false;
            state.keys = Object.create(null);
            state.buttons = Object.create(null);
            state.x = 0; state.y = 0; state.dx = 0; state.dy = 0;
            state.sx = 0; state.sy = 0; state.gamepads = [];
            canvas.addEventListener('keydown', e => {
                state.keys[e.code] = true;
                // A focused game canvas owns keyboard input (F-keys, Tab, Space, etc.).
                e.preventDefault();
            });
            canvas.addEventListener('keyup', e => { state.keys[e.code] = false; });
            const clearInput = () => {
                state.keys = Object.create(null);
                state.buttons = Object.create(null);
            };
            window.addEventListener('blur', clearInput);
            document.addEventListener('visibilitychange', () => {
                if (document.hidden) clearInput();
            });
            canvas.addEventListener('mousedown', e => {
                canvas.focus();
                state.buttons[e.button] = true;
                state.x = e.offsetX; state.y = e.offsetY;
            });
            canvas.addEventListener('contextmenu', e => e.preventDefault());
            window.addEventListener('mouseup', e => { state.buttons[e.button] = false; });
            canvas.addEventListener('mousemove', e => {
                if (document.pointerLockElement === canvas) {
                    state.dx += e.movementX || 0;
                    state.dy += e.movementY || 0;
                } else {
                    const rect = canvas.getBoundingClientRect();
                    const nextX = e.clientX - rect.left;
                    const nextY = e.clientY - rect.top;
                    state.dx += nextX - state.x;
                    state.dy += nextY - state.y;
                    state.x = nextX;
                    state.y = nextY;
                }
            });
            canvas.addEventListener('wheel', e => {
                state.sx += e.deltaX; state.sy += e.deltaY;
                e.preventDefault();
            }, { passive: false });
            window.addEventListener('gamepadconnected', () => {});
            window.addEventListener('beforeunload', () => { state.close = true; });
            return true;
            """)
    private static native boolean initializeHost(String canvasId, String title);

    @JSBody(script = "const s = window.__lwjglBrowser; if (s) { s.gamepads = navigator.getGamepads ? Array.from(navigator.getGamepads()) : []; }")
    private static native void pumpHostEvents();

    @JSBody(script = "/* WebGL commands are submitted immediately by the browser. */")
    private static native void presentHostFrame();

    @JSBody(script = "return !!(window.__lwjglBrowser && window.__lwjglBrowser.close);")
    private static native boolean hostShouldClose();

    @JSBody(params = { "value" }, script = "if (window.__lwjglBrowser) window.__lwjglBrowser.close = value;")
    private static native void setHostShouldClose(boolean value);

    @JSBody(script = """
            const s = window.__lwjglBrowser;
            if (!s) return;
            s.keys = Object.create(null);
            s.buttons = Object.create(null);
            if (s.canvas && document.pointerLockElement === s.canvas) {
                document.exitPointerLock();
            }
            """)
    private static native void hostDestroyWindow();

    @JSBody(params = { "width", "height", "framebufferWidth", "framebufferHeight" }, script = """
            const c = window.__lwjglBrowser && window.__lwjglBrowser.canvas;
            if (!c) return;
            c.width = framebufferWidth;
            c.height = framebufferHeight;
            c.style.width = width + 'px';
            c.style.height = height + 'px';
            """)
    private static native void hostSetWindowSize(int width, int height,
            int framebufferWidth, int framebufferHeight);

    @JSBody(params = { "title" }, script = "document.title = title;")
    private static native void setHostTitle(String title);

    @JSBody(script = "const c = window.__lwjglBrowser && window.__lwjglBrowser.canvas; return c ? Math.round(c.getBoundingClientRect().width) : 0;")
    private static native int hostWindowWidth();

    @JSBody(script = "const c = window.__lwjglBrowser && window.__lwjglBrowser.canvas; return c ? Math.round(c.getBoundingClientRect().height) : 0;")
    private static native int hostWindowHeight();

    @JSBody(script = "const c = window.__lwjglBrowser && window.__lwjglBrowser.canvas; return c ? c.width : 0;")
    private static native int hostFramebufferWidth();

    @JSBody(script = "const c = window.__lwjglBrowser && window.__lwjglBrowser.canvas; return c ? c.height : 0;")
    private static native int hostFramebufferHeight();

    @JSBody(script = "return (window.devicePixelRatio || 1);")
    private static native float hostDevicePixelRatio();

    @JSBody(params = { "code" }, script = "return !!(window.__lwjglBrowser && window.__lwjglBrowser.keys[code]);")
    private static native boolean hostKeyDown(String code);

    @JSBody(params = { "button" }, script = "return !!(window.__lwjglBrowser && window.__lwjglBrowser.buttons[button]);")
    private static native boolean hostMouseDown(int button);

    @JSBody(script = "return window.__lwjglBrowser ? window.__lwjglBrowser.x : 0;")
    private static native double hostCursorX();

    @JSBody(script = "return window.__lwjglBrowser ? window.__lwjglBrowser.y : 0;")
    private static native double hostCursorY();

    @JSBody(script = "const s = window.__lwjglBrowser; if (!s) return 0; const v = s.dx; s.dx = 0; return v;")
    private static native double hostCursorDeltaX();

    @JSBody(script = "const s = window.__lwjglBrowser; if (!s) return 0; const v = s.dy; s.dy = 0; return v;")
    private static native double hostCursorDeltaY();

    @JSBody(script = "const s = window.__lwjglBrowser; if (!s) return 0; const v = s.sx; s.sx = 0; return v;")
    private static native double hostScrollX();

    @JSBody(script = "const s = window.__lwjglBrowser; if (!s) return 0; const v = s.sy; s.sy = 0; return v;")
    private static native double hostScrollY();

    @JSBody(script = "const s = window.__lwjglBrowser; if (s && s.canvas && s.canvas.requestPointerLock) s.canvas.requestPointerLock();")
    private static native void hostRequestPointerLock();

    @JSBody(script = "const s = window.__lwjglBrowser; return !!(s && document.pointerLockElement === s.canvas);")
    private static native boolean hostPointerLocked();

    @JSBody(script = "return navigator.getGamepads ? Array.from(navigator.getGamepads()).filter(Boolean).length : 0;")
    private static native int hostGamepadCount();

    @JSBody(params = { "gamepad", "axis" }, script = "const p = navigator.getGamepads ? navigator.getGamepads()[gamepad] : null; return p && p.axes[axis] !== undefined ? p.axes[axis] : 0;")
    private static native float hostGamepadAxis(int gamepad, int axis);

    @JSBody(params = { "gamepad", "button" }, script = "const p = navigator.getGamepads ? navigator.getGamepads()[gamepad] : null; return !!(p && p.buttons[button] && p.buttons[button].pressed);")
    private static native boolean hostGamepadButton(int gamepad, int button);
}
