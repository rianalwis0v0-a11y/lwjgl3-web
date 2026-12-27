package org.lwjglx.browser.gl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class BrowserGL2IndexedDrawTest {
    @Test
    void acceptsNonEmptyUnsignedShortIndexData() {
        assertDoesNotThrow(() -> BrowserGL2IndexedDraw.validateIndexData(new short[] {0, 1, 2}));
    }

    @Test
    void rejectsNullIndexData() {
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2IndexedDraw.validateIndexData(null));
    }

    @Test
    void rejectsEmptyIndexData() {
        assertThrows(IllegalArgumentException.class, () -> BrowserGL2IndexedDraw.validateIndexData(new short[0]));
    }

    @Test
    void acceptsAlignedNonEmptyElementBufferUpdate() {
        assertDoesNotThrow(() -> BrowserGL2IndexedDraw.validateIndexUpdate(2, new short[] {2, 3}));
    }

    @Test
    void rejectsNegativeElementBufferUpdateOffset() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2IndexedDraw.validateIndexUpdate(-2, new short[] {2}));
    }

    @Test
    void rejectsUnalignedElementBufferUpdateOffset() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2IndexedDraw.validateIndexUpdate(1, new short[] {2}));
    }

    @Test
    void acceptsInRangeElementBufferUpdate() {
        assertDoesNotThrow(() ->
                BrowserGL2IndexedDraw.validateIndexUpdate(2, new short[] {2, 3}, 6));
    }

    @Test
    void rejectsElementBufferUpdatePastEnd() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2IndexedDraw.validateIndexUpdate(4, new short[] {2, 3}, 6));
    }

    @Test
    void rejectsElementBufferUpdateForUnknownBuffer() {
        assertThrows(IllegalArgumentException.class,
                () -> BrowserGL2IndexedDraw.validateIndexUpdate(0, new short[] {2}, -1));
    }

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
