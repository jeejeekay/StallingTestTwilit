# Forlorn Fossil

A Minecraft **Forge 1.20.1** mod of boss fights in phases, made for a modpack with **Ad Astra** (which it needs, with Ad Astra's own libraries). Every boss has ordinary health and can be hurt with any weapon, once you have found out when and where.

| Boss | Lives | Try it |
|---|---|---|
| Forlorn Fossil | under the Overworld, in the Boneyard | `/forlornfossil arena boneyard` |
| Driftback | drifts by now and then, out at sea | `arena isle` |
| Wreckhermit | oceans: a sandbank with wrecks on it | `arena shoals` |
| Sculk Rat King | under the Moon, in the Sculk Warren | `arena warren` |
| Selenmoth | the Moon: a spire with a lamp on top | `arena garden` |
| Vesper | under Mars, in the Bell Cave | `arena bells` |
| Halflife | under Venus, in the Glow Pit | `arena pit` |
| Ferrox and Azur | under Mercury, in the Lode Yard | `arena lodeyard` |
| Kilnback | Mercury: the Slag Works | `arena slagworks` |
| Smeltcoil | not in the world yet | `arena smeltcoil` |
| Cratersting | not in the world yet | `arena cratersting` |

Every `arena` command starts with `/forlornfossil`. Build them in open space, and well away from anything you want to keep. `/locate structure forlornfossil:` finds the ones in the world. `/forlornfossil phase 2` skips ahead. There is a spawn egg for each.

The arenas are built of the pack's own blocks: Ad Astra's, and Alex's Caves' where that mod is there. Without it they fall back to Minecraft's.

If everyone leaves a fight, the place mends and its boss goes back to sleep.

## The red cross
**Something is about to land there, and it lands when the cross is as big as it gets.** It is the same for every boss, on floors, walls and ceilings. A row of crosses is something coming down that line. There are three looks to choose from: `/forlornwarning cross`, `ring` or `fangs` (kept in `config/forlornfossil-client.toml`).

**Stars round its head** mean it is helpless.

## The Forlorn Fossil
The last of a herd of great horned beasts, held together by a string of amber in its throat. Asleep it is a heap of bones in the middle of a round hall.

**With its face on, nothing gets through.** The way in is its open mouth:

- When it **bites**, **bellows** or **draws breath**, the amber shows and sparks fall from it. Hit it with an arrow or a well-timed swing and it chokes, bolts blind, and runs face first into a wall or a pillar. Pillars do not survive that.
- It **flips** you off its horns and waits underneath with its mouth open. On the way down you have one good shot at the amber.
- Behind it, it kicks and lashes. From its breath, stand behind something.

**After the second wall its face comes off.** Then it gallops round and round the hall along the wall, while the middle of the floor comes up in bone spikes, without end. The only place left is in front of it.

- **Hit the amber as it comes** and its legs go. It ploughs along on its side and lies there.
- Otherwise it runs you down, and in the end it comes straight through the middle.
- **In the last third** it is faster, and lets itself fall apart to come up under you.

It drops the **Herd Horn** (blow it: old bones come up out of the ground where you look) and mask fragments.

## The Sculk Rat King
A rat the size of a horse, crowned with sculk, with twelve of his people riding on his back. He hears you better than he sees you: **sneak, and he goes for the last place he heard you.**

**His people are his armour.** While a rat sits where you hit, it takes most of the blow; two or three and it is knocked off. **Where he is bare he glows, and there it goes in.** With stars round his head (his bar turns yellow) hit him anywhere, for double. Coming at you teeth first he cannot be hurt from in front.

They are also what he can do: neck, shriek dead rats back up; shoulders, charge; ribs, bite whoever stands beside him; haunches, leap.

- **Dead rats leave an echo in a hoard.** Hit or touch the hoard to still it, or the rat comes back.
- **Openings:** get him to charge into a hoard, meet a rake with a raised shield, or outlast his four crossing dashes.
- **From four fifths** they can all let go at once and hunt as a pack, and he eats echoes to grow his hide again. Hurt him to stop it.
- **In the last half** he screams in one straight line that goes through shields. A hoard stops it, once.

**Or put down a block of cheese.** The fight is over that moment, he is your friend, and he keeps shop. He wants **cheese** for everything. (What he sells: `data/forlornfossil/rat_king_trades/moon.json`; which blocks end the fight: the block tag `forlornfossil:rat_king_cheese`.)

Beaten instead, he drops the **Echo Tooth**: a row of sculk spurs.

## The Driftback
A snapping turtle that has been mistaken for an island. At sea it is a green hump with a head, going its way. **Leave it be and so will it. Strike it, and it comes up under you**, and you fight on its back. It needs open, deep water all round.

- **It bites where the cross is.** Be gone, and its chin lies on the deck for a few seconds. That is when to hit it.
- **It lays its mouth on the rim** and blows bubbles. Hit what is on its tongue.
- **The spray runs along the deck**, no higher than your knee. Jump it. The same for the waves when it rolls, and the rings when a flipper lands.
- **From four fifths** it dives with you on it (air is where the bubbles are). **In the last half** it jumps.

It drops the **Tide Shell**, and there is only sea again.

## The Wreckhermit
A hermit crab that wears ships, block by block. **Break the one it has on and it runs for the next, soft end showing.** A warship has broadsides and mortars, a whaler a harpoon and an anchor, a lightship its lamp and its horn; and without any it is all claws.

If all its pinches miss, a claw sticks in the sand. If its sideways run ends at the water, it topples over. It drops the **Deck Gun**.

## The Selenmoth
Pale, soft, as big as a house, and helpless before a light. The light is at the top of a spire, fifteen up, with a stair winding round it.

- **Light the lamp and she comes to it. Put it out under her** and she is helpless, right there on the platform. Then it is cold for a while. If she drinks it dry instead, everything on the platform goes over the edge.
- **On the way up** she rakes the steps, beats her wings (crouch), and eats holes in the stair above you (jump them, they grow back). Late in the fight she comes up the whole flight herself.
- **Orbs** leave sideways and come round at you like a shulker's. Hit them, or put the spire between.
- **Eggs** lie about the garden, and each hatches one. An arrow breaks them.

She drops the **Moonlit Antenna**.

## Vesper
A great bat, quite blind. **She goes for what she hears.** Sneak and she forgets you, until she calls; keep low when she does. **The bells** in her cave are louder than you are: ring one and she flies into it head first. Each only works once. She drops the **Dusk Ear**.

## The Halflife
A salamander that goes where it likes: over the floor, up the wall, across the ceiling, and down on top of you. It is never stunned and never stands still. **What you get is the while it stays on the floor after it has come down.**

- From the ceiling it drips, spits and drops. From the wall it throws itself through you to the other side.
- **From four fifths** it sheds small ones as it runs. **At half there are two of it**, one high, one low, with one life between them.
- Everything of its own is radioactive, and it adds up.

It drops the **Half Life**.

## Ferrox and Azur
Twin rams, the two ends of a magnet, one life between them. Six spires stand in the yard, red and blue by turns, and there are plates of both in the wall.

- **A charge into its own colour throws it back at you. Into the other colour, it sticks, and is helpless.**
- **Ferrox** stamps, and the floor jumps. **Azur** perches on the spires and jumps off them at you, throws iron, and darts.
- **Stand between them when they both charge, and then don't.**
- Late in the fight the poles change places, and they lock horns and spin.

They drop the **Twin Poles**.

## The Kilnback
A slug with a furnace on its back. **Drawn into its shell it goes across the room like a thrown stone, and leaves a wall behind it**; a few of those and you are in a maze. It crawls over the walls. You go through where it has crossed them.

- **There are five valves in the floor. Hit one as it goes over**: one of its three vents goes out, and it lies stunned. The third time the shell cracks.
- **When it breathes in, get behind a wall.**
- Without the shell it is fast, and leaves fire.

It drops the **Kiln Heart**.

## The Smeltcoil
A foundry machine grown into a snake, asleep in the lava under a crust of basalt. Walk out over the middle and it wakes.

- **It dive bombs**, crashes, and lies there thrashing. Hit it.
- **It burrows** and hunts you from below. When the cross comes up under you, move.
- **It breaches** and sweeps its beam round itself: right underneath or far out is safe, and so is behind a pillar.
- **From four fifths** it sends a false trail (the real one has embers) and spits slag over old holes. **Get it to breach under a plug** and it is wedged.
- **In the last half** it closes a ring round you with its whole body. Slip through behind the tail.

It drops the Weld Lens (no use yet).

## The Cratersting
A scorpion grown out of moon rock, amethyst and diamond, asleep in the dust of its crater.

- **Its shell halves every blow. Its legs don't.** Break three before the first heals and it goes down.
- **In front:** claw swipes, a hammer blow that splits the ground, and three jabs of the sting. If the third finds only ground, it sticks.
- **Claws crossed**, nothing from the front gets through. Get round it.
- **From four fifths it throws diamonds round you and leaps from one to the next.** The one it is making for shines. Break that one first, and it has nothing to land on.
- **At half its health its young come off its back**, and it waltzes across the crater, one claw planted at a time. Jump the tail, or hit the planted claw.

Bane of Arthropods works on it, on the Selenmoth and on the Wreckhermit, and Smite on the fossil, wherever you hit them. It drops the Lodestar Sting (no use yet).

## The bag
`bag/` holds bosses and moves that have been taken out for now, with their code, pictures and notes: see `bag/README.md`. Nothing in there is part of the mod.
