package io.github.xalzeroph.livingvillages.population;

import java.util.*;

/** Maximum-cardinality assignment of eligible workers to unit-capacity jobs. */
public final class WorkAssignment {
    private WorkAssignment() {}

    public static Map<String, String> match(Map<String, Set<String>> eligibility) {
        var graph = new TreeMap<String, List<String>>();
        eligibility.forEach((worker, jobs) -> {
            var sorted = new ArrayList<>(jobs);
            Collections.sort(sorted);
            graph.put(worker, sorted);
        });
        var workerJob = new HashMap<String, String>();
        var jobWorker = new HashMap<String, String>();
        var distance = new HashMap<String, Integer>();
        while (layer(graph, workerJob, jobWorker, distance)) {
            for (var worker : graph.keySet()) {
                if (!workerJob.containsKey(worker)) augment(worker, graph, workerJob, jobWorker, distance);
            }
        }
        return Map.copyOf(workerJob);
    }

    private static boolean layer(Map<String, List<String>> graph, Map<String, String> workerJob,
            Map<String, String> jobWorker, Map<String, Integer> distance) {
        distance.clear();
        var queue = new ArrayDeque<String>();
        for (var worker : graph.keySet()) {
            if (!workerJob.containsKey(worker)) {
                distance.put(worker, 0);
                queue.add(worker);
            }
        }
        boolean reachable = false;
        while (!queue.isEmpty()) {
            String worker = queue.remove();
            int depth = distance.get(worker);
            for (var job : graph.get(worker)) {
                String other = jobWorker.get(job);
                if (other == null) reachable = true;
                else if (distance.putIfAbsent(other, depth + 1) == null) queue.add(other);
            }
        }
        return reachable;
    }

    private static boolean augment(String worker, Map<String, List<String>> graph,
            Map<String, String> workerJob, Map<String, String> jobWorker, Map<String, Integer> distance) {
        int depth = distance.getOrDefault(worker, Integer.MAX_VALUE);
        if (depth == Integer.MAX_VALUE) return false;
        for (var job : graph.get(worker)) {
            String other = jobWorker.get(job);
            if (other == null || (distance.getOrDefault(other, -1) == depth + 1
                    && augment(other, graph, workerJob, jobWorker, distance))) {
                workerJob.put(worker, job);
                jobWorker.put(job, worker);
                return true;
            }
        }
        distance.remove(worker);
        return false;
    }
}
