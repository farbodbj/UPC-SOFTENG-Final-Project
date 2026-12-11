package org.example.parser.model;

public class LParenToken extends Token {
    private final String functionName;
    private int argumentCount = 1;

    public LParenToken() {
        this(null);
    }

    public LParenToken(String functionName) {
        super("(");
        this.functionName = functionName;
    }

    public boolean isFunction() {
        return functionName != null;
    }

    public String getFunctionName() {
        return functionName;
    }

    public int getArgumentCount() {
        return argumentCount;
    }

    public void addArgument() {
        argumentCount++;
    }
}
