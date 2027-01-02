package org.lwjglx.browser.glfw;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class BrowserCursorModeTest {
    @Test
    void acceptsAllSupportedCursorModes() {
        assertDoesNotThrow(() -> BrowserCursorMode.validate(BrowserCursorMode.CURSOR_NORMAL));
        assertDoesNotThrow(() -> BrowserCursorMode.validate(BrowserCursorMode.CURSOR_HIDDEN));
        assertDoesNotThrow(() -> BrowserCursorMode.validate(BrowserCursorMode.CURSOR_DISABLED));
    }

    @Test
    void rejectsUnknownCursorModes() {
        assertThrows(IllegalArgumentException.class, () -> BrowserCursorMode.validate(0));
        assertThrows(IllegalArgumentException.class, () -> BrowserCursorMode.validate(-1));
    }
}
