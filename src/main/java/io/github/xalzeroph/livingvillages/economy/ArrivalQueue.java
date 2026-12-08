package io.github.xalzeroph.livingvillages.economy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.OptionalLong;
import java.util.PriorityQueue;
import java.util.Set;

/** Simulation-thread queue of arrival events, ordered by host-provided ticks. */
public final class ArrivalQueue {
    public enum Outcome { DELIVERED, BLOCKED, ALREADY_SETTLED }
    public record Result(Shipment shipment, long dueTick, Outcome outcome) {}
    private record Arrival(Shipment shipment, long dueTick, long sequence) {}

    private final PriorityQueue<Arrival> pending = new PriorityQueue<>(
            Comparator.comparingLong(Arrival::dueTick).thenComparingLong(Arrival::sequence));
    private final Set<Shipment> scheduled = new HashSet<>();
    private long sequence;

    public boolean schedule(Shipment shipment, long dueTick) {
        if (shipment.state() != Shipment.State.IN_TRANSIT || !scheduled.add(shipment)) {
            return false;
        }
        pending.add(new Arrival(shipment, dueTick, sequence++));
        return true;
    }

    public OptionalLong nextDueTick() {
        return pending.isEmpty() ? OptionalLong.empty() : OptionalLong.of(pending.element().dueTick());
    }

    /** Blocked arrivals are returned to the host for explicit rescheduling. */
    public List<Result> deliverDue(long tick) {
        var results = new ArrayList<Result>();
        while (!pending.isEmpty() && pending.element().dueTick() <= tick) {
            var arrival = pending.remove();
            var shipment = arrival.shipment();
            scheduled.remove(shipment);
            Outcome outcome = shipment.state() != Shipment.State.IN_TRANSIT
                    ? Outcome.ALREADY_SETTLED
                    : shipment.deliver() ? Outcome.DELIVERED : Outcome.BLOCKED;
            results.add(new Result(shipment, arrival.dueTick(), outcome));
        }
        return List.copyOf(results);
    }
}
