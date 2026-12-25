# The bag

What has been taken out of the mod but not thrown away: the code as it was, its pictures, and what it was for. Nothing here is compiled. `shared/` has the thrown things, props, small fry, drawing code, tests and generators from that time, because the bosses lean on them; the later versions of those files are in the mod.

**To give an idea to another boss**, read the note, find the move by its name in the file (`new LairMove<>(this, "name", ...)`) and copy that.

## Worth using again
| Idea | From | How it would work next time |
|---|---|---|
| **Builds a maze** | Kilnback, `kilnback/` | Where it has run there is a wall, for a while. You go through where it has crossed one. |
| **Totems** | Gustwright | An attack puts up two or three simple totems. A beam of particles runs from each to the boss, so that it is plain they matter. While one stands the boss has something (a shield, a spear, a wall). Break them all: a long stun. |
| **Four of it** | Meridian, `mirage` | All of them really attack, one at a time, the false ones first, and they do hurt. Hit one before it strikes and it is gone. An arrow in the back of the right one ends it. |
| **Light and mirrors** | Meridian, `trace` | The mirrors on the arena walls, not on the floor, and a beam that is a threat all the time. |
| **Shakes off its riders** | Sporestag, `young`, `kick`; Rat King does it too | Small ones come off when it shakes itself, on purpose, as an attack. |
| **Mines** | Sporestag, `plant`, `ripen` | Things left behind where it ran, set off all at once or by stepping on them. |
| **Things frozen in ice** | Tuskfall, `Prop.ICE` | You can see what is in a block before you break it: an enemy, a friend, something it cares about. |
| **Runs through the walls it broke** | the herd, `herd/` | A row of small ones on a lane of crosses. |
| **Lights that take aim** | Selenmoth, `beams`, `eclipse`, `strafe`, `lattice`, `moons` | Every bright spot on the body is a gun. White threads show where, half of them ahead of you. Rows of light across the floor; one long beam that is slower than you. |
| **A stair, a lamp and somebody who wants it** | Selenmoth, `LampGarden` | Climb while she knocks you off; light it to bring her, put it out to drop her. |
| **Walks on legs that break** | Cratersting, `Rig` | Eight legs that push the body round; break three and it falls. |
| **Stars to leap to** | Cratersting, `constellation` | It throws four diamonds and jumps from one to the next; break the shining one and it misses. |
| **Satellites** | Perigee, `launch`, `downlink` | Three things that look at you and burn what they see. |
| **Tears out the floor** | Perigee, `grab`, `hurl` | Takes a piece of the arena and throws it. |
| **Shorter legs each time** | Hoodoo Strider, `topple` | A boss that gets lower and faster as it is broken. |
| **Light off its wings** | the first Crescent Ray, `crescent_ray/`: `slices`, `loop`, `scythe`, `clap` | Flat crescents to jump and upright ones to step past; two that go round and come back; a cut across the whole room. |
| **Stars that stick, and fly back** | the first Crescent Ray, `starfall`, `touched` | They come down where you are going and stay in the floor; hit one and it goes back up into its owner. |
| **Goes under with you on it** | Driftback, `driftback/` | The arena fills with still water a layer at a time. Good for a boss that swims well; this one did not. |

## The bosses
**Cratersting** (Moon, `cratersting/`). A scorpion of moon rock and amethyst. *Bagged in 0.12.0:* it struck mostly at the air, the leaping from star to star did nothing for the fight, and the Moon is a place of crabs and starfish: what lives there now is the Moonshear, which eats them. Its body maths (`Rig`, `Poses`) and its trophy's picture are here; its models are in `models.py`, its checks in `test-steps.txt`.

**The first Crescent Ray** (Moon, `crescent_ray/`). A dark ray with the night sky on its belly, asleep in a ring of standing stones, whose wings lit up from a crescent to a full moon as the fight went on. *Bagged in 0.14.0:* it did not look right, and it did too many things. The new one is clear and fights with its reflections. `CrescentRay.java`, `RayBody.java` (its poses) and `QuietMare.java` (its place).

**The black Radamander** (Venus, `radamander_0.13.py`). Only its look: patches, stiff fronds, glands. *Bagged in 0.14.0* for the one with moss on its back and streamers.

**Gustwright** (Mars). A weaver bird that tied storms into knots: spears, walls of whirlwinds, a nest nothing got through. Cut the knots and it fell. *Bagged:* too noisy, too many boxes, the knots did not look as if they mattered, and the stun was too short.

**Meridian** (Mercury). A mantis in mirror plates with a beam of sunlight; six mirrors on the floor to turn it back. *Bagged:* the light was no threat and the mirrors were in the wrong place. The four images are the good part.

**Hoodoo Strider** (Mars). A heron on legs of stacked rock. Break a stilt and it came down. *Bagged:* no fun, mostly because of its shape: what you could reach was not what you wanted to hit.

**Sporestag** (Venus). A stag with a toadstool forest on its head. Bounce up and hit the crown. *Bagged:* too many boxes. Shaking off small ones and the mines are worth keeping.

**Perigee** (Earth orbit). A vulture made of dead satellites, over a ring of rafts. *Bagged.*

**Tuskfall** (Glacio). A mammoth under a glacier. *Bagged:* needs a far simpler design from the start.

**Kilnback** (Mercury), `kilnback/`. A slug with a furnace for a shell. It shot across the room in its shell and left walls behind, till you stood in a maze; five valves in the floor put its vents out. Its tests, arena, data and trophy are in there too. *Bagged:* its attacks never looked like anything, the shell counted as part of it, and it sank into the floor. The maze it builds is the good part.

**Vesper** (Mars), `vesper/`. A blind bat, queen of a cave with six stone bells: she flew at the last sound she had heard, and a bell brought her down head first. *Bagged:* you could sneak on one spot and shoot her, and ringing bells over and over was all there was to it. The dire mole has her cave, her bells and her blindness. Her flight (`Wings`), `listen` (a call that runs along the floor and passes over whoever keeps low) and `drain` are worth keeping.

**The herd** (Forlorn Fossil). Three small triceratops at a time ran out of the walls the fossil had broken. *Bagged:* the fossil itself is the runner now.

## What went wrong in general
- Too many boxes, and textures with a speck in every pixel. Flat colours, few shapes.
- Anything that moves the player about (pulling, magnets), blinds them, or heals the boss.
- Drawn lines and swirls. Particles are better.
- Phases that change when the fight is nearly over.

**Selenmoth** (the Moon). A moth of night sky with a moon on each wing, and a lamp on a crag to bring her down with. *Bagged* in 0.10.0, on the day it was rebuilt, for a flying boss that plays on the star crawlers instead. The lasers, the leading aim and the trailing ribbons (`Ribbon` and `Wings`, in `shared_0.18.0/`) are worth keeping.

**Moves taken out in 0.15.0**, `moves_0.14.0/` (each file as it was in 0.14.0): the Driftback's spouts, water cannon and deck flip; the Dredge's three turning beams; the Rat King's snare and everything he did with quills; the Crescent Ray's mirror light; the rams' noose and great wheel. *Bagged:* too much going on at once, or never as good as the rest of the fight. The path of light from reflection to reflection is worth keeping.

**Moves taken out in 0.17.0**, `moves_0.16.0/` (each file as it was in 0.16.0): the Dire Mole's burst out of the ground (`sink`, `erupt`) and its four heaps (`warrens`); every dig ends in the grab now. The Moonshear's five lobs of sand (`moonfall`), one spray of sand and crystals instead. *Bagged:* one good version of a thing beats three.

**Moves taken out in 0.18.0**, `moves_0.17.0/` (each file as it was in 0.17.0): the Rat King's three dashes (`Crosscut`), for one quick Z of three jumps; the Toxolotl's dash (`skitter`, and `spun` for the turning), in which it went round its own length like a crocodile, for one long glide on its own slime. *Bagged:* neither looked like something the animal would do.

**Moves taken out in 0.19.0**, `moves_0.18.0/` (each file as it was in 0.18.0): the Dire Mole's nose (`smell`, `scent`, the footprints that ran to it; `entity/Scent` is still there for its trophy); the Moonshear's leap out of its own hole and into the next, for a dive straight at you; the Driftback's two-boned flippers (`TurtleBody`), for arms that bend all along. *Bagged:* the scent said nothing the open eye does not say; the other two did not move like anything alive.

**Shared code nothing used any more**, `shared_0.18.0/`: the bodies of the bagged bosses (`Wings`, `Crawler`, `Ribbon`, the heron and the mantis in `Strider`, the stag and the mammoth in `Gait`), small creatures that fly or change sides (`Critter`), eggs, springs and stars in the ground (`Prop`), a turning column (`Field`).
