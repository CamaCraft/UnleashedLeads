# Unleashed Lead

A Forge mod for Minecraft 1.20.1 that gives leads the look and physics of Bedrock Edition and the changes of Java 1.21 to 1.21.6.

## Features

- Leads are ropes that sag, swing and drape over blocks.
- A lead pulls gently past 5 blocks and snaps at 12. A mob hanging from it takes no fall damage.
- Both ends feel the pull, so a heavy mob slows you down. Tamed animals keep pace with you.
- Boats, rafts and Automobility cars can be leashed and towed.
- Sneak and right-click a mob to tie the mobs you are leading to it.
- Right-click two fences with a lead to tie a rope between them, up to 12 blocks long. It can moor or tow Valkyrien Skies ships.
- Lead cleats hold leads on any side of a block. Craft two from four iron nuggets and a string.
- Upgrade a lead in a smithing table without a template. Add an iron ingot, then a diamond, then a netherite ingot. Each step makes it harder to snap.
- Shears cut leads, also from a dispenser.
- Two leads cost five string.

## Installation

Unleashed Lead needs Forge 47.4 or later and [Camafy](https://github.com/CamaCraft/Camafy) 0.1.23 or later. Put both jars in the `mods` folder of the server and of every client. Vanilla Backport is supported.

## Configuration

The physics and rules are in `serverconfig/unleashedlead-server.toml` in the world folder. The look of the rope is in `config/unleashedlead-client.toml`. Every option is explained in the file.

- `snapDistance` sets how far a lead stretches before it snaps.
- `massLeads` lets the holder feel the pull too.
- `neverLeash` lists entities that can't be leashed.

To craft leads with a slimeball again, turn off `newLeadRecipe` in `config/unleashedlead-common.toml`.

## For developers

Leads can be tied to every block in the tag `#unleashedlead:lead_anchors`. They leave an entity alone while another mod claims its motion through Camafy's `PhysicsOwnership`.

You need Java 17 to build. Run `./gradlew publishToMavenLocal` in Camafy first, then `./gradlew build` here. The jar is in `build/libs`. `./gradlew runGameTestServer` runs the tests.

## License

GPL-3.0, see [LICENSE.txt](LICENSE.txt).
