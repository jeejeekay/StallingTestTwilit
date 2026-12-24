# Antlion B with the bobbit worm in it: a plain body, few boxes, and all the detail in the mouth. python3 bobbit_antlion_b.py. Not part of the mod.
import os, sys, math, numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bobbit_antlion as A
from bobbit_antlion import B, K, Scene, V, unit, S2, C, font, pit, N, orb, man
from PIL import Image, ImageDraw
K.RAMPS['gullet'] = B.hexr(['#2a0c1c', '#4e1830', '#7c2a48', '#ac4664', '#d26e84', '#eaa0a8', '#fbd8d6'])
STEP = 1.75
def seg(phase, lit, spin=0):
    """one round piece, a light on either side. That is all"""
    def f(q, w, i, k):
        w = int(w * .86); m = f'sh{int((i * 2.2 + phase) % N)}'; L = int(STEP * 16) + 7
        q.box(-w / 2, -w * .36, -L / 2, w, int(w * .72), L, m).box(-w * .36, -w / 2, -L / 2 + 1, int(w * .72), w, L - 2, m)
        for s, n in S2: q.part(f'l{n}', (s * w / 2, 0, 0)).box(-1, -3, -3, 2, 6, 6, f'rb{int((i * 3 + spin) % N)}' if lit else 'spot')
    return f
def mouth(S, p, f, u, open_, phase=0, lit=False, spin=0, out=0.0, k=1.0):
    """open_ = 0 shut like a bud, 1 = wide; out = how far the second pair of jaws has shot out of the gullet"""
    h = S.put(p, f, u, k); a, b = f'sh{int(phase % N)}', f'sh{int((phase + 4) % N)}'
    h.box(-15, -11, -8, 30, 22, 18, a).box(-11, -15, -7, 22, 30, 16, a).box(-12, -8, -10, 24, 16, 3, b).box(-8, -12, -10, 16, 24, 3, b)      # a round head and a lip round the mouth
    h.box(-9, -6, -10.6, 18, 12, 2, 'gullet').box(-6, -9, -10.6, 12, 18, 2, 'gullet').box(-5, -5, -11, 10, 10, 2, 'dark')
    for i in range(8):                                          # two rings of teeth, the inner one turned against the outer
        q = h.part(f'ra{i}', rot=(0, 0, i * 45 + 22)).part(f'rb{i}', (0, -8.4, -10), (-(18 - 40 * open_), 0, 0)); q.box(-1.2, 0, -5, 2.4, 2, 6, 'ivory')
        if i % 2: h.part(f'rc{i}', rot=(0, 0, i * 45)).part(f'rd{i}', (0, -5.6, -11), (-10, 0, 0)).box(-1, 0, -3.4, 2, 1.6, 4, 'ivory')
    for i in range(4):                                          # four jaws: a hinge, an upper and a lower piece, a hook; each toothed along its inner edge, with a web at its root
        o = h.part(f'jr{i}', rot=(0, 0, 45 + i * 90)); q = o.part(f'j{i}', (0, -13, -7), (-(66 * open_ - 12), 0, 0)); long_ = 1.18 if i in (0, 3) else 1.0      # the lower two are longer
        q.box(-5, -4, -4, 10, 8, 8, b); L = int(15 * long_); q.box(-4, -3, -4 - L, 8, 6, L, 'jaw').box(-5, -4.4, -4 - L * .8, 10, 3, int(L * .7), a)
        for t in range(3): q.part(f't{i}{t}', (0, 2.6, -7 - t * 4.6), (52, 0, 0)).box(-1.1, -1.1, -5 + t * .5, 2.2, 2.2, 6, 'ivory')
        q.part(f'wb{i}', (0, 2, -5), (28 * open_, 0, 0)).box(-7, 0, -6, 14, 1, 8, 'gullet')
        q = q.part(f'k{i}', (0, 0, -4 - L), (30 + 26 * open_, 0, 0)); L = int(14 * long_); q.box(-3, -2.4, -L, 6, 5, L + 1, 'jaw')
        for t in range(2): q.part(f'u{i}{t}', (0, 2, -4 - t * 5), (52, 0, 0)).box(-.9, -.9, -4.4, 1.8, 1.8, 5, 'ivory')
        q = q.part(f'h{i}', (0, 0, -L), (34 + 14 * open_, 0, 0)); q.box(-2, -1.8, -8, 4, 3.6, 9, 'jaw').part(f'hh{i}', (0, 0, -8), (26, 0, 0)).box(-1.2, -1.2, -7, 2.4, 2.4, 8, 'ivory')
    if out > 0:                                                 # the bobbit worm's trick: a second mouth inside the first
        L = int(26 * out); t = h.part('ph', (0, 0, -10)); t.box(-5, -5, -L, 10, 10, L, 'gullet').box(-6, -6, -L * .55, 12, 12, 3, 'gullet').box(-6, -6, -L - 1, 12, 12, 4, 'gullet')
        for s, n in S2:
            q = t.part(f'px{n}', (s * 4, 0, -L), (0, s * -(20 + 34 * (1 - out * .4)), 0)); q.box(-2, -3, -9, 4, 6, 10, 'dark').part(f'py{n}', (0, 0, -9), (0, s * 40, 0)).box(-1.5, -2.4, -8, 3, 5, 9, 'dark').part(f'pz{n}', (0, 0, -8), (0, s * 34, 0)).box(-1, -1.6, -6, 2, 3.2, 7, 'ivory')
    for i in range(5):
        g = h.part(f'fe{i}', ((i - 2) * 5, -14 + abs(i - 2) * 1.5, 0), (-52, (2 - i) * 24, 0)); g.box(-1, -1, -12, 2, 2, 13, b).part(f'ff{i}', (0, 0, -12), (26, 0, 0)).box(-.8, -.8, -11, 1.6, 1.6, 12, 'ivory')
    for s, n in S2:
        for j in range(2): h.part(f'ey{n}{j}', (s * 15, -3 + j * 6, 2)).box(-1, -1.8, -1.8, 2, 3.6, 3.6, f'rb{int((j * 4 + spin) % N)}' if lit else 'spot')
    return h
def worm(S, pts, wide, sg): return B.body(S, pts, wide, sg, STEP)
def near(open_, out, lit): 
    def f(S): p, d = worm(S, [(0, 2, 0), (0, 2.1, -2), (.5, 1.6, -4), (1, .6, -6)], 1.8, seg(3, lit, 5)); mouth(S, p + d * .3, (0, 0, 1), (0, 1, 0), open_, 3, lit, 5, out)
    return f
H5 = lambda x, z: math.hypot(x, z + 5) < 1.8
def s2(S): S.floor(r=9.6, hole=H5); p, d = worm(S, [(1.2, 4.6, 2.2), (.4, 5.6, -.4), (-1.4, 4.4, -3), (-.8, 1.4, -4.8), (0, -2, -5)], 1.9, seg(0, True)); mouth(S, p + d * .3, (.15, -.4, .9), (0, 1, .4), .85, 0, True); man(S, (2.2, .75, 7), (-.1, 0, -1))
def s3(S): S.floor(r=9.6, hole=lambda x, z: math.hypot(x, z + 4) < 1.8); p, d = worm(S, [(-5.4, 1.7, 3.4), (-2.6, 1.3, 4.4), (1.4, 1.3, 2.8), (2.4, 1.6, -.8), (.8, 1.4, -3.4), (0, -1.8, -4.2)], 1.9, seg(8, True, 6)); mouth(S, p + d * .3, (-.95, .15, -.3), (0, 1, 0), .1, 8, True, 6); man(S, (-3.2, 3.9, 7), (.3, 0, -1), tip=1); S.crumbs((-2, .1, 5.4), 14, 1.6, 1, seed=3)
def s4(S): S.floor(r=9.6, hole=H5); p, d = worm(S, [(0, 4, -.8), (0, 4.5, -2.8), (0, 2.4, -4.9), (0, -1.8, -5)], 1.9, seg(14, True, 12)); mouth(S, p + d * .3, (0, -.12, 1), (0, 1, 0), 1, 14, True, 12); orb(S, (0, 2.5, 4), .8, (0, .25, -1)); man(S, (0, .75, 7.6), (0, 0, -1), 40)
ALL = [(near(0, 0, False), '1  shut: a bud of four jaws', 34, 14, 7.4, (0, 2, 1.4)), (near(1, 0, True), '2  open: teeth in two rings, a web at the root of each jaw', 26, 6, 6.2, (0, 2, 1.2)), (near(.8, 1, True), '3  and a second pair shoots out of the gullet', 48, 12, 6.0, (0, 2, 1.8)),
       (s2, '4  about to strike: the lights run through the rainbow', 52, 12, 2.6, (0, 2.9, 1)), (s3, '5  too close: it throws you off', 24, 20, 2.6, (-1, 1.8, 1)), (s4, '6  the moon orb rally', 62, 10, 2.6, (0, 2.8, 1.4))]
if __name__ == '__main__':
    W, H = 640, 500; im = Image.new('RGB', (W * 3, 50 + (H + 34) * 2), (20, 22, 34)); d = ImageDraw.Draw(im); d.text((16, 10), 'Antlion B with a bobbit worm in it: plain body, busy mouth', font=font(28, 1), fill=(255, 235, 160))
    for n, (fn, cap, yaw, pitch, sc, c) in enumerate(ALL):
        S = Scene(); fn(S); S.m.pack(); t, _ = S.m.paint(0); a = S.m.render(t, yaw, pitch, sc * 1.5, (W * 3 // 2, H * 3 // 2), center=tuple(C @ np.array(c, float) * 16), bg=(20, 22, 34)).resize((W, H), Image.LANCZOS)
        x, y = n % 3 * W, 50 + n // 3 * (H + 34); im.paste(a, (x, y)); d.text((x + 14, y + H + 4), cap, font=font(18), fill=(200, 210, 225)); print(n, sum(1 for _ in S.m.cubes()), flush=True)
    im.save('antlion-b-bobbit.png')
