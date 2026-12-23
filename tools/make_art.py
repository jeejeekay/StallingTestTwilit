"""Block and item textures. Run: python3 tools/make_art.py"""
import os, math
import numpy as np
from PIL import Image
from modelkit import RAMPS, smooth_noise
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../src/main/resources/assets/forlornfossil/textures')
STONE = np.array([[int(c[i:i+2], 16) for i in (1, 3, 5)] for c in ('#1c1720', '#2b2329', '#3b3034', '#4b3e3f', '#5c4d49', '#6f5e55', '#857264')], float)
DUST = np.array([[int(c[i:i+2], 16) for i in (1, 3, 5)] for c in ('#6b5a58', '#83706a', '#9a867a', '#b09c8a', '#c4b29c', '#d7c8b0', '#e8dcc6')], float)
R = dict(RAMPS, stone=STONE, dust=DUST)
Y, X = np.mgrid[0:16, 0:16]


def wrap_noise(seed, cell):   # tiles
    g = np.random.default_rng(seed).random((16 // cell, 16 // cell)); n = 16 // cell
    yi, xi, fy, fx = Y // cell, X // cell, (Y % cell) / cell, (X % cell) / cell
    a = g[yi, xi] * (1 - fx) + g[yi, (xi + 1) % n] * fx; b = g[(yi + 1) % n, xi] * (1 - fx) + g[(yi + 1) % n, (xi + 1) % n] * fx
    return a * (1 - fy) + b * fy


def save(kind, name, ramp, tone, alpha=None):
    r = R[ramp] if isinstance(ramp, str) else ramp
    rgb = r[np.clip(np.round(tone), 0, len(r) - 1).astype(int)].astype(np.uint8)
    a = np.full((*tone.shape, 1), 255, np.uint8) if alpha is None else (alpha[..., None] * 255).astype(np.uint8)
    os.makedirs(f'{A}/{kind}', exist_ok=True); Image.fromarray(np.concatenate([rgb, a], 2)).save(f'{A}/{kind}/{name}.png')


def rock(seed): return 2.2 + (wrap_noise(seed, 4) - .5) * 3 + (wrap_noise(seed + 9, 8) - .5) * 1.6 + (np.random.default_rng(seed).random((16, 16)) - .5) * .9


def bricks(seed):
    t = rock(seed) + .8; row = Y // 8; off = (X + row * 8) % 16
    t[(Y % 8 == 7) | (off == 15)] = .2; t[(Y % 8 == 0) & (off != 15)] += 1.3; t[(Y % 8 == 6) & (off != 15)] -= .8
    return t


def blocks():
    save('block', 'hollowstone', 'stone', rock(3) + (Y % 5 == 0) * -.5)
    b = bricks(5); save('block', 'hollowstone_bricks', 'stone', b)
    c = b.copy(); rng = np.random.default_rng(8)
    for sx, sy, a in ((2, 1, .9), (13, 4, 2.0), (6, 15, -1.0)):
        x, y = sx, sy
        for _ in range(9):
            c[int(y) % 16, int(x) % 16] = 0; c[(int(y) + 1) % 16, int(x) % 16] += .7; a += (rng.random() - .5) * 1.4; x += math.cos(a); y += math.sin(a)
    save('block', 'cracked_hollowstone_bricks', 'stone', c)
    e = np.minimum(np.minimum(X, 15 - X), np.minimum(Y, 15 - Y)); t = rock(12) + 1; t[e == 0] = .4; t[e == 1] += 1.4; t[e == 3] -= 1.6   # carved: a cog
    r = np.hypot(X - 7.5, Y - 7.5); ang = np.arctan2(Y - 7.5, X - 7.5); cog = (r < 3.6) | ((r < 5) & (np.cos(ang * 8) > .1)); t[cog] = 4.8; t[r < 1.6] = .5
    save('block', 'chiseled_hollowstone', 'stone', t)
    rng = np.random.default_rng(4); d = 3.4 + (wrap_noise(20, 4) - .5) * 1.8 + (rng.random((16, 16)) - .5) * 1.8
    for _ in range(9):
        x, y = rng.integers(0, 16, 2); d[y, x] = 6; d[y, (x + 1) % 16] = 5.6; d[(y + 1) % 16, x] = 1
    save('block', 'bone_dust', 'dust', d)
    # bone gate: bars
    g = 4 + (np.random.default_rng(9).random((16, 16)) - .5) * 1.2; m = ((X % 5 >= 1) & (X % 5 <= 3)) | (Y % 8 == 3) | (Y % 8 == 4); m &= X < 15
    g[(X % 5 == 3)] -= 2; g[(X % 5 == 1)] += 1.4; g[(Y % 8 == 4)] -= 1.6; save('block', 'bone_gate', 'bone', g, m)


def smelt_art():
    # cooled slag: near-black crust, hot in the cracks
    t = 2.4 + (wrap_noise(41, 4) - .5) * 3 + (np.random.default_rng(42).random((16, 16)) - .5) * 1.2
    n = wrap_noise(43, 4) + wrap_noise(44, 8) * .7; hot = abs(n - .85) < .045
    rgb = STONE[np.clip(np.round(t), 0, 6).astype(int)] * [.72, .74, .86]; rgb = np.where(hot[..., None], RAMPS['ember'][np.clip(np.round(1 + wrap_noise(45, 4) * 3), 0, 6).astype(int)], rgb)
    Image.fromarray(rgb.astype(np.uint8)).save(f'{A}/block/cooled_slag.png')
    # streak particle: a white dart, tinted in code
    os.makedirs(f'{A}/particle', exist_ok=True); y, x = np.mgrid[0:8, 0:32]
    a = np.clip(1 - abs(y - 3.5) / (.6 + 3.2 * (x / 31) ** 1.5), 0, 1) * np.clip(x / 26, 0, 1) * np.clip((31.5 - x) / 3, 0, 1)
    Image.fromarray(np.dstack([np.full((8, 32, 3), 255), a * 255]).astype(np.uint8)).save(f'{A}/particle/streak.png')


def crater_art():
    # regolith: fine grey dust with small craters, each with a lit far rim; tiles
    rng = np.random.default_rng(61); t = 4.5 + (wrap_noise(62, 4) - .5) * .9 + (rng.random((16, 16)) - .5) * .9
    for cx, cy, cr in ((4, 5, 1.5), (12, 11, 1.2), (8, 14, .6), (13, 3, .6)):
        dx, dy = (X - cx + 8) % 16 - 8, (Y - cy + 8) % 16 - 8; d = np.hypot(dx, dy); t[d <= cr] -= .55; t[(d <= cr) & (dy < 0)] -= .3; t[(d > cr) & (d <= cr + 1) & (dy > 0)] += .5
    save('block', 'regolith', 'moon', t)
    save('block', 'crater_rock', 'moon', 2.6 + (wrap_noise(63, 4) - .5) * 2.6 + (wrap_noise(64, 8) - .5) * 1.8 + (np.random.default_rng(65).random((16, 16)) - .5) * .8)
    # star crystal: upright shards side by side, each with a lit and a shaded face
    t = np.zeros((16, 16)); r = np.random.default_rng(66)
    for x0, w in ((0, 5), (5, 4), (9, 4), (13, 3)):
        b = 2.6 + r.random() * 1.2; cut = r.integers(2, 13)
        for x in range(x0, x0 + w):
            f = (x - x0) / (w - 1); t[:, x] = b + (1.6 if f < .4 else -.4) + (x == x0) * .9 - (x == x0 + w - 1) * 1.6; k = (cut + int(abs(f - .4) * w)) % 16; t[k, x] += 1.6; t[(k + 1) % 16, x] -= 1.1
    save('block', 'star_crystal', 'star', t + (r.random((16, 16)) - .5) * .5)


def warren_art():
    # a rat's nest: straw every which way, sculk growing through it; with an echo inside it lights up between the straws
    rng = np.random.default_rng(71); t = 1.6 + (wrap_noise(72, 4) - .5) * 1.6; straw = np.zeros((16, 16))
    for k in range(26):
        x, y, a = rng.random() * 16, rng.random() * 16, rng.choice([.3, -.5, 1.1, 2.6]) + rng.random() * .3; c = 3 + rng.random() * 2.6
        for i in range(rng.integers(4, 9)): straw[int(y) % 16, int(x) % 16] = c - (i % 3 == 2) * .8; x += math.cos(a); y += math.sin(a)
    sculk = wrap_noise(74, 4) + wrap_noise(75, 8) * .6 > 1.02
    for name, lit in (('rat_hoard', False), ('rat_hoard_echo', True)):
        base = RAMPS['echo'][np.clip(np.round(2.2 + wrap_noise(76, 4) * 4), 0, 6).astype(int)] if lit else RAMPS['sculk'][np.clip(np.round(t), 0, 6).astype(int)]
        rgb = np.where((straw > 0)[..., None], RAMPS['wood'][np.clip(np.round(straw), 0, 6).astype(int)] * [1.1, 1.06, .9], base)
        rgb = np.where((sculk & (straw < 4.4))[..., None], RAMPS['sculk'][np.clip(np.round(t + .6), 0, 6).astype(int)], rgb)
        Image.fromarray(np.clip(rgb, 0, 255).astype(np.uint8)).save(f'{A}/block/{name}.png')
    S = {str(i): ('mask', i) for i in range(7)}; E = {c: ('echo', i) for i, c in enumerate('abcdefg')}; P = {c: ('sculk', i) for i, c in enumerate('hijklmn')}
    item('echo_tooth', ['.............66.', '............6541', '...........65431', '..........65431.', '.........65421..', '........654310..', '.......65431....', '......6e4321....', '..j..6d431......', '..ki.5431.......', '...kjhl1.......',
        '...hkeli........', '..ijhkji........', '.hij...ki.......', '.ih......i......', '..h.............'], {**S, **E, **P})


def later_art():
    # the globe of a moth lamp, out and lit
    r = np.hypot(X - 7.5, Y - 7.5); n = wrap_noise(91, 4)
    save('block', 'moth_lamp', 'moon', np.clip(4.6 - r * .28 + n * 1.2 - 1.2, 0, 6)); save('block', 'moth_lamp_lit', 'moonlit', np.clip(6.4 - r * .34 + n * .6, 0, 6))
    t = 2.6 + (wrap_noise(92, 4) - .5) * 2.2 + (np.random.default_rng(93).random((16, 16)) - .5) * .8; ring = np.abs((r * 1.1) % 3 - 1.5) < .4; t[ring] -= 1.2
    save('block', 'dusk_bell', 'velvet', t + 1.2)
    # trophies and the bottle: a piece of the boss itself, seen small
    import bestiary as B
    from modelkit import Model, Part
    for name, model, piece, yaw, pitch, zoom, c, turn in (('stilt_drum', 'hoodoo_strider', 'drum_pale', 35, 30, 1.0, (0, 0, -5), 0), 
            ('crown_cap', 'things', 'toadstool', 30, -62, .5, (0, 0, -12), 0), ('half_life', 'things', 'acid', 30, 25, 1.2, (0, 0, 0), 0),
            ('twin_poles', 'things', 'lodestone', 30, -66, .34, (0, 0, -20), 0), ('kiln_heart', 'things', 'clinker', 30, 25, .8, (0, 0, 0), 0), 
            ('tide_shell', 'things', 'bubble', 30, 25, .66, (0, 0, 0), 0), ('deck_gun', 'things', 'cannonball', 30, 25, 1.0, (0, 0, 0), 0)):
        best = {'half_life': ('halflife', 'charm'), 'twin_poles': ('ferrox_azur', 'charm'), 'tide_shell': ('driftback', 'charm'), 'deck_gun': ('wreckhermit', 'charm'), 'crown_cap': ('sporestag', 'charm'), 'kiln_heart': ('kilnback', 'charm')}.get(name)
        if best and hasattr(B, best[0]): model, piece, yaw, pitch, zoom, c, turn = *best, *B.CHARMS[best[0]]
        m = getattr(B, model)(); m.pack(); tex, _ = m.paint(); keep = [p for p in m.root.kids if p.name == piece]; m.root.kids = keep; keep[0].rot = (0, turn, 0) if pitch > 60 else keep[0].rot
        k = (255, 0, 255); im = np.asarray(m.render(tex, yaw, pitch, zoom, (16, 16), center=c, bg=k)).astype(int); a = ~((im == k).all(2))
        rgb = np.where(a[..., None], np.clip(im * 1.08, 0, 255), 0); edge = a & ~(np.roll(a, 1, 0) & np.roll(a, -1, 0) & np.roll(a, 1, 1) & np.roll(a, -1, 1)); rgb[edge] = rgb[edge] * .62
        Image.fromarray(np.dstack([rgb, a * 255]).astype(np.uint8)).save(f'{A}/item/{name}.png')
    D = {str(i): ('dustwing', i) for i in range(7)}; N = {c: ('moonlit', i) for i, c in enumerate('abcdefg')}; V = {c: ('ivory', i) for i, c in enumerate('hijklmn')}; W = {c: ('straw', i) for i, c in enumerate('opqrstu')}; U = {c: ('sun', i) for i, c in enumerate('ABCDEFG')}; I = {c: ('ice', i) for i, c in enumerate('HIJKLMN')}; O = {c: ('storm', i) for i, c in enumerate('PQRSTUV')}
    item('moonlit_antenna', ['..........4.6...', '........4.56....', '......4.5.65.4..', '.....5.5.65.4...', '....4.5.65.5.4..', '...4.5.65.5.4...', '....5.65.5.4....', '...4.65.5.4.....', '....65.5.4......', '...65.4.3.......', '...6.3..........', '..56............', '.bdc............', '.dgfb...........', '.bfdb...........', '..bb............'], {**D, **N})
    item('weavers_needle', ['..............n.', '.............nm.', '............nl..', '...........nl...', '..........nl....', '.........nl.....', '........nl......', '.......ml.......', '......mlR.......', '.....mkTSQ......', '....sjSUTR......', '...tsrRTS.......', '..tsrqpQ........', '..srqp..........', '...qp...........', '................'], {**V, **W, **O})
    item('sunlit_shard', ['................', '...........FG...', '..........EGG...', '.........DFG....', '........CEGF....', '.......CDFG.....', '......BDEGF.....', '.....BCEFG......', '.....CDFGE......', '....BDEGF.......', '....CEFE........', '...BDFD.........', '...CEC..........', '...BB...........', '................', '................'], U)
    item('glacier_tusk', ['.............M..', '............MN..', '............LN..', '...........MN...', '...........LM...', '..........MN....', '.........LNM....', '........LMNL....', '......kLMNL.....', '....klmMLK......', '...jlmmlJ.......', '..jklmlk........', '..iklkj.........', '..hijii.........', '...hh...........', '................'], {**V, **I})
    G = {'g': ('ice', 5), 'h': ('ice', 3), 'i': ('ice', 6), 'w': ('wood', 4), 'v': ('wood', 2)}; S = {str(i): ('storm', i) for i in range(7)}
    E = {c: ('velvet', i) for i, c in enumerate('abcdefg')}; M = {str(i): ('membrane', i) for i in range(7)}
    item('dusk_ear', ['................', '............bb..', '..........bbde..', '........bbdee...', '.......bd34de...', '......bd345d....', '.....bd3454d....', '....bd24344b....', '....bd2434dd....', '....bd1323db....', '....bdd12dd.....', '.....bddddb.....', '...bcdfeddb.....', '..bcfgfedb......', '...bbceb........', '.....bb.........'], {**E, **M})
    F = {c: ('foil', i) for i, c in enumerate('abcdefg')}; H = {c: ('hull', i) for i, c in enumerate('hijklmn')}; C = {str(i): ('signal', i) for i in range(7)}
    item('downlink', ['................', '..iii...........', '.ilmmi......55..', '.immnmi....565..', '.imlnnmi..j55...', '.ilmllnmij......', '..ilmlljki......', '..iklmkjmni.....', '...ikjkllnmi....', '....ijiilmmi....', '...iki.iiii.....', '..ikji..........', '..jkkfe.........', '.bdeegfb........', '.bcdeedb........', '..bbbbb.........'], {**F, **H, **C})
    item('storm_bottle', ['................', '......wwvv......', '......wwvv......', '.....ghhhhh.....', '......g..h......', '......g45h......', '.....g3554h.....', '....g465443h....', '....g55.5432h...', '...g45...553h...', '...g54.6.453h...', '...g345..543h...', '....g345543h....',
        '.....h2333h.....', '......hhhh......', '................'], {**G, **S})


def horn_art():
    n = wrap_noise(81, 4) * .6 + wrap_noise(82, 8) * .8; t = 1.2 + n * 3.6; t += (np.random.default_rng(83).random((16, 16)) - .5) * .7
    for x, y in ((4, 11), (11, 4), (12, 12)): t[y, x] = 6; t[y, (x + 1) % 16] = 5.4; t[(y + 1) % 16, x] = .8
    for i in range(5): t[5 + i // 2, 5 + i] = .3      # something small that got caught
    t[4, 6] = t[7, 8] = t[8, 6] = .3; save('block', 'amber', 'amber', t)
    # one brow horn, hollowed, bound with a string of amber
    S = {str(i): ('mask', i) for i in range(7)}; G = {c: ('amber', i) for i, c in enumerate('abcdefg')}; B = {c: ('bone', i) for i, c in enumerate('hijklmn')}; K = {'z': ('dark', 0), 'y': ('dark', 1)}
    item('herd_horn', ['................', '.1..............', '.42.............', '.542............', '..643...........', '..6542..........', '...6543.........', '...65432........', '....eg432.......', '....cegd21..nn..', '.....bcdfd.nyzm.', '......4bcennyzzm',
        '......23454nzzzl', '.......1233mzzyk', '.........11lmyk.', '...........kjj..'], {**S, **G, **B, **K})


def item(name, rows, pal):
    im = np.zeros((16, 16, 4), np.uint8)
    for y, row in enumerate(rows):
        for x, ch in enumerate(row.ljust(16)[:16]):
            if ch != ' ' and ch != '.':
                ramp, i = pal[ch]; im[y, x] = (*R[ramp][i].astype(int), 255)
    os.makedirs(f'{A}/item', exist_ok=True); Image.fromarray(im).save(f'{A}/item/{name}.png')


def items():
    B = {str(i): ('brass', i) for i in range(7)}; N = {c: ('mask', i) for i, c in enumerate('abcdefg')}
    G = {c: ('glow', i) for i, c in enumerate('hijklmn')}; I = {c: ('iron', i) for i, c in enumerate('pqrstuv')}; W = {c: ('wood', i) for i, c in enumerate('ABCDEFG')}
    K = {c: ('star', i) for i, c in enumerate('0123456')}; Z = {c: ('dusk', i) for i, c in enumerate('abcdefg')}; Q = {c: ('rose', i) for i, c in enumerate('hijklmn')}
    item('lodestar_sting', ['..............6.', '.............65.', '............643.', '...........542..', '..5.......543...', '..64.....klj4...', '...53..ddkmk....', '....42dfedlj....', '.....dfgfedc3...', '.....cefedcb42..', '......cdedcb.53.', '.....24ccbb...4.', '....34.bba......', '...45...........', '..56............', '................'], {**K, **Z, **Q})
    H = {c: ('ember', i) for i, c in enumerate('HIJKLMN')}; V = {c: ('bronzed', i) for i, c in enumerate('OPQRSTU')}
    pal = {**B, **N, **G, **I, **W, **H, **V}
    item('weld_lens', ['................', '.....STTS.......', '...STRQQRTS.....', '..SRPsttsPRQ....', '..TPsIJJIsPQ....', '.SRsIKLLKIsQP...', '.TQtJLNNLJtPO...', '.TQtJLNMLJtPO...', '.SRsIKLLKIsQO...', '..RPsIJJIsPO....', '..QQPsttsPQO....', '...PQOPPOPO.....', '.....OPPOsr.....', '..........srq...', '...........rq...', '................'], pal)
    item('mask_fragment', ['................', '........df......', '......dfggd.....', '....dfgfeedc....', '..dfgfedeeedb...', '..cfeefeedcedb..', '...ceedffecdcb..', '...bdecefedccdb.',
        '....cddcfdcdccb.', '....bcdkldccdba.', '.....bckjcccba..', '......bdcccba...', '......abccba....', '.......abba.....', '........a.......', '................'], pal)


if __name__ == '__main__':
    blocks(); items(); smelt_art(); crater_art(); warren_art(); horn_art(); later_art()
    import glob
    fs = sorted(glob.glob(f'{A}/block/*.png')) + sorted(glob.glob(f'{A}/item/*.png'))
    s = Image.new('RGB', (8 * 136, ((len(fs) + 7) // 8) * 136), (70, 70, 80))
    for i, f in enumerate(fs):
        t = Image.open(f).convert('RGBA').resize((128, 128), 0); s.paste(t, (i % 8 * 136 + 4, i // 8 * 136 + 4), t)
    s.save(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'preview/blocks_items.png'))
