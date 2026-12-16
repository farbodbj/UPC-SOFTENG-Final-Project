package org.example.parser;

import org.example.model.Cell.CellLocation;
import org.example.model.Range.Range;
import org.example.parser.model.ArgSepToken;
import org.example.parser.model.CellToken;
import org.example.parser.model.InvalidFormulaException;
import org.example.parser.model.LParenToken;
import org.example.parser.model.NumToken;
import org.example.parser.model.OpToken;
import org.example.parser.model.RParenToken;
import org.example.parser.model.Token;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Tokenizer {
    public List<Token> tokenize(String expression) {
        expression = expandRanges(expression);
        List<Token> tokens = new ArrayList<>();
        int index = 0;
        while (index < expression.length()) {
            char ch = expression.charAt(index);
            if (Character.isWhitespace(ch)) {
                index++;
            } else if (isAsciiAlpha(ch)) {
                index = readCell(expression, index, tokens);
            } else if (isAsciiNumeric(ch)) {
                index = readNumber(expression, index, tokens);
            } else if (ch == '+' || ch == '-' || ch == '*' || ch == '/') {
                tokens.add(new OpToken(String.valueOf(ch)));
                index++;
            } else if (ch == '(') {
                tokens.add(new LParenToken());
                index++;
            } else if (ch == ';') {
                tokens.add(new ArgSepToken());
                index++;
            } else if (ch == ')') {
                tokens.add(new RParenToken());
                index++;
            } else {
                throw new InvalidFormulaException("Invalid character: " + ch);
            }
        }
        return tokens;
    }

    // A1:B2 -> A1;A2;B1;B2
    private String expandRanges(String expression) {
        Pattern range = Pattern.compile("([A-Za-z]+[1-9][0-9]*)\\s*:\\s*([A-Za-z]+[1-9][0-9]*)");
        Matcher matcher = range.matcher(expression);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            CellLocation start = CellLocation.parseCellReference(matcher.group(1));
            CellLocation end = CellLocation.parseCellReference(matcher.group(2));
            StringBuilder replacement = new StringBuilder();
            for (CellLocation cell : new Range(start, end).getCellLocations()) {
                if (replacement.length() > 0) {
                    replacement.append(';');
                }
                replacement.append(cell);
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement.toString()));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    // 12, 1.5 (but not .5, 1. or 1.2.3)
    private int readNumber(String expression, int start, List<Token> tokens) {
        int index = start;
        while (index < expression.length() && isAsciiNumeric(expression.charAt(index))) {
            index++;
        }
        if (index < expression.length() && expression.charAt(index) == '.') {
            index++;
            int fractionStart = index;
            while (index < expression.length() && isAsciiNumeric(expression.charAt(index))) {
                index++;
            }
            if (index == fractionStart) {
                throw new InvalidFormulaException("A decimal number needs digits after the '.'");
            }
        }
        tokens.add(new NumToken(expression.substring(start, index)));
        return index;
    }

    // A1, AA12
    private int readCell(String expression, int start, List<Token> tokens) {
        int index = start;
        while (index < expression.length() && isAsciiAlpha(expression.charAt(index))) {
            index++;
        }
        int columnEnd = index;
        while (index < expression.length() && isAsciiNumeric(expression.charAt(index))) {
            index++;
        }
        if (index == columnEnd) {
            if (index < expression.length() && expression.charAt(index) == '(') {
                tokens.add(new LParenToken(expression.substring(start, columnEnd).toUpperCase()));
                return index + 1;
            }
            throw new InvalidFormulaException("Unknown name: " + expression.substring(start, columnEnd));
        }
        String reference = expression.substring(start, index);
        if (!reference.matches("[A-Za-z]+[1-9][0-9]*")) {
            throw new InvalidFormulaException("Invalid cell reference: " + reference);
        }
        tokens.add(new CellToken(reference));
        return index;
    }

    private static boolean isAsciiAlpha(char ch) {
        return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z');
    }

    private static boolean isAsciiNumeric(char ch) {
        return ch >= '0' && ch <= '9';
    }
}