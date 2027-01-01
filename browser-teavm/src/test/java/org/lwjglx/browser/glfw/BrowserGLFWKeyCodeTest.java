package org.lwjglx.browser.glfw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

/** Verifies GLFW-to-DOM key translation without requiring a browser runtime. */
class BrowserGLFWKeyCodeTest {
    @Test
    void mapsExtendedFunctionKeysToDomCodes() {
        assertEquals("F13", BrowserGLFW.keyCode(BrowserGLFW.KEY_F13));
        assertEquals("F14", BrowserGLFW.keyCode(BrowserGLFW.KEY_F14));
        assertEquals("F15", BrowserGLFW.keyCode(BrowserGLFW.KEY_F15));
        assertEquals("F16", BrowserGLFW.keyCode(BrowserGLFW.KEY_F16));
        assertEquals("F17", BrowserGLFW.keyCode(BrowserGLFW.KEY_F17));
        assertEquals("F18", BrowserGLFW.keyCode(BrowserGLFW.KEY_F18));
        assertEquals("F19", BrowserGLFW.keyCode(BrowserGLFW.KEY_F19));
        assertEquals("F20", BrowserGLFW.keyCode(BrowserGLFW.KEY_F20));
        assertEquals("F21", BrowserGLFW.keyCode(BrowserGLFW.KEY_F21));
        assertEquals("F22", BrowserGLFW.keyCode(BrowserGLFW.KEY_F22));
        assertEquals("F23", BrowserGLFW.keyCode(BrowserGLFW.KEY_F23));
        assertEquals("F24", BrowserGLFW.keyCode(BrowserGLFW.KEY_F24));
        assertEquals("F25", BrowserGLFW.keyCode(BrowserGLFW.KEY_F25));
    }

    @Test
    void mapsMenuKeyAndLeavesUnsupportedKeysUnmapped() {
        assertEquals("ContextMenu", BrowserGLFW.keyCode(348));
        assertEquals("MetaLeft", BrowserGLFW.keyCode(BrowserGLFW.KEY_LEFT_SUPER));
        assertEquals("MetaRight", BrowserGLFW.keyCode(BrowserGLFW.KEY_RIGHT_SUPER));
        assertNull(BrowserGLFW.keyCode(BrowserGLFW.KEY_UNKNOWN));
    }
}
