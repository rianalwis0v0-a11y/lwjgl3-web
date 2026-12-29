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
    void exposesExtendedFunctionAndMenuKeysWithUpstreamValues() {
        assertEquals(302, GLFW.GLFW_KEY_F13);
        assertEquals(303, GLFW.GLFW_KEY_F14);
        assertEquals(304, GLFW.GLFW_KEY_F15);
        assertEquals(305, GLFW.GLFW_KEY_F16);
        assertEquals(306, GLFW.GLFW_KEY_F17);
        assertEquals(307, GLFW.GLFW_KEY_F18);
        assertEquals(308, GLFW.GLFW_KEY_F19);
        assertEquals(309, GLFW.GLFW_KEY_F20);
        assertEquals(310, GLFW.GLFW_KEY_F21);
        assertEquals(311, GLFW.GLFW_KEY_F22);
        assertEquals(312, GLFW.GLFW_KEY_F23);
        assertEquals(313, GLFW.GLFW_KEY_F24);
        assertEquals(314, GLFW.GLFW_KEY_F25);
        assertEquals(348, GLFW.GLFW_KEY_MENU);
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
