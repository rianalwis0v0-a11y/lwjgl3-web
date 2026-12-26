package org.lwjglx.browser.platform;

import org.teavm.jso.JSBody;

/**
 * Small TeaVM-facing browser host layer.
 *
 * This is deliberately separate from LWJGL's desktop System/GLFW bindings:
 * browser operations are explicit and report unavailable capabilities rather
 * than pretending native desktop functionality exists.
 */
public final class BrowserPlatform {
    private BrowserPlatform() {
    }

    /**
     * Resizes a canvas backing buffer to its displayed CSS size multiplied by
     * the device pixel ratio. Returns false if the canvas is missing.
     */
    @JSBody(params = { "canvasId" }, script = """
            const canvas = document.getElementById(canvasId);
            if (!(canvas instanceof HTMLCanvasElement)) return false;

            const rect = canvas.getBoundingClientRect();
            const scale = Math.max(1, window.devicePixelRatio || 1);
            const width = Math.max(1, Math.round(rect.width * scale));
            const height = Math.max(1, Math.round(rect.height * scale));

            if (canvas.width !== width) canvas.width = width;
            if (canvas.height !== height) canvas.height = height;
            return true;
            """)
    public static native boolean resizeCanvasForDisplay(String canvasId);

    /**
     * Returns a compact diagnostic string for browser features used by the
     * first backend layers. It is diagnostic data, not a compatibility claim.
     */
    @JSBody(params = {}, script = """
            const canvas = document.createElement('canvas');
            const gl2 = !!canvas.getContext('webgl2');
            const gl1 = !!(canvas.getContext('webgl') ||
                           canvas.getContext('experimental-webgl'));
            const features = [
                'WebGL2=' + gl2,
                'WebGL1=' + gl1,
                'PointerLock=' + ('pointerLockElement' in document),
                'Gamepad=' + (typeof navigator.getGamepads === 'function'),
                'Fullscreen=' + !!(document.documentElement.requestFullscreen ||
                                   document.documentElement.webkitRequestFullscreen),
                'DPR=' + (window.devicePixelRatio || 1)
            ];
            return features.join('; ');
            """)
    public static native String getCapabilitiesSummary();
    /** Updates the demo status element when it is present. */
    @JSBody(params = { "message" }, script = """
            const status = document.getElementById('status');
            if (status) status.textContent = message;
            """)
    public static native void setStatus(String message);

}
