package org.lwjglx.browser.glfw;

import org.teavm.jso.JSBody;

/**
 * Monotonic browser clock backing GLFW's glfwGetTime/glfwSetTime API.
 * Values are seconds relative to the most recent setTime operation.
 */
public final class BrowserClock {
    private static double originMillis = Double.NaN;
    private static double offsetSeconds;

    private BrowserClock() {
    }

    public static double getTime() {
        double now = nowMillis();
        if (Double.isNaN(originMillis)) {
            originMillis = now;
        }
        return offsetSeconds + (now - originMillis) / 1000.0;
    }

    public static void setTime(double seconds) {
        if (Double.isNaN(seconds) || Double.isInfinite(seconds) || seconds < 0.0) {
            throw new IllegalArgumentException("GLFW time must be a finite, non-negative number");
        }
        originMillis = nowMillis();
        offsetSeconds = seconds;
    }

    @JSBody(script = "return (typeof performance !== 'undefined' && performance.now) ? performance.now() : Date.now();")
    private static native double nowMillis();
}
