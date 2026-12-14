package org.example.view;

import org.example.model.Cell.*;
import org.example.model.Range.Range;
import org.example.model.SpreadSheet.InvalidModificationException;
import org.example.model.SpreadSheet.SpreadSheet;
import org.example.storage.S2VStorage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

public class SpreadSheetEditor {
    public SpreadSheetEditor(SpreadSheet spreadSheet, S2VStorage storage) {
        this.spreadSheet = spreadSheet;
        this.storage = storage;
    }

    private final SpreadSheet spreadSheet;
    private final S2VStorage storage;

    public void run() throws IOException {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Spreadsheet editor. Commands: view, edit, save, load, quit");

        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String command = scanner.nextLine().trim().toLowerCase();
            switch (command) {
                case "view" -> viewRange(scanner);
                case "edit" -> editCell(scanner);
                case "save" -> save(scanner);
                case "load" -> load(scanner);
                case "quit", "exit" -> {
                    return;
                }
                default -> System.out.println("Enter view, edit, save, load, or quit.");
            }
        }
    }

    private void viewRange(Scanner scanner) {
        System.out.print("Range (for example A1:B3): ");
        if (!scanner.hasNextLine()) {
            return;
        }

        try {
            Range range = Range.parse(scanner.nextLine().trim());
            int previousRow = -1;
            for (CellLocation location : range.getCellLocations()) {
                if (previousRow != -1) {
                    System.out.print(previousRow == location.getRow()
                            ? "\t" : System.lineSeparator());
                }
                Cell cell = spreadSheet.getCell(location);
                System.out.printf("%s%d: %s", location.getColumn(), location.getRow(), cell.asString());
                previousRow = location.getRow();
            }
            System.out.println();
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid range: " + e.getMessage());
        }
    }

    private void editCell(Scanner scanner) {
        System.out.print("Cell location (for example A1): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String location = scanner.nextLine().trim();

        System.out.print("New value: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String value = scanner.nextLine();

        try {
            CellLocation cellLocation = CellLocation.parseCellReference(location);
            spreadSheet.modifyCell(cellLocation, Cell.create(value));
            System.out.println("Cell updated.");
        } catch (IllegalArgumentException | InvalidModificationException e) {
            System.out.println("Could not update cell: " + e.getMessage());
        }
    }

    private void save(Scanner scanner) throws IOException {
        System.out.print("File path: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        storage.save(spreadSheet.getCells(), Path.of(scanner.nextLine().trim()));
        System.out.println("done!");
    }

    private void load(Scanner scanner) throws IOException {
        System.out.print("File path: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        Cell[][] cells = storage.load(Path.of(scanner.nextLine().trim()));
        spreadSheet.setCells(cells);

        System.out.println("done!");
    }
}
