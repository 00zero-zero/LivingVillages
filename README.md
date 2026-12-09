# LivingVillages

Autonomous settlements and emergent civilizations for Minecraft.

LivingVillages explores how settlements can develop through the interactions of villagers, local resources, production, transport, exchange, and social organization. The goal is to derive settlement behavior from local conditions rather than assign a predefined development script.

## Development status

Early development. This repository begins with a Java 21 simulation core. The core includes production, logistics, exchange, population demand, material accounting, and durable logistics checkpoints. Minecraft integration, in-world behaviors, and a playable release are not yet implemented.

## Design direction

- Material resources are accounted for at their actual location, including resources in transit.
- Production and specialization emerge from local resource availability, skills, needs, and exchange.
- Settlement simulation is independent of presentation and can later be connected to Minecraft's server lifecycle.
- Native Minecraft recipes, blocks, entities, and navigation should be reused rather than replaced by a parallel game system.

## Implemented simulation core

The Java core separates domains under the reverse-domain namespace
`io.github.xalzeroph.livingvillages`:

| Package | Responsibility |
| --- | --- |
| economy | Inventory, compiled material recipes, atomic stock operations and allocation |
| production | Recipe indexing, reachability, demand, input shortfalls and work scheduling |
| logistics | Cargo, routing, replenishment, arrival events and detached settlement state |
| trade | Reciprocal offers and market clearing |
| population | Worker assignment, consumption and rationing |
| accounting | Material totals, demand history and stock coverage |
| persistence | Snapshot encoding, atomic files and scheduled checkpoints |
| cli | Host-independent checkpoint commands |

The economy package contains the shared material primitives. Production, trade,
population and logistics build on those primitives; accounting reads live and
detached state; persistence serializes state; the CLI uses those APIs. Stock
mutation is owned by the simulation thread. Recipes are compiled once and
production work is proportional to their distinct material resources, not the
batch count.

See [logistics checkpoints](docs/checkpoints.md) for inspect and advance commands.


## Build

Build the dependency-free Java 21 core with Python 3 and a JDK on your PATH:

```sh
python tools/build.py
```

The resulting `build/livingvillages.jar` can be loaded by a host application. Use `--output` to select another destination. The build uses isolated temporary classes and a stable archive timestamp. The Minecraft adapter and its loader-specific build will be introduced with the first playable integration.

## Contributing

Open a pull request for a coherent feature or bug fix. Describe the behavior and the actual verification performed. Preserve accurate contributor attribution.
