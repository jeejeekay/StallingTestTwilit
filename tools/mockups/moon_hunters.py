# Five sea creatures that eat crabs and starfish, for the Moon (0.11.0). python3 moon_hunters.py [12345] draws hunter1.png ... Not part of the mod.
import os, sys, math, numpy as np
sys.path.insert(0, os.path.dirname(__file__))
from star_flyers import K, arm, disc, hexr
from PIL import Image, ImageDraw, ImageFont
K.RAMPS['plum'] = hexr(['#160c26', '#271740', '#3d255f', '#573781', '#7651a5', '#9d79c8', '#ceb2ea'])
K.RAMPS['petal'] = hexr(['#4b3f63', '#7b6d92', '#a89cb8', '#cdc4d4', '#e6dfe8', '#f6f1f5', '#ffffff'])
K.RAMPS['skin'] = hexr(['#1b2130', '#2a3447', '#3e4c61', '#58697e', '#7b8c9e', '#a5b3bf', '#d5dde2'])
K.RAMPS['tide'] = hexr(['#0a3550', '#115f80', '#1c93b0', '#3cc4d4', '#76e8e6', '#b8f8f0', '#f2fffc'])
K.EMISSIVE.add('tide'); K.SHINE['tide'] = .5
op = K.paint_face
def pf(w, h, mat, style, face, seed, cracks):
    if mat in ('petal', 'skin', 'plum') and style in ('rings', 'bars'):
        rng = np.random.default_rng(seed); y, x = np.mgrid[0:h, 0:w]; t = np.full((h, w), {'petal': 4.6, 'skin': 3.2, 'plum': 2.6}[mat]) + (K.smooth_noise(rng, w, h, 5) - .5) * 1.4
        if style == 'rings':
            for _ in range(max(1, w * h // 70)):
                cx, cy, r = rng.random() * w, rng.random() * h, 1.6 + rng.random() * 1.8; d = np.hypot(x + .5 - cx, y + .5 - cy); t[d < r] = .8; t[d < r - 1.1] = 2.4
        else: t += np.where(np.sin((y if h > w else x) * .9 + K.smooth_noise(rng, w, h, 6) * 5) > .35, -1.7, .5)
        e = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y)); t[e == 0] -= .5
        return t
    return op(w, h, mat, style, face, seed, cracks)
K.paint_face = pf
S2 = ((1, 'l'), (-1, 'r'))
def model(): m = K.Model('hunter', (1024, 1024)); return m, m.root.part('all', (0, -24, 0))
def limb(q, nm, at, rots, boxes):
    """a chain of boxes along -z: rots per joint, boxes = (w, h, l, mat)"""
    for i, (r, (w, h, l, mt)) in enumerate(zip(rots, boxes)):
        q = q.part(f'{nm}{i}', at, r); q.box(-w / 2, -h / 2, -l, w, h, l + 1, mt); at = (0, 0, -l)
    return q, at

def one(pose):                                             # mantis shrimp
    m, b = model(); hit = pose == 'punch'
    t = b.part('thx', (0, -4, -8), (-38, 0, 0)); t.box(-9, -8, -20, 18, 14, 24, 'plum').box(-10, -10, -14, 20, 6, 16, 'moon'); t.box(-6, 5, -18, 12, 3, 20, 'tide')
    h = t.part('hd', (0, -4, -20), (32, 0, 0)); h.box(-7, -6, -9, 14, 10, 11, 'plum').box(-4, -8, -12, 8, 5, 10, 'moon')
    for s, n in S2:
        e = h.part(f'ey{n}', (s * 5, -6, -7), (-20, s * -24, s * 14)); e.box(-1.4, -8, -1.4, 2.8, 9, 2.8, 'plum'); e.box(-3.4, -15, -4, 6.8, 8, 8, 'tide'); e.box(-3.6, -12, -4.2, 7.2, 1.8, 8.4, 'dark')
        a = h.part(f'an{n}', (s * 4, 0, -9), (-24, s * -20, 0)); a.box(-.8, -.8, -26, 1.6, 1.6, 27, 'tide'); h.part(f'sc{n}', (s * 8, 1, -7), (0, s * -46, s * 12)).box(-1, -5, -14, 2, 8, 15, 'gilt')
        if hit and s > 0: q, at = limb(t, f'cl{n}', (s * 10, 4, -14), ((26, s * -4, 0), (6, 0, 0), (4, 0, 0)), ((8, 9, 18, 'plum'), (9, 9, 22, 'moon'), (7, 7, 8, 'plum')))
        else: q, at = limb(t, f'cl{n}', (s * 11, 4, -15), ((62, s * -10, 0), (-140, 0, 0), (118, 0, 0)), ((8, 9, 18, 'plum'), (9, 9, 20, 'moon'), (6, 6, 9, 'plum')))
        c = q.part(f'fi{n}', at, (0, 0, 45)); c.box(-5.5, -5.5, -9, 11, 11, 11, 'geode').box(-3.5, -3.5, -12, 7, 7, 4, 'star')
        for k in range(3): limb(b, f'lg{n}{k}', (s * 8, 2, -6 + k * 7), ((-24, s * (-66 - k * 14), 0), (74, 0, 0)), ((4.4, 4.4, 14, 'plum'), (3.6, 3.6, 17, 'moon')))
    q = b.part('ab', (0, -4, -4), (4, 0, 0)); 
    for i in range(6):
        w = 21 - i * .8; q.box(-w / 2, -8, 0, w, 11, 11, 'plum').box(-w / 2 - 1.5, -9.5, 1, w + 3, 6, 8, 'moon').box(-w / 2 + 2, 3, 1, w - 4, 3, 8, 'tide'); q.part(f'sp{i}', (0, -9, 5), (20, 0, 0)).box(-1.5, -5, -2, 3, 6, 4, 'star')
        q = q.part(f'ab{i}', (0, 0, 10.5), (-7 if i < 3 else 10, 0, 0))
    q.box(-8, -7, 0, 16, 8, 13, 'moon').box(-2, -9, 1, 4, 4, 15, 'geode')
    for s, n in S2:
        for k in range(2): q.part(f'fan{n}{k}', (s * 7, -2, 3), (0, s * (30 + k * 30), 0)).box(-5, -1, 0, 10, 2, 17 - k * 3, 'gilt' if k else 'tide')
    return m

def two(pose):                                             # harlequin shrimp: petals
    m, b = model(); op_ = pose == 'open'
    b.box(-9, -10, -12, 18, 16, 24, 'petal', 'rings').box(-7, -14, -9, 14, 6, 18, 'petal', 'rings'); h = b.part('hd', (0, -8, -12), (14, 0, 0)); h.box(-6, -6, -10, 12, 11, 11, 'petal', 'rings'); h.part('ro', (0, -6, -8), (-22, 0, 0)).box(-1.5, -3, -13, 3, 4, 16, 'geode')
    for s, n in S2:
        h.part(f'ey{n}', (s * 6, -6, -6), (0, 0, s * 34)).box(-1.4, -8, -1.4, 2.8, 9, 2.8, 'petal').box(-2.8, -12, -2.8, 5.6, 5, 5.6, 'moonlit')
        a = h.part(f'an{n}', (s * 3, -6, -9), (-52, s * -26, 0)); a.box(-1, -1, -12, 2, 2, 13, 'petal'); f = a.part(f'af{n}', (0, 0, -12), (22, s * -10, s * 24)); f.box(-6, -.7, -15, 12, 1.4, 16, 'petal', 'rings').box(-3.5, -.7, -20, 7, 1.4, 6, 'geode')
        q, at = limb(b, f'cl{n}', (s * 8, -2, -12), ((-26 if op_ else -8, s * (-46 if op_ else -20), 0), (-24 if op_ else 24, s * (34 if op_ else 26), 0)), ((5, 5, 15, 'petal'), (6, 6, 13, 'petal')))
        c = q.part(f'pt{n}', at, (-30 if op_ else 10, s * (24 if op_ else 34), s * (62 if op_ else 80)))
        c.box(-14, -1.5, -22, 28, 3, 24, 'petal', 'rings').box(-10, -1.4, -30, 20, 2.8, 9, 'petal', 'rings').box(-15.5, -.8, -18, 31, 1.6, 17, 'geode'); c.part(f'th{n}', (0, -3, -4), (10, 0, 0)).box(-7, -1.2, -20, 14, 2.4, 21, 'plum')
        for k in range(3): limb(b, f'lg{n}{k}', (s * 8, 2, -5 + k * 8), ((-40, s * (-64 - k * 22), 0), (86, 0, 0)), ((3.4, 3.4, 18, 'petal'), (2.6, 2.6, 26, 'geode')))
    q = b.part('ab', (0, -4, 11), (18, 0, 0))
    for i in range(5):
        w = 17 - i * 1.8; q.box(-w / 2, -8, 0, w, 12, 9, 'petal', 'rings').box(-w / 2 - 1, -6, 2, w + 2, 11, 4, 'geode'); q = q.part(f'ab{i}', (0, 0, 8.5), (-24, 0, 0))
    for k in (-1, 0, 1): q.part(f'fan{k}', (0, -2, 0), (0, k * 32, 0)).box(-4, -.8, 0, 8, 1.6, 15, 'petal', 'rings')
    return m

def three(pose):                                           # octopus with a geode for a head
    m, b = model(); up = pose == 'rear'
    b.box(-10, -12, -9, 20, 14, 18, 'plum'); h = b.part('man', (0, -10, 2), (22 if not up else -6, 0, 0)); h.box(-12, -20, -10, 24, 22, 22, 'plum').box(-14, -17, -7, 28, 15, 16, 'plum').box(-10, -27, -7, 20, 9, 17, 'moon')
    g = h.part('geo', (0, -24, 1)); g.box(-6, -5, -5, 12, 5, 12, 'dark')
    for i in range(6): g.part(f'gc{i}', (4 * math.cos(i), -3, 1 + 4 * math.sin(i)), (16 * math.sin(i), 0, 16 * math.cos(i))).box(-1.8, -9 + i % 3 * 2, -1.8, 3.6, 10 - i % 3 * 2, 3.6, 'geode' if i % 2 else 'star')
    for s, n in S2: b.part(f'ey{n}', (s * 9, -10, -7), (0, s * -34, 0)).box(-4, -4, -4, 8, 8, 6, 'moon').box(-2.8, -2.4, -4.8, 5.6, 4.8, 3, 'tide').box(-2.4, -.8, -5.2, 4.8, 1.6, 1, 'dark')
    for i in range(8):
        a = 22.5 + i * 45; front = i in (0, 7)
        cu = (-16, 14, 26, 34) if up and front else (-22, -10, 18, 28) if not front else (-16, 16, 26, 20)
        arm(b.part(f'h{i}', rot=(0, a, 0)), f'a{i}', (0, -2, -7), (-52 if up and front else 14, 0, 0), 5, 10, 3.4, 13, cu=cu, bend=7 if i % 2 else -7, feet=False, tip='none', rock='plum', soft='tide')
    if up: b.part('beak', (0, 2, 0), (0, 45, 0)).box(-4, 0, -4, 8, 6, 8, 'ivory')
    return m

def four(pose):                                            # cuttlefish, afloat
    m, b = model(); go = pose == 'strike'
    b.box(-13, -7, -10, 26, 13, 40, 'skin', 'bars').box(-10, -10, -7, 20, 5, 34, 'skin', 'bars').box(-9, 5, -8, 18, 3, 34, 'tide').box(-9, -6, 30, 18, 10, 6, 'skin', 'bars'); b.box(-4, -11.4, -4, 8, 3, 28, 'star')
    for s, n in S2:
        for k in range(5): b.part(f'fn{n}{k}', (s * 12.5, 0, -7 + k * 9), (0, 0, s * (16 * math.sin(k * 1.4) + 4))).box(0 if s > 0 else -9, -.8, -4.6, 9, 1.6, 9.4, 'tide' if k % 2 else 'geode')
    h = b.part('hd', (0, 0, -10)); h.box(-11, -7, -14, 22, 13, 15, 'skin', 'bars')
    for s, n in S2: h.part(f'ey{n}', (s * 10.5, -3, -7), (0, s * -18, 0)).box(-2.5, -4.5, -4.5, 5, 9, 9, 'gilt').box(s * 1.9 - 1, -1.2, -3.4, 2, 2.4, 6.8, 'dark')
    for i in range(6):
        x = -7.5 + i * 3; arm(h, f'a{i}', (x, 2 if i in (0, 5) else -2 + 5 * (i % 2), -13), (8 if i % 2 else -10, -x * 2.4, 0), 3, 4.6, 2.4, 9, cu=(8, 12), feet=False, tip='none', rock='skin', soft='tide')
    for s, n in S2:
        q, at = limb(h, f'tt{n}', (s * 6, 3, -12), ((-6, s * -10, 0), (4, s * 8, 0), (6, 0, 0)) if go else ((-24, s * -42, 0), (24, s * 50, 0), (24, s * 26, 0)), ((3, 3, 24 if go else 14, 'skin'), (2.6, 2.6, 26 if go else 12, 'skin'), (2.4, 2.4, 14 if go else 10, 'skin')))
        q.part(f'tc{n}', at, (0, 0, 45)).box(-4, -4, -11, 8, 8, 12, 'geode')
    return m

def five(pose):                                            # eagle ray
    m, b = model(); d = pose == 'leap'
    if d: b.rot = (-34, 0, 14)
    b.box(-10, -8, -18, 20, 13, 38, 'plum').box(-7, -10, -12, 14, 4, 28, 'moon').box(-8, 4, -16, 16, 3, 32, 'petal')
    h = b.part('hd', (0, -2, -18), (8, 0, 0)); h.box(-8, -6, -12, 16, 11, 13, 'plum').box(-6, -2, -19, 12, 6, 9, 'moon'); h.part('jw', (0, 4, -13), (20 if d else 6, 0, 0)).box(-5.5, 0, -5, 11, 4, 15, 'petal').box(-5, -2, -4, 10, 3, 5, 'ivory')
    for s, n in S2:
        h.part(f'ey{n}', (s * 8, -4, -6)).box(-1.6, -2.4, -3, 3.2, 4.8, 6, 'tide')
        q = b; x0 = s * 9; up = (26, 10, -14) if d else (12, 10, 12)
        for i, (l, z0, z1) in enumerate(((20, -17, 19), (20, -13, 12), (18, -7, 7))):
            q = q.part(f'w{n}{i}', (x0, -3 if i == 0 else 0, 0), (0, s * (0 if i == 0 else 10), s * (-up[i]))); x = 0 if s > 0 else -l; t = 6 - i * 1.6
            q.box(x, -t / 2, z0, l, t, z1 - z0, 'plum').box(x, t / 2 - .4, z0 + 2, l, 1.6, z1 - z0 - 4, 'petal').box(x, -t / 2 - .7, z0 - 2, l, t * .7, 5, 'moon')
            for k in range(3 - i): q.part(f'st{n}{i}{k}', (s * l * (.3 + .3 * k), -t / 2, z0 + (z1 - z0) * (.35 + .22 * k)), (0, 45, 0)).box(-2, -1.4, -2, 4, 2, 4, 'star' if (i + k) % 2 else 'geode')
            x0 = s * l
        b.part(f'pf{n}', (s * 6, 0, 18), (0, s * 26, s * -8)).box(-4, -1, 0, 8, 2, 11, 'plum')
    q = b.part('tl', (0, -3, 19), (4, 0, 0))
    for i in range(6):
        w = 5 - i * .6; q.box(-w / 2, -w / 2, 0, w, w, 15, 'plum' if i % 2 else 'moon')
        if i in (1, 2): q.part(f'sg{i}', (0, -w / 2, 3), (-34, 0, 0)).box(-1.2, -1.2, 0, 2.4, 2.4, 13, 'geode')
        q = q.part(f'tl{i}', (0, 0, 14.5), (-7 if d else 5, 6 if d else 3, 0))
    q.part('tip', rot=(0, 0, 45)).box(-2.6, -2.6, -2, 5.2, 5.2, 8, 'star')
    return m

try: F = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 30); G = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 21)
except OSError: F = G = ImageFont.load_default()
def shot(fn, pose, yaw, pitch, scale, c=(0, -28, 0)):
    m = fn(pose); m.pack(); t, _ = m.paint(0); W, H = 620, 470
    return m.render(t, yaw, pitch, scale * 2, (W * 2, H * 2), center=c, bg=(20, 22, 34)).resize((W, H), Image.LANCZOS), sum(1 for _ in m.cubes())
ALL = [('1', 'Mantis shrimp', 'punches so hard the air cracks; walks', one, [('stand', 35, 14, 5.0, (0, -26, 6)), ('stand', 90, 6, 4.6, (0, -26, 14)), ('punch', 40, 12, 4.7, (0, -26, -4))]),
       ('2', 'Harlequin shrimp', 'petal claws, a dancer; lives on starfish; walks', two, [('stand', 32, 14, 5.0, (0, -20, 0)), ('open', 14, 8, 4.8, (0, -28, 0)), ('stand', 90, 8, 4.8, (0, -20, 6))]),
       ('3', 'Octopus', 'a geode for a crown, eight arms; walks and climbs', three, [('stand', 30, 18, 3.5, (0, -34, 0)), ('rear', 20, 6, 3.3, (0, -34, -6)), ('stand', 150, 30, 3.5, (0, -34, 0))]),
       ('4', 'Cuttlefish', 'floats; skin that flashes; two arms that shoot out', four, [('float', 38, 18, 5.4, (0, -20, 0)), ('float', 90, 6, 5.2, (0, -20, 2)), ('strike', 52, 14, 4.2, (0, -22, -20))]),
       ('5', 'Eagle ray', 'swims under the moon sand and leaps out; glides', five, [('glide', 35, 26, 3.1, (0, -26, 14)), ('glide', 25, -24, 3.1, (0, -26, 14)), ('leap', 40, 12, 3.1, (0, -26, 14))])]
if __name__ == '__main__':
    pick = sys.argv[1] if len(sys.argv) > 1 else '12345'
    for n, t, sub, fn, vs in ALL:
        if n not in pick: continue
        im = Image.new('RGB', (1860, 470))
        for i, v in enumerate(vs): a, c = shot(fn, *v); im.paste(a, (i * 620, 0))
        d = ImageDraw.Draw(im); d.text((14, 10), f'{n}  {t}', font=F, fill=(255, 235, 160)); d.text((14, 48), sub, font=G, fill=(200, 210, 225)); im.save(f'hunter{n}.png'); print(n, c)
