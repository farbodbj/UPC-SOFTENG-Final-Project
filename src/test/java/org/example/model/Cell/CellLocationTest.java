package org.example.model.Cell;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CellLocationTest {

    @Test
    void locationsWithTheSameAddressAreEqual() {
        assertEquals(CellLocation.parseCellReference("A1"), CellLocation.parseCellReference("A1"));
        assertEquals(CellLocation.parseCellReference("A1").hashCode(),
                CellLocation.parseCellReference("A1").hashCode());
        assertNotEquals(CellLocation.parseCellReference("A1"), CellLocation.parseCellReference("A2"));
    }

    @Test
    void parsesMultiLetterColumns() {
        CellLocation location = CellLocation.parseCellReference("AA12");

        assertEquals("AA", location.getColumn());
        assertEquals(12, location.getRow());
        assertEquals("AA12", location.toString());
    }

    @Test
    void columnIndexRoundTrips() {
        for (int index = 1; index <= 100; index++) {
            assertEquals(index, CellLocation.columnIndex(CellLocation.columnName(index)));
        }
        assertEquals(27, CellLocation.columnIndex("AA"));
    }

    @Test
    void rejectsInvalidReferences() {
        assertThrows(IllegalArgumentException.class, () -> CellLocation.parseCellReference("1A"));
        assertThrows(IllegalArgumentException.class, () -> CellLocation.parseCellReference("A0"));
        assertThrows(IllegalArgumentException.class, () -> CellLocation.parseCellReference(null));
    }
}
