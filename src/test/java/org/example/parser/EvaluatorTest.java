package org.example.parser;

import org.example.model.Cell.Cell;
import org.example.model.SpreadSheet.SpreadSheet;
import org.example.parser.model.EvaluationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EvaluatorTest {

    private Tokenizer tokenizer;
    private Parser parser;
    private Evaluator evaluator;

    @BeforeEach
    void setUp() {
        tokenizer = new Tokenizer();
        parser = new Parser();
        evaluator = new Evaluator(tokenizer, parser);
    }

    private float evaluate(String formula) {
        SpreadSheet spreadSheet = new SpreadSheet(evaluator, tokenizer, parser, new Cell[0][0]);
        return evaluator.evaluate(parser.parse(tokenizer.tokenize(formula.substring(1))), spreadSheet);
    }

    @Test
    void evaluatesParentheses() {
        assertEquals(9f, evaluate("=(1+2)*3"), 1e-6f);
    }

    @Test
    void evaluatesDecimals() {
        assertEquals(4f, evaluate("=1.5+2.5"), 1e-6f);
    }

    @Test
    void evaluatesNestedExpressions() {
        assertEquals(6f, evaluate("=(1+2)*(3-1)"), 1e-6f);
    }

    @Test
    void divisionByZeroIsAnError() {
        assertThrows(EvaluationException.class, () -> evaluate("=1/0"));
    }
}
