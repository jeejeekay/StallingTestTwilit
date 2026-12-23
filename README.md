# Forlorn Fossil

A Minecraft **Forge 1.20.1** mod of boss fights in phases, made for a modpack with **Ad Astra** (which it needs, with Ad Astra's own libraries). Every boss has ordinary health and can be hurt with any weapon, once you have found out when and where.

| Boss | Lives | Try it |
|---|---|---|
| Forlorn Fossil | under the Overworld, in the Boneyard | `/forlornfossil arena boneyard` |
| Driftback | warm and temperate oceans: a small island | `arena isle` |
| Wreckhermit | oceans: a sandbank with wrecks on it | `arena shoals` |
| Perigee | Earth orbit, among wrecked satellites | `arena wreckfield` |
| Sculk Rat King | under the Moon, in the Sculk Warren | `arena warren` |
| Selenmoth | the Moon: the Lamp Garden | `arena garden` |
| Hoodoo Strider | Mars: the Stilt Canyon | `arena canyon` |
| Gustwright | Mars: the Weaver Ground | `arena nest` |
| Vesper | under Mars, in the Bell Cave (Forlorn Hollows) | `arena bells` |
| Sporestag | Venus: the Crown Glade | `arena glade` |
| Halflife | under Venus, in the Glow Pit (Toxic Caves) | `arena pit` |
| Meridian | Mercury: the Dial Floor | `arena dial` |
| Ferrox and Azur | under Mercury, in the Lode Yard (Magnetic Caves) | `arena lodeyard` |
| Kilnback | Mercury: the Slag Works | `arena slagworks` |
| Tuskfall | Glacio: the Frozen Pass | `arena pass` |
| Smeltcoil | not in the world yet | `arena smeltcoil` |
| Cratersting | not in the world yet | `arena cratersting` |

Every `arena` command starts with `/forlornfossil`. Build them in open space, and well away from anything you want to keep. `/locate structure forlornfossil:` finds the ones in the world. `/forlornfossil phase 2` skips ahead. There is a spawn egg for each.

Alex's Caves is optional: the three cave bosses use its caves and stone if it is there, and the planet's own if not.

If everyone leaves a fight, the place mends and its boss goes back to sleep.

## The Forlorn Fossil
The last of a herd of great horned beasts, held together by a string of amber in its throat. Asleep it is a heap of bones in the middle of a round hall, with the rest of the herd lying in the walls.

**With its face on, nothing gets through.** Its frill and beak cover it, and blows glance off its bones. The way in is its open mouth:

- When it **bites**, **bellows** or **draws breath**, the amber shows. Hit the amber with an arrow or a well-timed swing and it chokes, bolts blind, and runs face first into a wall. The wall breaks, and so does a third of its face. Lying there it can also be worn down a little.
- If you miss: the bite takes you, the bellow turns into a charge, the breath drags you in and blows you out again.
- It **flips** you off its horns, high up, and waits underneath with its mouth open. On the way down you have one good shot at the amber.
- Behind it, it kicks and lashes.

**After the third wall its face comes off** in five great shards that stand round the hall. Now it is bare bone, quicker and angrier. Blows hurt it, half as much again at the amber, which hangs in the open; enough there and its legs go.

- It rears and comes down with a ring of ribs, gores three times in a row, runs along the wall, and calls **the herd out of the holes it has broken**. The shards of its face stop them, so stand behind one.
- It knows that too, and tears shards out of the ground to throw at you.
- **In the last fifth** it lets itself fall apart, slides under you as loose bones and comes together again.

If everyone leaves, the hall mends and it goes back to being a heap. It drops the **Herd Horn** (blow it, and three of the herd run where you look), mask fragments and amber.

## The Sculk Rat King
A rat the size of a horse, crowned with sculk, with twelve of his people riding on his back. He hears you better than he sees you: **sneak, and he goes for the last place he heard you.**

**His people are his armour.** A blow lands on the rat nearest you, and after a few it is shaken off and becomes a real enemy. Only where his back is bare does a blow reach him. From the front his teeth turn everything aside.

**They are also what he can do.** Strip a part and that is gone:

| Riders on his | Let him |
|---|---|
| neck | shriek dead rats back up |
| shoulders | charge |
| ribs | bite whoever stands beside him |
| haunches | leap |

- **Dead rats leave an echo in a hoard.** Hit or touch the hoard to still it, or the rat comes back.
- **Openings:** get him to charge into a hoard (his teeth stick), meet a rake with a raised shield, or outlast his four crossing dashes.
- **From two thirds health** they can all let go at once and hunt as a pack, and he eats echoes to grow his hide again. Hurt him to stop it.
- **In the last third** he screams in one straight line that goes through shields. A hoard stops it, once.

**Or put down a block of cheese.** The fight is over that moment. He strolls over, eats it, and from then on he is your friend, his people climb back on, and he keeps shop: diamonds for echo shards, ice shards, desh and other things from the Moon. (What he sells is in `data/forlornfossil/rat_king_trades/moon.json`; what counts as cheese is the block tag `forlornfossil:rat_king_cheese`.)

Beaten instead, he drops the **Echo Tooth**, a sword that raises a row of sculk spurs when used on the ground.

## The Driftback
A snapping turtle that has been mistaken for an island for so long that it has trees. Step ashore and it shakes them off. You fight it standing on its back: the head comes over the front rim, the tail over the back one, the flippers over the sides.

- **It bites where you stand.** Be gone, and its chin lies on the deck for a few seconds. That is when to hit it.
- **It gapes**, and draws in the sea and you with it. Hit the thing wriggling on its tongue and it chokes. Crouch to hold on.
- Flippers slap the deck (jump the ring), the tail sweeps the back half (jump that too), it breathes out through holes under you, and crabs climb aboard.
- **From two thirds health it rolls**: the deck slopes, the sea comes over the low side with one gap in it. **And it dives**, with you on it. There is air in the bubble columns.
- **In the last third it jumps**, all of it.

It drops the **Tide Shell**: pushes everything back like a wave going out.

## The Wreckhermit
A hermit crab that wears ships. **Break the one it has on and it runs for the next, soft end showing.** Hit it then. Each wreck has its own weapons:

| Wearing | Fights with |
|---|---|
| a warship | broadsides (it turns side on first) and mortar fire |
| a whaler | a harpoon that hauls you in, an anchor swung on its chain |
| a lightship | lamp beams that blind, a foghorn that throws you |
| nothing | both claws, very fast, and one of them thrown |

If all its pinches miss, a claw sticks in the sand. If its sideways run ends at the water, it topples over. It drops the **Deck Gun**.

## Perigee
A vulture put together out of dead satellites. The arena is one platform and ten rafts in space; if you fall it lets you off with a bruise.

- It **launches three satellites** that burn what they see. Break all three and it blacks out and drops.
- It tears rafts out of the ring and throws them, and it can bend gravity toward itself.
- **In the last third** it goes up out of sight and comes down burning on the raft you are on. Not being there leaves it stuck.

It drops the **Downlink**: marks a place, and something in orbit answers.

## The Selenmoth
Pale, soft, as big as a house, and helpless before a light. There are eight lamps in its garden.

- **Light one and she comes to it**, low enough to reach. **Put it out while she drinks** and she drops, dazed.
- Let her finish and she is stronger for it, and you will know.
- With every lamp dark she hides in her own dust and hunts you.
- Her cocoons hatch if you leave them.

She drops the **Moonlit Antenna**: five motes that find whoever you look at.

## The Hoodoo Strider
A heron whose legs have turned to stacked rock. Standing, its body is out of reach. **Break a stilt** and it comes down, head and all. Each third of its health it gets up on shorter legs: easier to reach, and much faster. When it stabs in a hurry the last one goes in too deep. The drums that break off it are cover for you and ammunition for it. It drops the **Stilt Drum**: a stack of rock throws you high up.

## The Gustwright
A weaver bird that knots the wind. **Its knots are what it can do**: spears, walls of whirlwinds, a nest nothing gets through. Cut a knot and that is gone; cut them all and it falls. Hold a **glass bottle** to a knot instead and you have the wind, to throw at it or at anything later. When it dives and misses, its bill sticks in the ground. It drops the **Weaver's Needle**.

## Vesper
A great bat, quite blind. **She goes for what she hears:** steps, blows, landing, doors. Sneak and she forgets you, until she calls; keep low when she does. **The bells** in her cave are louder than you are: ring one and she flies into it head first. Each bell only works once. She drops the **Dusk Ear**.

## The Sporestag
A stag the fungus has had for so long that it wears the forest on its head. **Its hide is hard, its crown is not**, and the way up is the toadstools that come out of its hoofprints: jump on one.

- **Three blows to the crown from the air** bring it down.
- Its charge ends with its antlers in the trees.
- **It can call every toadstool to burst**, so thin them out. It grazes among them to heal; one good blow stops that.
- Its young take root if you leave them.
- Late in the fight it runs rings round you, fences you in with toadstools, and comes through the fence.

It drops the **Crown Cap**.

## The Halflife
A salamander that cannot be cut in two for good. Whole, its rush ends in a wall and on its back. At two thirds health it splits.

- **The halves share one life.** Bring one down and it runs out into a puddle, and the other comes to put it back together. Hurt that one enough and it lets go.
- **Bring them both down at once, twice**, and they become one again. That one is not stable: it sheds small ones when you hit it, and it can go off. There is one safe place each time, and it glows blue. Or hit it hard enough to stop it.

It drops the **Half Life**.

## The Meridian
A mantis in mirror plates that has made the Sun its weapon. Blades slide off the plates. **Its own light does not.**

- There are six mirrors on the floor. **Use one to turn it the way you look** (sneak to turn it a little). Stand behind it while the beam follows you, facing it at the mantis, and the plates burst.
- Its splinters can be struck back into it.
- When it stands still with its blades crossed, don't hit it.
- **From two thirds health** the mirrors are strung together with light. **In the last third there are four of it.** Hitting the real one ends that.

It drops the **Sunlit Shard**.

## Ferrox and Azur
Twin rams, the two ends of a magnet, with one life between them. **Whatever they hit takes their charge** (there is a ring under you in its colour): the ram of that colour then pushes you off, the other pulls you in, and you hit that one harder.

- **Stand between them when they both charge, and then don't.** They slam together and lie there.
- A lodestone stops a charge too, and it breaks.
- They ride from stone to stone along a line you can see first.
- **In the last third** north and south change places, and they lock horns and spin.

They drop the **Twin Poles**.

## The Kilnback
A slug with a furnace on its back. What it crawls over burns, and then it is a wall.

- **There are five valves in the floor. Hit one as it goes over**: water on hot stone, one of its three vents goes out, and it lies stunned. The third time the shell cracks.
- **When it breathes in, get behind a wall.** What comes out is fire, as far as the next wall.
- It spins across the floor in its shell; its walls slow it, water stops it.
- Without the shell it is fast, and leaves fire.

It drops the **Kiln Heart**.

## Tuskfall
A mammoth that has carried the same glacier so long that things are frozen into it. It throws the ice, sheds it, and loses it to you a lump at a time. **Look who is inside before you break one:**

| In the ice | Let out |
|---|---|
| somebody pale | fights you |
| somebody in a brown coat | fights the mammoth |
| the calf | and it forgets about you for a while |

- **Behind a block the blizzard does not find you.** So leave some standing.
- Its trunk picks you up; hurt it and it lets go.
- Its charge ends with its tusks in the cliff.
- **In the last third** it sheds the lot and a tusk, and runs.

It drops the **Glacier Tusk**.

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
