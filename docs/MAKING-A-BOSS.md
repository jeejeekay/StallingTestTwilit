# Making another boss

Most of a new boss is its moves. Everything round them is shared.

## The short way
1. **A body.** Pick one and give it a build (sizes and weights): `Gait` (four legs; `Beast` hangs the pieces on it), `Strider` (any number of legs, plus arms), `Wings` (fliers), `Crawler` (one long foot). For something odd, write a small simulation like `TurtleBody`. Plain maths only: it runs on both sides, and outside the game.
2. **A pose for each move**, in `<Name>Body.pose(...)`: it only fills the body's *cues* (how high, where the head or a hand should be). The body gets there in its own time.
3. **A model of loose pieces** in `tools/bestiary.py`: each built round its own joint, length along -z, back toward -y. Then `python3 tools/make_models.py`.
4. **The boss**, a class that extends `Quarry`. Each move is a `LairMove` field; making one is enough for it to be known.
5. **Its arena**, a class that extends `Arena`: one function that says which block belongs at x, y, z. The same function serves the command, the tests and the world.
6. **One line in `BESTIARY`** in `tools/make_data.py`: names, trophy, drops, biome, where it generates, advancement. Then `python3 tools/make_data.py` and `tools/make_art.py`.
7. **Tests** with `Fight` (builds, every move ends, it can be killed, it goes home) and **pictures** with `Stage`.

`mercury/Kilnback` is a good one to copy. Something that walks on walls: `body/Cling`, as `venus/Halflife` uses it.

```java
private final LairMove<MyBoss> slam = new LairMove<>(this, "slam", 20, 6, 16, 12) {      // windup, active, recover, rest
    @Override public void windup(int t) {
        boss.turnTo(prey(), 6);
        if (t == 0) warn(boss.position(), 3, 22);                                        // full grown as the blow lands
    }
    @Override public void active(int t) {
        if (t != 2) return;
        hit(near(boss.position(), 3, -1), 10, 1, 0.4);
        boss.quake(boss.position(), 9, 5);
    }
};
```

| Class | What it is |
|---|---|
| `PhasedBoss` | Moves, acts, boss bar, telling the clients, dying |
| `LairBoss` | Asleep at home until someone comes; running, prowling, flying; putting the room back (`mess`) |
| `Quarry` | Picks moves by weight (`may`, `pick`), takes blows through one method (`suffers`), clears up after itself |
| `Paired` | Two bodies, one life |
| `Act` | A third of the fight: until which share of health, what to choose from, what it does in between, how it opens |
| `BossPart` | A box on it; `struck()` says which one was hit |

## What it can use
| | |
|---|---|
| `Shot` | anything thrown: `.waits .homes .bounces .pierces .lands(...)`; `Shot.lob` aims an arc |
| `warn`, `lane` | the red cross, or a row of them. **Every blow has one**, 12 ticks or more before it lands |
| `Field` | on the ground: `ring` (jump it), `pool` (don't stand in it), `column`; `.of(FIRE)` and so on says what it looks like |
| `Mote` | a square of light in any colour: the particle to use when none of Minecraft's fits |
| `Pack` | another mod's effect or particle, or one of Minecraft's where that mod is missing |
| `Ray` | a line that burns, seen as particles |
| `Prop` | a solid thing of its own in the room: struck (`broken`), used (`touched`), sprung off |
| `Critter` | small fry; `.turned()` ones are on your side |
| `GroundSpike` | things coming up out of the ground |

## The pattern of a fight
1. **Teach** one idea that is only this boss's: a crown you must bounce to, light you can turn round, two halves that must go down together.
2. **Turn it round**: the same idea, a new rule.
3. **Take something away.**

- One idea per boss. If two bosses would be beaten the same way, change one.
- **An opening for what it does wrong**: a missed bite, a charge into a wall. And one for what the player does right.
- Wind up for 12 ticks or more, with a sound and a pose of its own. Show where it will land before it does.
- Every act opens with something not seen before, and the second one opens at **four fifths** of its health, the third at **half**.
- **Never:** heal the boss, blind the player, or push and pull them about.
- When it is helpless, `stars(head)`.

## Looks
- 15 to 50 boxes. Say it with a few big shapes.
- Flat colours with a light and a dark edge; no speckle.
- Effects are particles. Nothing is drawn by hand but the red cross.
- Arenas use blocks the pack already has: `other("alexscaves:galena", Blocks.TUFF)`. A new block only if it does something.

## Weight (a rule for every boss)
Nothing swivels round on the spot.

- Turn with `turnTo(point, topSpeed)` every tick, never by setting the yaw. It gathers speed, brakes before the mark and follows through. `turnWeight()` is how many ticks it takes to get going: 4 for a newt, 11 for the slug.
- Feet that are down stay down; the body goes on without them until they have to step. The front leads, the back is towed, tails and trunks come last.
- Swings coil first, then travel outward.
- The self-test measures it: how far a planted foot slid (nothing), how far the back bent, the most it turned in one tick.

## Many legs, by hand
`cratersting/Rig` came before `Strider` and has more to it: legs that can be broken, and turning that depends on how hard the feet can push. Copy it when that is what the fight is about.
