package io.github.xalzeroph.livingvillages.economy;

import java.math.BigInteger;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

/** Exact material totals across locations and unsettled shipments. */
public final class MaterialLedger {
    private MaterialLedger() {}

    public static Map<String, BigInteger> totals(
            Iterable<Inventory> inventories, Iterable<Shipment> shipments) {
        var total = new HashMap<String, BigInteger>();
        var locations = Collections.newSetFromMap(new IdentityHashMap<Inventory, Boolean>());
        var cargo = Collections.newSetFromMap(new IdentityHashMap<Shipment, Boolean>());
        for (var inventory : inventories) {
            if (locations.add(inventory)) {
                inventory.forEachMaterial((resource, amount) -> accumulate(total, resource, amount));
            }
        }
        for (var shipment : shipments) {
            if (cargo.add(shipment)) {
                add(total, shipment.cargoInTransit());
            }
        }
        return Map.copyOf(total);
    }

    private static void add(Map<String, BigInteger> total, Map<String, Long> amounts) {
        amounts.forEach((resource, amount) -> accumulate(total, resource, amount));
    }

    private static void accumulate(Map<String, BigInteger> total, String resource, long amount) {
        total.merge(resource, BigInteger.valueOf(amount), BigInteger::add);
    }
}
