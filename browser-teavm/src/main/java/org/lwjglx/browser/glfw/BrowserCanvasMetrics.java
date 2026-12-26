package org.lwjglx.browser.glfw;

import org.teavm.jso.JSBody;

/**
 * Canvas layout and backing-store sizing for the single-window GLFW adapter.
 * CSS dimensions are logical window coordinates; canvas.width/height are
 * physical framebuffer pixels after applying devicePixelRatio.
 */
public final class BrowserCanvasMetrics {
    private BrowserCanvasMetrics() {
    }

    /** Validates GLFW logical window dimensions without touching the DOM. */
    public static void validateDimensions(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("window dimensions must be positive");
        }
    }

    public static void resize(int width, int height) {
        validateDimensions(width, height);
        resizeHost(width, height);
    }

    public static int framebufferWidth() {
        return framebufferWidthHost();
    }

    public static int framebufferHeight() {
        return framebufferHeightHost();
    }

    /** Returns the browser's current device-pixel ratio for both axes. */
    public static float contentScale() {
        float scale = contentScaleHost();
        return Float.isFinite(scale) && scale > 0.0f ? scale : 1.0f;
    }

    @JSBody(params = { "width", "height" }, script = """
            const canvas = document.getElementById('lwjgl-canvas');
            if (!(canvas instanceof HTMLCanvasElement)) {
                throw new Error('LWJGL browser canvas #lwjgl-canvas was not found');
            }
            canvas.style.width = width + 'px';
            canvas.style.height = height + 'px';
            const scale = window.devicePixelRatio || 1;
            canvas.width = Math.max(1, Math.round(width * scale));
            canvas.height = Math.max(1, Math.round(height * scale));
            """)
    private static native void resizeHost(int width, int height);

    @JSBody(script = """
            const canvas = document.getElementById('lwjgl-canvas');
            if (!(canvas instanceof HTMLCanvasElement)) {
                throw new Error('LWJGL browser canvas #lwjgl-canvas was not found');
            }
            return canvas.width;
            """)
    private static native int framebufferWidthHost();

    @JSBody(script = """
            const canvas = document.getElementById('lwjgl-canvas');
            if (!(canvas instanceof HTMLCanvasElement)) {
                throw new Error('LWJGL browser canvas #lwjgl-canvas was not found');
            }
            return canvas.height;
            """)
    private static native int framebufferHeightHost();

    @JSBody(script = "return (typeof window !== 'undefined' && window.devicePixelRatio) ? window.devicePixelRatio : 1;")
    private static native float contentScaleHost();
}
