package org.example.model.Cell;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CellLocation {

    // verfifies cell pattern: AA12, AZ24, B2
    private static final Pattern CELL_REFERENCE = Pattern.compile("([A-Za-z]+)([1-9][0-9]*)");

    private final String column;
    private final int row;

    public CellLocation(String column, int row) {
        if (column == null || !column.matches("[A-Za-z]+")) {
            throw new IllegalArgumentException("Enter a cell location such as A1");
        }
        if (row < 1) {
            throw new IllegalArgumentException("Enter a cell location such as A1");
        }
        this.column = column.toUpperCase();
        this.row = row;
    }

    public static CellLocation parseCellReference(String reference) {
        if (reference == null) {
            throw new IllegalArgumentException("Enter a cell location such as A1");
        }
        Matcher matcher = CELL_REFERENCE.matcher(reference);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Enter a cell location such as A1");
        }
        return new CellLocation(matcher.group(1), Integer.parseInt(matcher.group(2)));
    }

    public String getColumn() {
        return column;
    }

    public int getRow() {
        return row;
    }

    // A -> 1, Z -> 26, AA -> 27
    public static int columnIndex(String column) {
        int index = 0;
        for (char letter : column.toUpperCase().toCharArray()) {
            index = index * 26 + letter - 'A' + 1;
        }
        return index;
    }

    public static String columnName(int index) {
        StringBuilder name = new StringBuilder();
        while (index > 0) {
            index--;
            name.insert(0, (char) ('A' + index % 26));
            index /= 26;
        }
        return name.toString();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CellLocation location)) {
            return false;
        }
        return row == location.row && column.equals(location.column);
    }

    @Override
    public int hashCode() {
        return Objects.hash(column, row);
    }

    @Override
    public String toString() {
        return column + row;
    }
}
