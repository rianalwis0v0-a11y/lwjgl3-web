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
    void scalesLogicalDimensionsToPhysicalFramebufferPixels() {
        org.junit.jupiter.api.Assertions.assertEquals(854,
                BrowserGLFW.scaleDimension(854, 1.0f));
        org.junit.jupiter.api.Assertions.assertEquals(1708,
                BrowserGLFW.scaleDimension(854, 2.0f));
        org.junit.jupiter.api.Assertions.assertEquals(683,
                BrowserGLFW.scaleDimension(854, 0.8f));
        org.junit.jupiter.api.Assertions.assertEquals(1,
                BrowserGLFW.scaleDimension(1, 0.25f));
    }

    @Test
    void rejectsInvalidContentScale() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGLFW.scaleDimension(800, 0f));
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGLFW.scaleDimension(800, -1f));
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGLFW.scaleDimension(800, Float.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGLFW.scaleDimension(800, Float.POSITIVE_INFINITY));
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
