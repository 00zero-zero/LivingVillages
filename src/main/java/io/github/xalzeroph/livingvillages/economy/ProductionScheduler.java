package io.github.xalzeroph.livingvillages.economy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Executes demand-driven production in host-defined priority order. */
public final class ProductionScheduler {
    public record Job(String id, Inventory inventory, Recipe recipe,
                      Map<String, Long> targets, long workPerBatch, long priority) {
        public Job {
            Objects.requireNonNull(id);
            Objects.requireNonNull(inventory);
            Objects.requireNonNull(recipe);
            targets = Map.copyOf(targets);
            if (workPerBatch <= 0) throw new IllegalArgumentException("Work per batch must be positive");
        }
    }
    public record Execution(String jobId, long batches, long work) {}
    public record Result(List<Execution> executions, long workRemaining) {
        public Result { executions = List.copyOf(executions); }
    }
    private ProductionScheduler() {}

    public static Result execute(List<Job> jobs, long availableWork) {
        if (availableWork < 0) throw new IllegalArgumentException("Negative work");
        var ordered = new ArrayList<>(jobs);
        ordered.sort(Comparator.comparingLong(Job::priority).reversed().thenComparing(Job::id));
        var completed = new ArrayList<Execution>();
        long remaining = availableWork;
        for (var job : ordered) {
            if (remaining == 0) break;
            long budget = remaining / job.workPerBatch();
            if (budget == 0) continue;
            long batches = ProductionDemand.produce(job.inventory(), job.recipe(), job.targets(), budget);
            if (batches > 0) {
                long used = batches * job.workPerBatch();
                remaining -= used;
                completed.add(new Execution(job.id(), batches, used));
            }
        }
        return new Result(completed, remaining);
    }
}
