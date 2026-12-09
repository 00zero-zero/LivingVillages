package io.github.xalzeroph.livingvillages.logistics;

import java.util.*;

/** Directed transport graph. Edge costs are supplied by the host, not inferred from coordinates. */
public final class TransportNetwork {
    public record Edge(String destination, long cost) {
        public Edge {
            Objects.requireNonNull(destination);
            if (cost < 0) throw new IllegalArgumentException("Negative transport cost");
        }
    }
    public record Route(List<String> locations, long cost) {
        public Route { locations = List.copyOf(locations); }
    }
    private record Visit(String location, long cost) {}
    private final Map<String, List<Edge>> outgoing;

    public TransportNetwork(Map<String, List<Edge>> edges) {
        var graph = new HashMap<String, List<Edge>>();
        edges.forEach((location, links) -> graph.put(location, List.copyOf(links)));
        for (var links : edges.values()) {
            for (var link : links) graph.putIfAbsent(link.destination(), List.of());
        }
        outgoing = Map.copyOf(graph);
    }

    public Optional<Route> shortestRoute(String origin, String destination) {
        if (!outgoing.containsKey(origin) || !outgoing.containsKey(destination)) return Optional.empty();
        var distance = new HashMap<String, Long>();
        var predecessor = new HashMap<String, String>();
        var queue = new PriorityQueue<Visit>(Comparator.comparingLong(Visit::cost).thenComparing(Visit::location));
        distance.put(origin, 0L);
        queue.add(new Visit(origin, 0));
        while (!queue.isEmpty()) {
            var current = queue.remove();
            if (distance.get(current.location()) != current.cost()) continue;
            if (current.location().equals(destination)) {
                var path = new ArrayList<String>();
                for (String node = destination; node != null; node = predecessor.get(node)) path.add(node);
                Collections.reverse(path);
                return Optional.of(new Route(path, current.cost()));
            }
            for (var edge : outgoing.get(current.location())) {
                if (edge.cost() > Long.MAX_VALUE - current.cost()) continue;
                long cost = current.cost() + edge.cost();
                var old = distance.get(edge.destination());
                if (old == null || cost < old) {
                    distance.put(edge.destination(), cost);
                    predecessor.put(edge.destination(), current.location());
                    queue.add(new Visit(edge.destination(), cost));
                }
            }
        }
        return Optional.empty();
    }
}
