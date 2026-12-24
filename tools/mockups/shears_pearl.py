# The antlion as chosen: the Shears head on Pearl's body. python3 shears_pearl.py. Not part of the mod.
import sys, os, math, numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import antlion_a_five as F
from antlion_a_five import *
def head(S, p, f, u, o, ph=0, lit=False, spin=0, k=1.1):
    kd = 'ir' if lit else 'pe'; h = S.put(p, f, u, k); a, b = m(kd, ph - 2), m(kd, ph); h.box(-18, -6, -12, 36, 12, 24, a).box(-16, -9, -10, 32, 5, 20, b).part('br', (0, -7, -10), (16, 0, 0)).box(-12, -1, -9, 24, 4, 11, b)
    gape(h, -12, 16, 8, o, 5, 4); palps(h, -13, 4, 5, o, 'glass'); eyes(h, 18.4, -1, -5, 2, lit, spin); feelers(h, -7, -8, 6, 7, (b, 'glass', 'glass'), -38)
    for s, n in S2: jaw(h, s, n, (s * 13, -1.6 * s, -11), 4 + 50 * o, ((-6, 15, 13, 4, ((.3, 4), (.6, 4), (.9, 4))), (10, 15, 15, 3.6, ((.2, 5), (.5, 5), (.8, 5))), (15, 14, 12, 3.2, ((.2, 5), (.5, 4.4), (.8, 4))), (18, 11, 8, 2.8, ((.3, 3.6), (.7, 3)))), tip=11, mat='coal', edge=m('ir', ph + 3) if lit else m('pe', ph + 3))
def near_(o, lit): return neck('pe', 'slim', head, o, lit, 15, 6)
def mixed(ph, n, spin): return lambda q, w, i, k: seg('ir' if i < n else 'pe', 'slim', ph, i <= n, spin, 2.6)(q, w, i, k)
def s4(S): S.floor(r=9.6, hole=hole(0, -6)); p, d = B.body(S, [(.6, 1.0, 1.4), (-.8, 1.1, -1), (.9, 1.2, -3.4), (.3, 1, -5), (0, -2, -6.2)], 1.8, mixed(13, 9, 4), STEP); head(S, p + d * .4, (.05, 0, 1), (0, 1, 0), .75, 13, True, 4); man(S, (1, 3.0, 5.4), (0, 0, -1), 20)
def s5(S): S.floor(r=9.6, hole=hole(0, -5)); p, d = B.body(S, [(.4, 3.6, -.6), (0, 4.8, -2.6), (-.4, 2.6, -4.8), (0, -2, -5)], 1.8, mixed(13, 3, 8), STEP); head(S, p + d * .4, (0, -.08, 1), (0, 1, 0), .16, 13, True, 8); orb(S, p + V(0, -.45, 4.6), .9); man(S, (.6, .75, 7.9), (0, 0, -1), 40)
def s6(S):
    S.floor(r=9.6, hole=lambda x, z: math.hypot(x, z - 6.6) < 1.7 or math.hypot(x, z + 6.6) < 1.7); p, d = B.body(S, [(0, 3.2, 5.4), (0, 5.6, 2.8), (0, 6.2, -.4), (0, 4, -4.6), (0, -2, -6.8)], 1.8, mixed(13, 5, 4), STEP); head(S, p + d * .4, (0, -.75, .65), (0, .65, .75), .8, 13, True, 4); man(S, (2.4, .75, 3), (-.2, 0, 1), 20)
V6 = [(near_(1, False), 'calm: pearl, lights white', 24, 30, 4.7, near), (near_(0, True), 'about to strike: colour from the head down', 40, 20, 5.6, near), (near_(.5, False), 'blades lie one over the other', 12, 52, 5.2, (0, 2.0, 1.4)), (s4, 'the gate: along the floor, jump it', 42, 24, 3.0, (0, 1.2, .6)), (s5, 'the moon orb', 60, 12, 3.0, (0, 2.9, 1.6)), (s6, 'from hole to hole', 72, 8, 2.6, (0, 3.1, 1))]
if __name__ == '__main__':
    im = Image.new('RGB', (W * 3, 50 + (H + 34) * 2), (20, 22, 34)); d = ImageDraw.Draw(im); d.text((16, 10), 'Shears head, Pearl body', font=font(28, 1), fill=(255, 235, 160))
    for i, (fn, cap, yaw, pitch, sc, c) in enumerate(V6):
        S = Scene(); fn(S); S.m.pack(); t, _ = S.m.paint(0); a = S.m.render(t, yaw, pitch, sc * 1.5, (W * 3 // 2, H * 3 // 2), center=tuple(C @ np.array(c, float) * 16), bg=(20, 22, 34)).resize((W, H), Image.LANCZOS); x, y = i % 3 * W, 50 + i // 3 * (H + 34); im.paste(a, (x, y)); d.text((x + 14, y + H + 4), cap, font=font(18), fill=(200, 210, 225))
    im.save('/tmp/mk/antlion-shears-pearl.png')
