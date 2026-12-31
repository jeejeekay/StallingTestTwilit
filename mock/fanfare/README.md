How a fight begins on each player's screen. `client/Fanfare.java` is in Quicreate (Driftback: SEA). Here: `FanfareMocks.java.txt`, looks tried for the Wreckhermit
(0 planks, 1 ice, 2 frozen planks); to film them put it into Quicreate's boss/client and call `Fanfare.wakes(this, FanfareMocks.HERMIT[pick], stage, t, 12, () -> body.now.head)`
at the end of `Wreckhermit.live` on the client while it does "wake". `[only fanfare]` films (HomeDemo.fanfare).
`MoonMocks.java.txt` + `moon-hooks.patch`: two looks each for Cratershear (jaws, amethyst), Crescent Ray (night, wings) and Rat King (sculk, rats). The real ones live in Quicreate's `boss/client/Looks.java`.
`MarsMercuryMocks.java.txt` + `mars-mercury-hooks.patch`: Dire Mole (feelers, red earth and claws), Captive Fossil (ribs, chains), Ferrox and Azur (filings, magnets). `rats.py` draws Quicreate's textures/gui/fanfare/rats.png.
`third-lot.patch` (on Quicreate `657aa6c`, replaces the first Mars and Mercury mock-ups): Dire Mole (feelers above, eight fingers below), Captive Fossil (backbone, heap), Ferrox and Azur (galena spires), Toxolotl (waste, peeking), the Dredge (body, crust), and the Rat King's crowd made lower. `pieces.py` draws their pictures.
`fourth-lot.patch` (on Quicreate `657aa6c`): what became `f6a0d37`, and with it the Rat King's smaller crowd (`COURT_FEW`), which is not in the mod.
`rats2.py`: three new ways to draw the five rats (A cleaned up, B and C out of boxes), mock-ups only.
