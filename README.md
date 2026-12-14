# Table Top Craft: NeoForge Port (Unofficial)

An unofficial port of [Table Top Craft](https://www.curseforge.com/minecraft/mc-mods/table-top-craft) to **NeoForge 1.21.1**,
built on a port of the [Pandora Core](https://github.com/andrew0030/PandoraCore) instanced renderer.

Table Top Craft and Pandora Core are made by **andrew0030**; the Pandora Core renderer is by **GiantLuigi4**.
This port is not made or supported by them. Please report problems with this port here, not to the original authors.

## What's in it

- Chess (with timers and custom piece sets), Connect Four, Tic-Tac-Toe and chess piece figures, from Table Top Craft's
  `1.20.1-instancer` branch.
- Pandora Core's instanced renderer, so boards full of pieces and rooms full of figures are drawn in batches instead of
  one model at a time. Pandora Core ships inside the Table Top Craft jar as its own mod; you only install one file.

## Requirements

- Minecraft 1.21.1, NeoForge 21.1.100 or newer.
- Optional: Sodium 0.8 and Iris 1.8. Tested with Complementary Unbound r5.10.1, with and without Euphoria Patches 1.11.7.

Note: Complementary turns block entity shadows off by default, so chess pieces and figures only cast shadows when the
pack's entity shadow option is set to show all entities.

## Building

Java 21, then `./gradlew build`. Iris and Sodium are downloaded from Maven to compile against; they are not shipped.
The jar to install is `table-top-craft/build/libs/table-top-craft-neoforge-port-<version>.jar`.

Pandora Core's source is in `pandora-core/`. It is built and nested into the Table Top Craft jar automatically.

## License

LGPL-3.0, like the original mods. See `LICENSE` and `NOTICE`.
