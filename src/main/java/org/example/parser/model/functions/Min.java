package org.example.parser.model.functions;

import java.util.List;

public class Min implements Function {
    @Override
    public float apply(List<Float> arguments) {
        // I assume that the input to this will be a non-empty list
        float min = 0;
        for (float value : arguments) {
            min = Math.min(min, value);
        }
        return min;
    }
}
