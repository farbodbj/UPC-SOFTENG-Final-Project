package org.example.parser.model.functions;

import java.util.List;

public class Max implements Function {
    @Override
    public float apply(List<Float> arguments) {
        // I assume that the input to this will be a non-empty list
        float max = 0;
        for (float value : arguments) {
            max = Math.max(max, value);
        }
        return max;
    }
}
