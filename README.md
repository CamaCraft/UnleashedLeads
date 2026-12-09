# Unleashed Lead

Bedrock Edition's leads on Java Edition, for Forge 1.20.1, with the lead changes of Java 1.21 to 1.21.6 backported. Every lead is drawn as a simulated rope that sags, swings, pays out slack and drapes over fences; leashed mobs are pulled by an elastic lead that snaps at 12 blocks; a lead pulls both ends by their masses, so a heavy mob slows you and a car tows what it holds; leads come in iron, diamond and netherite; a rope can be tied from fence to fence, and on a Valkyrien Skies ship it moors the ship.

Both sides need the mod: the server runs the physics and rules, the client draws the rope. It needs **Camafy 0.1.23 or newer** (`[0.1.23,0.2)`) for impulses, physics claims, gravity, entity scale, weights and the Valkyrien Skies bridge. Optional: Vanilla Backport (the two share the work, below), Gravity Unbound, Valkyrien Skies, Automobility and MKW Mobility (cars take a lead), Pehkui (resized mobs), Full Stop.

## Install

Put `unleashedlead-<version>.jar` and Camafy into `mods`. Config: `config/unleashedlead-common.toml`, `serverconfig/unleashedlead-server.toml` (per world, sent to clients), `config/unleashedlead-client.toml`.

## Features

### The rope (client, `[rope]`)

Each lead is a chain of points solved with position-based dynamics, pinned to the holder's hand or the knot and to the collar. It sags along the local gravity (a sixth on the Moon, floating in space), drapes over blocks and wraps round posts (`collisions`), hangs its spare length as slack (`slack`), is twice vanilla's thickness with the two-tone stripes (`thickness`, `color`, `stripeShade`), and takes the light along its length. The simulation runs at 20 ticks a second, interpolated per frame; only the nearest ropes are simulated (`maxSimulated`, `simulationDistance`), farther ones are a fixed curve, and none is drawn past `renderDistance`. `enabled` off draws vanilla's line. Other lead renderers (vanilla's, Vanilla Backport's) stand down.

### The physics (server, `[physics]`)

Distances are measured centre to centre. Within `freeLength` (5 blocks) the lead does nothing; past it a spring pulls (`stiffness`, `maxPull`) and a damper removes the speed away from the holder (`radialDamping`); past `snapDistance` (12) the lead snaps and drops. A taut lead never builds up fall damage (`noFallDamageWhileHeld`); dragged entities turn to face the holder (`faceHolder`). Boats a player steers are not pulled unless `pullPlayerDrivenBoats`; Automobility's cars take a lead and are pulled while driven (`pullDrivenVehicles`), through Camafy's `Impulses` so MKW Mobility keeps control. Resized mobs (Pehkui) lead like any other: the rope's thickness follows the smaller end, its lengths the larger one. Every force goes through Camafy's gravity and Valkyrien Skies bridges, so leads work under Gravity Unbound and to a knot on a ship.

### Leads by mass (`physics.massLeads`)

A lead pulls both ends, each by the other's share of their masses (Camafy's weights, with riders and cargo; a ship's physical mass): leading a mob heavier than you slows you, an iron golem holds you at the lead's length, a car or a ridden horse feels what it tows, a lead to a ship's fence tows the ship at the knot. Tamed animals, and anything in `ledByNature` (allay, camel, happy ghast), walk after their holder at the holder's pace (`ledHurry`) and put only `ledWeight` of their weight on a taut lead; untamed ones are wrangled with all of it (`untamedLedWeight`, `untamedTowedHurry`). A creative or spectating holder is never pulled (`creativeHoldersHold`). Near the snap distance a lead with mass on both ends becomes a tow rope that holds rather than snaps.

### Chains of mobs (`features.mobChains`)

A lead between two mobs pulls whichever end is further from what moves the chain (a player, a knot, a boat, or a mob another mod holds), so a chain can be dragged by any of its mobs; two mobs equally far pull each other by mass. Using a lead on a mob another mob holds takes the whole chain.

### Upgraded leads (`[upgradedLeads]`)

At the smithing table with the template slot empty: lead + iron ingot = **Iron Lead**, + diamond = **Diamond Lead**, + netherite ingot = **Netherite Lead** (survives fire and lava). Each is a lead in every way and stretches its strength times as far before it snaps: 15.5, 22.5 and 33 blocks (`ironStrength` 1.5, `diamondStrength` 2.5, `netheriteStrength` 4). It stays what it is when tied, moved, dropped or saved, and is drawn in its own colour (`rope.ironColor`, `diamondColor`, `netheriteColor`).

### The lead cleat

`unleashedlead:lead_cleat`: a small iron cleat (four iron nuggets and a string make two) placed on any face of a block like a button. Leads and fence-to-fence ropes tie to it as to a fence, the knot resting on a floor cleat's horn, under a ceiling cleat's and flush with the wall at a wall cleat's; it has no collision and weighs 1 kg on a ship, so it is the clean way to rig ropes on a hull. Breaking it or its block drops its leads.

### Fence-to-fence ropes and mooring (`[tethers]`)

Use a lead on a fence or cleat, then another within 12 blocks: a rope is tied between them, as long as the distance plus `slack`. Using the first fence again takes it back; an empty hand on a knot takes its ropes; shears, a dispenser with shears, a broken fence or a punched knot cut them (one lead dropped per rope); a fence holds up to 32 ropes. On a Valkyrien Skies ship (ship to world or ship to ship) the rope holds the ship back: slack to its length, then a spring and damper at the knot (`stiffness`, growing with the square root of the ship's mass; `damping`), several ropes add up, and each snaps on its own past `breakingStrength` (1,000,000 N; an upgraded lead's rope holds its strength times more). The pull runs on Valkyrien Skies' physics thread through Camafy's ship force hook. Ropes are saved with the world and wait, slack, for an unloaded fence. Tying and cutting ask the minigame host's match policies.

### Bedrock and Java 1.21 to 1.21.6 parity (`[features]`)

Leashed boats, chest boats and rafts (`leashBoats`); mob-to-mob leads by sneak-using a mob with leashed mobs in hand (`mobToMob`); shears and dispensers with shears cut leads (`shearsSnip`, `dispenserShears`); a lead used on a tied entity takes it over (`releashTakesOver`); knots tie and take leads and vanish when empty, and break with their fence (`knotRules`, `knotBreaksWithFence`); a firework boost while gliding breaks the leads you hold (`fireworkBreaksLeads`); free length 5 and snap 12; the 1.21.6 string recipe (`recipe.newLeadRecipe` in the common config, a `forge:conditional`); the "Lead tied", "untied" and "snaps" sounds from vanilla's own audio (`leadSounds`). `neverLeash` lists entities that can never be leashed (ids, `#tags`, wildcards, `/regex/`). Wall knots are not added: Bedrock removed them.

### With Vanilla Backport

Both can be installed; Unleashed Lead loads after it and splits the work: Vanilla Backport keeps the leash data on boats, its happy ghast and quad leash, and the leash tick of pathfinding mobs and boats, with Unleashed Lead's pull, distances, ship handling and drawing plugged into its hooks; Unleashed Lead handles every interaction (its handler runs first), the knot and fence rules, dispenser shears, the sounds and the recipe. Its `features.*` toggles then cover its own handlers only. The happy ghast's facing on clients is resynced (`vanillaBackport.ghastFacingResync`, `rope.vanillaBackport.ghastKeepTurns`).

## Configuration

| File | Sections |
|---|---|
| `unleashedlead-common.toml` | `[recipe]` `newLeadRecipe` |
| `unleashedlead-server.toml` | `[physics]` (the pull, masses, led animals), `[features]` (the 1.21.6 rules, `neverLeash`), `[tethers]` (ropes on ships), `[upgradedLeads]`, `[vanillaBackport]` |
| `unleashedlead-client.toml` | `[rope]` (look, simulation budget, colours) |

Every key has a comment in the file. There are no commands.

## API

Other mods need nothing from Unleashed Lead: a mod that moves an entity itself claims `MOTION` through Camafy's `PhysicsOwnership` and the lead never pulls or walks it (Physgun Unbound's grab, an MKW kart in a race); Full Stop sees a short `G_FORCE` claim while a lead is taut, so a jerk is not a crash; a minigame host answers `MatchPolicies.canHarm` and `mayAlter`. Unleashed Lead names no class of Valkyrien Skies, Pehkui, Automobility or Vanilla Backport (reflection and Camafy's bridges).

## Building

Java 17, Forge 1.20.1. Publish Camafy to mavenLocal first (`./gradlew build publishToMavenLocal` in its folder). `./gradlew build` makes the jar in `build/libs`. `./gradlew runGameTestServer` runs the gametests on a fresh flat world (its own `run-gametest/`); `-PvanillaBackport` adds Vanilla Backport, `-PshipTests` real Valkyrien Skies ships on ropes (`-PvsBackend=classic` for VS's classic backend), `-Ppehkui` resized mobs, `-PadAstra` Ad Astra's orbit and Moon; the release jar never carries the tests. `TESTING_CHECKLIST.md` lists what needs checking in game.

## Licence

GPL-3.0 (`LICENSE.txt`), the same as Camafy.
