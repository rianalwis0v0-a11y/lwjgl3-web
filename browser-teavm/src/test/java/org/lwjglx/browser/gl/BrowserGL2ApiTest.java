package org.lwjglx.browser.gl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class BrowserGL2ApiTest {
    @Test
    void acceptsColorBufferClear() {
        assertDoesNotThrow(() -> BrowserGL2.validateClearMask(BrowserGL2.COLOR_BUFFER_BIT));
    }

    @Test
    void rejectsUnsupportedClearBits() {
        UnsupportedOperationException error = assertThrows(
                UnsupportedOperationException.class,
                () -> BrowserGL2.validateClearMask(0x00000100));
        assertTrue(error.getMessage().contains("COLOR_BUFFER_BIT only"));
    }

    @Test
    void rejectsMixedSupportedAndUnsupportedBits() {
        assertThrows(
                UnsupportedOperationException.class,
                () -> BrowserGL2.validateClearMask(BrowserGL2.COLOR_BUFFER_BIT | 0x00000100));
    }

    @Test
    void acceptsNonEmptyBufferData() {
        assertDoesNotThrow(() -> BrowserGL2.validateBufferData(new float[] {0.0f, 1.0f, -1.0f}));
    }

    @Test
    void rejectsNullBufferData() {
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2.validateBufferData(null));
    }

    @Test
    void rejectsEmptyBufferData() {
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2.validateBufferData(new float[0]));
    }

    @Test
    void acceptsAlignedNonEmptyBufferUpdate() {
        assertDoesNotThrow(() -> BrowserGL2.validateBufferUpdate(4, new float[] {2.0f, 3.0f}));
    }

    @Test
    void rejectsNegativeBufferUpdateOffset() {
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2.validateBufferUpdate(-4, new float[] {2.0f}));
    }

    @Test
    void rejectsUnalignedBufferUpdateOffset() {
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2.validateBufferUpdate(2, new float[] {2.0f}));
    }

    @Test
    void rejectsEmptyBufferUpdate() {
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2.validateBufferUpdate(0, new float[0]));
    }

    @Test
    void acceptsPositiveVertexArrayHandle() {
        assertDoesNotThrow(() -> BrowserGL2.validateVertexArrayHandle(1));
    }

    @Test
    void rejectsZeroVertexArrayHandle() {
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2.validateVertexArrayHandle(0));
    }

    @Test
    void rejectsNegativeVertexArrayHandle() {
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2.validateVertexArrayHandle(-1));
    }

    @Test
    void acceptsValidFloatVertexAttribute() {
        assertDoesNotThrow(() -> BrowserGL2.validateVertexAttribute(0, 3, 12, 0));
    }

    @Test
    void rejectsNegativeAttributeIndex() {
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2.validateVertexAttribute(-1, 2, 0, 0));
    }

    @Test
    void rejectsInvalidAttributeComponentCount() {
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2.validateVertexAttribute(0, 5, 0, 0));
    }

    @Test
    void rejectsStrideOutsideWebGlLimit() {
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2.validateVertexAttribute(0, 2, 256, 0));
    }

    @Test
    void rejectsUnalignedAttributeOffset() {
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2.validateVertexAttribute(0, 2, 0, 2));
    }
}
