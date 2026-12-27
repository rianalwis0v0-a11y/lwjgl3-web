package org.lwjglx.browser.gl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class BrowserGL2ProgramTest {
    @Test
    void rejectsZeroProgramHandle() {
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2Program.validateProgramHandle(0));
    }

    @Test
    void rejectsNegativeUniformHandle() {
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2Program.validateUniformHandle(-1));
    }

    @Test
    void rejectsBlankVariableName() {
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2Program.validateName("  "));
    }

    @Test
    void acceptsNonBlankVariableName() {
        assertDoesNotThrow(() -> BrowserGL2Program.validateName("u_color"));
    }

    @Test
    void requiresExactlySixteenMatrixValues() {
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2Program.validateMatrix4(new float[15]));
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2Program.validateMatrix4(new float[17]));
        assertDoesNotThrow(() -> BrowserGL2Program.validateMatrix4(new float[16]));
    }

    @Test
    void acceptsNonBlankShaderSources() {
        assertDoesNotThrow(() -> BrowserGL2Program.validateShaderSource(
                "#version 300 es\nvoid main() { gl_Position = vec4(0.0); }", "vertex"));
    }

    @Test
    void rejectsNullVertexSource() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2Program.validateShaderSource(null, "vertex"));
    }

    @Test
    void rejectsBlankFragmentSource() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2Program.validateShaderSource("  \n  ", "fragment"));
    }

    @Test
    void rejectsEmptyShaderSource() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2Program.validateShaderSource("", "vertex"));
    }
}
