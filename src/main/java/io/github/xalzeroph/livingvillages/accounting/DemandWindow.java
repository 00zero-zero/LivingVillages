package io.github.xalzeroph.livingvillages.accounting;

import java.math.BigInteger;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

/** Sliding demand history on a monotonic, nonnegative simulation clock. */
public final class DemandWindow {
    private record Event(long tick, Map<String, Long> amounts) {}
    private final long windowTicks;
    private final ArrayDeque<Event> history = new ArrayDeque<>();
    private final Map<String, BigInteger> totals = new HashMap<>();
    private long currentTick;

    public DemandWindow(long windowTicks) {
        if (windowTicks <= 0) throw new IllegalArgumentException("Nonpositive window");
        this.windowTicks = windowTicks;
    }

    /** Retain events in (tick - windowTicks, tick], touching each expired event once. */
    public void advance(long tick) {
        if (tick < currentTick) throw new IllegalArgumentException("Clock moved backwards");
        currentTick = tick;
        long cutoff = tick - windowTicks;
        while (!history.isEmpty() && history.getFirst().tick() <= cutoff) {
            var event = history.removeFirst();
            event.amounts().forEach((resource, amount) -> {
                var remaining = totals.get(resource).subtract(BigInteger.valueOf(amount));
                if (remaining.signum() == 0) totals.remove(resource);
                else totals.put(resource, remaining);
            });
        }
    }

    public void record(long tick, Map<String, Long> amounts) {
        var event = Map.copyOf(amounts);
        event.values().forEach(amount -> {
            if (amount <= 0) throw new IllegalArgumentException("Demand must be positive");
        });
        advance(tick);
        if (event.isEmpty()) return;
        history.addLast(new Event(tick, event));
        event.forEach((resource, amount) ->
                totals.merge(resource, BigInteger.valueOf(amount), BigInteger::add));
    }

    public Map<String, BigInteger> totals() {
        return Map.copyOf(totals);
    }

    public long windowTicks() {
        return windowTicks;
    }
}
