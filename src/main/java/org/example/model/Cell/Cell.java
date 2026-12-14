package org.example.model.Cell;

import org.example.model.Cell.errors.InvalidValue;

import java.util.regex.Pattern;

public abstract class Cell {
    private static final Pattern NUMBER = Pattern.compile("[+-]?\\d+(?:\\.\\d+)?");

    private final String content;
    private Object value;

    // column, row
    // column: A, AA, BZ etc.
    // row idx starts from 1
    private CellLocation location;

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

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }
    public abstract String asString();

    public abstract double asNumber();

    public boolean isEmpty() {
        return false;
    }

    public static Cell create(String content) {
        if (content.isEmpty()) {
            return EmptyCell.INSTANCE;
        }
        if (content.startsWith("=")) {
            return new FormulaCell(content);
        }
        try {
            return new NumericCell(content);
        } catch (InvalidValue e) {
            return new TextualCell(content);
        }
    }

    // strict: the whole text must be a number, so "1+2" is not accepted
    protected static double parseNumber(String text) {
        String trimmed = text.trim();
        if (!NUMBER.matcher(trimmed).matches()) {
            throw new NumberFormatException("Not a number: " + text);
        }
        return Double.parseDouble(trimmed);
    }

    // 3.0 is shown as "3", 1.5 stays "1.5"
    protected static String formatNumber(double number) {
        if (number == Math.rint(number) && !Double.isInfinite(number) && Math.abs(number) < 1e15) {
            return String.valueOf((long) number);
        }
        return String.valueOf(number);
    }
}
