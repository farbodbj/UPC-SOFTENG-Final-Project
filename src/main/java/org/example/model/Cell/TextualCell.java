package org.example.model.Cell;

import org.example.model.Cell.errors.InvalidValue;
import org.example.model.Cell.errors.NotANumber;

public class TextualCell extends Cell {

    public TextualCell(String content) {
        super(content);
        setValue(content);
    }

    @Override
    public void validate() throws InvalidValue {}

    @Override
    public String asString() {
        return getContent();
    }

    @Override
    public double asNumber() {
        if (getContent().isEmpty()) {
            return 0;
        }
        try {
            return parseNumber(getContent());
        } catch (NumberFormatException e) {
            throw new NotANumber(getContent());
        }
    }
}
