# LivingVillages

Autonomous settlements and emergent civilizations for Minecraft.

LivingVillages explores how settlements can develop through the interactions of villagers, local resources, production, transport, exchange, and social organization. The goal is to derive settlement behavior from local conditions rather than assign a predefined development script.

## Development status

Early development. This repository begins with a Java 21 simulation core. Minecraft integration, in-world behaviors, persistence, and a playable release are not yet implemented.

## Design direction

- Material resources are accounted for at their actual location, including resources in transit.
- Production and specialization emerge from local resource availability, skills, needs, and exchange.
- Settlement simulation is independent of presentation and can later be connected to Minecraft's server lifecycle.
- Native Minecraft recipes, blocks, entities, and navigation should be reused rather than replaced by a parallel game system.

## Implemented simulation core

The economy package provides location-specific inventories, material shipments with delivery and return semantics, and immutable host-defined production recipes. Batch production consumes all inputs and credits all outputs in a single inventory transaction. A failed operation leaves the inventory unchanged. Production capacity, exact production and adaptive production share a single feasibility calculation that accounts for gross inputs and net output headroom. Work is proportional to the number of recipe resources, independent of stock size and batch count.

## Build

Build the dependency-free Java 21 core with Python 3 and a JDK on your PATH:

```sh
python tools/build.py
```

The resulting `build/livingvillages.jar` can be loaded by a host application. Use `--output` to select another destination. The build uses isolated temporary classes and a stable archive timestamp. The Minecraft adapter and its loader-specific build will be introduced with the first playable integration.

## Contributing

Open a pull request for a coherent feature or bug fix. Describe the behavior and the actual verification performed. Preserve accurate contributor attribution.
