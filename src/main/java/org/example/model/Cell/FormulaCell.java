package org.example.model.Cell;

import org.example.model.Cell.errors.InvalidValue;

public class FormulaCell extends Cell {

    public FormulaCell(String content) {
        super(content);
    }

    @Override
    public void validate() throws InvalidValue {
        // just naive validation
        if (getContent() == null || !getContent().startsWith("=")) {
            throw new InvalidValue();
        }
    }

    @Override
    public String asString() {return formatNumber(asNumber());}

    @Override
    public double asNumber() {
        if (getValue() == null) {
            throw new IllegalStateException(getContent() + " has not been evaluated yet");
        }
        return ((Number) getValue()).doubleValue();
    }
}
