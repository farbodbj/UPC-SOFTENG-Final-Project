package org.example.storage;

import org.example.model.Cell.Cell;
import org.example.model.Cell.FormulaCell;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class S2VStorage {
    public void save(Cell[][] cells, Path path) throws IOException {
        int[] size = {cells.length, cells[0].length};
        List<String> lines = new ArrayList<>();
        for (int row = 1; row <= size[0]; row++) {
            List<String> fields = new ArrayList<>();
            for (int column = 1; column <= size[1]; column++) {
                Cell cell = cells[row][column];
                String content = cell.getContent();
                if (cell instanceof FormulaCell) {
                    content = content.replace(';', ',');
                }
                fields.add(content);
            }
            while (!fields.isEmpty() && fields.get(fields.size() - 1).isEmpty()) {
                fields.remove(fields.size() - 1);
            }
            lines.add(String.join(";", fields));
        }
        while (!lines.isEmpty() && lines.get(lines.size() - 1).isEmpty()) {
            lines.remove(lines.size() - 1);
        }
        Files.write(path, lines, StandardCharsets.UTF_8);
    }

    public Cell[][] load(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        int columns = 0;
        for (String line : lines) {
            columns = Math.max(columns, line.split(";", -1).length);
        }

        Cell[][] cells = new Cell[lines.size()][columns];
        for (int row = 0; row < lines.size(); row++) {
            String[] fields = lines.get(row).split(";", -1);
            for (int column = 0; column < fields.length; column++) {
                String content = fields[column];
                if (content.startsWith("=")) {
                    content = content.replace(',', ';');
                }
                cells[row][column] = Cell.create(content);
            }
        }

        return cells;
    }
}
