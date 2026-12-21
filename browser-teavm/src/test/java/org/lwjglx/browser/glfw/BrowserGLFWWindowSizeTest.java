package org.lwjglx.browser.glfw;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class BrowserGLFWWindowSizeTest {
    @Test
    void acceptsPositiveCanvasDimensions() {
        assertDoesNotThrow(() -> BrowserGLFW.validateWindowSize(854, 480));
        assertDoesNotThrow(() -> BrowserGLFW.validateWindowSize(1, 1));
    }

    @Test
    void rejectsZeroOrNegativeCanvasDimensions() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGLFW.validateWindowSize(0, 480));
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGLFW.validateWindowSize(854, 0));
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGLFW.validateWindowSize(-1, 480));
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGLFW.validateWindowSize(854, -1));
    }
}
