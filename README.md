# Forlorn Fossil

A Minecraft **Forge 1.20.1** mod with four bosses so far. Ride the **Gear Top** along brass rails and take apart the **Forlorn Fossil**, a three-phase boss that is beaten by hitting the right place at the right speed, not by wearing down a health bar. No other mods needed.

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

## The Smeltcoil
A foundry machine of dark gunmetal and red heat grown into a snake, asleep in the lava under a crust of basalt. Walk out over the middle and it wakes. It has ordinary health: any weapon hurts it, when it can be reached. `/forlornfossil arena smeltcoil` builds its flat test arena, the Cinder Shelf (its own biome included). It does not generate in the world yet.

- **In the air** it circles and fires a weld beam: a thin line follows you, locks, then burns. Pillars stop it.
- **It dive bombs** a ring of fire, crashes, and lies there thrashing. Harmless. Hit it.
- **It burrows** head first through the crust, leaving a hole, and hunts you from below: heat, smoke and embers come up over it. When a ring boils under you, move.
- **It breaches**, sweeps its beam round itself (right underneath or far out is safe), snaps at anyone close, and dives again.
- **From two thirds health** it stitches in and out of the crust, sends a false trail (the real one has embers), and spits slag that sets over old holes. **Slag is harder than its drill:** get it to breach under a plug and it is wedged, taking half as much damage again.
- **In the last third** it closes a ring round you with its whole body. Slip through behind the tail.

If everyone leaves, it mends the crust and goes back to sleep. It drops the Weld Lens (no use yet).

## The Cratersting
A scorpion grown out of moon rock and star crystal, asleep in the dust of its crater. It looks like a boulder until you come close. Ordinary health, any weapon. `/forlornfossil arena cratersting` builds its test arena, the Still Crater. It does not generate in the world yet.

**It turns with its legs.** Nothing about it spins on the spot: eight feet hold the ground, the body is carried round between them, the front leads and the tail swings wide. That is also how you beat it.

- **Its shell halves every blow. Its legs don't.** Break one and it trails: the boss turns more weakly, most of all towards that side. Break three before the first heals and it goes down.
- **When the star on its back opens, hit it.** Everything counts half as much again. That is when it is down, when its sting is stuck, and while it draws its stars.
- **In front:** claw swipes, a hammer blow that splits the ground in a line of crystal, and three jabs of the sting. The third goes deep: if it finds only ground, it sticks.
- **Claws crossed**, nothing from the front gets through. Get round it: faster than its legs can follow.
- **Behind it**, it winds up its legs and comes about with its tail lashing. **Underneath**, it goes up on tiptoe and drops. **Far off**, it scuttles in, or drives its sting into the ground and vaults over you.
- **From two thirds health** it throws stars into the ground and draws burning lines between them. A thin line shows first; one hit breaks a star, and its lines with it. Its young climb off its back.
- **In the last third** its star never quite shuts, and it waltzes: one claw planted, its whole weight swung round it, then the other claw, right across the crater. Jump the tail, or hit the planted claw hard enough to bring it down.

If everyone leaves, it goes home, heals and sleeps. It drops the Lodestar Sting (no use yet).

## Cairnfang
A dire wolf of withered bone with two stone swords for teeth. What looks like its fur is twelve smaller wolves holding on. `/forlornfossil arena cairnfang` builds its den, the Cairn Den (own biome included); it does not generate in the world yet. Walk up to the heap in the middle and it wakes. Any weapon works.

**Its hide is its armour.** A blow lands on the wolf nearest you, and after a few it lets go and becomes a real enemy, a Cairnling. Only where the hide is gone does a blow reach the beast. From the front its swords turn everything aside.

**Its hide is also what it can do.** Strip a part and that is gone:

| Part | Lets it |
|---|---|
| Mane | howl killed wolves back up |
| Shoulders | charge |
| Ribs | bite whoever stands beside it |
| Haunches | leap |

With less on, it moves faster and fights with stone instead.

- **Killed wolves leave an ember in a cairn.** Hit or touch the cairn to put it out, or the wolf comes back. Loose wolves climb back on when they can.
- **Openings:** get it to charge into a cairn (its swords stick), meet a rake with a raised shield, or outlast its four crossing cuts. Then blows from any side count, and shake wolves off twice as fast.
- **From two thirds health** the whole hide can let go at once and hunt as a pack, and it eats embers to grow its hide again. Hurt it or snuff the cairn to stop that.
- **In the last third** it throws one of its swords. Break it while it stands in the ground and that sword is gone, and that side of its face is open.

If everyone leaves, it heals, the cairns are stacked again and it goes back to sleep. It drops the **Stone Fang**, a heavy sword that raises a row of stone teeth when used, and cairns.

## Changing things without code
- Minions: the entity tag `forlornfossil:fossil_minions` (one is picked at random). The Shardling is a stand-in; put another mod's mob in the tag to use it instead.
- More rails: the block tag `forlornfossil:gear_rails`.
- What the Smeltcoil can drill through: the block tag `forlornfossil:smeltcoil_breaks`.
- What falls apart when Cairnfang runs a cairn down: the block tag `forlornfossil:cairnfang_breaks`.
- Where the fossil's hall generates: the biome tag `forlornfossil:has_structure/hollow_gearworks`, and `worldgen/structure_set/hollow_gearworks.json` for how often.

## Commands (operators)
`/forlornfossil arena` builds the hall around you, `/forlornfossil arena smeltcoil` the Cinder Shelf, `/forlornfossil arena cairnfang` the Cairn Den, `/forlornfossil arena cratersting` the Still Crater, `/forlornfossil wake` wakes the boss here, `/forlornfossil phase 1-3` jumps to a phase.

## For making more bosses
See [docs/MAKING-A-BOSS.md](docs/MAKING-A-BOSS.md).

## Models and textures
Everything is drawn by the scripts in `tools/` (Python with Pillow and numpy): `make_models.py` (geometry, texture, Java model and a preview picture from one description), `make_art.py` (blocks, items), `make_data.py` (JSON). Rerunning a script overwrites its textures, so hand edits belong after the last run.
