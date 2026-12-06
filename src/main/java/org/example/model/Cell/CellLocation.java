package org.example.model.Cell;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CellLocation extends Pair<String, Integer> {

    // verfifies cell pattern: AA12, AZ24, B2
    private static final Pattern CELL_REFERENCE = Pattern.compile("([A-Za-z]+)([1-9][0-9]*)");


    public CellLocation(String row, Integer column) {
        super(row, column);
    }

    public static CellLocation parseCellReference(String reference) {
        Matcher matcher = CELL_REFERENCE.matcher(reference);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Enter a cell location such as A1");
        }
        return new CellLocation(matcher.group(1).toUpperCase(), Integer.parseInt(matcher.group(2)));
    }
}
