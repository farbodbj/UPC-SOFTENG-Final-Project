package org.example.parser.model;

public class NumToken extends Token {
    private final double number;
    public NumToken(String stringRepr) {
        super(stringRepr);
        this.number = Double.parseDouble(stringRepr);
    }

    public double getNumber() {
        return this.number;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof NumToken)) return false;
        else return Double.compare(((NumToken) obj).number, this.number) == 0;
    }
}
