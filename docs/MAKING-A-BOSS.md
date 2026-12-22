# Making another phased boss

The package `boss` knows nothing about the fossil. A boss is a list of **phases**; a phase has **moves** and **zones**.

| Class | What it is |
|---|---|
| `PhasedBoss` | The entity: runs phases and moves, tells clients, boss bar, saving, "weapons glance off" |
| `BossPhase` | Its own rules: moves, `idle()` between them, `zones()` that can be rammed now, `rammed()` deciding hit or clang, `hitsNeeded` |
| `BossMove` | Wind-up, active, recovery (ticks). `weight()` 0 = not now. The model animates from the same three stages |
| `RamZone` | A box in front of / above the boss |

## The pattern
1. **Teach:** one safe tell, one opening. (The mask can only be reached while it charges.)
2. **Turn it round:** the same tool, a new rule. (The boss takes the rails.)
3. **Test:** take something away. (Sight, for both of you.)

Give every move a wind-up of 12 ticks or more with its own sound and pose, and every opening a sound.

## Weight (a rule for every boss)
Big creatures look wrong in Minecraft when the whole body swivels at once. A boss may turn fast, but it has to *move* to do it.

- Turn with `turnTo(point, topSpeed)` every tick, never by setting the yaw. It gathers speed, brakes before the mark and follows through. `turnWeight()` = ticks to full speed; raise it for heavier bosses. `face()` is only for placing.
- Walk with `stride(speed)`: eases the pace and slows it down in a tight turn.
- In the model, spread the turn over the body: the head's yaw (already ahead) over head, neck and chest; lean from `turnRate`; feet stepping from `turnedInAll`; tails and other trailing parts from `yawAgo`, each piece a little later than the one before. `FossilModel.turn` is the example.
- Swings (tails, arms) coil first, then travel outward from the hips, piece by piece. Never spin the root part to make a swing.

## Steps
1. Extend `PhasedBoss`: `createPhases()`, `createScripted()` (waking, staggering, dying: moves the fight starts itself), `challengers()`, `beaten()` (play a death move, then `finish()`).
2. One `BossPhase` per phase; `add(new SomeMove())` in its constructor.
3. Start scripted moves with `startMove`. A hit that isn't the last usually starts a stagger; the last one calls the next phase's `enter()`.
4. In the model: `switch (boss.move().id)`, then `stage()` and `stageProgress(partial)`. `FossilModel.hold` gives the usual ease in, hold, ease out.
5. Register the entity with `PhasedBoss.attributes()`.

```java
final class Slam extends BossMove<MyBoss> {
    Slam(MyBoss boss) { super(boss, "slam", 20, 6, 16); }
    @Override public int weight() { return boss.nearest() != null ? 4 : 0; }
    @Override public void windup(int t) { boss.turnTo(boss.nearest().position(), 6); }
    @Override public void active(int t) { if (t == 0) boss.shake(true); }
}
```

## Two kinds of boss
- **Beaten by hits** (the fossil): `hitsNeeded`, zones and `rammed()`. Weapons glance off.
- **Ordinary health** (the Smeltcoil): override `woundable()` to true, give each phase an `until()` (the share of health that ends it), and `sheltered()` for when it is out of reach. A killing blow calls `beaten()`, which plays the death move and then `finish()`.

A fight that follows a pattern overrides `BossPhase.choose()` and names the next move from `lastMove()` (see `SmeltMoves.after`) instead of using weights.

## Many legs
`cratersting/Rig` is a body that is walked, not animated. It is a small simulation that runs on both sides every tick, and it is plain maths (it only uses `Vec3` and `Mth`), so it can be run and filmed outside the game.

- **Feet hold still.** A foot that is down never moves. It steps when its place has got too far from under the body, to where it will be needed halfway through its next stand. Neighbours never lift together, so the alternating fours of a real scorpion come out by themselves, as do short quick steps on the inside of a turn and long ones outside.
- **Legs make the turn.** `Rig.drive()` says how hard the feet that are down can push. `Cratersting.bear(point, speed)` multiplies its turning by it, which gives the heave, step, heave, and turns round `Rig.pivot(way)`, a foot on the inside, so the middle travels. Never call `turnTo` alone for a legged boss.
- **Weight follows.** The body hangs between its feet, sags on a broken leg and dips on each landing; the front leads, the abdomen lags, claws and tail tip are weights on springs.
- **Moves only give cues** (`Poses` fills `Cues`): how high to stand, where a claw or the sting should be, which way the legs should wind up. Both sides run it, so the claw you see is the claw that hits.
- **Big swings need something to hold on to.** The waltz goes round a planted claw, the vault round a planted sting (`held`, `swung`).
- `Pieces` puts the model on the joints; the model is loose pieces, each built round its own joint.

For another many-legged boss: copy `Rig`, change the hip and rest places and the bone lengths at the top.

## Long bodies
`SerpentBody` is a chain that goes exactly where the head went, so it follows it through its own hole, and can knot up for a thrash. `Smeltcoil.swim(point, speed, turn, weave)` steers the head with weight: it can only turn so tightly. `SerpentPart` makes each segment hittable.

## Four legs and a spine
`cairnfang/Gait` does for a running animal what `Rig` does for a crawling one. The shoulders lead and the hips are **towed** behind them, so the back bends through every turn; it leans into the turn, more the faster it goes; paws that are down stay down; slow it walks, faster it trots, flat out it bounds. `Cairnfang.run(point, speed, turn)` gathers speed, turns less tightly the faster it is, and digs in and slides when the point is far round to the side. `Stance` turns the move under way into cues, `Bones` puts the model on the joints. All plain maths.

## Armour that is alive
`Hide` is a list of seats on the body. Each has a bit in a synced number: set = someone sits there. A blow goes to the seat nearest the attacker; the entity (`Cairnling`) only exists while it is off. `Hide.MANE`, `SHOULDERS`... are groups of seats, and `FangMoves.next()` asks `has(group)` before offering a move, so what is stripped changes the fight without any extra states.

## A different key item
Hits come in through `PhasedBoss.rammedBy(GearTopEntity, rider)`. For another tool, add a method like it that checks `phase().zones()` and calls `hitBy`.

`ArenaControl` (gates, lamps, wall rails) only looks for blocks near the boss's home, so it works in any room.

## Testing
`src/selftest` plays the whole fight on a real server at every GitHub build (only commits with `[build]` in the message are built; `[build] [only cratersting]` or `[only cairnfang]` tests just that boss), and `client/Demo` photographs each pose. Both are left out of the jar. Results: the branch `ci-out/main`.
