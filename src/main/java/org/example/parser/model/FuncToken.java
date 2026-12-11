package org.example.parser.model;

public class FuncToken extends Token {
    private final String name;
    private final int argumentCount;

    public FuncToken(String name, int argumentCount) {
        super(name);
        this.name = name;
        this.argumentCount = argumentCount;
    }

    public String getName() {
        return name;
    }

    public int getArgumentCount() {
        return argumentCount;
    }
}
