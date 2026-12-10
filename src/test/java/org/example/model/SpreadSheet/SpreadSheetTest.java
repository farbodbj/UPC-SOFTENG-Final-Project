package org.example.model.SpreadSheet;

import org.example.model.Cell.Cell;
import org.example.model.Cell.CellLocation;
import org.example.model.Cell.EmptyCell;
import org.example.model.Cell.FormulaCell;
import org.example.model.Cell.NumericCell;
import org.example.model.Cell.TextualCell;
import org.example.parser.Evaluator;
import org.example.parser.Parser;
import org.example.parser.Tokenizer;
import org.example.parser.model.CellToken;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpreadSheetTest {

    private Tokenizer tokenizer;
    private Parser parser;
    private SpreadSheet spreadSheet;

    @BeforeEach
    void setUp() {
        tokenizer = new Tokenizer();
        parser = new Parser();
        spreadSheet = new SpreadSheet(new Evaluator(tokenizer, parser), tokenizer, parser, new Cell[0][0]);
    }

    private CellLocation at(String reference) {
        return CellLocation.parseCellReference(reference);
    }

    @Test
    void formulaCanBeStored() {
        spreadSheet.modifyCell(at("A1"), new NumericCell("2"));

        assertDoesNotThrow(() -> spreadSheet.modifyCell(at("B1"), new FormulaCell("=A1*3")));
        assertEquals("=A1*3", spreadSheet.getCell(at("B1")).getContent());
    }

    @Test
    void textWithPunctuationCanBeStored() {
        assertDoesNotThrow(() -> spreadSheet.modifyCell(at("A1"), new TextualCell("hello!")));
        assertDoesNotThrow(() -> spreadSheet.modifyCell(at("A2"), new TextualCell("1,5")));
    }

    @Test
    void textThatLooksLikeACellDoesNotCreateADependency() {
        spreadSheet.modifyCell(at("B2"), new TextualCell("Q1"));

        assertDoesNotThrow(() -> spreadSheet.modifyCell(at("Q1"), new FormulaCell("=B2+1")));
    }

    @Test
    void circularDependenciesAreRejected() {
        spreadSheet.modifyCell(at("A1"), new FormulaCell("=A2+1"));

        assertThrows(InvalidModificationException.class,
                () -> spreadSheet.modifyCell(at("A2"), new FormulaCell("=A1+1")));
    }

    @Test
    void selfReferenceIsRejected() {
        assertThrows(InvalidModificationException.class,
                () -> spreadSheet.modifyCell(at("A1"), new FormulaCell("=A1+1")));
    }

    @Test
    void emptyCellsAreReturnedAsEmptyCell() {
        assertTrue(spreadSheet.getCell(at("Z99")).isEmpty());
    }

    @Test
    void aCellCanBeCleared() {
        spreadSheet.modifyCell(at("A1"), new TextualCell("note"));
        spreadSheet.modifyCell(at("A1"), EmptyCell.INSTANCE);

        assertTrue(spreadSheet.getCell(at("A1")).isEmpty());
    }

    @Test
    void emptyCellEvaluatesToZero() {
        float value = new Evaluator(tokenizer, parser)
                .evaluate(List.of(new CellToken("A1")), spreadSheet);

        assertEquals(0f, value);
    }

    @Test
    void decimalAndParenthesizedFormulasCanBeStored() {
        assertDoesNotThrow(() -> spreadSheet.modifyCell(at("A1"), new FormulaCell("=1.2+3")));
        assertDoesNotThrow(() -> spreadSheet.modifyCell(at("B1"), new FormulaCell("=(1+2)*3")));
    }

    @Test
    void invalidFormulasAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> spreadSheet.modifyCell(at("A1"), new FormulaCell("=1+")));
        assertThrows(IllegalArgumentException.class,
                () -> spreadSheet.modifyCell(at("A1"), new FormulaCell("=(1+2")));
        assertThrows(IllegalArgumentException.class,
                () -> spreadSheet.modifyCell(at("A1"), new FormulaCell("=1 2")));
        assertThrows(IllegalArgumentException.class,
                () -> spreadSheet.modifyCell(at("A1"), new FormulaCell("=-3")));
    }
}
