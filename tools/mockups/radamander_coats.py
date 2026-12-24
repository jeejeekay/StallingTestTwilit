# Four new looks for the Radamander (0.14.0), after what lives in the Toxic Caves. Used by the preview rig. Not part of the mod.
import os, sys, math, numpy as np
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
import modelkit as K, bestiary
hexr = lambda c: np.array([[int(x[i:i+2], 16) for i in (1, 3, 5)] for x in c], float)
R = {
 'camo':   ['#0f1f0d', '#183414', '#24501a', '#357023', '#4a8f2c', '#6bb03c', '#9ccf62'],
 'murk':   ['#070c0b', '#0e1715', '#172521', '#23372f', '#33503f', '#4c6d50', '#7a9468'],
 'steelp': ['#1d2630', '#31404d', '#4c5e6c', '#6f838f', '#97a9b1', '#c0ced1', '#e9f0ee'],
 'stripe': ['#15130f', '#15130f', '#15130f', '#f2b51d', '#f7c63a', '#ffd95e', '#ffe98f'],
 'brainy': ['#5a2438', '#8c3d53', '#bd6474', '#dc8f92', '#eeb5ac', '#f8d3c4', '#fff0e4'],
 'core':   ['#0a6a08', '#149a0c', '#22cc14', '#3df024', '#7dff5a', '#c3ffa6', '#f6fff0'],
 'drumy':  ['#4a3307', '#6f4f0b', '#9a7311', '#c8981b', '#e6b92e', '#f6d459', '#fff0a4'],
 'belly2': ['#3b4a1c', '#586a28', '#7a8c3a', '#a0ae55', '#c0c97a', '#dbe0a2', '#f2f3cf'],
 'glassy': ['#2f5a52', '#417c70', '#5fa594', '#8ccbb8', '#b8e8d8', '#dcf8ee', '#ffffff'],
}
for k, v in R.items(): K.RAMPS[k] = hexr(v)
K.EMISSIVE.add('core')
op = K.paint_face
def pf(w, h, mat, style, face, seed, cracks):
    if mat not in R: return op(w, h, mat, style, face, seed, cracks)
    rng = np.random.default_rng(seed); y, x = np.mgrid[0:h, 0:w].astype(float); N = K.smooth_noise; side = face not in ('top', 'bottom')
    e = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y)); lit = .5 if face == 'top' else -.8 if face == 'bottom' else .7 - 1.4 * y / max(1, h - 1)
    if mat == 'stripe': t = np.where((x + y) % 8 < 4, 1.0, 4.0) + lit * .3; return t
    if mat in ('camo', 'murk'):                                    # blotches in three flat greens, and folds that run down the sides
        n = N(rng, w, h, 5); t = np.full((h, w), 2.9) + lit; t[n > .6] += 1.0; t[n < .38] -= 1.1
        if side and min(w, h) >= 7: t[(x + (seed % 5)) % 6 < 1] -= .7
        if min(w, h) >= 4: t[e == 0] += .4; t[-1, :] -= .9
        return t
    if mat in ('steelp', 'drumy'):
        t = np.full((h, w), 3.2) + lit + (N(rng, w, h, 8) - .5) * .6
        if mat == 'drumy' and side and h >= 9: t[(y % 7) < 1.2] = 1.4; t[((y % 7) >= 1.2) & ((y % 7) < 2.2)] = 5.0
        if min(w, h) >= 5:
            for cx in {1, w - 2} | ({w // 2} if w > 13 else set()):
                for cy in (1, h - 2): t[cy, cx] = 5.8; t[min(h - 1, cy + 1), cx] = 1.2
        if min(w, h) >= 4: t[e == 0] += .8; t[-1, :] -= 1.5
        return t
    if mat == 'brainy':                                            # winding furrows
        n = N(rng, w, h, 6) * 9 + np.sin(x * .9) * .7; f = np.abs(np.sin(n * 1.9)); t = 3.3 + lit + (f - .5) * 1.6; t[f < .2] = 1.2; return t
    if mat == 'core': t = np.full((h, w), 3.4) + (N(rng, w, h, 4) - .5) * 2.4; t[e == 0] -= .8; t[e >= min(w, h) * .3] += 1; return t
    t = np.full((h, w), 3.2) + lit + (N(rng, w, h, 5) - .5) * 1.2; t[e == 0] += .4; return t
K.paint_face = pf
SIDES = ((1, 'l'), (-1, 'r'))
def base(hide, light, belly, teeth='ivory'):
    m = bestiary.radamander(); m.size = (1024, 512); mp = {'slime': hide, 'toxic': light, 'membrane': belly}
    def dye(p):
        for c in p.cubes:
            c['mat'] = mp.get(c['mat'], c['mat'])
            if c['style'] == 'patched': c['style'] = 'plain'
        for q in p.kids: dye(q)
    for p in m.root.kids: dye(p)
    return m, {p.name: p for p in m.root.kids}
def clear(p): p.cubes, p.kids = [], []
def collar(p, z, w, h, d, y=0, mat='steelp'):                      # an iron band right round, with a rib before and behind
    p.box(-w/2, y - h/2, z, w, h, d, mat).box(-w/2 - 1, y - h/2 - 1, z + d/2 - 1.5, w + 2, h + 2, 3, mat)
def a():
    """Reactor: a walking bomb. Iron bands, a glowing core under a cage on its back, a tail like a missile."""
    m, P = base('camo', 'core', 'belly2')
    collar(P['chest'], -6, 23, 17, 7, -1); collar(P['hips'], -7, 21, 16, 6, -1); collar(P['neck'], -7, 18, 13, 4)
    q = P['chest']; q.box(-6, -16, -6, 12, 9, 14, 'core')
    for s in (-1, 1): q.box(s*6 - 1 if s > 0 else -7, -17, -7, 2, 10, 3, 'steelp').box(s*6 - 1 if s > 0 else -7, -17, 5, 2, 10, 3, 'steelp').box(s*6 - 1 if s > 0 else -7, -18, -7, 2, 2, 15, 'steelp')
    q.box(-7, -18, -7, 14, 2, 3, 'steelp').box(-7, -18, 5, 14, 2, 3, 'steelp')
    for s, n in SIDES: q.box(11 if s > 0 else -13, -5, -4, 2, 6, 3, 'stripe')
    h = P['head']; h.box(-9.5, -6.5, -3, 19, 3, 9, 'steelp').box(-4, -8, -2, 8, 2, 6, 'steelp').box(-2, -8.6, -1, 1.4, 1, 1.4, 'core').box(.6, -8.6, -1, 1.4, 1, 1.4, 'stripe')
    f = P['frond']; clear(f); f.box(-1.5, -1.5, -8, 3, 3, 9, 'steelp').box(-1, -1, -17, 2, 2, 10, 'core').box(-1.5, -1.5, -19, 3, 3, 3, 'steelp')
    g = P['gland']; clear(g); g.box(-1.5, -4, -1.5, 3, 3, 3, 'steelp')
    t = P['tail_tip']; clear(t); t.box(-4, -4, -12, 8, 8, 13, 'steelp').box(-3, -3, -18, 6, 6, 7, 'stripe').box(-1.5, -1.5, -22, 3, 3, 5, 'steelp')
    for i in range(4): t.part(f'fin{i}', (0, 0, -3), (0, 0, i*90 + 45)).box(-.8, 3, -5, 1.6, 7, 9, 'camo')
    for n in ('forearm', 'shin'): P[n].box(-4, -4, -3, 8, 8, 5, 'steelp') if n in P else None
    return m
def b():
    """Brain and barrel: heavy in front, nearly black, its brain grown out of its skull, a drum of waste strapped to its back."""
    m, P = base('murk', 'core', 'brainy')
    q = P['chest']; q.box(-12.5, -10, -10, 25, 15, 18, 'murk')
    q.part('drum', (0, -15, 3), (0, 0, 0)).box(-7, -7, -10, 14, 14, 20, 'drumy').part('dr2', rot=(0, 0, 45)).box(-7, -7, -9.8, 14, 14, 19.6, 'drumy').box(-7.4, -7.4, -2, 14.8, 14.8, 4, 'stripe')
    q.box(-3, -20, 11, 6, 6, 3, 'core').box(-13.2, -9, -2, 26.4, 3, 3, 'steelp').box(-13.2, -20, -2, 2, 12, 3, 'steelp').box(11.2, -20, -2, 2, 12, 3, 'steelp').box(-9, -23, -2, 18, 2, 3, 'steelp')
    q.box(-6, 5, -12, 3, 7, 3, 'core').box(4, 5, -4, 2, 4, 2, 'core')
    h = P['head']; h.box(-7.5, -12, -8, 15, 8, 14, 'brainy').box(-5.5, -14, -6, 11, 3, 10, 'brainy').box(-.6, -14.6, -7, 1.2, 9, 13, 'murk').box(-8.6, -7, -9, 17.2, 3, 16, 'murk')
    j = P['jaw']; j.box(-11, -2, -16, 22, 5, 19, 'murk')
    for s in (-1, 1):
        for i in range(4): j.box(s*(8.6 - i*.4) - 1, -5.4 + (i % 2), -15 + i*4, 2, 4, 2, 'ivory')
    f = P['frond']; clear(f); f.box(-1.5, -1.5, -10, 3, 3, 11, 'murk').box(-1, -1, -15, 2, 2, 6, 'brainy')
    g = P['gland']; clear(g); g.box(-2, -3, -2, 4, 4, 4, 'brainy')
    for n in ('arm', 'forearm'):
        P[n].box(-6, -6, -6, 12, 12, 12, 'murk')
    return m
def c():
    """Fuel rods: lean and long, every rib of its back a rod in a clamp. They rise one after another; that is its clock."""
    m, P = base('camo', 'core', 'core')
    for n in ('chest', 'hips', 'spine'):
        for c in P[n].cubes:
            if c['mat'] == 'core' and n != 'x': c['mat'] = 'belly2'
    g = P['gland']; clear(g); g.box(-2.5, -4, -2.5, 5, 6, 5, 'steelp').box(-1.5, -16, -1.5, 3, 13, 3, 'core').box(-2, -18, -2, 4, 3, 4, 'steelp')
    h = P['head']; h.box(-8.5, -5.5, -17.6, 17, 4, 9, 'steelp').box(-9.6, -3, -17, 19.2, 2.4, 12, 'steelp').box(-5, -6.4, -16, 10, 1.4, 6, 'stripe')
    P['jaw'].box(-9, -2.4, -20.6, 18, 5, 8, 'steelp')
    f = P['frond']; clear(f); f.box(-.7, -3, -15, 1.4, 6, 16, 'core').box(-1.2, -1, -17, 2.4, 2, 18, 'camo')
    t = P['tail_tip']; clear(t); t.box(-3, -4, -14, 6, 8, 15, 'camo').box(-.8, -9, -22, 1.6, 16, 21, 'core').box(-1.4, -10, -20, 2.8, 2, 18, 'steelp')
    for n in ('arm', 'thigh'): P[n].box(-5, -5, -3, 10, 10, 4, 'steelp') if n in P else None
    return m
def d():
    """In a jar: its brain in a glass on its head, tubes from there into the core on its rump. The front end thinks, the back end burns."""
    m, P = base('murk', 'core', 'belly2')
    h = P['head']; h.box(-8.5, -8, -8, 17, 3, 15, 'steelp').box(-5.5, -15, -5, 11, 8, 10, 'brainy').box(-.6, -15.6, -5.4, 1.2, 8, 11, 'core')
    for sx in (-7.5, 6.5):
        for sz in (-7, 5): h.box(sx, -18, sz, 1, 11, 1, 'glassy')
    h.box(-7.5, -19, -7, 15, 1.4, 13, 'glassy').box(-4, -20.4, -4, 8, 2, 7, 'steelp')
    n = P['neck']; n.box(-7, -10, -9, 3, 5, 13, 'steelp').box(4, -10, -9, 3, 5, 13, 'steelp')
    for nm in ('chest', 'spine'):
        p = P[nm]; L = 25 if nm == 'chest' else 11
        for s in (-1, 1): p.box(s*5.5 - 1.5, -11, -L/2, 3, 3, L, 'core' if s > 0 else 'steelp')
    q = P['hips']; q.box(-8, -15, -8, 16, 9, 15, 'core').box(-9, -10, -9, 18, 4, 17, 'steelp').box(-9, -17, -2, 18, 3, 4, 'steelp').box(-9.6, -15, -2, 2, 7, 4, 'stripe').box(7.6, -15, -2, 2, 7, 4, 'stripe')
    g = P['gland']; clear(g); g.box(-1, -1, -1, 2, 2, 2, 'steelp')
    f = P['frond']; clear(f); f.box(-1.5, -1.5, -11, 3, 3, 12, 'murk').box(-1, -1, -18, 2, 2, 8, 'core')
    return m
