# Forlorn Fossil

A Minecraft **Forge 1.20.1** mod of boss fights in phases, made for a modpack with **Ad Astra** (which it needs, with Ad Astra's own libraries). Every boss has ordinary health and can be hurt with any weapon, once you have found out when and where.

| Boss | Lives | Try it |
|---|---|---|
| Forlorn Fossil | under the Overworld, in the Boneyard | `/forlornfossil arena boneyard` |
| Sculk Rat King | under the Moon, in the Sculk Warren | `/forlornfossil arena warren` |
| Smeltcoil | not in the world yet | `/forlornfossil arena smeltcoil` |
| Cratersting | not in the world yet | `/forlornfossil arena cratersting` |

`/locate structure forlornfossil:boneyard` and `forlornfossil:sculk_warren` find them. `/forlornfossil phase 2` skips ahead.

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
