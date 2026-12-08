package io.github.xalzeroph.livingvillages.economy;

import java.util.Map;

/** A host-defined material transformation, expressed per production batch. */
public record Recipe(Map<String, Long> inputs, Map<String, Long> outputs) {
    public Recipe {
        inputs = Map.copyOf(inputs);
        outputs = Map.copyOf(outputs);
        if (inputs.isEmpty() || outputs.isEmpty()) {
            throw new IllegalArgumentException("A production recipe requires inputs and outputs");
        }
        inputs.values().forEach(Recipe::requirePositive);
        outputs.values().forEach(Recipe::requirePositive);
    }

    private static void requirePositive(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Recipe quantities must be positive");
        }
    }
}
