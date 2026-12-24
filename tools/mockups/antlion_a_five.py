# Five ways to do the bobbit worm antlion with sickle jaws ("A"): plainer bodies, busier mouths, and one thing each that only it does.
# python3 antlion_a_five.py [12345] draws them. Not part of the mod.
import os, sys, math, colorsys, numpy as np
from concurrent.futures import ProcessPoolExecutor
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bobbit_antlion as A
from bobbit_antlion import B, K, Scene, V, unit, S2, C, font, N, orb, man
from PIL import Image, ImageDraw
def hsv(h, s, v): return [255 * c for c in colorsys.hsv_to_rgb(h % 1, max(0, min(1, s)), v)]
for i in range(N):                                          # the colour itself turns from shadow to light: that is the shimmer
    h = i / N
    K.RAMPS[f'ir{i}'] = np.array([hsv(h - .10 + .035 * j, .74 - .06 * j, v) for j, v in enumerate((.16, .27, .40, .55, .70, .84, .97))])
    K.RAMPS[f'dk{i}'] = np.array([hsv(h - .16 + .06 * j, .55 + .05 * j if j < 5 else .5, v) for j, v in enumerate((.07, .10, .15, .22, .36, .62, .92))])
    K.RAMPS[f'pe{i}'] = np.array([hsv(h - .12 + .05 * j, s, v) for j, (s, v) in enumerate(((.36, .38), (.32, .52), (.27, .66), (.22, .78), (.17, .88), (.11, .95), (.05, 1)))])
K.RAMPS['gullet'] = B.hexr(['#2a0c1c', '#4e1830', '#7c2a48', '#ac4664', '#d26e84', '#eaa0a8', '#fbd8d6'])
K.RAMPS['horn'] = B.hexr(['#1c0f14', '#38201f', '#5b3630', '#855343', '#b07a5c', '#d8ab82', '#f6dcb4'])
K.RAMPS['coal'] = B.hexr(['#0b0a12', '#15131f', '#221f30', '#343046', '#4d4862', '#726c88', '#a9a3bb'])
K.RAMPS['glass'] = B.hexr(['#5b6b96', '#7d90bb', '#a3b5d8', '#c4d2ea', '#dde7f6', '#f0f6fd', '#ffffff'])
op = K.paint_face
def pf(w, h, mat, style, face, seed, cracks):
    kind = mat[:2] if mat[2:].isdigit() else mat
    if kind not in ('ir', 'dk', 'pe', 'horn', 'coal', 'glass', 'gullet'): return op(w, h, mat, style, face, seed, cracks)
    rng = np.random.default_rng(seed); y, x = np.mgrid[0:h, 0:w].astype(float); up = face in ('top', 'bottom')
    t = np.full((h, w), {'dk': 2.6}.get(kind, 3.1)) + (1.0 if face == 'top' else -1.1 if face == 'bottom' else .7 - 1.7 * y / max(1, h - 1)) + (K.smooth_noise(rng, w, h, 9) - .5) * .9
    if face == 'top' and kind in ('ir', 'dk', 'pe'): t += 1.5 * np.exp(-((x - w * .36) / max(1.5, w * .1)) ** 2)          # one long wet light down the back
    if kind in ('horn', 'coal') and w * h > 60: t += np.where(((y if up else x) + K.smooth_noise(rng, w, h, 8) * 4) % 7 < 1, -.7, 0)                   # grown in rings
    e = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y)); t[e == 0] -= .45; return t
K.paint_face = pf
STEP = 1.45; LL = int(STEP * 16) + 5
def m(kind, i): return f'{kind}{int(i % N)}'
def light(i, lit, spin): return f'rb{int((i + spin) % N)}' if lit else 'spot'
def seg(kind, shape, phase, lit, spin=0, run=1.7):
    def f(q, w, i, k):
        a, b = m(kind, i * run + phase), m(kind, i * run + phase + 2)
        if shape == 'plate': h = int(w * .7); q.box(-w / 2, -h * .5, -LL / 2, w, h, LL, a).box(-w / 2 - 1, -h * .5 - 3, -LL / 2 - 1, w + 2, int(h * .55), LL - 6, b); x, y = w / 2 + 1, h * .22
        if shape == 'flat': h = int(w * .5); w = int(w * 1.12); q.box(-w / 2 + 3, -h * .5, -LL / 2, w - 6, h, LL, a).box(-w / 2, -h * .5 - 2, -LL / 2 - 1, w, int(h * .5), LL - 5, b); x, y = w / 2 - 3, h * .24
        if shape == 'round': w = int(w * .84); h = int(w * .72); q.box(-w / 2, -h / 2, -LL / 2, w, h, LL, a).box(-h / 2, -w / 2, -LL / 2 + 1, h, w, LL - 2, a); x, y = w / 2, 0
        if shape == 'slim': w = int(w * .8); h = int(w * .8); q.box(-w / 2, -h / 2, -LL / 2, w, h, LL, a).box(-w * .3, -h / 2 - 2, -LL / 2, int(w * .6), 3, LL - 4, b); x, y = w / 2, 0
        for s, n in S2: q.part(f'l{n}', (s * x, y, -1)).box(-1, -2.6, -3, 2, 5.2, 6, light(i * 2, lit, spin))
    return f
def jaw(h, s, n, at, out, parts, roll=0, tip=9, mat='horn', edge=None, tipmat='ivory'):
    """parts = (turn in, long, wide, thick, [teeth as (how far along, how long)]) from the hinge on"""
    q = h.part(f'J{n}', at, (0, 0, s * roll)).part(f'j{n}', (0, 0, 0), (0, s * -out, 0)); q.box(-parts[0][2] * .62, -parts[0][3] * .66, -4, parts[0][2] * 1.24, parts[0][3] * 1.32, 8, edge or mat)
    for j, (turn, L, w, t, teeth) in enumerate(parts):
        q = q.part(f'{n}k{j}', (0, 0, 0 if j == 0 else -parts[j - 1][1]), (0, s * turn, 0)); q.box(-w / 2, -t / 2, -L, w, t, L + 1.5, mat)
        if edge: q.box(-w / 2 if s < 0 else w / 2 - 2.4, -t / 2 - .8, -L + 1, 2.4, t + 1.6, L - 1, edge)      # a bright back to it
        for z, l in teeth: q.part(f'{n}t{j}{int(z * 100)}', (-s * w * .42, 0, -L * z), (0, s * 66, 0)).box(-l * .16, -l * .18, -l, l * .32, l * .36, l + 1, tipmat)
    L, w, t = parts[-1][1:4]; q = q.part(f'{n}e', (0, 0, -L), (0, s * 12, 0)); q.box(-w * .34, -t * .34, -tip * .55, w * .68, t * .68, tip * .55 + 1, tipmat); q.part(f'{n}f', (0, 0, -tip * .5), (0, s * 14, 0)).box(-w * .2, -t * .22, -tip * .6, w * .4, t * .44, tip * .6 + 1, tipmat)
def gape(h, z, w, t, open_=1, upper=4, lower=3):
    """the mouth between the jaws: pink inside, a row of teeth over it and one under it, a lower lip that drops"""
    h.box(-w / 2, -t / 2, z - 1, w, t, 3, 'gullet').box(-w / 2 + 2, -t / 2 + 2, z - 1.6, w - 4, t - 4, 2, 'dark')
    for i in range(upper): x = (i - (upper - 1) / 2) * (w - 4) / max(1, upper - 1); h.part(f'gu{i}', (x, -t / 2 + .6, z - 1), (24, 0, -x)).box(-1.2, 0, -1.5, 2.4, 5 - abs(i - (upper - 1) / 2) * .8, 2.4, 'ivory')
    l = h.part('lip', (0, t / 2, z + 5), (12 + 24 * open_, 0, 0)); l.box(-w / 2 + 1, 0, -8, w - 2, 3, 9, 'gullet')
    for i in range(lower): x = (i - (lower - 1) / 2) * (w - 7) / max(1, lower - 1); l.part(f'gl{i}', (x, .5, -7), (-20, 0, x)).box(-1, -4, -1, 2, 5, 2, 'ivory')
def palps(h, z, y, x, open_, mat='horn'):
    """two little arms that push things in"""
    for s, n in S2: q = h.part(f'pa{n}', (s * x, y, z), (22, s * -(16 + 26 * open_), 0)); q.box(-1.6, -1.6, -9, 3.2, 3.2, 10, mat).part(f'pb{n}', (0, 0, -8.5), (8, s * 52, 0)).box(-1.2, -1.2, -7, 2.4, 2.4, 8, mat).part(f'pc{n}', (0, 0, -7), (0, s * 22, 0)).box(-.8, -.8, -4, 1.6, 1.6, 5, 'ivory')
def feelers(h, z, y, gap, long_, mats, back=-46):
    for i in range(5):
        q = h.part(f'fe{i}', ((i - 2) * gap, y, z), (back + abs(i - 2) * 8, (2 - i) * 21, 0))
        for j in range(3): w = 2.4 - j * .5; q.box(-w / 2, -w / 2, -long_, w, w, long_ + 1, mats[j % len(mats)]); q = q.part(f'fe{i}{j}', (0, 0, -long_), (15, 0, 0))
def web(h, z, x, open_, high=9):
    for s, n in S2: h.part(f'wb{n}', (s * x, 0, z), (0, s * -(8 + 30 * open_), 0)).box(-3, -high / 2, -9, 6, high, 11, 'gullet')
def eyes(h, x, y, z, n_, lit, spin, dz=6):
    for s, n in S2:
        for j in range(n_): h.part(f'ey{n}{j}', (s * x, y, z + j * dz)).box(-1, -1.8, -1.8, 2, 3.6, 3.6, light(-j * 2, lit, spin))

# ---- the five heads
def stag(S, p, f, u, o, ph=0, lit=False, spin=0, k=1.1):
    h = S.put(p, f, u, k); a, b = m('ir', ph - 2), m('ir', ph); h.box(-17, -8, -13, 34, 15, 23, a).box(-15, -12, -10, 30, 6, 18, b).box(-9, -10, -17, 18, 6, 9, b)
    gape(h, -13, 18, 11, o); palps(h, -13, 5, 6, o); web(h, -12, 12, o); eyes(h, 17.4, -2, -6, 2, lit, spin); feelers(h, -8, -11, 6, 8, (a, 'horn', 'ivory'))
    for s, n in S2: jaw(h, s, n, (s * 14.5, 0, -12), 10 + 46 * o, ((0, 13, 10, 8, ((.6, 5),)), (14, 13, 9, 7, ((.35, 8), (.85, 5))), (18, 12, 7.6, 6, ((.5, 10),)), (20, 11, 6, 5, ((.2, 5), (.7, 6))), (20, 10, 4.6, 4, ())), roll=8, tip=12)
def shears(S, p, f, u, o, ph=0, lit=False, spin=0, k=1.1):
    h = S.put(p, f, u, k); a, b = m('ir', ph - 2), m('ir', ph); h.box(-20, -6, -12, 40, 12, 22, a).box(-18, -9, -10, 36, 5, 19, b).part('br', (0, -7, -10), (16, 0, 0)).box(-13, -1, -9, 26, 4, 11, b)
    gape(h, -12, 16, 8, o, 5, 4); palps(h, -13, 4, 5, o); eyes(h, 20.4, -1, -5, 2, lit, spin); feelers(h, -7, -8, 6, 6, (a, 'horn', 'ivory'), -34)
    for s, n in S2:                                         # broad blades, one lies over the other, with a saw for an edge
        jaw(h, s, n, (s * 13, -1.6 * s, -11), 4 + 50 * o, ((-6, 15, 13, 4, ((.3, 4), (.6, 4), (.9, 4))), (10, 15, 15, 3.6, ((.2, 5), (.5, 5), (.8, 5))), (15, 14, 12, 3.2, ((.2, 5), (.5, 4.4), (.8, 4))), (18, 11, 8, 2.8, ((.3, 3.6), (.7, 3)))), tip=11, mat='coal', edge=m('ir', ph + 5))
def trap(S, p, f, u, o, ph=0, lit=False, spin=0, k=1.1):
    h = S.put(p, f, u, k); a, b = m('dk', ph), m('dk', ph + 3); h.box(-13, -10, -10, 26, 20, 20, a).box(-10, -13, -8, 20, 26, 17, a).box(-10, -7, -13, 20, 14, 4, b)
    gape(h, -13, 15, 12, o, 5, 4); palps(h, -13, 6, 5, o, 'coal'); web(h, -9, 11, o, 12); eyes(h, 13.4, -3, -5, 3, lit, spin, 5); feelers(h, -6, -12, 4.6, 11, ('ivory', m('ir', ph + 4)), -40)
    for s, n in S2:                                         # they lie right back against its neck until something touches a feeler
        jaw(h, s, n, (s * 12, 0, -9), 14 + 116 * o, ((0, 15, 8, 9, ((.75, 5),)), (10, 15, 7, 8, ((.4, 7), (.9, 5))), (16, 13, 6, 6.4, ((.5, 7),)), (34, 9, 5, 5, ())), tip=15, mat='coal', edge=b)
def twin(S, p, f, u, o, ph=0, lit=False, spin=0, k=1.1, out=0):
    h = S.put(p, f, u, k); a, b = m('ir', ph - 2), m('ir', ph); h.box(-17, -11, -11, 34, 20, 21, a).box(-14, -14, -9, 28, 5, 18, b).box(-12, 7, -10, 24, 4, 18, a); web(h, -10, 13, o, 12); eyes(h, 17.4, -3, -5, 2, lit, spin); feelers(h, -7, -13, 5.6, 7, (a, 'horn', 'ivory'))
    for s, n in S2: jaw(h, s, n, (s * 15, -4, -10), 16 + 48 * o, ((0, 15, 11, 9, ((.7, 6),)), (18, 15, 9.4, 8, ((.3, 6), (.75, 9))), (24, 14, 7.4, 6.4, ((.5, 7),)), (24, 12, 5.4, 5, ())), roll=-14, tip=13)
    L = 5 + 26 * out; t = h.part('ph', (0, 3, -11)); t.box(-7, -6, -L, 14, 12, L, 'gullet').box(-8, -7, -L - 1, 16, 14, 4, 'gullet').box(-5, -4, -L - 1.6, 10, 8, 2, 'dark')
    if out > .3: t.box(-8, -7, -L * .52, 16, 14, 3, 'gullet')
    for i in range(6): t.part(f'tr{i}', (0, 0, -L - .6), (0, 0, i * 60)).part(f'ts{i}', (0, -5.4, 0), (-20, 0, 0)).box(-1, 0, -4, 2, 2, 5, 'ivory')
    for s, n in S2: jaw(t, s, 'i' + n, (s * 5.6, 0, -L), 10 + 40 * max(o, out), ((0, 8, 5, 5, ((.7, 3.4),)), (30, 8, 4, 4, ((.5, 3.4),)), (30, 6, 3, 3, ())), tip=7, mat='coal')
def pearl(S, p, f, u, o, ph=0, lit=False, spin=0, k=1.1):
    kd = 'ir' if lit else 'pe'; h = S.put(p, f, u, k); a, b = m(kd, ph - 2), m(kd, ph); h.box(-11, -8, -14, 22, 15, 26, a).box(-9, -11, -11, 18, 5, 20, b)
    for s, n in S2:                                         # a crescent for a head, and the jaws are its points
        q = h.part(f'cr{n}', (s * 9, -1, -4), (0, s * 24, 0)); q.box(0 if s > 0 else -13, -6, -8, 13, 11, 16, a).part(f'cs{n}', (s * 12, 0, 0), (0, s * 22, 0)).box(-2 if s > 0 else -9, -5, -8, 11, 9, 14, b)
    gape(h, -14, 14, 10, o); palps(h, -14, 5, 5, o, 'glass'); feelers(h, -8, -10, 4.6, 9, (b, 'glass', 'glass'), -50)
    for s, n in S2:
        h.part(f'ey{n}', (s * 11, -7.4, -8)).box(-2, -1, -2, 4, 2, 4, light(0, lit, spin)); jaw(h, s, n, (s * 22, -1, -11), 0 + 34 * o, ((6, 14, 8, 7, ()), (14, 14, 7, 6, ((.5, 6),)), (20, 13, 5.6, 5, ((.5, 7),)), (22, 11, 4.4, 4, ((.4, 4),))), tip=13, mat='glass', tipmat='spot' if not lit else light(3, 1, spin))

# ---- what each of them does
def neck(kind, shape, hd, o, lit, ph=0, spin=0, **k):
    def f(S): p, d = B.body(S, [(0, 2, 0), (0, 2.1, -2), (.6, 1.6, -4), (1.4, .4, -6)], 1.8, seg(kind if not (lit and kind == 'pe') else 'ir', shape, ph, lit, spin), STEP); hd(S, p + d * .4, (0, 0, 1), (0, 1, 0), o, ph, lit, spin, **k)
    return f
def hole(x0, z0, r=1.7): return lambda x, z: math.hypot(x - x0, z - z0) < r
def d1(S):                                                  # holds the orb in its tips
    S.floor(r=9.6, hole=hole(0, -5)); p, d = B.body(S, [(.4, 3.6, -.6), (0, 4.8, -2.6), (-.4, 2.6, -4.8), (0, -2, -5)], 1.8, seg('ir', 'plate', 12, True, 8), STEP); stag(S, p + d * .4, (0, -.08, 1), (0, 1, 0), .3, 12, True, 8); orb(S, p + V(0, -.45, 4.7), 1.0); man(S, (.6, .75, 7.9), (0, 0, -1), 40)
def d2(S):                                                  # along the floor, a gate of blades
    S.floor(r=9.6, hole=hole(0, -6)); p, d = B.body(S, [(.6, 1.0, 1.4), (-.8, 1.1, -1), (.9, 1.2, -3.4), (.3, 1, -5), (0, -2, -6.2)], 1.8, seg('ir', 'flat', 17, True, 3), STEP); shears(S, p + d * .4, (.05, 0, 1), (0, 1, 0), .75, 17, True, 3); man(S, (1, 3.0, 5.4), (0, 0, -1), 20)
    for i in range(18): z = 2.6 + (i % 9) * .6; s = 1 if i < 9 else -1; S.put((.8 + s * 3.4, .1, z), (0, 0, 1), (s * .3 + (i % 3 - 1) * .3, 1, 0)).box(-4, -4 - i % 3 * 3, -4, 8, 9 + i % 3 * 3, 8, 'dust')
def d3(S):                                                  # under the sand; only the feelers and the points of the jaws
    S.floor(lambda x, z: -.7 * max(0, 1 - math.hypot(x, z) / 3.4), r=9.6, hole=hole(0, 0, 1.0)); p, d = B.body(S, [(0, -1.75, 0), (0, -3.4, 0), (0, -5, 0)], 1.8, seg('dk', 'round', 15, False), STEP); trap(S, p + d * .4, (0, 1, 0), (0, 0, -1), .78, 15, False, 0); man(S, (2.0, .9, 4.6), (-.3, 0, -1), 0)
def d4(S):                                                  # catches with the big pair, the little pair comes for you
    S.floor(r=9.6, hole=hole(0, -5)); p, d = B.body(S, [(.3, 4.0, .6), (0, 5.2, -1.6), (-.8, 3.6, -4.4), (0, -2, -5)], 1.8, seg('ir', 'plate', 21, True, 14), STEP); twin(S, p + d * .4, (0, -.42, 1), (0, 1, .3), .85, 21, True, 14, out=1); man(S, (.4, .75, 5.6), (0, 0, -1), 30)
def d5(S):                                                  # white until it means it, and the colour runs down from the head
    S.floor(r=9.6, hole=lambda x, z: math.hypot(x, z - 6.6) < 1.7 or math.hypot(x, z + 6.6) < 1.7)
    def s(q, w, i, k): seg('ir' if i < 5 else 'pe', 'slim', 13, i < 6, 4, 2.6)(q, w, i, k)
    p, d = B.body(S, [(0, 3.2, 5.4), (0, 5.6, 2.8), (0, 6.2, -.4), (0, 4, -4.6), (0, -2, -6.8)], 1.8, s, STEP); pearl(S, p + d * .4, (0, -.75, .65), (0, .65, .75), .9, 13, True, 4); man(S, (2.4, .75, 3), (-.2, 0, 1), 20)
near = (0, 2.25, 1.9)
ALL = [('1', 'Stag', 'the last one, tidied: long sickles with big and small teeth, a real mouth and two small arms between them', [(neck('ir', 'plate', stag, 1, False, 11), 'open', 24, 26, 4.8, near), (neck('ir', 'plate', stag, 0, True, 11, 6), 'shut', 40, 14, 6.0, near), (d1, 'charges the moon orb between its jaw tips, then lets it go', 60, 12, 3.0, (0, 2.9, 1.6))]),
       ('2', 'Shears', 'flat and broad: two saw blades that slide over each other', [(neck('ir', 'flat', shears, 1, False, 15), 'open', 24, 30, 4.6, near), (neck('ir', 'flat', shears, 0, True, 15, 6), 'shut', 40, 20, 5.8, near), (d2, 'cuts along the floor like a gate: jump it', 42, 24, 3.0, (0, 1.2, .6))]),
       ('3', 'Trap', 'closest to the real bobbit worm: dark, round, jaws laid right back, banded feelers', [(neck('dk', 'round', trap, 1, False, 15), 'set', 24, 24, 4.7, (0, 2.3, .2)), (neck('dk', 'round', trap, 0, True, 15, 6), 'sprung', 40, 14, 5.8, near), (d3, 'under the sand; touch a feeler and it goes off', 26, 30, 3.6, (0, .6, .6))]),
       ('4', 'Twin', 'a big pair to catch with, and a second mouth with its own small pair', [(neck('ir', 'plate', twin, 1, False, 20), 'open', 24, 20, 4.9, near), (neck('ir', 'plate', twin, .15, True, 20, 6), 'shut', 40, 14, 5.6, near), (d4, 'the big pair pens you in, the small one shoots out', 64, 8, 3.0, (0, 2.9, 1.2))]),
       ('5', 'Pearl', 'slim and white like the moon, a crescent for a head; it only turns rainbow when it is about to strike', [(neck('pe', 'slim', pearl, 1, False, 15), 'open, calm', 24, 28, 4.8, near), (neck('pe', 'slim', pearl, .1, True, 15, 6), 'shut, about to strike', 40, 16, 5.4, near), (d5, 'the colour runs down it from the head as it dives', 72, 8, 2.6, (0, 3.1, 1))])]
W, H = 640, 470
def one(job):
    r, c = job; fn, cap, yaw, pitch, sc, ctr = ALL[r][3][c]; S = Scene(); fn(S); S.m.pack(); t, _ = S.m.paint(0)
    return r, c, S.m.render(t, yaw, pitch, sc * 1.5, (W * 3 // 2, H * 3 // 2), center=tuple(C @ np.array(ctr, float) * 16), bg=(20, 22, 34)).resize((W, H), Image.LANCZOS), sum(1 for _ in S.m.cubes())
if __name__ == '__main__':
    rows = [i for i in range(5) if ALL[i][0] in (sys.argv[1] if len(sys.argv) > 1 else '12345')]; R = H + 84; im = Image.new('RGB', (W * 3, R * len(rows)), (20, 22, 34)); d = ImageDraw.Draw(im)
    with ProcessPoolExecutor(2) as ex:
        for r, c, a, n in ex.map(one, [(r, c) for r in rows for c in range(3)]): im.paste(a, (c * W, rows.index(r) * R + 50)); d.text((c * W + 16, rows.index(r) * R + 50 + H + 3), ALL[r][3][c][1], font=font(18), fill=(200, 210, 225)); print(ALL[r][1], c, n, flush=True)
    for y, r in enumerate(rows): t = f'{ALL[r][0]}   {ALL[r][1]}'; d.text((16, y * R + 12), t, font=font(28, 1), fill=(255, 235, 160)); d.text((30 + d.textlength(t, font=font(28, 1)), y * R + 20), ALL[r][2], font=font(19), fill=(150, 160, 180))
    im.save('/tmp/mk/antlion-a-five.png')
