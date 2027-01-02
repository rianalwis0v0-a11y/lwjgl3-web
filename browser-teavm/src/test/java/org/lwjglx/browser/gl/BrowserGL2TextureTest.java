package org.lwjglx.browser.gl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class BrowserGL2TextureTest {
    @Test
    void rejectsNonPositiveDimensions() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2Texture.validateImage(0, 1, new byte[0]));
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2Texture.validateImage(1, -1, new byte[0]));
    }

    @Test
    void requiresExactlyFourBytesPerPixel() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2Texture.validateImage(2, 2, new byte[15]));
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2Texture.validateImage(2, 2, null));
        assertDoesNotThrow(() -> BrowserGL2Texture.validateImage(2, 2, new byte[16]));
    }

    @Test
    void rejectsImageSizesThatOverflowJavaArrayLength() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2Texture.validateImage(1_000_000, 1_000_000, new byte[0]));
    }

    @Test
    void rejectsInvalidTextureHandlesAndUnits() {
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2Texture.validateHandle(0));
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2Texture.validateHandle(-1));
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2Texture.bind2D(-1, 0));
    }
}
