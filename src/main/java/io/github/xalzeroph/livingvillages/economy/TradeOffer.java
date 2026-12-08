package io.github.xalzeroph.livingvillages.economy;

import java.util.Map;

/** A reusable reciprocal exchange of material bundles between two locations. */
public final class TradeOffer {
    private final Recipe outgoing;
    private final Recipe incoming;

    public TradeOffer(Map<String, Long> offered, Map<String, Long> requested) {
        outgoing = new Recipe(offered, requested);
        incoming = new Recipe(outgoing.outputs(), outgoing.inputs());
    }

    public Map<String, Long> offered() {
        return outgoing.inputs();
    }

    public Map<String, Long> requested() {
        return outgoing.outputs();
    }

    public long maxExecutableBatches(Inventory seller, Inventory buyer) {
        if (seller == buyer) {
            return 0;
        }
        return Math.min(seller.maxProducibleBatches(outgoing),
                buyer.maxProducibleBatches(incoming));
    }

    /** Both sides settle together on the simulation thread, or neither changes. */
    public boolean execute(Inventory seller, Inventory buyer, long batches) {
        if (batches <= 0) {
            throw new IllegalArgumentException("Trade batches must be positive");
        }
        if (maxExecutableBatches(seller, buyer) < batches) {
            return false;
        }
        seller.applyProduction(outgoing, batches);
        buyer.applyProduction(incoming, batches);
        return true;
    }
}
