package org.example.model.Cell;

import org.example.model.Cell.errors.InvalidValue;
import org.example.model.Cell.errors.NotANumber;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CellValueTest {

    @Test
    void numericCellShowsWholeNumbersWithoutDecimalPart() {
        assertEquals("3", new NumericCell("3").asString());
        assertEquals("3", new NumericCell("3.0").asString());
    }

    @Test
    void numericCellKeepsDecimals() {
        assertEquals(1.2, new NumericCell("1.2").asNumber(), 1e-9);
        assertEquals("1.2", new NumericCell("1.2").asString());
    }

    @Test
    void numericCellRejectsTextThatOnlyStartsWithANumber() {
        assertThrows(InvalidValue.class, () -> new NumericCell("1+2"));
        assertThrows(InvalidValue.class, () -> new NumericCell("12A"));
        assertThrows(InvalidValue.class, () -> new NumericCell(""));
    }

    @Test
    void numericCellRequiresCompleteDecimals() {
        assertThrows(InvalidValue.class, () -> new NumericCell(".5"));
        assertThrows(InvalidValue.class, () -> new NumericCell("1."));
        assertEquals(-3, new NumericCell("-3").asNumber());
    }

    @Test
    void textualCellReturnsItsContentAsString() {
        assertEquals("TOTAL", new TextualCell("TOTAL").asString());
    }

    @Test
    void textualCellConvertsNumbers() {
        assertEquals(0, new TextualCell("").asNumber());
        assertEquals(1, new TextualCell("1").asNumber());
        assertEquals(1.2, new TextualCell("1.2").asNumber(), 1e-9);
    }

    @Test
    void textualCellRejectsNonNumbers() {
        assertThrows(NotANumber.class, () -> new TextualCell("TOTAL").asNumber());
        assertThrows(NotANumber.class, () -> new TextualCell("1+2").asNumber());
    }

    @Test
    void emptyCellIsZeroAndEmptyString() {
        assertEquals("", EmptyCell.INSTANCE.asString());
        assertEquals(0, EmptyCell.INSTANCE.asNumber());
        assertTrue(EmptyCell.INSTANCE.isEmpty());
    }
}
