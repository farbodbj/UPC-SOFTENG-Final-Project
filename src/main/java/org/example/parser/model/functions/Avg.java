package org.example.parser.model.functions;

import java.util.List;

public class Avg implements Function {
    @Override
    public float apply(List<Float> arguments) {
        float sum = 0;
        for (float value : arguments) {
            sum += value;
        }
        return sum / arguments.size();
    }
}
