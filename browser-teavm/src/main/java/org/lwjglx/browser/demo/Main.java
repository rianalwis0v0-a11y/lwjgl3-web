package org.lwjglx.browser.demo;

import org.teavm.jso.JSBody;
import org.lwjglx.browser.gl.BrowserGL2;

/** First browser-host smoke test for the LWJGL browser backend. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        resizeCanvasForDisplay("lwjgl-canvas");
        boolean available = BrowserGL2.initialize("lwjgl-canvas");
        if (available) {
            BrowserGL2.clearColor(0.035f, 0.055f, 0.09f, 1.0f);
            BrowserGL2.clear(BrowserGL2.COLOR_BUFFER_BIT);
            BrowserGL2.drawTestTriangle();
        }
        String status = available
                ? "TeaVM started; WebGL 2 backend rendered its test triangle."
                : "TeaVM started, but WebGL 2 is unavailable.";
        setStatus(status + " " + getCapabilitiesSummary());
    }

    /**
     * Keeps the demo canvas backing store in device pixels without depending
     * on the separate browser-platform facade, which is not part of this branch.
     */
    @JSBody(params = { "canvasId" }, script = """
            const canvas = document.getElementById(canvasId);
            if (!(canvas instanceof HTMLCanvasElement)) return;
            const rect = canvas.getBoundingClientRect();
            const scale = window.devicePixelRatio || 1;
            const width = Math.max(1, Math.round(rect.width * scale));
            const height = Math.max(1, Math.round(rect.height * scale));
            if (canvas.width !== width) canvas.width = width;
            if (canvas.height !== height) canvas.height = height;
            """)
    private static native void resizeCanvasForDisplay(String canvasId);

    @JSBody(script = """
            const gl = window.__lwjglWebGL2;
            return gl ? String(gl.getParameter(gl.VERSION)) : "WebGL 2 context unavailable";
            """)
    private static native String getCapabilitiesSummary();

    @JSBody(params = { "message" }, script = """
            const status = document.getElementById('status');
            if (status) status.textContent = message;
            """)
    private static native void setStatus(String message);
}
