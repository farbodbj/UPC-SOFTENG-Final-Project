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
import java.util.ArrayList;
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


    // very ugly to enable getting and setting cells from outside, I will change this
    public Cell[][] getCells() {
        return cells;
    }

    public void setCells(Cell[][] cells) {
        this.cells = cells;
        initialize();
    }

    public Cell getCell(CellLocation location) {
        int row = getRowIndex(location);
        int column = getColumnIndex(location);
        if (row >= cells.length || column >= cells[row].length || cells[row][column] == null) {
            return EmptyCell.INSTANCE;
        }
        return cells[row][column];
    }

    private void initialize() {
        dependencies.clear();
        reverseDependencies.clear();
        Set<CellLocation> formulaLocations = new HashSet<>();
        for (int row = 0; row < cells.length; row++) {
            for (int column = 0; column < cells[row].length; column++) {
                Cell cell = cells[row][column];
                if (cell == null || cell.isEmpty()) {
                    continue;
                }
                CellLocation location = new CellLocation(CellLocation.columnName(column + 1), row + 1);
                cell.setLocation(location);
                if (cell instanceof FormulaCell) {
                    updateDependencies(location, extractReferences(cell));
                    formulaLocations.add(location);
                }
            }
        }

        for (CellLocation location : topologicalOrder(formulaLocations)) {
            FormulaCell formula = (FormulaCell) cells[getRowIndex(location)][getColumnIndex(location)];
            formula.setError(null);
            formula.setValue(evaluator.evaluateFormula(formula, this));
        }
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

        if (newCell instanceof FormulaCell formula) {
            try {
                formula.setError(null);
                formula.setValue(evaluator.evaluateFormula(formula, this));
            } catch (RuntimeException e) {
                throw new InvalidModificationException("Cannot compute " + newCell.getContent() + ": " + e.getMessage());
            }
        }

        updateDependencies(location, references);

        ensureCapacity(row + 1, column + 1);
        if (newCell.isEmpty()) {
            cells[row][column] = null;
        } else {
            newCell.setLocation(location);
            cells[row][column] = newCell;
        }

        recomputeDependents(location);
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
        // basic dfs :)
        // should I avoid it and instead pre-compute intermediate dependencies?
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

    private void recomputeDependents(CellLocation changed) {
        // when a cell is changed we create a tree from the cells depending on it (collectDependents)
        // updating hem should happen in topological order meaning that if a dependant cell A1 denepnds on
        // another dependant cell like B2, we should first calculate B2 then A1 and this is what topologicalOrder does
        Set<CellLocation> dependantCells = collectDependents(changed);
        List<CellLocation> levelSortedDependancies = topologicalOrder(dependantCells);
        for (CellLocation location : levelSortedDependancies) {
            Cell cell = getCell(location);
            if (!(cell instanceof FormulaCell formula)) {
                continue;
            }
            try {
                formula.setError(null);
                formula.setValue(evaluator.evaluateFormula(formula, this));
            } catch (RuntimeException e) {
                formula.setValue(null);
                formula.setError(e.getMessage());
            }
        }
    }

    private Set<CellLocation> collectDependents(CellLocation changed) {
        Set<CellLocation> affected = new HashSet<>();
        Deque<CellLocation> stack = new ArrayDeque<>();
        stack.push(changed);
        while (!stack.isEmpty()) {
            CellLocation current = stack.pop();
            for (CellLocation dependent : reverseDependencies.getOrDefault(current, Set.of())) {
                if (affected.add(dependent)) {
                    stack.push(dependent);
                }
            }
        }
        return affected;
    }

    private List<CellLocation> topologicalOrder(Set<CellLocation> affected) {
        List<CellLocation> order = new ArrayList<>();
        Set<CellLocation> visited = new HashSet<>();
        for (CellLocation location : affected)
            visit(location, affected, visited, order);

        return order;
    }

    private void visit(CellLocation location, Set<CellLocation> affected, Set<CellLocation> visited, List<CellLocation> order) {
        if (!visited.add(location)) {return;}
        for (CellLocation dependency : dependencies.getOrDefault(location, Set.of()))
            if (affected.contains(dependency)) visit(dependency, affected, visited, order);
        order.add(location);
    }
}