package org.example.parser;

import org.example.parser.model.CellToken;
import org.example.parser.model.InvalidFormulaException;
import org.example.parser.model.LParenToken;
import org.example.parser.model.NumToken;
import org.example.parser.model.OpToken;
import org.example.parser.model.RParenToken;
import org.example.parser.model.Token;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

// the math operation parser
// will use shanting yard and deliver the RPN notation for a math expression
// the input will be a list of tokens and the output is a re-arranged list of tokens
public class Parser {
    public List<Token> parse(List<Token> expression) {
        List<Token> output = new ArrayList<>();
        Stack<Token> operators = new Stack<>();
        boolean expectOperand = true;

        for (Token token : expression) {
            if (token instanceof NumToken || token instanceof CellToken) {
                if (!expectOperand) {
                    throw new InvalidFormulaException("Missing operator before " + token.content);
                }
                output.add(token);
                expectOperand = false;
            } else if (token instanceof LParenToken) {
                if (!expectOperand) {
                    throw new InvalidFormulaException("Missing operator before (");
                }
                operators.push(token);
                expectOperand = true;
            } else if (token instanceof RParenToken) {
                if (expectOperand) {
                    throw new InvalidFormulaException("Empty or incomplete parentheses");
                }
                while (!operators.isEmpty() && !(operators.peek() instanceof LParenToken)) {
                    output.add(operators.pop());
                }
                if (operators.isEmpty()) {
                    throw new InvalidFormulaException("Unbalanced parentheses");
                }
                operators.pop();
                expectOperand = false;
            } else if (token instanceof OpToken operator) {
                if (expectOperand) {
                    throw new InvalidFormulaException("Missing operand before " + operator.content);
                }
                while (!operators.isEmpty() && operators.peek() instanceof OpToken top
                        && top.getPrecedence() >= operator.getPrecedence()) {
                    output.add(operators.pop());
                }
                operators.push(operator);
                expectOperand = true;
            } else {
                throw new InvalidFormulaException("Unexpected token: " + token.content);
            }
        }

        if (expectOperand) {
            throw new InvalidFormulaException("Incomplete expression");
        }
        while (!operators.isEmpty()) {
            Token token = operators.pop();
            if (token instanceof LParenToken) {
                throw new InvalidFormulaException("Unbalanced parentheses");
            }
            output.add(token);
        }

        validateRpn(output);
        return output;
    }

    // the RPN list must leave exactly one value on the stack
    private void validateRpn(List<Token> rpn) {
        int operands = 0;
        for (Token token : rpn) {
            if (token instanceof NumToken || token instanceof CellToken) {
                operands++;
            } else if (token instanceof OpToken) {
                if (operands < 2) {
                    throw new InvalidFormulaException("Not enough operands for " + token.content);
                }
                operands--;
            }
        }
        if (operands != 1) {
            throw new InvalidFormulaException("Invalid expression");
        }
    }
}
