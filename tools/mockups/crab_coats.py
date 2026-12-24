# Five coats for the hermit crab (0.11.0). Used by the preview rig: crab_coats.a ... crab_coats.e. Not part of the mod.
import os, sys, math, numpy as np
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
import modelkit as K, bestiary
hexr = lambda c: np.array([[int(x[i:i+2], 16) for i in (1, 3, 5)] for x in c], float)
R = {
 'coco':   ['#0f1230', '#1b2150', '#2b3676', '#41529c', '#6277bd', '#93a8da', '#ccd8f0'],
 'cocoj':  ['#4a1410', '#7a2416', '#ab3c1c', '#d75f27', '#f0883f', '#fbb56a', '#ffe0ad'],
 'calico': ['#6b1720', '#9c2a2a', '#c8553c', '#e6b48c', '#f3d9b4', '#fbeed3', '#fffaec'],
 'relic':  ['#1f1a14', '#383022', '#564a32', '#756747', '#958762', '#b8ab86', '#dcd2b2'],
 'algae':  ['#16281a', '#234127', '#365f34', '#4f8043', '#74a45a', '#a2c67e', '#d2e6b0'],
 'halloo': ['#0d0b14', '#191624', '#2a2438', '#3f3752', '#5b5070', '#847796', '#b9aec6'],
 'hallob': ['#6b2106', '#9b3a08', '#cd5c0c', '#f08218', '#ffa93a', '#ffce74', '#ffecbe'],
 'hallop': ['#2a1040', '#431c63', '#612c88', '#8443ad', '#a965cc', '#cb95e4', '#ecccf7'],
 'reef':   ['#062b33', '#0b4750', '#136b72', '#1f9290', '#4ab8ac', '#93dccb', '#e9fbf1'],
}
for k, v in R.items(): K.RAMPS[k] = hexr(v)
op = K.paint_face
def pf(w, h, mat, style, face, seed, cracks):
    if mat not in R: return op(w, h, mat, style, face, seed, cracks)
    rng = np.random.default_rng(seed); y, x = np.mgrid[0:h, 0:w].astype(float); N = K.smooth_noise
    base = {'calico': 4.7, 'cocoj': 3.4, 'hallob': 3.5, 'hallop': 3.0, 'algae': 3.0, 'reef': 2.4, 'coco': 2.4, 'relic': 3.0, 'halloo': 2.2}[mat]
    t = np.full((h, w), base) + (N(rng, w, h, 7) - .5) * 1.6; side = face not in ('top', 'bottom')
    if face == 'top': t += .5
    if face == 'bottom': t -= .9
    if side: t += (.9 - 1.8 * y / max(1, h - 1))                                   # lit from above
    if mat == 'calico':                                                            # cream, blotched with red that runs together
        n = N(rng, w, h, 4) + .35 * N(rng, w, h, 2); t[n > .78] = 1.6; t[n > .9] = .8; t[(n > .72) & (n <= .78)] = 2.4
    elif mat == 'coco':                                                            # dark blue, with short paler strokes all one way
        s = np.sin((x + y * .5) * .8 + N(rng, w, h, 5) * 7); t += np.where(s > .7, 1.2, 0); n = N(rng, w, h, 6); t[n > .74] += .9
    elif mat == 'relic':                                                           # worn: growth lines, chips, barnacles
        s = (y + N(rng, w, h, 8) * 6) % 5; t[s < 1] -= .9; t[(s >= 1) & (s < 2)] += .5
        if min(w, h) >= 8:
            for _ in range(max(1, w * h // 200)): cx, cy = rng.random() * w, rng.random() * h; d = np.hypot(x + .5 - cx, y + .5 - cy); t[d < 2.1] = 5.6; t[d < 1.0] = .6
    elif mat == 'reef':                                                            # a net of pale lines over sea green
        n = N(rng, w, h, 9); e = np.abs(np.sin(n * 7.5)); t[e < .24] = 4.6; t[(e >= .24) & (e < .42)] = 3.4
    elif mat in ('hallob', 'cocoj'): t += np.where((y if h > w else x) % 6 < 1.4, -.9, 0)
    e = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y))
    if min(w, h) >= 4: t[e == 0] += .55 if side else .3; t[-1, :] -= .9
    return t
K.paint_face = pf
def coat(body, joint, claw, tip='ivory', back=None):
    m = bestiary.wreckhermit()
    def dye(p, c):
        for k in p.cubes:
            if k['mat'] == 'chitin': k['mat'] = c
            elif k['mat'] == 'ivory': k['mat'] = tip
        for q in p.kids: dye(q, c)
    for p in m.root.kids:
        n = p.name; dye(p, claw if n.startswith(('claw', 'finger')) else joint if n in ('wrist', 'tibia', 'stalk', 'palp', 'feeler') else back if back and n == 'carapace' else body)
    return m
def a(): return coat('coco', 'cocoj', 'coco', 'ivory')
def b(): return coat('calico', 'calico', 'calico', 'ivory')
def c(): return coat('relic', 'relic', 'relic', 'ivory', 'algae')
def d(): return coat('hallob', 'hallob', 'hallop', 'ivory', 'halloo')
def e(): return coat('reef', 'reef', 'reef', 'cocoj')
# ---- the old one again: no green, a claw of steel to hide behind, and flesh that looks like flesh
R.update({k: v for k, v in {
 'oldred':  ['#24100c', '#451b13', '#6e2c1c', '#96462a', '#b96a42', '#d39a6c', '#edcfa2'],
 'oldwine': ['#1a0b10', '#33131c', '#54202a', '#77343a', '#9a5450', '#bd8474', '#e2bda4'],
 'oldsand': ['#231811', '#42301f', '#665035', '#8c7250', '#ae9470', '#cdb794', '#ebddc0'],
 'steel':   ['#14171c', '#272c34', '#3f4751', '#5d6772', '#828d97', '#adb6bd', '#e2e7ea'],
 'blued':   ['#0e131d', '#1b2536', '#2d3c54', '#455875', '#657a96', '#92a5ba', '#cfdae4'],
 'rusted':  ['#1c1613', '#352b26', '#54473f', '#74675d', '#938880', '#b6aea6', '#dedad4'],
 'flesh':   ['#3c1420', '#6a2634', '#974048', '#be6460', '#dc8f82', '#f0bcaa', '#fde5d8'],
 'fleshv':  ['#2a1630', '#4c2a50', '#74456f', '#9c658b', '#c08ca6', '#dcb8c4', '#f6e4e6'],
 'greystone': ['#1c1a19', '#33302e', '#4e4a46', '#6d6862', '#8e8981', '#b1aca3', '#d9d5cc']}.items()})
for k in ('oldred', 'oldwine', 'oldsand', 'steel', 'blued', 'rusted', 'flesh', 'fleshv', 'greystone'): K.RAMPS[k] = hexr(R[k])
def pf2(w, h, mat, style, face, seed, cracks):
    if mat not in ('oldred', 'oldwine', 'oldsand', 'steel', 'blued', 'rusted', 'flesh', 'fleshv', 'greystone'): return pf(w, h, mat, style, face, seed, cracks)
    rng = np.random.default_rng(seed); y, x = np.mgrid[0:h, 0:w].astype(float); N = K.smooth_noise; side = face not in ('top', 'bottom'); big = min(w, h) >= 8
    lit = .5 if face == 'top' else -.9 if face == 'bottom' else .7 - 1.5 * y / max(1, h - 1); e = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y))
    if mat.startswith('old'):                              # an old shell: broad growth bands, a pale rubbed edge, barnacles on the large faces
        t = np.full((h, w), 2.9) + lit + (N(rng, w, h, 8) - .5) * 1.5; b = (y if h >= w else x) + N(rng, w, h, 9) * 5; q = b % 7; t[q < 1.2] -= 1.0; t[(q >= 1.2) & (q < 2.4)] += .55
        if min(w, h) >= 4: t[e == 0] += .9; t[-1, :] -= 1.2
        if min(w, h) >= 13 and seed % 3:
            for _ in range(max(1, w * h // 420)):
                cx, cy = 3 + rng.random() * (w - 6), 3 + rng.random() * (h - 6); d = np.hypot(x + .5 - cx, y + .5 - cy); t[(d >= 2.3) & (d < 3.1)] = 1.0; t[d < 2.3] = 5.7; t[d < 1.0] = .5
        return t
    if mat in ('steel', 'blued', 'rusted'):                # plates, riveted, scraped by everything it has ever stopped
        t = np.full((h, w), 3.1) + lit * 1.15 + (N(rng, w, h, 9) - .5) * .9
        if big:
            s = w // 2 if w > 14 else -9
            if s > 0: t[:, s] = 1.0; t[:, min(w - 1, s + 1)] += .9
            for cx in {2, w - 3} | ({s - 3, s + 4} if s > 0 else set()):
                for cy in (2, h - 3):
                    if 0 < cx < w - 1 and 0 < cy < h - 1: t[cy, cx] = 5.6; t[cy + 1, cx] = 1.4; t[cy, cx + 1] = 4.4
            for _ in range(max(1, w * h // 150)):           # scratches, all going down and across
                px, py, l = rng.integers(0, w), rng.integers(0, h), rng.integers(3, 8)
                for j in range(l):
                    if px + j < w and py + j // 2 < h: t[py + j // 2, px + j] = max(t[py + j // 2, px + j], 5.0)
        if mat == 'rusted' and big: n = N(rng, w, h, 5); t[n > .66] -= 1.2
        if min(w, h) >= 4: t[e == 0] += 1.1; t[-1, :] -= 1.6
        return t
    if mat.startswith('flesh'):                            # soft: folds with a wet light along the top of each, and veins under it
        L = max(h, w); a = y if h >= w else x; f = (a + N(rng, w, h, 7) * 3) % 6 / 6; t = 2.6 + 1.7 * np.sin(np.pi * f) + lit * .8 + (N(rng, w, h, 8) - .5) * .6; t[f < .12] = 1.1; t[(f > .42) & (f < .56)] += .8
        return t
    t = np.full((h, w), 2.8) + lit + (N(rng, w, h, 5) - .5) * 1.8; t[e == 0] += .5; return t
K.paint_face = pf2
def old(shell, claw, soft, eye=None):
    m = coat(shell, shell, shell, 'ivory')
    def dye(p, k):
        for c in p.cubes: c['mat'] = {'slug': soft, 'membrane': soft, 'shellrock': 'greystone', 'lantern': eye or 'sun', shell: claw if k else shell}.get(c['mat'], c['mat'])
        for q in p.kids: dye(q, k)
    for p in m.root.kids: dye(p, p.name in ('claw_l', 'finger_l'))
    return m
def c1(): return old('oldred', 'steel', 'flesh')
def c2(): return old('oldwine', 'blued', 'fleshv')
def c3(): return old('oldsand', 'rusted', 'flesh')
def c4(): return old('oldred', 'blued', 'fleshv')
