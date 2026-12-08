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
        long remaining = available - amount;
        if (remaining == 0) {
            quantities.remove(resource);
        } else {
            quantities.put(resource, remaining);
        }
        return true;
    }

    private static void requirePositive(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
    }
}
