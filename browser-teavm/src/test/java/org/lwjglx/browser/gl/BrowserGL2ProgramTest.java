package org.lwjglx.browser.gl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class BrowserGL2ProgramTest {
    @Test
    void acceptsNonBlankShaderSources() {
        assertDoesNotThrow(() -> BrowserGL2Program.validateShaderSource(
                "#version 300 es\\nvoid main() { gl_Position = vec4(0.0); }", "vertex"));
    }

    @Test
    void rejectsNullVertexSource() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2Program.validateShaderSource(null, "vertex"));
    }

    @Test
    void rejectsBlankFragmentSource() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2Program.validateShaderSource("  \\n  ", "fragment"));
    }

    @Test
    void rejectsEmptyShaderSource() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2Program.validateShaderSource("", "vertex"));
    }
}
