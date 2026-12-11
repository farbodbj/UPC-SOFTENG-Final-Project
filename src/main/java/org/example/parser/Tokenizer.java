package org.example.parser;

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

public class Tokenizer {
    public List<Token> tokenize(String expression) {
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