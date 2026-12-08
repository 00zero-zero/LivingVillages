package io.github.xalzeroph.livingvillages.economy;

import java.util.Objects;
import java.util.Optional;

/**
 * Resources physically removed from an origin and carried in transit until
 * delivery or return. The simulation owns the shipment's identity and route.
 */
public final class Shipment {
    private final Inventory origin;
    private final Inventory destination;
    private final String resource;
    private final long amount;
    private State state = State.IN_TRANSIT;

    public enum State {
        IN_TRANSIT, DELIVERED, RETURNED
    }

    private Shipment(Inventory origin, Inventory destination, String resource, long amount) {
        this.origin = origin;
        this.destination = destination;
        this.resource = resource;
        this.amount = amount;
    }

    public static Optional<Shipment> dispatch(
            Inventory origin, Inventory destination, String resource, long amount) {
        Objects.requireNonNull(origin);
        Objects.requireNonNull(destination);
        return origin.withdraw(resource, amount)
                ? Optional.of(new Shipment(origin, destination, resource, amount))
                : Optional.empty();
    }

    public String resource() {
        return resource;
    }

    public long amount() {
        return amount;
    }

    public State state() {
        return state;
    }

    public long quantityInTransit() {
        return state == State.IN_TRANSIT ? amount : 0;
    }

    public boolean deliver() {
        return finish(destination, State.DELIVERED);
    }

    public boolean returnToOrigin() {
        return finish(origin, State.RETURNED);
    }

    private boolean finish(Inventory target, State terminal) {
        if (state != State.IN_TRANSIT) {
            return false;
        }
        target.receive(resource, amount);
        state = terminal;
        return true;
    }
}
