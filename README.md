# Forlorn Fossil

A Minecraft **Forge 1.20.1** mod. Ride the **Gear Top** along brass rails and take apart the **Forlorn Fossil**, a three-phase boss that is beaten by hitting the right place at the right speed, not by wearing down a health bar. No other mods needed.

## The Gear Top
A cog you stand on. Use it to get on, sneak to get off (the item comes back).

| | |
|---|---|
| Move | steer where you look |
| Jump | dash (about once a second) |
| Run into a gear rail | the teeth lock and it carries you along: round corners, up and down ramps |
| On a rail | push along it to speed up, against it to brake and turn round; look up or down where a ramp forks off |
| Jump on a rail | leap off, towards where you look; rail speed carries over |

It hurts what it hits by how fast it is going (about 8 at cruising speed, 28 in a dash). The brass gauge over the hotbar has a mark: past it you crack bone, and small bone creatures shatter outright.

**Gear Rail** blocks work on all four sides, anywhere. Rails join along walls, round inside and outside corners, and one block up or down.

## The fight
Find the Hollow Gearworks underground (`/locate structure forlornfossil:hollow_gearworks`), use a **Winding Key** on the altar, and the gate shuts.

1. **The Mask.** Its broad face is out of reach until it lowers it to charge. Meet the charge head-on, past the mark on the gauge. A charge into a wall or pillar leaves it dazed, face down: also a chance. Three cracks.
2. **The Bone Wheel.** It curls up and rides *your* rail. The rim crushes; the burning hub, from the side, is open. Three topples.
3. **The Blind Heart.** The lamps go out. Faceless, it only hears: gears on a rail are loud, sneaking is silent. It leaps at noise; when it leaps at the wall its claws stick and its heart is open. A thrown **Clatter Gear** makes noise for you. Three hits.

If everyone dies or leaves, it goes back to sleep and gives the key back.

It drops the **Hollow Heart** (held in the off hand, the Gear Top is 20% faster) and Mask Fragments (no use yet).

## Changing things without code
- Minions: the entity tag `forlornfossil:fossil_minions` (one is picked at random). The Shardling is a stand-in; put another mod's mob in the tag to use it instead.
- More rails: the block tag `forlornfossil:gear_rails`.
- Where it generates: the biome tag `forlornfossil:has_structure/hollow_gearworks`, and `worldgen/structure_set/hollow_gearworks.json` for how often.

## Commands (operators)
`/forlornfossil arena` builds the hall around you, `/forlornfossil wake` wakes the boss here, `/forlornfossil phase 1-3` jumps to a phase.

## For making more bosses
See [docs/MAKING-A-BOSS.md](docs/MAKING-A-BOSS.md).

## Models and textures
Everything is drawn by the scripts in `tools/` (Python with Pillow and numpy): `make_models.py` (geometry, texture, Java model and a preview picture from one description), `make_art.py` (blocks, items), `make_data.py` (JSON). Rerunning a script overwrites its textures, so hand edits belong after the last run.
