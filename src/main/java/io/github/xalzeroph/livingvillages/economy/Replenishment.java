package io.github.xalzeroph.livingvillages.economy;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Match one supplier's spare stock to another location's material deficits. */
public final class Replenishment {
    private Replenishment() {}

    public static Map<String, Long> plan(Inventory supplier, Inventory recipient,
            Map<String, Long> targets, Map<String, Long> reserves) {
        if (supplier == recipient) {
            return Map.of();
        }
        var cargo = new HashMap<String, Long>();
        targets.forEach((resource, target) -> {
            long reserve = reserves.getOrDefault(resource, 0L);
            if (target < 0 || reserve < 0) {
                throw new IllegalArgumentException("Stock targets must be nonnegative");
            }
            long deficit = target - recipient.quantity(resource);
            long surplus = supplier.quantity(resource) - reserve;
            long amount = Math.min(deficit, surplus);
            if (amount > 0) {
                cargo.put(resource, amount);
            }
        });
        return Map.copyOf(cargo);
    }

    /** Plan and dispatch immediately against the current simulation-thread stock. */
    public static Optional<Shipment> dispatch(Inventory supplier, Inventory recipient,
            Map<String, Long> targets, Map<String, Long> reserves) {
        var cargo = plan(supplier, recipient, targets, reserves);
        return cargo.isEmpty() ? Optional.empty() : Shipment.dispatch(supplier, recipient, cargo);
    }
}
