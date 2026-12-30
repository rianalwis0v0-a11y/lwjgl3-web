package org.lwjgl.glfw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class BrowserWindowLifecycleTest {
    @Test
    void createsOnlyOneLiveBrowserWindow() {
        BrowserWindowLifecycle lifecycle = new BrowserWindowLifecycle();
        assertEquals(1L, lifecycle.create());
        assertThrows(IllegalStateException.class, lifecycle::create);
    }

    @Test
    void rejectsUnknownAndDestroyedHandles() {
        BrowserWindowLifecycle lifecycle = new BrowserWindowLifecycle();
        assertThrows(IllegalStateException.class, () -> lifecycle.require(1L));
        lifecycle.create();
        assertThrows(IllegalArgumentException.class, () -> lifecycle.require(2L));
        lifecycle.destroy(1L);
        assertThrows(IllegalStateException.class, () -> lifecycle.require(1L));
    }

    @Test
    void allowsRecreatingTheCanvasAfterDestroy() {
        BrowserWindowLifecycle lifecycle = new BrowserWindowLifecycle();
        lifecycle.create();
        lifecycle.destroy(1L);
        assertEquals(1L, lifecycle.create());
        lifecycle.require(1L);
    }
}
