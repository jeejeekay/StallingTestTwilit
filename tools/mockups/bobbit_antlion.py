# The antlion with what a bobbit worm has: a hide that shimmers through every colour, a row of white lights, five feelers. python3 bobbit_antlion.py. Not part of the mod.
import os, sys, math, colorsys, numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import moon_beasts as B
from moon_beasts import K, Scene, V, unit, S2, C, font, pit
from PIL import Image, ImageDraw
N = 24
def ramp(h, s, vs, white=0): return np.array([[255 * c for c in colorsys.hsv_to_rgb(h % 1, max(0, s * (1 - white * i / 6)), v)] for i, v in enumerate(vs)])
for i in range(N):
    h = i / N; K.RAMPS[f'sh{i}'] = ramp(h, .62, (.10, .17, .27, .40, .56, .74, .93), .45); K.RAMPS[f'rb{i}'] = ramp(h, .95, (.7, .85, 1, 1, 1, 1, 1), .75); K.EMISSIVE.add(f'rb{i}'); K.SHINE[f'rb{i}'] = .6
K.RAMPS['spot'] = B.hexr(['#a9b8d8', '#c8d4ec', '#e2eafa', '#f2f6ff', '#fbfdff', '#ffffff', '#ffffff']); K.EMISSIVE.add('spot'); K.SHINE['spot'] = .5
op = K.paint_face
def pf(w, h, mat, style, face, seed, cracks):
    if not mat.startswith('sh') or not mat[2:].isdigit(): return op(w, h, mat, style, face, seed, cracks)
    rng = np.random.default_rng(seed); y, x = np.mgrid[0:h, 0:w].astype(float); side = face not in ('top', 'bottom')      # rings, finely drawn, and a wet light along them
    t = np.full((h, w), 2.4) + (1.1 if face == 'top' else -.8 if face == 'bottom' else .9 - 2.0 * y / max(1, h - 1)); a = (x if w >= h else y) if not side else x; t += np.where((a % 4) < 1, -.8, 0) + (K.smooth_noise(rng, w, h, 7) - .5) * 1.2
    if face == 'top': t += 1.6 * np.exp(-((y - h * .4) / max(1.5, h * .14)) ** 2)
    e = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y)); t[e == 0] -= .5; return t
K.paint_face = pf
def seg(phase, lit, spin=0):
    """phase = where the shimmer is just now; lit = the lights run through the colours instead of being white"""
    def f(q, w, i, k):
        m = f'sh{int((i * 1.25 + phase) % N)}'; m2 = f'sh{int((i * 1.25 + phase + 3) % N)}'; w2 = int(w * .94); hh = int(w * .72)
        q.box(-w2 / 2, -hh * .55, -9, w2, hh, 18, m).box(-w2 / 2 + 3, -hh * .55 - 3, -8, w2 - 6, 4, 15, m2).box(-w2 / 2 + 2, hh * .42, -8, w2 - 4, 3, 15, 'jaw')
        for s, n in S2:
            q.part(f'l{n}', (s * (w2 / 2 + .4), -hh * .12, 0)).box(-1.4, -2.6, -2.6, 2.8, 5.2, 5.2, f'rb{int((i * 2 + spin) % N)}' if lit else 'spot')
            for j in (-1, 1): q.part(f'b{n}{j}', (s * (w2 / 2), hh * .3, j * 4), (0, s * 62, s * 26)).box(-1, -1, -9, 2, 2, 10, 'ivory')
    return f
def head(S, p, f, u, open_, phase=0, lit=False, spin=0, k=1.15):
    h = S.put(p, f, u, k); a, b = f'sh{int(phase % N)}', f'sh{int((phase + 3) % N)}'
    h.box(-18, -8, -15, 36, 16, 24, a).box(-15, -12, -11, 30, 6, 19, b).box(-11, 7, -13, 22, 3, 17, 'jaw').box(-12, -3, -16, 24, 8, 3, 'dark')
    for i in range(5): t = h.part(f'fe{i}', ((i - 2) * 6, -10, -9), (-46 + abs(i - 2) * 8, (2 - i) * 20, 0)); t.box(-1.2, -1.2, -12, 2.4, 2.4, 13, f'sh{int((phase + i * 2) % N)}').part(f'fg{i}', (0, 0, -11), (18, 0, 0)).box(-1, -1, -11, 2, 2, 12, 'ivory')
    for s, n in S2:
        for j in range(3): h.part(f'ey{n}{j}', (s * 18.4, -4 + j * 4, -8 + j * 5)).box(-1.4, -1.8, -1.8, 2.8, 3.6, 3.6, f'rb{int((j * 3 + spin) % N)}' if lit else 'spot')
    B.sickles(h, open_, 1.05); return h
def orb(S, p, r, trail=None):
    for a in ((0, 0), (45, 20), (20, 45)): S.put(p, (math.sin(math.radians(a[0])), math.sin(math.radians(a[1])), 1), (0, 1, .2)).box(-r * 8, -r * 8, -r * 8, r * 16, r * 16, r * 16, 'spot' if a[0] else 'moonlit')
    if trail is not None:
        for i in range(9): s = max(2, (r * 11) * (1 - i / 9)); S.put(V(*p) + V(*trail) * (.5 + i * .5), trail, (0, 1, .1)).box(-s / 2, -s / 2, -5, s, s, 9, 'moonlit' if i % 2 else 'tide')
def man(S, p, f, swing=0, tip=0):
    b = S.put(p, f, (0, 1, 0) if not tip else (0, .5, -.6)); b.box(-4, -12, -2, 8, 12, 4, 'azure').box(-4, -20, -4, 8, 8, 8, 'paw').box(-4, 0, -2, 4, 12, 4, 'night').box(0, 0, -2, 4, 12, 4, 'night')
    b.part('al', (-6, -10, 0), (-20 + tip * 60, 0, 0)).box(-2, -2, -2, 4, 12, 4, 'azure'); a = b.part('ar', (6, -10, 0), (-80 - swing, 0, 0)); a.box(-2, -2, -2, 4, 12, 4, 'azure'); a.part('sw', (0, 9, -1), (0, 0, 0)).box(-.7, -1, -17, 1.4, 2, 18, 'diamond')
def s1(S): S.floor(pit(), r=9.6, hole=lambda x, z: math.hypot(x, z) < 1.5); p, f = B.body(S, [(0, .2, .9), (0, -1.6, 0), (0, -3.4, -.7), (0, -5.4, -1)], 1.8, seg(2, False)); head(S, p + f * .5, (0, .62, .78), (0, .78, -.62), 1, 2)
def s2(S): S.floor(r=9.6, hole=lambda x, z: math.hypot(x, z + 5) < 1.7); p, f = B.body(S, [(1.6, 4.6, 2.8), (.6, 5.6, .2), (-1.6, 4.4, -2.8), (-1, 1.6, -4.6), (0, -1.8, -5)], 1.8, seg(0, True)); head(S, p + f * .5, (.2, -.35, .9), (0, 1, .3), .95, 0, True); man(S, (2.6, .75, 7.4), (-.1, 0, -1))
def s3(S): S.floor(r=9.6, hole=lambda x, z: math.hypot(x, z + 4) < 1.7); p, f = B.body(S, [(-6, 1.6, 3.4), (-2.6, 1.2, 4.4), (1.4, 1.2, 2.8), (2.4, 1.6, -.8), (.8, 1.4, -3.4), (0, -1.6, -4.2)], 1.8, seg(8, True, 6)); head(S, p + f * .5, (-.95, .1, -.3), (0, 1, 0), .2, 8, True, 6); man(S, (-3.4, 3.8, 7), (.3, 0, -1), tip=1); S.crumbs((-2, .1, 5.4), 14, 1.6, 1, seed=3)
def s4(S): S.floor(r=9.6, hole=lambda x, z: math.hypot(x, z + 5) < 1.7); p, f = B.body(S, [(0, 4.2, -.4), (0, 4.6, -2.6), (0, 2.4, -4.8), (0, -1.6, -5)], 1.8, seg(14, True, 12)); head(S, p + f * .5, (0, -.12, 1), (0, 1, 0), .8, 14, True, 12); orb(S, (0, 2.5, 4), .8, (0, .25, -1)); man(S, (0, .75, 7.6), (0, 0, -1), 40)
def s5(S): S.floor(r=9.6, hole=lambda x, z: math.hypot(x, z + 5) < 1.7); p, f = B.body(S, [(-.6, 3.4, .4), (-1.4, 4.4, -2), (-.6, 2.6, -4.6), (0, -1.6, -5)], 1.8, seg(20, False)); head(S, p + f * .5, (.5, -.05, .9), (-.35, 1, 0), .1, 20); orb(S, (1.7, 2.9, 3.6), .8, (-.7, 0, -.7)); man(S, (.4, .75, 8), (0, 0, -1))
def s6(S): S.floor(r=9.6, hole=lambda x, z: math.hypot(x, z + 5) < 1.7); p, f = B.body(S, [(1.4, 1.1, 5), (.4, 1.3, 2.4), (-1.6, 1.5, -.4), (-1, 2, -3.2), (0, -1.6, -5)], 1.8, seg(5, False)); head(S, p + f * .5, (.5, -.12, .85), (.25, 1, 0), .8, 5); S.crumbs((2, .6, 6.6), 26, 2, 2.4, ('spot', 'moonlit', 'tide'), 5, seed=5); man(S, (4.4, .75, 4.6), (-1, 0, -.1), 60)
ALL = [(s1, '1  lies in its pit: five feelers, jaws open, lights white', 28, 34, 2.7, (0, -.2, 0)), (s2, '2  about to strike: the lights run through the rainbow', 52, 12, 2.6, (0, 2.9, 1)), (s3, '3  come close and it throws you off, every time', 24, 20, 2.6, (-1, 1.8, 1)),
       (s4, '4  so shoot it; and send its moon orb back', 62, 10, 2.6, (0, 2.8, 1.4)), (s5, '5  after the first time it has learned, and returns it once', 58, 12, 2.6, (0, 2.6, 1.6)), (s6, '6  send it back again: down it goes, now get in there', 32, 24, 2.6, (.6, 1.2, 1.6))]
if __name__ == '__main__':
    W, H = 640, 500; im = Image.new('RGB', (W * 3, 50 + (H + 34) * 2), (20, 22, 34)); d = ImageDraw.Draw(im); d.text((16, 10), 'Antlion with a bobbit worm in it', font=font(28, 1), fill=(255, 235, 160))
    for n, (fn, cap, yaw, pitch, sc, c) in enumerate(ALL):
        S = Scene(); fn(S); S.m.pack(); t, _ = S.m.paint(0); a = S.m.render(t, yaw, pitch, sc * 1.5, (W * 3 // 2, H * 3 // 2), center=tuple(C @ np.array(c, float) * 16), bg=(20, 22, 34)).resize((W, H), Image.LANCZOS)
        x, y = n % 3 * W, 50 + n // 3 * (H + 34); im.paste(a, (x, y)); d.text((x + 14, y + H + 4), cap, font=font(18), fill=(200, 210, 225)); print(n, sum(1 for _ in S.m.cubes()), flush=True)
    im.save('antlion-bobbit.png')
