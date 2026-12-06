package org.example.model.Cell;

import org.example.model.Cell.errors.InvalidValue;

// represents a cell that has no content
public class EmptyCell extends Cell {

    public static final EmptyCell INSTANCE = new EmptyCell();

    private EmptyCell() {
        super("");
    }

    @Override
    public void setLocation(CellLocation loc) {
        // empty cells are shared, they never own a location
    }

    @Override
    public void validate() throws InvalidValue {}

    @Override
    public String asString() {
        return "";
    }

    @Override
    public double asNumber() {
        return 0;
    }

    @Override
    public boolean isEmpty() {
        return true;
    }
}
