package org.lwjgl.glfw;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GLFWCursorModeContractTest {
    @Test
    void exposesUpstreamCursorModeConstants() {
        assertEquals(0x00033001, GLFW.GLFW_CURSOR);
        assertEquals(0x00034001, GLFW.GLFW_CURSOR_NORMAL);
        assertEquals(0x00034002, GLFW.GLFW_CURSOR_HIDDEN);
        assertEquals(0x00034003, GLFW.GLFW_CURSOR_DISABLED);
    }
}
