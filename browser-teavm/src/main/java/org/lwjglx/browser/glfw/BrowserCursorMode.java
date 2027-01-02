package org.lwjglx.browser.glfw;

import org.teavm.jso.JSBody;

/**
 * Browser implementation of GLFW cursor input modes for the single canvas.
 *
 * <p>DISABLED requests Pointer Lock, which is asynchronous and subject to
 * browser user-activation policy. The stored mode is the requested GLFW mode;
 * callers can inspect actual lock state separately through BrowserGLFW.</p>
 */
public final class BrowserCursorMode {
    public static final int CURSOR_NORMAL = 0x00034001;
    public static final int CURSOR_HIDDEN = 0x00034002;
    public static final int CURSOR_DISABLED = 0x00034003;

    private static int mode = CURSOR_NORMAL;

    private BrowserCursorMode() {
    }

    public static void set(int nextMode) {
        validate(nextMode);
        applyHostMode(nextMode);
        mode = nextMode;
    }

    public static int get() {
        return mode;
    }

    public static void reset() {
        applyHostMode(CURSOR_NORMAL);
        mode = CURSOR_NORMAL;
    }

    static void validate(int candidate) {
        if (candidate != CURSOR_NORMAL && candidate != CURSOR_HIDDEN
                && candidate != CURSOR_DISABLED) {
            throw new IllegalArgumentException("unsupported GLFW cursor mode: " + candidate
                    + " (supported: NORMAL, HIDDEN, DISABLED)");
        }
    }

    @JSBody(params = { "nextMode" }, script = """
            const state = window.__lwjglBrowser;
            const canvas = state && state.canvas;
            if (!(canvas instanceof HTMLCanvasElement)) {
                throw new Error('GLFW cursor mode requires an initialized browser canvas');
            }
            if (nextMode === 0x00034001) {
                canvas.style.cursor = '';
                if (document.pointerLockElement === canvas && document.exitPointerLock) {
                    document.exitPointerLock();
                }
            } else if (nextMode === 0x00034002) {
                canvas.style.cursor = 'none';
                if (document.pointerLockElement === canvas && document.exitPointerLock) {
                    document.exitPointerLock();
                }
            } else if (nextMode === 0x00034003) {
                canvas.style.cursor = 'none';
                // Browsers may reject this unless the call is made during a user gesture.
                canvas.requestPointerLock();
            } else {
                throw new Error('unsupported GLFW cursor mode: ' + nextMode);
            }
            """)
    private static native void applyHostMode(int nextMode);
}
