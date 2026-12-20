package org.lwjglx.browser.demo;

import org.teavm.jso.JSBody;
import org.lwjglx.browser.gl.BrowserGL2;
import org.lwjglx.browser.platform.BrowserPlatform;

/** First browser-host smoke test for the LWJGL browser backend. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        BrowserPlatform.resizeCanvasForDisplay("lwjgl-canvas");
        boolean available = BrowserGL2.initialize("lwjgl-canvas");
        if (available) {
            BrowserGL2.clearColor(0.035f, 0.055f, 0.09f, 1.0f);
            BrowserGL2.clear(BrowserGL2.COLOR_BUFFER_BIT);
            BrowserGL2.drawTestTriangle();
        }
        String status = available
                ? "TeaVM started; WebGL 2 backend rendered its test triangle."
                : "TeaVM started, but WebGL 2 is unavailable.";
        setStatus(status + " " + BrowserPlatform.getCapabilitiesSummary());
    }

    @JSBody(params = { "message" }, script = """
            const status = document.getElementById('status');
            if (status) status.textContent = message;
            """)
    private static native void setStatus(String message);
}
