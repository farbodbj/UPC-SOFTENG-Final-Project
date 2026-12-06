package org.example.model.Cell;

import org.example.model.Cell.errors.InvalidValue;

public class NumericCell extends Cell {

    public NumericCell(String content) throws InvalidValue {
        super(content);
        try {
            setValue(parseNumber(content));
        } catch (NumberFormatException e) {
            throw new InvalidValue();
        }
    }

    @Override
    public void validate() throws InvalidValue {}

    @Override
    public String asString() {
        return formatNumber(asNumber());
    }

    @Override
    public double asNumber() {
        return ((Number) getValue()).doubleValue();
    }
}
