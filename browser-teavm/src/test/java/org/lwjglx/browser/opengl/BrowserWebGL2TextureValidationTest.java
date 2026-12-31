package org.lwjglx.browser.opengl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class BrowserWebGL2TextureValidationTest {
    @Test
    void acceptsExactlySizedRgba8Images() {
        assertDoesNotThrow(() ->
                BrowserWebGL2.validateRgba8TextureData(2, 1, new byte[8]));
        assertDoesNotThrow(() ->
                BrowserWebGL2.validateRgba8TextureData(0, 4, new byte[0]));
        assertDoesNotThrow(() ->
                BrowserWebGL2.validateRgba8TextureData(0, 0, new byte[0]));
    }

    @Test
    void rejectsNegativeDimensionsAndMismatchedPixelData() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserWebGL2.validateRgba8TextureData(-1, 1, new byte[0]));
        assertThrows(IllegalArgumentException.class,
                () -> BrowserWebGL2.validateRgba8TextureData(1, -1, new byte[0]));
        assertThrows(IllegalArgumentException.class,
                () -> BrowserWebGL2.validateRgba8TextureData(2, 2, new byte[15]));
        assertThrows(IllegalArgumentException.class,
                () -> BrowserWebGL2.validateRgba8TextureData(1, 1, new byte[5]));
    }

    @Test
    void rejectsNullPixelsAndLengthsBeyondJavaArrayCapacity() {
        assertThrows(NullPointerException.class,
                () -> BrowserWebGL2.validateRgba8TextureData(1, 1, null));
        assertThrows(IllegalArgumentException.class,
                () -> BrowserWebGL2.validateRgba8TextureData(
                        Integer.MAX_VALUE, Integer.MAX_VALUE, new byte[0]));
    }
}
