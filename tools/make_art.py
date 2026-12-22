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
    # gear rail: a recessed iron channel between brass lips, brass teeth 4 px apart
    p = 3.4 + (np.random.default_rng(6).random((16, 16)) - .5) * .8; ee = e
    q = p.copy(); q[ee == 0] = 1.4; q[ee == 1] = 5.2; q[(ee > 3)] -= 1
    for cx, cy in ((3, 3), (12, 3), (3, 12), (12, 12)): q[cy, cx] = 6; q[cy + 1, cx] = .8
    save('block', 'gear_rail_top', 'brass', q)
    s = p.copy(); s[(Y == 0) | (Y == 13)] = 5.6; s[(Y == 2) | (Y == 15)] = 1; s[(Y == 1) | (Y == 14)] = 3.6; s[(Y == 1) & (X % 8 == 3)] = 6; s[(Y == 14) & (X % 8 == 7)] = 6
    save('block', 'gear_rail_side', 'brass', s)
    save('block', 'gear_rail_channel', 'iron', 1.5 + (wrap_noise(30, 4) - .5) * 1.4 + (Y == 3) * -1 + (Y == 12) * .8)
    save('block', 'gear_rail_tooth', 'brass', 3.8 + (X % 4 == 1) * 1.4 - (X % 4 == 3) * 1.6 + (np.random.default_rng(7).random((16, 16)) - .5) * .6)
    # lamp
    for name, lit in (('cog_lamp', False), ('cog_lamp_lit', True)):
        frame = R['brass'][np.clip(np.round(2.6 + (e == 1) * 2.4 - (e == 0) * 1.4), 0, 6).astype(int)]
        core = R['glow' if lit else 'dark'][np.clip(np.round((6.6 if lit else 5.4) - r * .75), 0, 6).astype(int)]
        im = np.where(((e > 2) & ~((X == 7) | (Y == 8)))[..., None], core, frame).astype(np.uint8); Image.fromarray(im).save(f'{A}/block/{name}.png')
    # bone gate: bars
    g = 4 + (np.random.default_rng(9).random((16, 16)) - .5) * 1.2; m = ((X % 5 >= 1) & (X % 5 <= 3)) | (Y % 8 == 3) | (Y % 8 == 4); m &= X < 15
    g[(X % 5 == 3)] -= 2; g[(X % 5 == 1)] += 1.4; g[(Y % 8 == 4)] -= 1.6; save('block', 'bone_gate', 'bone', g, m)
    # winding altar
    t = bricks(14); save('block', 'winding_altar_side', 'stone', np.where(Y < 3, 5 - Y * 1.2, t))
    top = rock(15) + 1.2; top[e == 0] = 1; rgb = STONE[np.clip(np.round(top), 0, 6).astype(int)]
    ring = (r > 3.4) & (r < 6.2) | ((r < 7.2) & (r > 3.4) & (np.cos(ang * 10) > .2)); bt = R['brass'][np.clip(np.round(4.6 - (Y - X) * .12 - (r > 6) * 1.2), 0, 6).astype(int)]
    rgb = np.where(ring[..., None], bt, rgb); key = (r < 1.7) | ((abs(X - 7.5) < 1) & (Y > 7) & (Y < 11)); rgb = np.where(key[..., None], R['dark'][0], rgb)
    Image.fromarray(rgb.astype(np.uint8)).save(f'{A}/block/winding_altar_top.png')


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


def den_art():
    # fieldstone, knapped and lichened; with an ember inside it glows out of the cracks
    t = 3.0 + (wrap_noise(71, 4) - .5) * 2.8 + (wrap_noise(72, 8) - .5) * 1.4 + (np.random.default_rng(73).random((16, 16)) - .5) * 1.0
    n = wrap_noise(74, 4) + wrap_noise(75, 8) * .7; crack = abs(n - .85) < .05; t[crack] = .3; save('block', 'cairn', 'cairn', t)
    rgb = RAMPS['cairn'][np.clip(np.round(t - .4), 0, 6).astype(int)]; hot = abs(n - .85) < .085; core = np.clip(np.round(5.6 - abs(n - .85) * 46), 1, 6).astype(int)
    Image.fromarray(np.where(hot[..., None], RAMPS['soul'][core], rgb).astype(np.uint8)).save(f'{A}/block/cairn_ember.png')
    C = {str(i): ('cairn', i) for i in range(7)}; F = {c: ('fur', i) for i, c in enumerate('abcdefg')}; S = {c: ('soul', i) for i, c in enumerate('hijklmn')}
    item('stone_fang', ['.............66.', '............6541', '...........65431', '..........65431.', '.........65421..', '........654310..', '.......65431....', '......654321....', '..2..65431......', '..32.5431.......', '...3243l1.......', '...e3lk0........', '..dfb233........', '.cec...32.......', '.db......2......', '..a.............'], {**C, **F, **S})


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
    item('gear_top', ['................', '................', '.....15..52.....', '..14.5664464.21.', '..255EFFFFEE431.', '.1.5EFFGGFFED31.',
        '134EFFGvuGFFED41', '155DFFGtrGFEDD32', '.24DDFFFFFEDDC2.', '.0334DDEEDDCC310', '.134.2343321.210', '..11.13.2310.10.', '.....01srq0.....', '.......sq.......', '.......p........', '................'], pal)
    item('winding_key', ['................', '..2443....2442..', '.246653..345542.', '.25..452.35..42.', '.24..1455431.31.', '.13..2.1551.231.', '..123320342321..', '...0110.341.10..',
        '........541.....', '........531.....', '........541.....', '........531.....', '.......65431....', '........53.31...', '.......65421....', '........10......'], pal)
    item('clatter_gear', ['................', '......34........', '...3..56..32....', '...55455443.....', '....5pqqp42.....', '..34pqstrp421...', '.565qsuutqp4310.', '..45qtuvsqp32...',
        '...4prstqqp31...', '..344pqqqp3210..', '.35..4pp332..1..', '......4321......', '......31.10.....', '.......0........', '................', '................'], pal)
    item('hollow_heart', ['................', '......45........', '..34..54..43....', '..455455443.....', '...5hjkkjh3.....', '...4jlmmlkh21...', '.455kmnnmlj3321.', '.344kmnnmli3210.',
        '...4jlmmlkh1....', '...3hikkih21....', '..332h1111210...', '..21..32..10....', '......21........', '................', '................', '................'], pal)
    item('mask_fragment', ['................', '........df......', '......dfggd.....', '....dfgfeedc....', '..dfgfedeeedb...', '..cfeefeedcedb..', '...ceedffecdcb..', '...bdecefedccdb.',
        '....cddcfdcdccb.', '....bcdkldccdba.', '.....bckjcccba..', '......bdcccba...', '......abccba....', '.......abba.....', '........a.......', '................'], pal)


if __name__ == '__main__':
    blocks(); items(); smelt_art(); crater_art(); den_art()
    import glob
    fs = sorted(glob.glob(f'{A}/block/*.png')) + sorted(glob.glob(f'{A}/item/*.png'))
    s = Image.new('RGB', (8 * 136, ((len(fs) + 7) // 8) * 136), (70, 70, 80))
    for i, f in enumerate(fs):
        t = Image.open(f).convert('RGBA').resize((128, 128), 0); s.paste(t, (i % 8 * 136 + 4, i // 8 * 136 + 4), t)
    s.save(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'preview/blocks_items.png'))
