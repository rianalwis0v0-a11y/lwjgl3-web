package org.lwjgl.glfw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class GLFWBrowserContractTest {
    @Test
    void exposesExpectedGlfwActionValues() {
        assertEquals(0, GLFW.GLFW_RELEASE);
        assertEquals(1, GLFW.GLFW_PRESS);
        assertEquals(2, GLFW.GLFW_REPEAT);
    }

    @Test
    void rejectsWindowOperationsBeforeInitialization() {
        assertThrows(IllegalStateException.class,
                () -> GLFW.glfwWindowShouldClose(1L));
    }

    @Test
    void rejectsNativeMonitorAndSharedContextsExplicitly() {
        assertThrows(UnsupportedOperationException.class,
                () -> GLFW.glfwCreateWindow(800, 600, "unsupported", 1L, 0L));
    }
}
