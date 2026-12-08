package io.github.xalzeroph.livingvillages.economy;

import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;

/** Match uncovered recipient deficits to stock available above supplier reserves. */
public final class Replenishment {
    private Replenishment() {}

    public static Map<String, Long> plan(Inventory supplier, Inventory recipient,
            Map<String, Long> targets, Map<String, Long> reserves,
            Iterable<Shipment> outstanding) {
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
            // Keep the full deficit until inbound cargo has been accounted for.
            if (amount > 0) {
                cargo.put(resource, deficit);
            }
        });
        var seen = Collections.newSetFromMap(new IdentityHashMap<Shipment, Boolean>());
        for (var shipment : outstanding) {
            if (cargo.isEmpty()) {
                break;
            }
            if (shipment.destination() == recipient
                    && shipment.state() == Shipment.State.IN_TRANSIT && seen.add(shipment)) {
                shipment.cargo().forEach((resource, amount) ->
                        cargo.computeIfPresent(resource, (key, deficit) ->
                                amount >= deficit ? null : deficit - amount));
            }
        }
        cargo.replaceAll((resource, deficit) -> Math.min(deficit,
                supplier.quantity(resource) - reserves.getOrDefault(resource, 0L)));
        return Map.copyOf(cargo);
    }

    /** Plan and dispatch immediately against current stock and outstanding cargo. */
    public static Optional<Shipment> dispatch(Inventory supplier, Inventory recipient,
            Map<String, Long> targets, Map<String, Long> reserves,
            Iterable<Shipment> outstanding) {
        var cargo = plan(supplier, recipient, targets, reserves, outstanding);
        return cargo.isEmpty() ? Optional.empty() : Shipment.dispatch(supplier, recipient, cargo);
    }
}
