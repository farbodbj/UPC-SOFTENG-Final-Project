package org.example.view;

import org.example.model.Cell.*;
import org.example.model.Cell.errors.InvalidValue;
import org.example.model.Range.Range;
import org.example.model.SpreadSheet.InvalidModificationException;
import org.example.model.SpreadSheet.SpreadSheet;

import java.util.Scanner;

public class SpreadSheetEditor {
    public SpreadSheetEditor(SpreadSheet spreadSheet) {
        this.spreadSheet = spreadSheet;
    }

    private final SpreadSheet spreadSheet;

    public void run() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Spreadsheet editor. Commands: view, edit, quit");

        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String command = scanner.nextLine().trim().toLowerCase();
            switch (command) {
                case "view" -> viewRange(scanner);
                case "edit" -> editCell(scanner);
                case "quit", "exit" -> {
                    return;
                }
                default -> System.out.println("Enter view, edit, or quit.");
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
                System.out.printf("%s%d: %s", location.getColumn(), location.getRow(), cell.getContent());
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
            spreadSheet.modifyCell(cellLocation, createCell(value));
            System.out.println("Cell updated.");
        } catch (IllegalArgumentException | InvalidModificationException e) {
            System.out.println("Could not update cell: " + e.getMessage());
        }
    }

    private Cell createCell(String value) {
        if (value.isEmpty()) {
            return EmptyCell.INSTANCE;
        }
        if (value.startsWith("=")) {
            return new FormulaCell(value);
        }

        try {
            NumericCell numericCell = new NumericCell(value);
            return numericCell;
        } catch (InvalidValue e) {
            return new TextualCell(value);
        }
    }
}
