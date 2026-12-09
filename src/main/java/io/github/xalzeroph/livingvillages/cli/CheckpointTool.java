package io.github.xalzeroph.livingvillages.cli;

import io.github.xalzeroph.livingvillages.accounting.MaterialLedger;
import io.github.xalzeroph.livingvillages.persistence.CheckpointCodec;
import io.github.xalzeroph.livingvillages.persistence.ScheduledCheckpoint;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.TreeMap;

/** Inspect and advance a saved logistics checkpoint without a Minecraft host. */
public final class CheckpointTool {
    private CheckpointTool() {}

    public static void main(String[] args) throws Exception {
        run(args, System.out);
    }

    public static void run(String[] args, PrintStream output) throws Exception {
        if (args.length == 2 && args[0].equals("inspect")) {
            var checkpoint = CheckpointCodec.load(Path.of(args[1]));
            output.println("tick=" + checkpoint.tick());
            output.println("locations=" + checkpoint.economy().stocks().size());
            output.println("in_transit=" + checkpoint.economy().shipments().size());
            output.println("scheduled=" + checkpoint.arrivals().size());
            new TreeMap<>(MaterialLedger.totals(checkpoint.economy())).forEach((resource, amount) ->
                    output.println(resource + "=" + amount));
            return;
        }
        if (args.length == 4 && args[0].equals("advance")) {
            var restored = CheckpointCodec.load(Path.of(args[1])).restore();
            long tick = Long.parseLong(args[2]);
            if (tick < restored.tick()) throw new IllegalArgumentException("Cannot move clock backwards");
            for (var result : restored.queue().deliverDue(tick)) {
                output.println(result.dueTick() + " " + result.outcome());
            }
            var next = ScheduledCheckpoint.capture(tick, restored.inventories(),
                    restored.shipments(), restored.queue());
            CheckpointCodec.save(Path.of(args[3]), next);
            output.println("tick=" + tick);
            return;
        }
        throw new IllegalArgumentException("Usage: inspect <checkpoint> | advance <input> <tick> <output>");
    }
}
