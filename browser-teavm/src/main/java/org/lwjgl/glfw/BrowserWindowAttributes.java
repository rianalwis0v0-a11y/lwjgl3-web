package org.lwjgl.glfw;

import org.teavm.jso.JSBody;

/**
 * Browser-backed implementation of the subset of GLFW window attributes
 * that have direct and meaningful DOM equivalents.
 */
final class BrowserWindowAttributes {
    private static final int FOCUSED = 0x00020001;
    private static final int VISIBLE = 0x00020004;

    private BrowserWindowAttributes() {
    }

    static int get(int attribute) {
        if (attribute == FOCUSED) {
            return isCanvasFocused() ? GLFW.GLFW_TRUE : GLFW.GLFW_FALSE;
        }
        if (attribute == VISIBLE) {
            return isCanvasVisible() ? GLFW.GLFW_TRUE : GLFW.GLFW_FALSE;
        }
        throw new UnsupportedOperationException(
                "Browser GLFW window attribute 0x" + Integer.toHexString(attribute)
                + " is not supported; supported attributes are GLFW_FOCUSED and GLFW_VISIBLE");
    }

    static boolean isSupported(int attribute) {
        return attribute == FOCUSED || attribute == VISIBLE;
    }

    @JSBody(script = """
            const canvas = document.getElementById('lwjgl-canvas');
            return !!canvas && document.hasFocus()
                && document.visibilityState === 'visible'
                && canvas.contains(document.activeElement);
            """)
    private static native boolean isCanvasFocused();

    @JSBody(script = """
            const canvas = document.getElementById('lwjgl-canvas');
            if (!canvas || !canvas.isConnected) return false;
            const style = window.getComputedStyle(canvas);
            return style.display !== 'none' && style.visibility !== 'hidden'
                && canvas.getClientRects().length > 0;
            """)
    private static native boolean isCanvasVisible();
}
