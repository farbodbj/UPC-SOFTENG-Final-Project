package org.example.model.Cell;

import org.example.model.Cell.errors.InvalidValue;

public class TextualCell extends Cell<String> {

    public TextualCell(String content) {
        super(content);
        super.value = content;
    }

    @Override
    public void validate() throws InvalidValue {}
}
