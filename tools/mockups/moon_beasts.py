# The Crescent Ray and the antlion, each at what it does and not just standing there (for the version after 0.11.0).
# python3 moon_beasts.py ray|ant|intro [rows] draws them. Not part of the mod.
import os, sys, math, numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from moon_hunters import K, hexr
from PIL import Image, ImageDraw, ImageFont
K.RAMPS['dust'] = hexr(['#3c3a46', '#56535f', '#716d79', '#8b8793', '#a5a1ab', '#bfbbc3', '#dad7dc'])
K.RAMPS['hide'] = hexr(['#2c2430', '#463a48', '#665564', '#877382', '#a8949e', '#c8b8bd', '#e6dcdc'])
K.RAMPS['jaw'] = hexr(['#1a1018', '#33202a', '#55343a', '#7e504c', '#a87866', '#cfa78c', '#f0d6bc'])
K.RAMPS['night'] = hexr(['#07080f', '#0e1120', '#171c34', '#232b4c', '#344068', '#4d5c8a', '#7787b4'])
K.RAMPS['ame'] = hexr(['#2c1450', '#48227c', '#6a3aa8', '#8f5bcf', '#b487ea', '#d6b6f8', '#f6eaff']); K.EMISSIVE.add('ame'); K.SHINE['ame'] = .45
C = np.diag([1, -1, -1]).astype(float); V = lambda *a: np.array(a, float)
def unit(v): return v / max(1e-9, np.linalg.norm(v))
def euler(R):
    y = math.asin(max(-1, min(1, -R[2, 0]))); return tuple(math.degrees(v) for v in (math.atan2(R[2, 1], R[2, 2]), y, math.atan2(R[1, 0], R[0, 0])))
class Scene:
    """World in blocks, y up, looking down +z. Pieces are modelled in pixels with -z ahead and y down."""
    def __init__(self): self.m = K.Model('beast', (2048, 2048)); self.n = 0
    def put(self, p, f=(0, 0, 1), u=(0, 1, 0), s=1):
        f = unit(np.array(f, float)); u = np.array(u, float); u = u - f * (u @ f)
        if np.linalg.norm(u) < 1e-3: u = V(0, 0, 1) - f * f[2]
        u = unit(u); L = np.cross(u, f); q = K.Part(f'p{self.n}', self.m.root, tuple(C @ np.array(p, float) * 16), euler(C @ np.stack([L, -u, -f], 1))); self.n += 1
        if s != 1: q.scale = (s, s, s)
        return q
    def floor(self, h=lambda x, z: 0, r=11, t=1.6, hole=None):
        k = int(r / t) + 1; rng = np.random.default_rng(3)
        for i in range(-k, k + 1):
            for j in range(-k, k + 1):
                x, z = i * t, j * t
                if x * x + z * z > r * r or hole and hole(x, z): continue
                y = h(x, z); y = round(y * 4) / 4; n = int(t * 16)
                self.put((x, y, z)).box(-n / 2, 0, -n / 2, n, 26, n, 'dust' if rng.random() < .9 else 'moon')
    def crumbs(self, at, n, wide, high, mats=('moon', 'dust'), big=7, seed=1):
        rng = np.random.default_rng(seed)
        for i in range(n):
            a = rng.random() * 6.3; d = wide * (.3 + .7 * rng.random()); s = int(3 + rng.random() * big); y = high * rng.random()
            self.put((at[0] + math.cos(a) * d, at[1] + y, at[2] + math.sin(a) * d), rng.normal(size=3), rng.normal(size=3)).box(-s / 2, -s / 2, -s / 2, s, s, s, mats[i % len(mats)])
S2 = ((1, 'l'), (-1, 'r'))
# ---------------------------------------------------------------- rays
def wing(b, s, n, spans, x0, up, turn, skin='plum', top='moon', under='petal', edge='star', y=-3, twist=0):
    """spans = (length, chord ahead, chord behind, thick); turn = degrees each one goes on forward, up = degrees each one goes up"""
    q = b
    for i, (l, za, zb, t) in enumerate(spans):
        q = q.part(f'w{n}{i}', (x0, y if i == 0 else 0, 0), (twist, s * (-turn[i]), s * -up[i])); x = 0 if s > 0 else -l
        q.box(x - 1, -t / 2, -za, l + 2, t, za + zb, skin).box(x, t / 2 - .5, -za + 2, l, 1.6, za + zb - 3, under)
        q.box(x, -t / 2 - 1.2, -za - 1, l, t * .6 + 1, max(4, (za + zb) * .55), top)
        if edge: q.box(x, -t / 2 + .4, -za - 2.4, l, max(1.6, t - 2), 2, edge)
        x0 = s * l; 
    return q
def tail(b, n, w0, l, bend, side=0, mats=('plum', 'moon'), tip='star', at=(0, -2, 14)):
    q = b.part('tl', at, (bend[0], 0, 0))
    for i in range(n):
        w = max(2, w0 - i * w0 / (n + 2)); q.box(-w / 2, -w / 2, 0, w, w, l + 1, mats[i % 2]); q = q.part(f'tl{i}', (0, 0, l), (bend[min(i + 1, len(bend) - 1)], side, 0))
    return q
def crescent(S, p, f, u, up, turn, k=1.0, folded=0):
    b = S.put(p, f, u, k); b.box(-11, -7, -14, 22, 12, 34, 'plum').box(-8, -10, -10, 16, 5, 27, 'moon').box(-9, 4, -12, 18, 3, 28, 'petal')
    h = b.part('hd', (0, -1, -14), (8, 0, 0)); h.box(-8, -5, -9, 16, 9, 10, 'plum').box(-6, -7, -7, 12, 4, 8, 'moon').box(-7, 2, -10, 14, 2, 5, 'ivory')
    for s, n in S2:
        h.part(f'ey{n}', (s * 8, -2, -4)).box(-1.6, -2.4, -3, 3.2, 4.8, 6, 'tide'); h.part(f'ho{n}', (s * 6, 0, -8), (6, s * 12, 0)).box(-2, -3, -11, 4, 6, 12, 'moon')
        wing(b, s, n, ((15, 15, 19, 7), (15, 13, 16, 6), (14, 11, 12, 5), (13, 8, 9, 4), (12, 5, 6, 3)), s * 9, up, turn, under='tide')
    return b
UP, FW = (10, 8, 4, -4, -8), (6, 14, 18, 20, 20)
def r1a(S): b = crescent(S, (0, 4.6, 0), (.3, -.1, 1), (0.1, 1, 0), UP, FW); q = tail(b, 6, 6, 15, (4, 4, -3), 3, at=(0, -2, 19)); q.part('t', rot=(0, 0, 45)).box(-3, -3, -2, 6, 6, 9, 'star'); S.floor(r=8)
def r1b(S):
    b = crescent(S, (0, 2.6, 0), (0, 0, 1), (1, .12, 0), (0, 0, 0, 0, 0), (14, 22, 24, 24, 22)); tail(b, 6, 6, 14, (2, -4, -4), 4, at=(0, -2, 19)); S.floor(lambda x, z: -1.5 if abs(x) < 1 and z < 1 else 0, r=9); S.crumbs((0, .2, 2), 26, 2.2, 2.4)
def r1c(S):
    b = crescent(S, (0, 6.4, 0), (0, -.12, 1), (0, 1, 0), (-4, -6, -8, -12, -12), FW); tail(b, 6, 6, 14, (-20, -14, -8), 0, at=(0, -2, 19)); S.floor(r=8)
    for i, w in enumerate((30, 38, 46)): S.put((0, 4.9 - i * 1.7, 0)).box(-w / 2, 0, -w / 2, w, 2, w, 'tide') if False else None
    rng = np.random.default_rng(5)
    for i in range(34): a = rng.random() * 6.3; d = 3.4 * math.sqrt(rng.random()); s = 4 + rng.random() * 8; S.put((math.cos(a) * d, .6 + rng.random() * 4.2, math.sin(a) * d), rng.normal(size=3), rng.normal(size=3)).box(-s / 2, -s / 2, -s / 2, s, s, s, ('moon', 'dust', 'tide')[i % 3])
    for i in range(12): a = i * math.pi / 6; S.put((math.cos(a) * 3.7, .1, math.sin(a) * 3.7), (-math.sin(a), 0, math.cos(a))).box(-2, -1, -11, 4, 3, 22, 'tide')
def phases(S, p, f, u, wrap, k=1.0, lit='star'):
    """wings that can close round it: wrap 0 = a thin crescent, 1 = a ball"""
    b = S.put(p, f, u, k); b.box(-9, -8, -12, 18, 14, 26, 'night').box(-7, -10, -8, 14, 4, 20, 'night')
    h = b.part('hd', (0, 0, -12), (10, 0, 0)); h.box(-6, -5, -8, 12, 9, 9, 'night')
    for s, n in S2:
        h.part(f'ey{n}', (s * 5.4, -1, -5), (0, 0, s * 20)).box(-1.4, -1.4, -4, 2.8, 2.8, 7, lit)
        up = tuple(-w * wrap + o * (1 - wrap) for w, o in zip((26, 40, 40, 38, 36), (4, 6, 4, 0, -4))); tn = tuple(o * (1 - wrap) for o in (10, 20, 24, 24, 22))
        wing(b, s, n, tuple((l * (1 - .25 * wrap), a * (1 - wrap) + 15 * wrap, c * (1 - wrap) + 15 * wrap, t) for l, a, c, t in ((14, 13, 13, 7), (14, 11, 12, 6), (14, 9, 10, 5), (13, 6, 8, 4), (11, 4, 5, 3))), s * 8, up, tn, 'night', 'moon' if wrap > .5 else 'night', 'night', lit, y=-6 if wrap > .5 else -3)
    return b
def r2a(S): b = phases(S, (0, 4.8, 0), (.2, -.05, 1), (-.25, 1, 0), 0); q = tail(b, 7, 4, 14, (3, 3, -2), 4, ('night', 'night'), at=(0, -2, 13)); q.box(-3, -1, 0, 6, 2, 12, 'star'); S.floor(r=8)
def ball(S, p, r, mat='moon', seed=2):
    n = 0
    for lat in (-60, -30, 0, 30, 60):
        k = max(5, int(12 * math.cos(math.radians(lat))))
        for i in range(k):
            a = i / k * 2 * math.pi + lat; o = V(math.cos(math.radians(lat)) * math.cos(a), math.sin(math.radians(lat)), math.cos(math.radians(lat)) * math.sin(a)); w = int(r * 16 * .5); S.put(V(*p) + o * r * .9, V(-math.sin(a), 0, math.cos(a)), o).box(-w / 2, -3, -w / 2, w, 9, w, mat if (i * 7 + int(lat)) % 9 else 'star')
    w = int(r * 17); S.put(p).box(-w / 2, -w / 2, -w / 2, w, w, w, mat)
def r2b(S):
    ball(S, (0, 2.2, 1.5), 2.3); b = S.put((0, 2.6, -.8), (0, 0, -1), (0, 1, 0)); S.floor(lambda x, z: -.7 if abs(x) < 1.8 and z < 1 else 0, r=9); S.crumbs((0, .2, 2.6), 26, 3, 2.2)
    q = tail(S.put((0, 3.2, -.4), (0, 0, 1)), 6, 4, 14, (10, 4, -6), 5, ('night', 'night'), at=(0, 0, 14)); q.box(-3, -1, 0, 6, 2, 12, 'star')
def r2c(S):
    b = phases(S, (0, 5.6, -1), (0, -.35, 1), (0, 1, 0), 0); tail(b, 7, 4, 13, (10, 8, 6), 0, ('night', 'night'), at=(0, -2, 13)); S.floor(r=8)
    for k in range(3):                                      # crescents of light it has let go
        z, r = 2.4 + k * 1.7, 1.5 + k * .5
        for i in range(-4, 5): a = i * 16; S.put((r * math.sin(math.radians(a)) * 1.5, 3.6 - k * 1.1, z + r * math.cos(math.radians(a)) * .9), (math.cos(math.radians(a)), 0, -math.sin(math.radians(a)))).box(-(5 - abs(i)) / 2 - 1, -1.5, -4.5, 7 - abs(i), 3, 9, 'star')
def rider(S, p, f, u, up, turn, legs, k=1.0):
    """still half a star crawler: two arms are wings, the others hang under it"""
    b = S.put(p, f, u, k); b.box(-12, -8, -12, 24, 13, 26, 'moon').part('d', rot=(0, 45, 0)).box(-11, -7, -11, 22, 11, 22, 'plum'); b.box(-5, 4.6, -5, 10, 2, 10, 'tide')
    for i in range(5): a = i * 1.257; b.part(f'g{i}', (4 * math.cos(a), -8, 4 * math.sin(a)), (18 * math.sin(a), 0, 18 * math.cos(a))).box(-2, -8 + i % 2 * 3, -2, 4, 9, 4, 'geode' if i % 2 else 'star')
    for s, n in S2: wing(b, s, n, ((17, 11, 13, 7), (17, 10, 13, 6), (15, 8, 11, 5), (13, 5, 8, 4)), s * 10, up, turn, under='tide', edge=None)
    for i, (a, pi, be) in enumerate(legs):
        q = b.part(f'l{i}', rot=(0, a, 0)).part(f'm{i}', (0, 0, -10), (pi, 0, 0))
        for j in range(4): w = 9 - j * 1.8; q.box(-w / 2, -w / 2, -13, w, w, 14, 'plum').box(-w / 2 + 1, w / 2 - .6, -12, w - 2, 1.6, 11, 'tide').box(-w / 2 - .6, -w / 2 - .8, -10, w + 1.2, 3, 7, 'moon'); q = q.part(f'n{i}{j}', (0, 0, -13), (be, 0, 0))
        q.box(-1.5, -1.5, -7, 3, 3, 8, 'star')
    return b
def r3a(S): rider(S, (0, 4.8, 0), (.2, -.08, 1), (0, 1, 0), (12, 8, 2, -6), (4, 14, 16, 16), ((160, 6, -6), (180, 4, -4), (200, 6, -6))); S.floor(r=8)
def r3b(S): rider(S, (0, 2.5, 0), (0, .05, 1), (0, 1, 0), (28, -50, -48, -16), (-4, 6, 6, 4), ((150, 40, -22), (210, 40, -22), (180, 10, -16))); S.floor(r=8); S.crumbs((3.6, .1, 0), 8, 1, .8, seed=4); S.crumbs((-3.6, .1, 0), 8, 1, .8, seed=5)
def star(S, p, f, u, k=.55):
    b = S.put(p, f, u, k); b.box(-6, -4, -6, 12, 7, 12, 'moon').box(-3, -6, -3, 6, 3, 6, 'star')
    for i in range(5): q = b.part(f's{i}', rot=(0, i * 72, 0)).part(f'v{i}', (0, 0, -5), (8, 0, 0)); q.box(-3.5, -3, -10, 7, 6, 11, 'plum').part(f'x{i}', (0, 0, -10), (22, 0, 0)).box(-2.5, -2, -9, 5, 4, 10, 'moon')
def r3c(S):
    rider(S, (0, 6.2, 0), (.15, 0, 1), (0, 1, 0), (10, 6, 0, -6), (4, 14, 16, 16), ((150, 50, -8), (180, 60, -8), (210, 50, -8))); S.floor(r=8); rng = np.random.default_rng(9)
    for i in range(7): a = i * .9; star(S, (3.6 * math.cos(a), .4 if i % 2 else 1.6 + i * .5, 1 + 3.4 * math.sin(a)), rng.normal(size=3) * (0 if i % 2 else 1) + V(.3, 0, 1), V(0, 1, 0) if i % 2 else rng.normal(size=3))
# ---------------------------------------------------------------- the antlion
def path(pts, step):
    """a smooth line through these, cut into even lengths"""
    P = [np.array(p, float) for p in pts]; P = [P[0] * 2 - P[1]] + P + [P[-1] * 2 - P[-2]]; out = []
    for i in range(1, len(P) - 2):
        for t in np.linspace(0, 1, 24, endpoint=False): a, b, c, d = P[i - 1:i + 3]; out.append(.5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t ** 3))
    out.append(P[-2]); res, gone = [out[0]], 0
    for a, b in zip(out, out[1:]):
        gone += np.linalg.norm(b - a)
        if gone >= step: res.append(b); gone = 0
    return res
def body(S, pts, wide, seg, step=1.05, up=(0, 1, 0)):
    """from the head back; seg(part, width, i, how far down it)"""
    P = path(pts, step); u = np.array(up, float); n = len(P) - 1
    for i in range(n):
        f = unit(P[i] - P[i + 1]); u = u - f * (u @ f); u = unit(u) if np.linalg.norm(u) > .05 else V(0, 0, 1)
        k = i / max(1, n - 1); seg(S.put((P[i] + P[i + 1]) / 2, f, u), int(wide * 16 * (.82 + .3 * math.sin(math.pi * min(1, k * 1.25)) if k < .8 else 1.0 - (k - .8) * 2.6)), i, k)
    return P[0], unit(P[0] - P[1])
def plain(q, w, i, k):
    q.box(-w / 2, -w * .4, -10, w, w * .8, 20, 'hide').box(-w / 2 - 2, -w * .4 - 3, -7, w + 4, w * .45, 13, 'moon').box(-w / 2 + 3, w * .36, -8, w - 6, 3, 16, 'jaw')
    for s, n in S2: q.part(f'b{n}', (s * (w / 2 + 1), 0, 0), (0, s * 40, s * -20)).box(-1.5, -1.5, -1, 3, 3, 11, 'jaw')
def sickles(h, open_, big=1.0, teeth=4, w=15, y=0, mat='jaw'):
    for s, n in S2:
        q = h.part(f'mj{n}', (s * w, y, -14), (0, s * -(14 + 44 * open_), 0)); L = 17 * big
        for j in range(4):
            a = (9 - j * 1.8) * big; q.box(-a / 2, -a * .4, -L, a, a * .8, L + 2, mat)
            if j < teeth: q.part(f'tt{n}{j}', (s * -a / 2, 0, -L * .55), (0, s * 62, 0)).box(-1.4 * big, -1.6 * big, -8 * big, 2.8 * big, 3.2 * big, 9 * big, 'ivory')
            q = q.part(f'mk{n}{j}', (0, 0, -L), (0, s * (17 if j else 24), 0))
        q.box(-1.5 * big, -1.5 * big, -9 * big, 3 * big, 3 * big, 10 * big, 'ivory')
def flat_head(S, p, f, u, open_, k=1.0):
    h = S.put(p, f, u, k); h.box(-19, -9, -16, 38, 17, 24, 'hide').box(-16, -13, -12, 32, 6, 20, 'moon').box(-11, 7, -14, 22, 3, 18, 'jaw').box(-13, -4, -17, 26, 9, 3, 'dark')
    for s, n in S2:
        for j in range(3): h.part(f'ey{n}{j}', (s * (19 - j), -7 + j * 4, -9 - j * 2)).box(-2, -2, -2, 4, 4, 4, 'star')
        h.part(f'an{n}', (s * 9, -9, -14), (-30, s * -30, 0)).box(-1, -1, -13, 2, 2, 14, 'jaw')
    sickles(h, open_); return h
def pit(R=7, deep=4.2): return lambda x, z: -deep * max(0, 1 - math.hypot(x, z) / R)
def a1a(S):
    S.floor(pit(), r=9.6, hole=lambda x, z: math.hypot(x, z) < 1.5); p, f = body(S, [(0, -1.0, .5), (0, -2.6, -.6), (0, -5, -1.2)], 1.9, plain); flat_head(S, p + f * .5, (0, .75, .6), (0, .6, -.75), 1); S.crumbs((0, -1.8, 0), 18, 3.6, 1.2, seed=6)
def a1b(S):
    hole = lambda x, z: math.hypot(x, z - 7) < 1.8 or math.hypot(x, z + 7) < 1.8
    S.floor(r=10, hole=hole); p, f = body(S, [(0, 1.0, 8), (0, 5.2, 4.6), (0, 6.4, 0), (0, 4.6, -4.8), (0, -1, -7.4)], 1.9, plain); flat_head(S, p + f * .5, f, (0, 1, .6), .8); S.crumbs((0, .1, 7), 16, 2.4, 1.6, seed=7); S.crumbs((0, .1, -7), 16, 2.4, 1.6, seed=8)
def a1c(S):
    S.floor(r=10, hole=lambda x, z: math.hypot(x + 5, z + 5) < 1.8); p, f = body(S, [(3.4, 1.15, 5), (1.6, 1.3, 1.6), (-2.6, 1.7, -.6), (-4.4, 2, -3.6), (-5, -1.4, -5.2)], 1.9, plain); flat_head(S, p + f * .5, (.4, -.05, 1), (0, 1, 0), .12); S.crumbs((4.6, .1, 7), 16, 1.6, 1.2, seed=9)
def round_head(S, p, f, u, open_):
    h = S.put(p, f, u); h.box(-15, -15, -8, 30, 30, 16, 'hide').part('o', rot=(0, 0, 45)).box(-15, -15, -7, 30, 30, 14, 'moon'); h.box(-11, -11, -9.4, 22, 22, 3, 'dark').box(-6, -6, -10, 12, 12, 3, 'ame')
    for i in range(4):
        q = h.part(f'r{i}', rot=(0, 0, 45 + i * 90)).part(f'j{i}', (0, -15, -8), (-(16 + 62 * open_), 0, 0))
        for j in range(4):
            a = 13 - j * 2.6; q.box(-a / 2, -3.5 + j * .5, -14, a, 7 - j, 15, 'jaw').box(-a / 2 - 1, -5 + j * .5, -10, a + 2, 4, 9, 'moon')
            if j: q.part(f'z{i}{j}', (0, 3 - j * .5, -7), (56, 0, 0)).box(-1.5, -1.5, -9, 3, 3, 10, 'ivory')
            q = q.part(f'k{i}{j}', (0, 0, -14), (22 + 6 * j, 0, 0))
        q.box(-1.5, -1.5, -8, 3, 3, 9, 'ivory')
    for i in range(12): a = i * math.pi / 6; h.part(f'gm{i}', (10 * math.cos(a), 10 * math.sin(a), -9), (0, 0, math.degrees(a) + 90)).part(f'gn{i}', rot=(24, 0, 0)).box(-1.4, -6, -2, 2.8, 7, 3, 'ivory')
    return h
def ringed(q, w, i, k):
    w = int(w * .86)
    for r in (0, 45): e = q.part(f'e{r}', rot=(0, 0, r)); e.box(-w / 2, -w / 2, -9, w, w, 18, 'hide' if r else 'moon')
    if i % 2 == 0: q.part('s', rot=(0, 0, 0)).box(-w / 2 - 3, -w / 2 - 3, -4, w + 6, w + 6, 7, 'moon').box(-w / 2 - 3.5, -4, -2, w + 7, 8, 3, 'ame')
def a2a(S): S.floor(r=9.6, hole=lambda x, z: math.hypot(x, z) < 1.9); p, f = body(S, [(0, 5.8, .8), (0, 3.6, .3), (0, 1, 0), (0, -2, 0)], 1.9, ringed); round_head(S, p + f * .4, (0, 1, .25), (0, 0, -1), 1); S.crumbs((0, .2, 0), 34, 4.4, 5, seed=10)
def a2b(S): 
    S.floor(lambda x, z: -3.0 * max(0, 1 - math.hypot(x, z) / 8) + .3 * math.sin(math.atan2(z, x) * 3 + math.hypot(x, z) * 1.3), r=9.6, hole=lambda x, z: math.hypot(x, z) < 1.6); p, f = body(S, [(0, -1.6, 0), (0, -3.6, 0), (0, -6, 0)], 1.9, ringed); round_head(S, p + f * .2, (0, 1, 0), (0, 0, -1), .62)
    for i in range(30): a = i * .72; d = 7.6 - i * .2; S.put((math.cos(a) * d, -3.0 * max(0, 1 - d / 8) + .5, math.sin(a) * d), (-math.sin(a), 0, math.cos(a)), (.3, 1, .2)).box(-3, -3, -5, 6, 6, 10, 'ame' if i % 4 == 0 else 'moon')
def a2c(S):
    S.floor(r=9.6, hole=lambda x, z: math.hypot(x, z + 4) < 1.9); p, f = body(S, [(0, 5, 1), (0, 5.4, -1.6), (0, 3.4, -3.8), (0, -1.6, -4)], 1.9, ringed); round_head(S, p + f * .4, (0, .1, 1), (0, 1, 0), .8); rng = np.random.default_rng(11)
    for i in range(12): z = 3.6 + rng.random() * 5; S.put((rng.normal() * z * .3, 5 - (z - 3) ** 2 * .12 + rng.normal() * .6, z), rng.normal(size=3), rng.normal(size=3)).box(-3, -8, -3, 6, 16, 6, 'ame' if i % 3 else 'geode')
def crusted(q, w, i, k):
    q.box(-w / 2, -w * .4, -10, w, w * .8, 20, 'hide').box(-w / 2 + 3, w * .36, -8, w - 6, 3, 16, 'tide'); rng = np.random.default_rng(i)
    if i % 3 == 0:                                          # somebody's shell
        e = q.part('sh', (0, -w * .4, 0), (rng.normal() * 8, rng.normal() * 14, rng.normal() * 8)); e.box(-w * .62, -7, -10, w * 1.24, 11, 20, 'ame' if i % 2 else 'plum').box(-w * .44, -11, -7, w * .88, 5, 14, 'plum')
        for s, n in S2: e.part(f'lg{n}', (s * w * .6, 0, 0), (0, 0, s * 38)).box(-1.5 if s < 0 else -1.5, 0, -2, 3, 12, 4, 'plum')
    else:
        q.box(-w / 2 - 2, -w * .4 - 3, -8, w + 4, w * .4, 15, 'moon')
        for j in range(3): q.part(f'c{j}', ((j - 1) * w * .32, -w * .44, rng.normal() * 3), (rng.normal() * 22, 0, (j - 1) * 24)).box(-2.5, -11 - 5 * rng.random(), -2.5, 5, 14, 5, 'ame' if j % 2 else 'geode')
def a3a(S):
    S.floor(r=10); pts = [(4.7 * math.cos(a), 1.2, 4.7 * math.sin(a)) for a in np.linspace(.5, 5.9, 12)]; p, f = body(S, pts, 1.8, crusted); flat_head(S, p + f * .4, (-.45, .05, .9), (0, 1, 0), .7)
def a3b(S):
    S.floor(r=10, hole=lambda x, z: math.hypot(x, z + 5.4) < 1.8); p, f = body(S, [(0, 1.1, 4.4), (0, 2.6, 1.4), (0, 4.4, -1.6), (0, 2.6, -4.6), (0, -1.4, -5.6)], 1.8, crusted); flat_head(S, p + f * .5, (0, -.12, 1), (0, 1, 0), .4); rng = np.random.default_rng(12)
    for i in range(14): a = rng.random() * 3.14; S.put((math.cos(a) * (2 + 3 * rng.random()), 4.6 + 2.4 * rng.random(), -2 + rng.normal() * 2.4), (math.cos(a), .8, 0), (0, 0, 1)).box(-2.5, -2.5, -8, 5, 5, 15, 'ame')
def a3c(S):
    S.floor(r=10, hole=lambda x, z: math.hypot(x, z + 6) < 1.8)
    def bare(q, w, i, k):
        if i in (3, 4, 5): q.box(-w / 2, -w * .4, -10, w, w * .8, 20, 'tide').box(-w / 2 - 1, -w * .1, -9, w + 2, w * .45, 18, 'hide')
        else: crusted(q, w, i, k)
    p, f = body(S, [(-3.6, 1, 4.6), (-.8, 1.1, 2.6), (1.4, 1.3, -.8), (.4, 1.4, -4), (0, -1.4, -6.2)], 1.8, bare); flat_head(S, p + f * .5, (-.7, -.06, .7), (.2, 1, 0), .9); S.crumbs((1.4, .1, 0), 22, 3.6, .6, ('ame', 'moon', 'plum'), 9, seed=13)
def larva(S, p, f, u, jaws, legs=0, head=(0, 0), k=1.0):
    b = S.put(p, f, u, k); b.box(-21, -11, -6, 42, 20, 20, 'hide').box(-24, -14, -3, 48, 10, 15, 'moon')
    q = b.part('ab', (0, -1, 13), (-8, 0, 0))
    for i in range(6):
        w = (54, 58, 54, 44, 32, 20)[i]; q.box(-w / 2, -w * .24, 0, w, w * .4, 11, 'hide').box(-w / 2 - 2, -w * .24 - 4, 1, w + 4, w * .2, 9, 'moon')
        for s, n in S2: q.part(f'b{n}{i}', (s * w / 2, 0, 5), (0, 0, s * 20)).part(f'c{n}{i}', rot=(0, s * -60, 0)).box(-1.5, -1.5, -13, 3, 3, 14, 'jaw')
        q = q.part(f'ab{i}', (0, 0, 10.5), (9, 0, 0))
    h = b.part('nk', (0, -1, -6), (head[0], head[1], 0)); h.box(-9, -7, -8, 18, 13, 10, 'jaw'); h = h.part('hd', (0, 0, -8)); h.box(-17, -8, -20, 34, 15, 22, 'hide').box(-14, -11, -16, 28, 5, 17, 'moon')
    for s, n in S2:
        for j in range(3): h.part(f'ey{n}{j}', (s * 17, -5 + j * 3, -15 + j * 2)).box(-2, -2, -2, 4, 4, 4, 'star')
        for j in range(3):
            a = b.part(f'lg{n}{j}', (s * 20, 2, -2 + j * 7), (legs, s * (-50 - j * 34), 0)).part(f'li{n}{j}', rot=(-28, 0, 0)); a.box(-3, -3, -17, 6, 6, 18, 'hide'); a.part(f'lj{n}{j}', (0, 0, -16), (74, 0, 0)).box(-2, -2, -19, 4, 4, 20, 'jaw')
    g = h.part('jj', (0, 1, -6)); sickles(g, jaws, 1.25, 4, 12); return b
def a4a(S):
    S.floor(pit(7, 3.4), r=9.6); larva(S, (0, -2.0, -1.2), (0, .5, 1), (0, 1, -.5), 1, head=(0, 0)); star(S, (0, -1.4, 1.6), (0, .2, 1), (0, 1, 0), .8); S.crumbs((0, -1, 0), 20, 4, 1, seed=14)
def a4b(S):
    S.floor(r=9.6); larva(S, (0, 1.7, -.6), (.2, 0, 1), (0, 1, 0), .35, head=(-46, 14)); rng = np.random.default_rng(15)
    for i in range(26): t = rng.random(); s = 4 + rng.random() * 8; S.put((1.2 + 2.6 * t + rng.normal() * .5, 4 + 3 * t - 2.4 * t * t + rng.normal() * .4, 2.4 + 5 * t), rng.normal(size=3), rng.normal(size=3)).box(-s / 2, -s / 2, -s / 2, s, s, s, 'dust' if i % 3 else 'moon')
def a4c(S): S.floor(r=9.6); larva(S, (0, 4.6, 0), (0, -.35, 1), (0, 1, .35), 1, legs=-30); S.crumbs((0, .1, -4.4), 24, 2.6, 2, seed=16)
# ---------------------------------------------------------------- how it comes in
def crab(S, p, f=(0, 0, 1), u=(0, 1, 0), k=1.0, up=0):
    b = S.put(p, f, u, k); b.box(-13, -9, -9, 26, 11, 19, 'plum').box(-10, -12, -7, 20, 4, 14, 'plum').box(-11, 1, -8, 22, 3, 17, 'petal')
    for i, (x, z, h, a) in enumerate(((-6, 1, 15, -16), (0, -1, 20, 4), (6, 2, 13, 20), (-2, 6, 12, -6), (4, 6, 10, 14))): b.part(f'cr{i}', (x, -10, z), (8 - z * 3, 0, a)).box(-3, -h, -3, 6, h + 2, 6, 'ame')
    for s, n in S2:
        b.part(f'ey{n}', (s * 4, -8, -9), (0, 0, s * 8)).box(-1, -6, -1, 2, 7, 2, 'plum').box(-1.6, -9, -1.6, 3.2, 3.4, 3.2, 'star')
        a = b.part(f'ar{n}', (s * 12, -3, -7), (-10 - up, s * -30, 0)); a.box(-3, -3, -12, 6, 6, 13, 'plum'); c = a.part(f'cl{n}', (0, 0, -12), (0, s * 50, 0)); c.box(-6, -5, -11, 12, 10, 13, 'plum').box(-6, -4, -20, 5, 8, 10, 'ame').box(2, -4, -18, 4, 8, 8, 'ame')
        for j in range(3): l = b.part(f'lg{n}{j}', (s * 12, 0, -2 + j * 6), (-24, s * (-70 - j * 22), 0)); l.box(-2, -2, -12, 4, 4, 13, 'plum').part(f'lh{n}{j}', (0, 0, -12), (70, 0, 0)).box(-1.5, -1.5, -13, 3, 3, 14, 'geode')
def i1(S): S.floor(r=9.6); crab(S, (0, .85, 0), (.35, 0, 1), k=1.25)
def i2(S): S.floor(pit(6.6, 2.2), r=9.6); crab(S, (0, -1.0, .4), (.35, .25, 1), (.25, 1, -.2), 1.25, 26); S.crumbs((0, -1, 0), 26, 4.4, .8, seed=17)
def i3(S):
    S.floor(pit(6.6, 3), r=9.6); crab(S, (0, 1.6, .1), (.35, .2, 1), (.3, 1, 0), 1.25, 40); h = S.put((0, -1.9, -.2), (0, 1, 0), (0, 0, -1), 1.45); h.box(-19, -9, -10, 38, 17, 18, 'hide').box(-13, -5, -11, 26, 10, 3, 'dark'); sickles(h, .72, 1.3); S.crumbs((0, -.6, 0), 40, 3.6, 3.6, seed=18)
def i4(S):
    S.floor(pit(6.6, 3), r=9.6, hole=lambda x, z: math.hypot(x, z) < 1.4); p, f = body(S, [(0, 5.2, .4), (0, 3, .1), (0, .6, 0), (0, -3, 0)], 1.9, plain); h = flat_head(S, p + f * .5, (0, .8, .6), (0, .6, -.8), .12, 1.25); crab(S, p + V(0, 2.5, 1.7), (.3, .8, .4), (.5, .3, -.7), .7, 60); S.crumbs(p + V(0, 2.2, 1.4), 40, 3, 2.4, ('ame', 'plum', 'star'), 7, seed=19); S.crumbs((0, -.6, 0), 26, 3.6, 2, seed=20)
def i5(S): S.floor(pit(6.6, 3), r=9.6, hole=lambda x, z: math.hypot(x, z) < 1.4); p, f = body(S, [(0, 4.0, 3.2), (0, 4.4, .8), (0, 2.6, -.4), (0, -3, -.4)], 1.9, plain); flat_head(S, p + f * .5, (0, -.1, 1), (0, 1, 0), 1, 1.25); S.crumbs((0, -.4, 2), 24, 3.4, .5, ('ame', 'plum', 'moon'), 7, seed=21)
def font(n, b=False):
    try: return ImageFont.truetype(f'/usr/share/fonts/truetype/dejavu/DejaVuSans{"-Bold" if b else ""}.ttf', n)
    except OSError: return ImageFont.load_default()
SHEETS = {
 'ray': [('A', 'Crescent Ray: the blade', 'horns first, moon rock above, light below', 34, [(r1a, 'soars; its shadow is the warning', 38, 26, 2.9, (0, 3.6, 0)), (r1b, 'turns on edge and cuts a trench clean across the room', 52, 14, 2.9, (0, 3, .5)), (r1c, 'eclipse: hangs over you, and whatever is under it floats up', 30, 8, 2.9, (0, 3.2, 0))]),
         ('B', 'Crescent Ray: the phases of the moon', 'dark as the sky but for its rim', 34, [(r2a, 'crescent: quick, hard to see', 35, 30, 3.0, (0, 3.6, 0)), (r2b, 'full: wraps up into a boulder, drops, rolls you down', 48, 14, 3.0, (0, 2.6, 0)), (r2c, 'waning: throws slices of light to jump and duck', 58, 14, 2.9, (0, 3.4, 1.5))]),
         ('C', 'Crescent Ray: still half a star', 'closest to our crawlers', 34, [(r3a, 'glides on two arms, three trail behind', 35, 24, 2.9, (0, 3.4, -1)), (r3b, 'lands on its wing tips and stalks you like a bat', 32, 10, 3.0, (0, 2.6, 0)), (r3c, 'sheds star crawlers from its belly', 28, 6, 2.9, (0, 3.4, 0))])],
 'ant': [('A', 'Antlion: sickle jaws', 'the real larva, as long as a dune worm', 0, [(a1a, 'waits at the bottom of a pit; the sand runs down to it', 28, 40, 2.6, (0, -.6, 0)), (a1b, 'leaps from hole to hole; the arch is your way under', 78, 10, 2.5, (0, 3, 0)), (a1c, 'closes its jaws like scissors along the floor', 24, 26, 2.6, (0, 1, 1))]),
         ('B', 'Antlion: four jaws round a gullet', 'more worm than insect', 0, [(a2a, 'comes up under you, all four open', 30, 10, 2.6, (0, 3.6, 0)), (a2b, 'breathes in: sand, rocks and you go round and down', 26, 44, 2.6, (0, -.6, 0)), (a2c, 'coughs up the crystals it has eaten', 48, 10, 2.6, (0, 3.2, 1.6))]),
         ('C', 'Antlion: the hoarder', 'wears the crabs it has eaten; what it wears is its armour', 0, [(a3a, 'lays itself round you: the room gets small', 24, 40, 2.6, (0, .8, 0)), (a3b, 'arches its back and shakes the crystals off at you', 62, 12, 2.6, (0, 3, 0)), (a3c, 'knock the shells off, and there is the soft part', 30, 34, 2.6, (0, .8, -.4))]),
         ('D', 'Antlion: the trapper', 'short, broad, on six legs; walks backwards, hides, throws sand', 0, [(a4a, 'hides under a pit with a star for bait', 24, 36, 2.8, (0, -.6, .4)), (a4b, 'flings sand and rock with its head', 40, 12, 2.8, (0, 3, 1)), (a4c, 'pounces', 38, 8, 2.8, (0, 3, 0))])],
 'intro': [('', 'How it comes in', 'any of the antlions; shown with A', 0, [(i1, '1  an amethyst crab minds its own business', 30, 18, 2.7, (0, 1.4, 0)), (i2, '2  the floor begins to slide', 30, 24, 2.7, (0, .6, 0)), (i3, '3  jaws on both sides of it', 26, 16, 2.7, (0, 1.6, 0)), (i4, '4  crushed, and swallowed whole', 30, 8, 2.4, (0, 4, 0)), (i5, '5  and then it looks at you', 26, 6, 2.6, (0, 2.6, 0))])]}
if __name__ == '__main__':
    W, H = 640, 500; which = sys.argv[1]; pick = sys.argv[2] if len(sys.argv) > 2 else None
    for tag, name, sub, _, vs in SHEETS[which]:
        if pick and tag not in pick: continue
        im = Image.new('RGB', (W * len(vs), H + 84), (20, 22, 34)); d = ImageDraw.Draw(im); most = 0
        for i, (fn, cap, yaw, pitch, sc, c) in enumerate(vs):
            S = Scene(); fn(S); S.m.pack(); t, _ = S.m.paint(0); most = max(most, sum(1 for _ in S.m.cubes()))
            im.paste(S.m.render(t, yaw, pitch, sc * 1.5, (W * 3 // 2, H * 3 // 2), center=tuple(C @ np.array(c, float) * 16), bg=(20, 22, 34)).resize((W, H), Image.LANCZOS), (W * i, 50)); d.text((W * i + 16, H + 52), cap, font=font(18), fill=(200, 210, 225))
        d.text((16, 12), (tag + '   ' if tag else '') + name, font=font(28, 1), fill=(255, 235, 160)); d.text((26 + d.textlength((tag + '   ' if tag else '') + name, font=font(28, 1)), 20), sub, font=font(19), fill=(150, 160, 180)); im.save(f'{which}{tag}.png'); print(which, tag, most, flush=True)
