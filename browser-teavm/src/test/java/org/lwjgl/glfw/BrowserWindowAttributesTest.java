package org.lwjgl.glfw;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BrowserWindowAttributesTest {
    @Test
    void supportsOnlyAttributesWithDefinedBrowserSemantics() {
        assertTrue(BrowserWindowAttributes.isSupported(GLFW.GLFW_FOCUSED));
        assertTrue(BrowserWindowAttributes.isSupported(GLFW.GLFW_VISIBLE));
        assertFalse(BrowserWindowAttributes.isSupported(GLFW.GLFW_ICONIFIED));
        assertFalse(BrowserWindowAttributes.isSupported(0x00020003));
    }

    @Test
    void rejectsUnsupportedAttributesInsteadOfInventingState() {
        UnsupportedOperationException error = assertThrows(
                UnsupportedOperationException.class,
                () -> BrowserWindowAttributes.get(GLFW.GLFW_ICONIFIED));
        assertTrue(error.getMessage().contains("GLFW_FOCUSED"));
        assertTrue(error.getMessage().contains("GLFW_VISIBLE"));
    }
}
