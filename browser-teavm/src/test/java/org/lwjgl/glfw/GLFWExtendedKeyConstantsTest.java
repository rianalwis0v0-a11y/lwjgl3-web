package org.lwjgl.glfw;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Verifies that browser-mapped physical keys are exposed by the public facade. */
class GLFWExtendedKeyConstantsTest {
    @Test
    void exposesLockAndSystemKeysWithUpstreamGlfwValues() {
        assertEquals(280, GLFW.GLFW_KEY_CAPS_LOCK);
        assertEquals(281, GLFW.GLFW_KEY_SCROLL_LOCK);
        assertEquals(282, GLFW.GLFW_KEY_NUM_LOCK);
        assertEquals(283, GLFW.GLFW_KEY_PRINT_SCREEN);
        assertEquals(284, GLFW.GLFW_KEY_PAUSE);
        assertEquals(260, GLFW.GLFW_KEY_INSERT);
    }

    @Test
    void exposesNumpadKeysMappedByTheBrowserAdapter() {
        assertEquals(320, GLFW.GLFW_KEY_KP_0);
        assertEquals(321, GLFW.GLFW_KEY_KP_1);
        assertEquals(322, GLFW.GLFW_KEY_KP_2);
        assertEquals(323, GLFW.GLFW_KEY_KP_3);
        assertEquals(324, GLFW.GLFW_KEY_KP_4);
        assertEquals(325, GLFW.GLFW_KEY_KP_5);
        assertEquals(326, GLFW.GLFW_KEY_KP_6);
        assertEquals(327, GLFW.GLFW_KEY_KP_7);
        assertEquals(328, GLFW.GLFW_KEY_KP_8);
        assertEquals(329, GLFW.GLFW_KEY_KP_9);
        assertEquals(330, GLFW.GLFW_KEY_KP_DECIMAL);
        assertEquals(331, GLFW.GLFW_KEY_KP_DIVIDE);
        assertEquals(332, GLFW.GLFW_KEY_KP_MULTIPLY);
        assertEquals(333, GLFW.GLFW_KEY_KP_SUBTRACT);
        assertEquals(334, GLFW.GLFW_KEY_KP_ADD);
        assertEquals(335, GLFW.GLFW_KEY_KP_ENTER);
        assertEquals(336, GLFW.GLFW_KEY_KP_EQUAL);
    }
    @Test
    void exposesFiveBrowserMouseButtonsWithGlfwIndices() {
        assertEquals(0, GLFW.GLFW_MOUSE_BUTTON_1);
        assertEquals(1, GLFW.GLFW_MOUSE_BUTTON_2);
        assertEquals(2, GLFW.GLFW_MOUSE_BUTTON_3);
        assertEquals(3, GLFW.GLFW_MOUSE_BUTTON_4);
        assertEquals(4, GLFW.GLFW_MOUSE_BUTTON_5);
    }
}
