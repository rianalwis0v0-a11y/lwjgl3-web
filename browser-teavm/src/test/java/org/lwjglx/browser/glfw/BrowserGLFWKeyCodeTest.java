package org.lwjglx.browser.glfw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class BrowserGLFWKeyCodeTest {
    @Test
    void mapsPrintableKeysToPhysicalDomCodes() {
        assertEquals("KeyW", BrowserGLFW.keyCode(BrowserGLFW.KEY_W));
        assertEquals("KeyZ", BrowserGLFW.keyCode(90));
        assertEquals("Digit7", BrowserGLFW.keyCode(BrowserGLFW.KEY_7));
        assertEquals("Space", BrowserGLFW.keyCode(BrowserGLFW.KEY_SPACE));
        assertEquals("Quote", BrowserGLFW.keyCode(BrowserGLFW.KEY_APOSTROPHE));
        assertEquals("BracketLeft", BrowserGLFW.keyCode(BrowserGLFW.KEY_LEFT_BRACKET));
        assertEquals("Backquote", BrowserGLFW.keyCode(BrowserGLFW.KEY_GRAVE_ACCENT));
    }

    @Test
    void mapsMinecraftRelevantModifiersAndNavigationKeys() {
        assertEquals("ShiftLeft", BrowserGLFW.keyCode(BrowserGLFW.KEY_LEFT_SHIFT));
        assertEquals("ControlRight", BrowserGLFW.keyCode(BrowserGLFW.KEY_RIGHT_CONTROL));
        assertEquals("ArrowUp", BrowserGLFW.keyCode(BrowserGLFW.KEY_UP));
        assertEquals("Delete", BrowserGLFW.keyCode(261));
        assertEquals("PageDown", BrowserGLFW.keyCode(267));
        assertEquals("F3", BrowserGLFW.keyCode(BrowserGLFW.KEY_F3));
    }

    @Test
    void mapsNumpadAndReturnsNullForUnsupportedKeys() {
        assertEquals("Numpad0", BrowserGLFW.keyCode(BrowserGLFW.KEY_KP_0));
        assertEquals("NumpadEnter", BrowserGLFW.keyCode(BrowserGLFW.KEY_KP_ENTER));
        assertNull(BrowserGLFW.keyCode(BrowserGLFW.KEY_UNKNOWN));
        assertNull(BrowserGLFW.keyCode(999));
    }
}
