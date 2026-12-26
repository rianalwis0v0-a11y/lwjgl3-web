package org.lwjglx.browser.gl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class BrowserGL2IndexedDrawTest {
    @Test
    void acceptsThreeUnsignedShortIndices() {
        assertDoesNotThrow(() -> BrowserGL2IndexedDraw.validateIndexDraw(3, 0, 6));
    }

    @Test
    void rejectsZeroIndexCount() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2IndexedDraw.validateIndexDraw(0, 0, 6));
    }

    @Test
    void rejectsNegativeIndexOffset() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2IndexedDraw.validateIndexDraw(3, -2, 6));
    }

    @Test
    void rejectsUnalignedIndexOffset() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2IndexedDraw.validateIndexDraw(3, 1, 8));
    }

    @Test
    void rejectsIndexRangePastBufferEnd() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2IndexedDraw.validateIndexDraw(3, 2, 6));
    }

    @Test
    void rejectsNegativeBufferLength() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2IndexedDraw.validateIndexDraw(3, 0, -1));
    }
}
