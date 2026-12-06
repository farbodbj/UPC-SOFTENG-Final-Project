package org.example.model.Cell;

import org.example.model.Cell.errors.InvalidValue;

public abstract class Cell<T> {
    String content;
    T value;
    // column, row
    // column: A, AA, BZ etc.
    // row idx starts from 1
    CellLocation location;

    protected Cell(String content) {
        this.content = content;
    }

    public void setLocation(CellLocation loc) {
        this.location = loc;
    }

    public CellLocation getLocation() {
        return this.location;
    }

    public String getContent() {
        return content;
    }

    public abstract void validate() throws InvalidValue;

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }
}
