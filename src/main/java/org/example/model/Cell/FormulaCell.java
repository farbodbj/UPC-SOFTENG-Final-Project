package org.example.model.Cell;

import org.example.model.Cell.errors.InvalidValue;

public class FormulaCell extends Cell {

    private String error;

    public FormulaCell(String content) {
        super(content);
    }

    public boolean hasError() {
        return error != null;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    @Override
    public void validate() throws InvalidValue {
        // just naive validation
        if (getContent() == null || !getContent().startsWith("=")) {
            throw new InvalidValue();
        }
    }

    @Override
    public String asString() {
        if (hasError()) return "#ERROR";
        return formatNumber(asNumber());
    }

    @Override
    public double asNumber() {
        if (hasError()) {
            throw new IllegalStateException(error);
        }
        if (getValue() == null) {
            throw new IllegalStateException("not evaluated yet");
        }
        return ((Number) getValue()).doubleValue();
    }
}
