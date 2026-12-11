package org.example.parser;


import org.example.model.Cell.Cell;
import org.example.model.Cell.CellLocation;
import org.example.model.Cell.FormulaCell;
import org.example.model.Cell.errors.NotANumber;
import org.example.model.SpreadSheet.SpreadSheet;
import org.example.parser.model.CellToken;
import org.example.parser.model.EvaluationException;
import org.example.parser.model.FuncToken;
import org.example.parser.model.NumToken;
import org.example.parser.model.OpToken;
import org.example.parser.model.Token;
import org.example.parser.model.functions.Function;
import org.example.parser.model.functions.Functions;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Evaluator {
    private final Tokenizer tokenizer;
    private final Parser parser;

    public Evaluator(Tokenizer tokenizer, Parser parser) {
        this.tokenizer = tokenizer;
        this.parser = parser;
    }

    public float evaluate(List<Token> rpnTokens, SpreadSheet spreadSheet) throws EvaluationException {
        // the input tokens are in RPN format, the spreadsheet class provides values and contents of other cells so
        // they can be used to evaluate the token list which might reference other cells
        // consider the tokens passed here checked for cyclic dependencies before being passed here, the only responsibility
        // of the RPNEvaluator is evaluation and not validation
        return evaluate(rpnTokens, spreadSheet, new HashSet<>());
    }

    public float evaluateFormula(Cell cell, SpreadSheet spreadSheet) {
        return evaluateFormula(cell, spreadSheet, new HashSet<>());
    }

    private float evaluate(List<Token> rpnTokens, SpreadSheet spreadSheet, Set<String> resolvingCells) {
        if (rpnTokens == null) {
            throw new EvaluationException("No expression to evaluate");
        }

        Deque<Float> operands = new ArrayDeque<>();
        for (Token token : rpnTokens) {
            switch (token) {
                case NumToken numToken -> operands.push((float) numToken.getNumber());
                case CellToken cellToken -> operands.push(resolveCellValue(cellToken, spreadSheet, resolvingCells));
                case FuncToken funcToken -> operands.push(applyFunction(funcToken, operands));

                case OpToken opToken -> {
                    if (operands.size() < 2) {
                        throw new EvaluationException("invalid syntax");
                    }
                    float right = operands.pop();
                    float left = operands.pop();
                    operands.push(doOperation(opToken, left, right));
                }
                default -> throw new EvaluationException("Unsupported!!");
            }
        }

        return operands.pop();
    }

    private float applyFunction(FuncToken token, Deque<Float> operands) {
        int argc = token.getArgumentCount();
        if (operands.size() < argc) {
            throw new EvaluationException("expected more args");
        }
        List<Float> arguments = new ArrayList<>(argc);
        for (int i = 0; i < argc; i++) {
            arguments.add(operands.pop());
        }
        Function function = Functions.getInstance().get(token.getName());
        if (function == null) {
            throw new EvaluationException("unknown func name " + token.getName());
        }
        return function.apply(arguments);
    }

    private float doOperation(OpToken token, float left, float right) {
        return switch (token.getOp()) {
            case PLUS -> left + right;
            case MINUS -> left - right;
            case MULT -> left * right;
            case DIV -> {
                if (right == 0f) {
                    throw new EvaluationException("Division by zero");
                }
                yield left / right;
            }
        };
    }

    private Float resolveCellValue(CellToken token, SpreadSheet spreadSheet, Set<String> resolvingCells) {
        CellLocation location = CellLocation.parseCellReference(token.content);

        Cell cell = spreadSheet.getCell(location);
        if (cell == null || cell.isEmpty()) {
            return 0f;
        }

        if (cell instanceof FormulaCell formula) {
            if (formula.hasError()) {
                throw new EvaluationException("Cell " + token.content + " has an error");
            }
            if (formula.getValue() == null) {
                String key = location.toString();
                resolvingCells.add(key);
                try {
                    return evaluateFormula(formula, spreadSheet, resolvingCells);
                } finally {
                    resolvingCells.remove(key);
                }
            }
        }

        try {
            return (float) cell.asNumber();
        } catch (NotANumber | IllegalStateException e) {
            throw new EvaluationException("Cell " + token.content + " does not contain a numeric value");
        }
    }

    private float evaluateFormula(Cell cell, SpreadSheet spreadSheet, Set<String> resolvingCells) {
        String content = cell.getContent();
        String expression = content.startsWith("=") ? content.substring(1) : content;
        List<Token> tokens = tokenizer.tokenize(expression);
        List<Token> rpnTokens = parser.parse(tokens);
        return evaluate(rpnTokens, spreadSheet, resolvingCells);
    }
}
