package org.example.model.Cell;

import org.example.model.Cell.errors.InvalidValue;

import java.text.NumberFormat;
import java.text.ParseException;

public class NumericCell extends Cell<Float> {

    public NumericCell(String content) throws InvalidValue {
        super(content);
        try {
            NumberFormat numberFormatParser = NumberFormat.getInstance();
            super.value = numberFormatParser.parse(getContent()).floatValue();
        } catch (NumberFormatException | ParseException e) {
            throw new InvalidValue();
        }
    }

    @Override
    public void validate() throws InvalidValue {}
}
