package dev.fullstack.lesson;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BoxesTest {
    @Test
    void handlesAnExactBoxAndAnExtraItem() {
        assertEquals(1, Boxes.needed(12, 12));
        assertEquals(2, Boxes.needed(13, 12));
    }

    @Test
    void rejectsZeroCapacity() {
        assertThrows(IllegalArgumentException.class, () -> Boxes.needed(13, 0));
    }
}
