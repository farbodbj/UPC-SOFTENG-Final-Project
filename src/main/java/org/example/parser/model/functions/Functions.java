package org.example.parser.model.functions;

import java.util.HashMap;
import java.util.Map;

public class Functions {
    private static final Functions INSTANCE = new Functions();

    private final Map<String, Function> functions = new HashMap<>();

    private Functions() {
        functions.put("SUM", new Sum());
        functions.put("MIN", new Min());
        functions.put("MAX", new Max());
        functions.put("AVG", new Avg());
    }

    public static Functions getInstance() {
        return INSTANCE;
    }

    public Function get(String name) {
        return functions.get(name);
    }
}
