package org.lwjgl.glfw;

/**
 * Tracks the one browser-backed GLFW window without relying on native handles.
 * Kept separate from DOM operations so its lifecycle contract is JVM-testable.
 */
final class BrowserWindowLifecycle {
    private static final long HANDLE = 1L;
    private boolean created;

    long create() {
        if (created) {
            throw new IllegalStateException("The browser GLFW canvas window already exists");
        }
        created = true;
        return HANDLE;
    }

    void require(long handle) {
        if (!created) {
            throw new IllegalStateException("The browser GLFW window has been destroyed or not created");
        }
        if (handle != HANDLE) {
            throw new IllegalArgumentException("Unknown browser GLFW window handle: " + handle);
        }
    }

    void destroy(long handle) {
        require(handle);
        created = false;
    }
}
