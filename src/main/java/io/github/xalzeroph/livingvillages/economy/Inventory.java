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

    /** Maximum feasible simultaneous batch count at current stock. */
    public long maxProducibleBatches(Recipe recipe) {
        Objects.requireNonNull(recipe);
        long limit = Long.MAX_VALUE;
        for (var input : recipe.inputs().entrySet()) {
            limit = Math.min(limit, quantity(input.getKey()) / input.getValue());
            if (limit == 0) {
                return 0;
            }
        }
        for (var output : recipe.outputs().entrySet()) {
            String resource = output.getKey();
            long net = output.getValue() - recipe.inputs().getOrDefault(resource, 0L);
            if (net > 0) {
                limit = Math.min(limit, (Long.MAX_VALUE - quantity(resource)) / net);
                if (limit == 0) {
                    return 0;
                }
            }
        }
        return limit;
    }

    /** Execute exactly the requested batches, or leave stock unchanged. */
    public boolean produce(Recipe recipe, long batches) {
        requirePositive(batches);
        if (maxProducibleBatches(recipe) < batches) {
            return false;
        }
        applyProduction(recipe, batches);
        return true;
    }

    /** Execute the largest feasible batch count up to the requested limit. */
    public long produceUpTo(Recipe recipe, long requested) {
        requirePositive(requested);
        long batches = Math.min(requested, maxProducibleBatches(recipe));
        if (batches > 0) {
            applyProduction(recipe, batches);
        }
        return batches;
    }

    // Net changes avoid intermediate overflow when a recipe returns inputs.
    private void applyProduction(Recipe recipe, long batches) {
        recipe.inputs().forEach((resource, amount) -> {
            long net = recipe.outputs().getOrDefault(resource, 0L) - amount;
            store(resource, quantity(resource) + net * batches);
        });
        recipe.outputs().forEach((resource, amount) -> {
            if (!recipe.inputs().containsKey(resource)) {
                store(resource, quantity(resource) + amount * batches);
            }
        });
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
