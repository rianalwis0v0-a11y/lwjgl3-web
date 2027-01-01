package org.lwjgl.glfw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Method;
import java.nio.DoubleBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import org.junit.jupiter.api.Test;

/**
 * Contract checks for the currently implemented Minecraft-facing GLFW slice.
 * These tests verify Java signatures and constants only; they do not imply
 * that the complete Minecraft client can run in a browser.
 */
class GLFWMinecraftContractTest {
    @Test
    void rejectsInvalidInitialAndSubsequentWindowDimensions() {
        assertThrows(IllegalArgumentException.class,
                () -> org.lwjglx.browser.glfw.BrowserCanvasMetrics.validateDimensions(0, 480));
        assertThrows(IllegalArgumentException.class,
                () -> org.lwjglx.browser.glfw.BrowserCanvasMetrics.validateDimensions(640, -1));
        org.lwjglx.browser.glfw.BrowserCanvasMetrics.validateDimensions(854, 480);
    }

    @Test
    void exposesMinecraftRelevantInputConstants() {
        assertEquals(0, GLFW.GLFW_RELEASE);
        assertEquals(1, GLFW.GLFW_PRESS);
        assertEquals(2, GLFW.GLFW_REPEAT);
        assertEquals(1, GLFW.GLFW_TRUE);
        assertEquals(0, GLFW.GLFW_FALSE);
        assertEquals(0x00020001, GLFW.GLFW_FOCUSED);
        assertEquals(0x00020004, GLFW.GLFW_VISIBLE);
        assertEquals(343, GLFW.GLFW_KEY_LEFT_SUPER);
        assertEquals(347, GLFW.GLFW_KEY_RIGHT_SUPER);
        assertEquals(256, GLFW.GLFW_KEY_ESCAPE);
        assertEquals(87, GLFW.GLFW_KEY_W);
        assertEquals(65, GLFW.GLFW_KEY_A);
        assertEquals(83, GLFW.GLFW_KEY_S);
        assertEquals(68, GLFW.GLFW_KEY_D);
        assertEquals(48, GLFW.GLFW_KEY_0);
        assertEquals(57, GLFW.GLFW_KEY_9);
        assertEquals(66, GLFW.GLFW_KEY_B);
        assertEquals(90, GLFW.GLFW_KEY_Z);
        assertEquals(44, GLFW.GLFW_KEY_COMMA);
        assertEquals(61, GLFW.GLFW_KEY_EQUAL);
        assertEquals(261, GLFW.GLFW_KEY_DELETE);
        assertEquals(268, GLFW.GLFW_KEY_HOME);
        assertEquals(269, GLFW.GLFW_KEY_END);
        assertEquals(0, GLFW.GLFW_MOUSE_BUTTON_1);
        assertEquals(1, GLFW.GLFW_MOUSE_BUTTON_2);
        assertEquals(2, GLFW.GLFW_MOUSE_BUTTON_3);
    }

    @Test
    void exposesTheDocumentedWindowAndInputSignatures() throws Exception {
        assertMethod("glfwInit");
        assertMethod("glfwCreateWindow", int.class, int.class, CharSequence.class,
                long.class, long.class);
        assertMethod("glfwSetWindowSize", long.class, int.class, int.class);
        assertMethod("glfwGetFramebufferSize", long.class, IntBuffer.class, IntBuffer.class);
        assertMethod("glfwDestroyWindow", long.class);
        assertMethod("glfwWindowShouldClose", long.class);
        assertMethod("glfwGetWindowAttrib", long.class, int.class);
        assertMethod("glfwSetWindowShouldClose", long.class, boolean.class);
        assertMethod("glfwPollEvents");
        assertMethod("glfwGetTime");
        assertMethod("glfwSetTime", double.class);
        assertMethod("glfwGetKey", long.class, int.class);
        assertMethod("glfwGetMouseButton", long.class, int.class);
        assertMethod("glfwGetWindowSize", long.class, IntBuffer.class, IntBuffer.class);
        assertMethod("glfwGetWindowContentScale", long.class, FloatBuffer.class, FloatBuffer.class);
        assertMethod("glfwGetCursorPos", long.class, DoubleBuffer.class, DoubleBuffer.class);
        assertMethod("glfwRequestPointerLock", long.class);
    }

    private static void assertMethod(String name, Class<?>... parameterTypes)
            throws NoSuchMethodException {
        Method method = GLFW.class.getMethod(name, parameterTypes);
        assertNotNull(method);
    }
}
