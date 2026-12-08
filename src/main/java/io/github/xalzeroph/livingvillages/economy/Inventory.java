package io.github.xalzeroph.livingvillages.economy;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Material quantities at one location in a settlement.
 *
 * <p>Owned by the simulation thread. Resource identifiers come from the host
 * registry; the ledger does not prescribe a list of resources.
 */
public final class Inventory {
    private final Map<String, Long> quantities = new HashMap<>();

    public long quantity(String resource) {
        return quantities.getOrDefault(Objects.requireNonNull(resource), 0L);
    }

    public Map<String, Long> snapshot() {
        return Map.copyOf(quantities);
    }

    public void receive(String resource, long amount) {
        requirePositive(amount);
        quantities.put(resource, Math.addExact(quantity(resource), amount));
    }

    /**
     * Withdraw the requested quantity if it is available. A failed withdrawal
     * leaves the inventory unchanged.
     */
    public boolean withdraw(String resource, long amount) {
        requirePositive(amount);
        long available = quantity(resource);
        if (available < amount) {
            return false;
        }
        store(resource, available - amount);
        return true;
    }

    /**
     * Execute complete batches in one inventory transaction. Insufficient
     * input or arithmetic overflow cannot partially consume materials.
     *
     * <p>The cost is proportional to the distinct resources in the recipe,
     * independent of the total inventory size and batch count.
     */
    public boolean produce(Recipe recipe, long batches) {
        Objects.requireNonNull(recipe);
        requirePositive(batches);
        var changes = new HashMap<String, Long>();
        for (var input : recipe.inputs().entrySet()) {
            String resource = input.getKey();
            long required = Math.multiplyExact(input.getValue(), batches);
            long available = quantity(resource);
            if (available < required) {
                return false;
            }
            changes.put(resource, available - required);
        }
        for (var output : recipe.outputs().entrySet()) {
            String resource = output.getKey();
            long produced = Math.multiplyExact(output.getValue(), batches);
            long remaining = changes.containsKey(resource)
                    ? changes.get(resource) : quantity(resource);
            changes.put(resource, Math.addExact(remaining, produced));
        }
        changes.forEach(this::store);
        return true;
    }

    private void store(String resource, long amount) {
        if (amount == 0) {
            quantities.remove(resource);
        } else {
            quantities.put(resource, amount);
        }
    }

    private static void requirePositive(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
    }
}
