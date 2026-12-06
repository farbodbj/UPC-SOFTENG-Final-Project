package org.example.model.Range;

import org.example.model.Cell.CellLocation;

import java.util.ArrayList;
import java.util.List;

import static org.example.model.Cell.CellLocation.parseCellReference;

public class Range {

    private final CellLocation start;
    private final CellLocation end;

    public Range(CellLocation start, CellLocation end) {
        this.start = start;
        this.end = end;
        if (CellLocation.columnIndex(start.getColumn()) > CellLocation.columnIndex(end.getColumn())
                || start.getRow() > end.getRow()) {
            throw new IllegalArgumentException("Range start must be above and to the left of its end");
        }
    }

    public static Range parse(String reference) {
        String[] endpoints = reference.split(":", -1);
        if (endpoints.length != 2) {
            throw new IllegalArgumentException("Enter a range such as A1:B3");
        }
        return new Range(parseCellReference(endpoints[0]), parseCellReference(endpoints[1]));
    }

    public CellLocation getStart() {
        return start;
    }

    public CellLocation getEnd() {
        return end;
    }

    public List<CellLocation> getCellLocations() {
        List<CellLocation> locations = new ArrayList<>();
        for (int row = start.getRow(); row <= end.getRow(); row++) {
            for (int column = CellLocation.columnIndex(start.getColumn());
                 column <= CellLocation.columnIndex(end.getColumn());
                 column++) {
                locations.add(new CellLocation(CellLocation.columnName(column), row));
            }
        }
        return locations;
    }
}
