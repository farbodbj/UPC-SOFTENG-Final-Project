package org.example.model.SpreadSheet;

import org.example.model.Cell.Cell;
import org.example.model.Cell.CellLocation;
import org.example.model.Cell.EmptyCell;
import org.example.model.Cell.FormulaCell;
import org.example.model.Cell.errors.InvalidValue;
import org.example.parser.Evaluator;
import org.example.parser.Parser;
import org.example.parser.Tokenizer;
import org.example.parser.model.CellToken;
import org.example.parser.model.Token;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SpreadSheet {
    // to be used for when loading from file is implemented
    public SpreadSheet(Evaluator evaluator, Tokenizer tokenizer, Parser parser, Cell[][] cells) {
        this.evaluator = evaluator;
        this.cells = cells;
        this.tokenizer = tokenizer;
        this.parser = parser;
    }

    private final Evaluator evaluator;
    private final Tokenizer tokenizer;
    private final Parser parser;

    private Cell[][] cells;
    // cell -> cells it reads
    private final Map<CellLocation, Set<CellLocation>> dependencies = new HashMap<>();
    // cell -> cells that read it
    private final Map<CellLocation, Set<CellLocation>> reverseDependencies = new HashMap<>();

    public Cell getCell(CellLocation location) {
        int row = getRowIndex(location);
        int column = getColumnIndex(location);
        if (row >= cells.length || column >= cells[row].length || cells[row][column] == null) {
            return EmptyCell.INSTANCE;
        }
        return cells[row][column];
    }

    public void modifyCell(CellLocation location, Cell newCell) throws InvalidModificationException {
        int row = getRowIndex(location);
        int column = getColumnIndex(location);
        try {
            newCell.validate();
        } catch (InvalidValue e) {
            throw new InvalidModificationException("This modification contains invalid input");
        }
        Set<CellLocation> references = extractReferences(newCell);

        // check before touching anything
        CellLocation illegalDep = areDepsCircular(location, references);
        if (illegalDep != null) {
            throw new InvalidModificationException(
                    String.format("circular dependency from %s to %s", location, illegalDep));
        }
        updateDependencies(location, references);

        ensureCapacity(row + 1, column + 1);
        if (newCell.isEmpty()) {
            cells[row][column] = null;
        } else {
            newCell.setLocation(location);
            cells[row][column] = newCell;
        }
    }

    private int getRowIndex(CellLocation location) {
        if (location == null || location.getRow() < 1) {
            throw new IllegalArgumentException("Enter a valid cell location");
        }
        return location.getRow() - 1;
    }

    private int getColumnIndex(CellLocation location) {
        if (location == null) {
            throw new IllegalArgumentException("Enter a valid cell location");
        }
        return CellLocation.columnIndex(location.getColumn()) - 1;
    }

    private void ensureCapacity(int requiredRows, int requiredColumns) {
        int currentColumns = cells.length == 0 ? 0 : cells[0].length;
        int newRows = Math.max(requiredRows, cells.length);
        int newColumns = Math.max(requiredColumns, currentColumns);
        Cell[][] expanded = new Cell[newRows][newColumns];
        for (int row = 0; row < cells.length; row++) {
            System.arraycopy(cells[row], 0, expanded[row], 0, cells[row].length);
        }
        cells = expanded;
    }

    private Set<CellLocation> extractReferences(Cell cell) {
        Set<CellLocation> references = new HashSet<>();
        // only formulas contain references, the text of any other cell is not an expression
        if (!(cell instanceof FormulaCell)) {
            return references;
        }
        String content = cell.getContent();
        String expression = content.startsWith("=") ? content.substring(1) : content;
        List<Token> tokens = tokenizer.tokenize(expression);
        parser.parse(tokens);
        for (Token token : tokens) {
            if (token instanceof CellToken) {
                references.add(CellLocation.parseCellReference(token.content));
            }
        }
        return references;
    }

    private void updateDependencies(CellLocation location, Set<CellLocation> references) {
        for(CellLocation old: dependencies.getOrDefault(location, Set.of())) {
            Set<CellLocation> dependents = reverseDependencies.get(old);
            if(dependents != null) {
                dependents.remove(location);
                if(dependents.isEmpty()) {
                    reverseDependencies.remove(old);
                }
            }
        }
        dependencies.remove(location);

        if(references.isEmpty()) {
            return;
        }
        dependencies.put(location, references);
        for(CellLocation reference: references) {
            reverseDependencies.computeIfAbsent(reference, k -> new HashSet<>()).add(location);
        }
    }

    private CellLocation areDepsCircular(CellLocation location, Set<CellLocation> references) {
        for (CellLocation reference : references) {
            if (dependsOn(reference, location)) {
                return reference;
            }
        }
        return null;
    }

    private boolean dependsOn(CellLocation start, CellLocation target) {
        Deque<CellLocation> stack = new ArrayDeque<>();
        Set<CellLocation> visited = new HashSet<>();
        stack.push(start);
        while(!stack.isEmpty()) {
            CellLocation current = stack.pop();
            if(current.equals(target)) {
                return true;
            }
            if(visited.add(current)) {
                for(CellLocation next: dependencies.getOrDefault(current, Set.of())) {
                    stack.push(next);
                }
            }
        }
        return false;
    }
}