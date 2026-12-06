package org.example.model.Cell.errors;

public class NotANumber extends RuntimeException {
    public NotANumber(String content) {
        super("The text \"" + content + "\" cannot be used as a number");
    }
}
