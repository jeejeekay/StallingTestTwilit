"""Every model of the mod. Run: python3 tools/make_models.py  (previews go to tools/preview)"""
import os, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(__file__))
from modelkit import Model
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
TEX = os.path.join(ROOT, 'src/main/resources/assets/forlornfossil/textures/entity')
JAVA = os.path.join(ROOT, 'src/main/java/IGoByJake/forlornfossil/client/model')
SIDES = ((1, 'l'), (-1, 'r'))


def gear(part, name, r, thick, bars, axis, mat='brass', width=4):
    """A cog made of bars crossing at the middle; axis is the way it spins."""
    for i in range(bars):
        a = 180.0 * i / bars
        if axis == 'z': part.part(f'{name}{i}', rot=(0, 0, a)).box(-width/2, -r, -thick/2, width, 2*r, thick, mat)
        if axis == 'x': part.part(f'{name}{i}', rot=(a, 0, 0)).box(-thick/2, -r, -width/2, thick, 2*r, width, mat)
        if axis == 'y': part.part(f'{name}{i}', rot=(0, a, 0)).box(-width/2, -thick/2, -r, width, thick, 2*r, mat)


def fossil():
    m = Model('forlorn_fossil', (512, 512)); body = m.root.part('body', (0, -32.4, 10))
    body.box(-8, -8, -9, 16, 15, 19).box(-2, -17, -7, 4, 10, 14, 'old')
    for s, n in SIDES:
        body.part(f'hip_{n}', (s*8, -3, 0), (0, 0, s*-16)).box(-2 if s > 0 else -3, -11, -10, 5, 22, 21)
        # legs: thigh forward, shin back, long raptor foot
        th = body.part(f'thigh_{n}', (s*13, 1, 0), (-32, 0, 0)).box(-4.5, -4, -6, 9, 27, 12).box(-3, 20, -4, 6, 6, 8, 'old')
        sh = th.part(f'shin_{n}', (0, 23, 0), (62, 0, 0)).box(-3.5, -2, -4, 7, 26, 8).box(-1, 2, 3, 2, 17, 3, 'old')
        me = sh.part(f'ankle_{n}', (0, 23, 0), (-52, 0, 0)).box(-3, -2, -3, 6, 17, 6)
        ft = me.part(f'foot_{n}', (0, 14, 0), (22, 0, 0)).box(-4, -2, -5, 8, 5, 9)
        for i, a in enumerate((-20, 20)):
            ft.part(f'toe_{n}{i}', (a/8, 0, -4), (0, -a, 0)).box(-2, -1, -11, 4, 4, 11).box(-1, 0, -16, 2, 3, 5, 'old')
        ft.part(f'sickle_{n}', (s*-4, -1, -3), (-48, s*10, 0)).box(-1.5, -2, -11, 3, 4, 11, 'old').box(-1, -5, -13, 2, 6, 3, 'mask')
    # spine to the chest
    t1 = body.part('torso', (0, -3, -8), (4, 0, 0)).box(-5, -5, -14, 10, 10, 14)
    for i in range(2): t1.part(f'fin_a{i}', (0, -4, -3 - i*7), (18, 0, 0)).box(-1.5, -12 - i, -3, 3, 12 + i, 5, 'old')
    t2 = t1.part('chest', (0, 0, -14), (5, 0, 0)).box(-6, -6, -22, 12, 11, 22)
    for i in range(3): t2.part(f'fin_b{i}', (0, -5, -3 - i*7), (18, 0, 0)).box(-1.5, -14 + i, -3, 3, 14 - i, 5, 'old')
    for s, n in SIDES:
        cage = t2.part(f'ribs_{n}', (s*5, -1, 0))
        for i, (up, lo) in enumerate(((13, 11), (16, 14), (17, 15), (14, 12))):
            u = cage.part(f'rib_{n}{i}', (0, 0, -1 - i*6), (0, 0, s*-56)).box(-2, -1, -2, 4, up, 4)
            u.part(f'rib_low_{n}{i}', (0, up-1, 0), (0, 0, s*68)).box(-1.5, 0, -1.5, 3, lo, 3)
    h = t2.part('heart', (0, 13, -10)); gear(h, 'heart_cog', 10, 4, 4, 'z')
    h.box(-5, -5, -4, 10, 10, 8, 'glow').part('heart_core', rot=(0, 0, 45)).box(-5, -5, -3.5, 10, 10, 7, 'glow')
    for s, n in SIDES:   # raptor arms
        a = t2.part(f'arm_{n}', (s*10, 8, -18), (28, 0, s*-10)).box(-3, -2, -3, 6, 19, 6)
        f = a.part(f'forearm_{n}', (0, 16, 0), (-78, 0, 0)).box(-2.5, -1, -2.5, 5, 17, 5)
        for i in range(3):
            f.part(f'claw_{n}{i}', ((i-1)*2.6, 15, 0), (28, 0, (i-1)*-14)).box(-1, 0, -1, 2, 8, 2).box(-.5, 7, -3, 1, 6, 3, 'mask')
    n1 = t2.part('neck', (0, -1, -21), (-28, 0, 0)).box(-5, -5, -13, 10, 10, 14).box(-1.5, -11, -11, 3, 7, 7, 'old')
    n2 = n1.part('neck2', (0, 0, -12), (-10, 0, 0)).box(-4.5, -4.5, -12, 9, 9, 13).box(-1.5, -10, -9, 3, 6, 6, 'old')
    # the skull under the mask: long and raptor-like, the muzzle a box turned 45 degrees so it comes to a point
    hd = n2.part('head', (0, -1, -11), (34, 0, 0)).box(-9, -8, -14, 18, 14, 17)
    hd.part('muzzle', (0, 1, -14), (0, 45, 0)).box(-8, -6, -8, 16, 10, 16)
    hd.part('muzzle_tip', (0, 2, -21), (0, 45, 0)).box(-5, -4, -5, 10, 8, 10, 'mask')
    for s, n in SIDES:
        hd.box(6.2 if s > 0 else -9.2, -5, -12, 3, 6, 7, 'dark')
        for i in range(3): hd.part(f'fang_{n}{i}', (s*(8.5 - i*2.4), 6, -11 - i*3.6), (0, 45, 0)).box(-1, 0, -1, 2, 4, 2, 'mask')
    jw = hd.part('jaw', (0, 6, 0), (14, 0, 0)).box(-7, 0, -15, 14, 4, 16, 'old')
    jw.part('jaw_tip', (0, 1.5, -15), (0, 45, 0)).box(-5, -1.5, -5, 10, 4, 10, 'old')
    # the mask. Plates turned 45 degrees make one wide face that narrows to the chin, instead of a stack of smaller boxes
    k = hd.part('mask', (0, -2, -25), (-6, 0, 0))
    k.part('plate_main', (0, 0, 0), (0, 0, 45)).box(-19, -19, -4, 38, 38, 8, 'mask')
    k.part('plate_brow', (0, -14, -1), (10, 0, 0)).box(-25, -8, -4, 50, 15, 9, 'mask')
    k.part('plate_chin', (0, 21, -2), (-12, 0, 45)).box(-8, -8, -5, 16, 16, 9, 'mask')
    k.part('ridge', (0, -2, -3), (0, 45, 0)).box(-5, -17, -5, 10, 34, 10, 'mask')
    k.part('ridge_low', (0, 17, -4), (14, 45, 0)).box(-3.5, -3, -3.5, 7, 13, 7, 'bone')
    k.part('nose_horn', (0, 3, -9), (28, 45, 0)).box(-3, -12, -3, 6, 13, 6, 'old').part('nose_horn2', (0, -11, 0), (8, 0, 0)).box(-2, -8, -2, 4, 8, 4, 'mask')
    for s, n in SIDES:
        c = k.part(f'cheek_{n}', (s*21, -1, 3), (0, s*-26, 0))
        c.part(f'cheek_plate_{n}', rot=(0, 0, 45)).box(-11, -11, -3, 22, 22, 6, 'mask')
        c.part(f'cheek_spur_{n}', (s*13, 5, 1), (0, 0, s*-38)).box(-3, 0, -2, 6, 13, 5, 'old')
        k.box(12 if s > 0 else -20, -10, -5.6, 8, 5, 2, 'dark').box(14 if s > 0 else -18, -9, -6.2, 4, 2, 1, 'eye')
        hn = k.part(f'horn_{n}', (s*17, -20, -2), (-52, s*-14, 0)).box(-4.5, -4, -4.5, 9, 7, 9, 'old')
        hb = hn.part(f'horn_b_{n}', (0, -3, 0), (14, s*45, 0)).box(-3.5, -15, -3.5, 7, 15, 7, 'bone')
        hb.part(f'horn_c_{n}', (0, -14, 0), (12, 0, s*8)).box(-2.5, -13, -2.5, 5, 13, 5, 'mask').part(f'horn_d_{n}', (0, -12, 0), (10, 0, s*8)).box(-1.5, -9, -1.5, 3, 9, 3, 'mask')
    fr = k.part('frill', (0, -10, 8), (-24, 0, 0))
    for i, a in enumerate((-74, -37, 0, 37, 74)):
        L = (27, 30, 31, 30, 27)[i]
        q = fr.part(f'frill{i}', rot=(0, 0, a)).box(-10, -L, -2, 20, L, 4, 'bone')
        q.part(f'scute{i}', (0, -L, 0), (0, 0, 45)).box(-6.5, -6.5, -2.5, 13, 13, 5, 'mask')
    # tail
    p, w = body, 11
    for i in range(6):
        p = p.part(f'tail{i}', (0, -2, 9) if i == 0 else (0, 0, 13), ((-6, 4, 5, 3, -4, -6)[i], 0, 0)).box(-w/2, -w/2, 0, w, w, 14)
        p.part(f'tail_fin{i}', (0, -w/2 + 1, 6), (-20, 0, 0)).box(-1.5, -(9 - i), -3, 3, 9 - i, 6, 'old')
        w -= 1.5 if i % 2 else 1; w = int(w)
    p.part('tail_club', (0, 0, 15), (0, 0, 45)).box(-5, -5, -3, 10, 10, 10, 'mask')
    return m


def wheel():
    m = Model('forlorn_wheel', (256, 256)); w = m.root.part('wheel', (0, -20, 0))
    for i in range(12):
        s = w.part(f'seg{i}', rot=(i*30, 0, 0)).box(-7, -39, -9, 14, 12, 18, 'bone').box(-2, -44, -5, 4, 6, 10, 'old')
        if i % 2 == 0:
            for sx, n in SIDES: s.part(f'spoke_{n}{i}', (sx*7, -30, 0), (0, 0, sx*7)).box(-1.5, 0, -2, 3, 22, 4, 'bone')
        else:
            for sx, n in SIDES: s.part(f'shard_{n}{i}', (sx*8, -33, 0), (45, 0, 0)).box(-1.5, -6, -6, 3, 12, 12, 'mask')
    h = w.part('hub'); gear(h, 'hub_cog', 15, 12, 4, 'x', width=6)
    h.box(-9, -7, -7, 18, 14, 14, 'glow').part('hub_core', rot=(45, 0, 0)).box(-8, -7, -7, 16, 14, 14, 'brass')
    return m


def gear_top():
    m = Model('gear_top', (256, 128)); t = m.root.part('top', (0, 20, 0))
    gear(t, 'tooth', 10, 3, 7, 'y', width=2)                       # 14 teeth, 4 px apart: the rail's own spacing
    for i in range(4): t.part(f'ring{i}', rot=(0, i*22.5, 0)).box(-3.5, -2, -8.5, 7, 4, 17, 'brass')
    for i in range(2): t.part(f'deck{i}', rot=(0, i*45, 0)).box(-6, -3, -6, 12, 2, 12, 'wood')
    t.part('cap', rot=(0, 45, 0)).box(-2, -4, -2, 4, 2, 4, 'iron')
    t.box(-3, 1.5, -3, 6, 2, 6, 'iron').box(-1.5, 3, -1.5, 3, 1, 3, 'iron')
    return m


def shardling():
    m = Model('shardling', (128, 64)); b = m.root.part('body', (0, 12.67, 1)).box(-3, -3, -4, 6, 5, 8)
    b.box(-.5, -5, -3, 1, 2, 6, 'old')
    for s, n in SIDES:
        t = b.part(f'leg_{n}', (s*3, 0, 1), (-25, 0, 0)).box(-1, -1, -1.5, 2, 7, 3)
        s2 = t.part(f'shin_{n}', (0, 5, 0), (50, 0, 0)).box(-1, 0, -1, 2, 7, 2, 'old')
        s2.part(f'foot_{n}', (0, 6.4, 0), (-25, 0, 0)).box(-1.5, 0, -4, 3, 1, 5)
        b.part(f'arm_{n}', (s*3, 1, -3), (-40, 0, 0)).box(-.5, 0, -.5, 1, 5, 1, 'old')
        for i in range(2): b.part(f'rib_{n}{i}', (s*2, 1, -2 + i*3), (0, 0, s*-18)).box(-.5, 0, -.5, 1, 4, 1)
    h = b.part('head', (0, -2, -4)).box(-2.5, -4, -5, 5, 4, 6)
    f = h.part('face', (0, -2.5, -5.5), (-10, 0, 0))
    f.part('face_plate', rot=(0, 0, 45)).box(-3.5, -3.5, -.5, 7, 7, 1, 'mask')
    f.box(-5, -4, -.4, 10, 3, 1, 'mask').box(-3, -2.5, -.9, 1, 1, 1, 'eye').box(2, -2.5, -.9, 1, 1, 1, 'eye')
    h.part('jaw', (0, 0, 0), (12, 0, 0)).box(-1.5, 0, -5, 3, 1, 5, 'old')
    t = b.part('tail', (0, -1, 4), (-8, 0, 0)).box(-1.5, -1.5, 0, 3, 3, 6)
    t.part('tail2', (0, 0, 6), (6, 0, 0)).box(-1, -1, 0, 2, 2, 6, 'old')
    return m


def octa(part, name, r, z, d, mat):
    """An eight-sided barrel: two boxes, one turned 45 degrees."""
    w = round(r * 1.53)
    part.box(-w/2, -w/2, z, w, w, d, mat).part(name, rot=(0, 0, 45)).box(-w/2, -w/2, z + .15, w, w, d, mat)


def smelt_head():
    """Built round 0,0,0, facing -z. Three drill petals close to a point and open on a furnace."""
    m = Model('smeltcoil_head', (256, 256)); h = m.root.part('head')
    octa(h, 'skull', 13, -8, 20, 'blued'); octa(h, 'collar', 15, 8, 5, 'verd'); octa(h, 'brow', 14.5, -11, 4, 'verd')
    h.box(-6, -6, -13, 12, 12, 4, 'hot').part('throat', rot=(0, 0, 45)).box(-6, -6, -12.6, 12, 12, 4, 'hot')
    for i in range(3):
        q = h.part(f'arm{i}', rot=(0, 0, i*120)).part(f'petal{i}', (0, -9, -11), (17, 0, 0))
        q.box(-8, -3, -10, 16, 6, 11, 'blued')
        q.part(f'blade{i}', (0, .5, -10), (0, 45, 0)).box(-6, -3, -6, 12, 5, 12, 'blued')
        q.part(f'point{i}', (0, 4, -18), (24, 45, 0)).box(-4, -2, -4, 8, 4, 8, 'iron')
        q.box(-1.5, -5, -13, 3, 3, 13, 'verd').box(-5, 3, -8, 10, 1, 7, 'glow')
    for s, n in SIDES:
        for i in range(3): h.box(s*10.6 - .5, -6 + i*4, -6 + i*3, 1, 2, 6, 'hot')
        f = h.part(f'fin_{n}', (s*8, -9, 4), (28, s*22, s*38)); f.box(-1.5, -16, -1, 3, 18, 8, 'verd').part(f'fin_tip_{n}', (0, -15, 3), (45, 0, 0)).box(-1, -5, -5, 2, 10, 10, 'blued')
    return m


def smelt_segment():
    m = Model('smeltcoil_segment', (128, 128)); b = m.root.part('segment')
    octa(b, 'barrel', 10, -10, 20, 'blued'); octa(b, 'band', 11.5, -3, 6, 'verd')
    octa(b, 'seam', 8.5, -12, 3, 'hot')
    p = b.part('stack', (0, -9, 2), (-26, 0, 0)); p.box(-2, -9, -3, 4, 10, 7, 'iron').box(-1, -9.6, -2, 2, 1, 5, 'hot')
    for s, n in SIDES: b.part(f'vane_{n}', (s*8.5, 3, 1), (0, s*24, s*20)).box(0 if s > 0 else -7, -1, -4, 7, 2, 9, 'verd')
    return m


def smelt_tail():
    m = Model('smeltcoil_tail', (128, 128)); b = m.root.part('tail')
    octa(b, 'barrel', 8, -10, 10, 'blued'); octa(b, 'mid', 6, 0, 9, 'verd'); octa(b, 'seam', 6.5, -12, 3, 'hot')
    for i in range(3):
        q = b.part(f'hook_arm{i}', rot=(0, 0, i*120)).part(f'hook{i}', (0, -3, 7), (-34, 0, 0)); q.box(-2, -2, 0, 4, 4, 13, 'blued')
        q.part(f'hook_tip{i}', (0, 0, 12), (-62, 0, 0)).box(-1.5, -1.5, 0, 3, 3, 9, 'iron')
    return m


def shard(part, name, at, rot, w, h, mat='star'):
    """A crystal standing on a surface: a square prism turned 45 degrees with a smaller one for its point."""
    q = part.part(name, at, rot).part(name + '_p', rot=(0, 45, 0)); q.box(-w/2, -h, -w/2, w, h + 1, w, mat)
    t = max(1, w - 2); q.box(-t/2, -h - t, -t/2, t, t, t, mat)


def cratersting():
    """Loose pieces, each built round its own joint: -z runs along the bone, -y is its back. The game places them (Pieces)."""
    m = Model('cratersting', (512, 256)); r = m.root
    p = r.part('shield')
    p.box(-15, -7, -20, 30, 11, 36, 'moon').box(-11, 4, -19, 22, 5, 34, 'dusk').box(-7, -12, -13, 14, 6, 27, 'moon')
    p.part('sh_star', (0, -1, -5), (0, 45, 0)).box(-15, -7, -15, 30, 9, 30, 'moon')
    p.part('sh_crown', (0, -11, -4), (0, 45, 0)).box(-7, -3, -7, 14, 5, 14, 'moon')
    b = p.part('sh_brow', (0, -3, -20), (12, 0, 0)); b.box(-12, -5, -8, 24, 9, 10, 'moon'); b.part('sh_nose', (0, 0, -7), (0, 45, 0)).box(-8, -4, -8, 16, 7, 16, 'moon')
    b.box(-10, 2, -11, 20, 3, 12, 'dusk')
    for s, n in SIDES:
        e = p.part(f'eye_{n}', (s*4, -9.5, -17), (18, s*-14, 0)); e.box(-2.5, -2.5, -3, 5, 5, 4, 'dusk').box(-1.5, -1.5, -4, 3, 3, 2, 'rose')
        for i in range(3): b.box(s*(8.5 + i*1.3) - 1, -4 + i*2.2, -8.8 + i*1.4, 2, 2, 2, 'rose')
        for i, (z, h) in enumerate(((-9, 7), (0, 10), (9, 8))): shard(p, f'rim_{n}{i}', (s*13, -5, z), (0, 0, s*52), 4, h)
        p.part(f'sh_cheek_{n}', (s*13, 0, -15), (0, s*-28, s*8)).box(-4, -5, -9, 8, 9, 18, 'moon')
    # abdomen: three plates, each tucked under the one before
    for i, (w, h, d) in enumerate(((32, 13, 16), (29, 12, 16), (23, 11, 15))):
        q = r.part(f'plate{i}'); q.box(-w/2, -h + 5, -12, w, h, d, 'moon').box(-w/2 + 3, 4, -11, w - 6, 5, d - 2, 'dusk')
        q.part(f'pl_lip{i}', (0, -h + 5, -1), (9, 0, 0)).box(-w/2 + 2, -2, -9, w - 4, 4, 10, 'moon')
        q.part(f'pl_keel{i}', (0, -h + 4, -5), (0, 45, 0)).box(-5, -3, -5, 10, 5, 10, 'moon')
        for s, n in SIDES:
            q.part(f'pl_side_{n}{i}', (s*(w/2 - 1), 0, -5), (0, s*34, s*14)).box(-3, -4, -7, 7, 8, 12, 'moon')
            shard(q, f'pl_shard_{n}{i}', (s*(w/2 - 4), -h + 6, -4), (-14, 0, s*36), 3, 7 - i)
    # the star on its back: five petals, rock outside and crystal inside, over a warm heart
    h = r.part('heart'); h.box(-6, -5, -6, 12, 6, 12, 'rose').part('ht_turn', rot=(0, 45, 0)).box(-6, -4, -6, 12, 5, 12, 'rose'); h.box(-9, -1, -9, 18, 3, 18, 'dusk')
    h.part('ht_ring', rot=(0, 45, 0)).box(-9, -1, -9, 18, 3, 18, 'dusk')
    q = r.part('petal'); q.box(-6, -4, -12, 12, 3, 13, 'moon').box(-5, -1, -12, 10, 2, 13, 'star')
    q.part('pt_mid', (0, 0, -12), (0, 45, 0)).box(-4.2, -3.6, -4.2, 8, 3, 8, 'moon').box(-3.5, -.8, -3.5, 7, 2, 7, 'star')
    q.part('pt_tip', (0, -1, -18), (0, 45, 0)).box(-2.5, -1.5, -2.5, 5, 2, 5, 'star'); q.box(-1.5, -6, -10, 3, 3, 9, 'moon')
    # tail
    q = r.part('tail'); q.box(-6, -6, -16, 12, 12, 15, 'moon').part('tl_turn', rot=(0, 0, 45)).box(-5.5, -5.5, -14, 11, 11, 12, 'moon')
    q.box(-4, -4, -19, 8, 8, 7, 'dusk').box(-6.5, -7, -5, 13, 4, 4, 'moon')
    shard(q, 'tl_fin', (0, -6, -7), (24, 0, 0), 4, 8)
    for s, n in SIDES: shard(q, f'tl_side_{n}', (s*5, -4, -9), (16, 0, s*58), 2, 5)
    q = r.part('sting'); q.box(-6, -6, -10, 12, 12, 12, 'dusk').part('st_turn', rot=(0, 0, 45)).box(-6, -6, -9, 12, 12, 10, 'dusk')
    q.box(-3.5, -3.5, -12, 7, 7, 4, 'rose').box(-2.5, -2.5, -18, 5, 5, 8, 'star').box(-1.5, -1.5, -22, 3, 3, 5, 'star').box(-.5, -.5, -25, 1, 1, 4, 'star')
    for i in range(4):
        a = q.part(f'st_arm{i}', rot=(0, 0, 45 + i*90)).part(f'st_blade{i}', (0, -6, -5), (-38, 0, 0)); a.box(-2, -9, -2, 4, 10, 4, 'star').part(f'st_point{i}', (0, -9, 0), (0, 45, 0)).box(-1.5, -4, -1.5, 3, 5, 3, 'star')
        q.part(f'st_vein{i}', rot=(0, 0, i*90)).box(-1, -6.8, -8, 2, 1, 7, 'rose')
    # leg
    r.part('hip').box(-5, -5, -5, 10, 10, 10, 'dusk').part('hp_turn', rot=(0, 45, 0)).box(-4.5, -4, -4.5, 9, 8, 9, 'moon')
    q = r.part('femur'); q.box(-4, -5, -18, 8, 10, 20, 'moon').box(-3, -4, -32, 6, 8, 15, 'moon').box(-1.5, -6.5, -20, 3, 3, 16, 'moon').box(-2.5, 3, -29, 5, 3, 22, 'dusk')
    shard(q, 'fm_knee', (0, -3, -30), (34, 0, 0), 4, 8); shard(q, 'fm_back', (0, -5, -21), (30, 0, 0), 3, 5)
    q = r.part('tibia'); q.box(-4, -4, -4, 8, 8, 8, 'dusk').box(-3, -3.5, -20, 6, 7, 18, 'moon').box(-2.5, -3, -33, 5, 6, 14, 'moon').box(-1, -5, -18, 2, 2, 12, 'moon')
    shard(q, 'tb_spur', (0, 3, -26), (150, 0, 0), 2, 5)
    q = r.part('tarsus'); q.box(-3, -3, -3, 6, 6, 6, 'dusk').box(-2, -2, -13, 4, 4, 12, 'moon').box(-1.5, -1.5, -19, 3, 3, 7, 'dusk').box(-1, -1, -23, 2, 2, 5, 'star')
    # arms
    q = r.part('upper'); q.box(-4.5, -4.5, -4, 9, 9, 8, 'dusk').box(-3.5, -4, -23, 7, 8, 22, 'moon').box(-1.5, -6, -18, 3, 3, 12, 'moon')
    q = r.part('fore'); q.box(-4, -4, -4, 8, 8, 8, 'dusk').box(-4.5, -4.5, -20, 9, 9, 17, 'moon').part('fr_turn', (0, 0, -11), (0, 0, 45)).box(-4.5, -4.5, -7, 9, 9, 14, 'moon')
    shard(q, 'fr_spike', (0, -5, -12), (22, 0, 0), 4, 7); shard(q, 'fr_spike2', (0, -4, -5), (22, 0, 0), 3, 4)
    q = r.part('maul'); q.box(-5, -5, -4, 10, 10, 7, 'dusk').box(-10, -8, -20, 20, 16, 17, 'moon').part('ml_turn', (0, 0, -11), (0, 45, 0)).box(-9, -7, -9, 18, 14, 18, 'moon')
    f = q.part('ml_jaw', (-6, 0, -18), (0, 6, 0)); f.box(-5, -6, -14, 10, 12, 16, 'moon').box(-3, -4, -22, 7, 8, 9, 'moon').box(4, -2, -19, 2, 4, 15, 'star'); shard(f, 'ml_tip', (1, 0, -21), (90, 0, 10), 5, 4)
    for i, (x, z, w, h, a, b) in enumerate(((-5, -12, 6, 12, -8, -24), (2, -8, 5, 9, 10, 12), (4, -15, 4, 7, -20, 26), (-7, -5, 4, 6, 22, -34))): shard(q, f'ml_growth{i}', (x, -7, z), (a, 0, b), w, h)
    q = r.part('maul_finger'); q.box(-4, -5, -3, 8, 10, 8, 'dusk').box(-4, -5, -14, 8, 10, 13, 'moon').box(-3.5, -4, -21, 6, 8, 8, 'moon').box(-5, -2, -18, 2, 4, 14, 'star'); shard(q, 'mf_tip', (-1, 0, -20), (90, 0, -12), 4, 3)
    q = r.part('shear'); q.box(-4, -4, -4, 8, 8, 7, 'dusk').box(-6, -6, -17, 12, 12, 14, 'moon').part('sr_turn', (0, 0, -10), (0, 45, 0)).box(-6, -5, -6, 12, 10, 12, 'moon')
    f = q.part('sr_jaw', (4, 0, -15), (0, -5, 0)); f.box(-3, -4, -12, 6, 8, 13, 'moon').box(-2.5, -3, -22, 5, 6, 11, 'moon').box(-4, -1.5, -21, 2, 3, 18, 'star').box(-1.5, -1.5, -27, 3, 3, 6, 'star')
    shard(q, 'sr_growth', (3, -5, -9), (16, 0, 24), 4, 7); shard(q, 'sr_growth2', (-2, -5, -5), (24, 0, -16), 3, 5)
    q = r.part('shear_finger'); q.box(-3, -4, -3, 6, 8, 7, 'dusk').box(-2.5, -3, -13, 5, 6, 11, 'moon').box(-2, -2.5, -21, 4, 5, 9, 'moon').box(2, -1.5, -19, 2, 3, 16, 'star').box(-1, -1, -25, 2, 2, 5, 'star')
    q = r.part('fang'); q.box(-3, -2, -3, 6, 9, 6, 'dusk').part('fg_tip', (0, 7, 0), (-20, 0, 0)).box(-2, -1, -2, 4, 5, 4, 'moon').box(-1, 3, -1, 2, 4, 2, 'star')
    return m


def star_spike():
    """What breaks out of the ground when it strikes it. The ground is y = 24."""
    m = Model('star_spike', (64, 64)); b = m.root.part('cluster', (0, 24, 0))
    for i, (x, z, a, c, w, h) in enumerate(((0, 0, 0, 0, 7, 20), (-4, 2, 8, -20, 5, 13), (4, 1, 6, 22, 5, 14), (1, -4, 24, 4, 4, 11), (-1, 5, -24, -5, 4, 10))): shard(b, f'spike{i}', (x, 1, z), (a, 0, c), w, h)
    return m


def star_seed():
    """A star lodged in the ground: a ring of points round a warm middle."""
    m = Model('star_seed', (64, 64)); b = m.root.part('seed', (0, 12, 0)); b.box(-3, -3, -3, 6, 6, 6, 'rose').part('sd_turn', rot=(45, 45, 0)).box(-3, -3, -3, 6, 6, 6, 'rose')
    for i in range(5): shard(b, f'point{i}', (0, 0, 0), (0, 0, i*72), 4, 11)
    for i, a in enumerate((90, -90)): shard(b, f'pole{i}', (0, 0, 0), (a, 0, 0), 4, 7)
    return m


def star_mite():
    """Its young: a five-legged star the size of a cat."""
    m = Model('star_mite', (64, 64)); b = m.root.part('body', (0, 18.2, 0)); b.box(-3, -2, -3, 6, 4, 6, 'moon').part('mt_turn', rot=(0, 45, 0)).box(-3, -2.5, -3, 6, 4, 6, 'moon')
    b.box(-1.5, -3.5, -1.5, 3, 2, 3, 'rose')
    for i in range(5):
        a = b.part(f'leg{i}', rot=(0, i*72, 0)).part(f'thigh{i}', (0, 0, -3), (-30, 0, 0)); a.box(-1.5, -1, -6, 3, 2, 7, 'moon').box(-.5, -2, -5, 1, 1, 4, 'star')
        a.part(f'shin{i}', (0, 0, -6), (102, 0, 0)).box(-1, -1, -7, 2, 2, 7, 'dusk').box(-.5, -.5, -9, 1, 1, 3, 'star')
    return m


if __name__ == '__main__':
    prev = os.path.join(ROOT, 'tools/preview')
    for d in (TEX, JAVA, prev): os.makedirs(d, exist_ok=True)
    for fn, cls in ((fossil, 'FossilGeometry'), (wheel, 'WheelGeometry'), (gear_top, 'GearTopGeometry'), (shardling, 'ShardlingGeometry'),
                    (smelt_head, 'SmeltHeadGeometry'), (smelt_segment, 'SmeltSegmentGeometry'), (smelt_tail, 'SmeltTailGeometry'),
                    (cratersting, 'CraterstingGeometry'), (star_spike, 'StarSpikeGeometry'), (star_seed, 'StarSeedGeometry'), (star_mite, 'StarMiteGeometry')):
        m = fn(); m.pack(); tex, glow = m.paint()
        tex.save(f'{TEX}/{m.name}.png')
        if m.name != 'gear_top': glow.save(f'{TEX}/{m.name}_glow.png')
        if fn is fossil:
            for c in (1, 2):
                a, g = m.paint(c); a.save(f'{TEX}/{m.name}_cracked{c}.png'); g.save(f'{TEX}/{m.name}_cracked{c}_glow.png')
        open(f'{JAVA}/{cls}.java', 'w').write(m.java('IGoByJake.forlornfossil.client.model', cls))
        print(m.name, 'texture rows used', m.used, 'of', m.size[1], 'cubes', sum(1 for _ in m.cubes()))
        if fn is cratersting: continue                             # loose pieces: tools/preview_sting.py puts them together
        if fn is fossil:
            v = [m.render(tex, 0, 5, 3.6, (560, 560), center=(0, -34, 0)), m.render(tex, 38, 14, 3.1, (760, 560), center=(0, -28, 0)),
                 m.render(tex, 90, 4, 3.1, (760, 560), center=(0, -28, 0)), m.render(tex, 30, 10, 3.4, (560, 560), hide=('mask',), center=(0, -28, -14))]
        else:
            sc = {'star_spike': 16, 'star_seed': 18, 'star_mite': 20, 'smeltcoil_head': 9, 'smeltcoil_segment': 11, 'smeltcoil_tail': 10, 'forlorn_wheel': 5.5, 'gear_top': 18, 'shardling': 17}[m.name]; ce = {'star_spike': (0, 13, 0), 'star_seed': (0, 12, 0), 'star_mite': (0, 20, 0), 'smeltcoil_head': (0, 0, -4), 'smeltcoil_segment': (0, 0, 0), 'smeltcoil_tail': (0, 0, 6), 'forlorn_wheel': (0, -20, 0), 'gear_top': (0, 20, 0), 'shardling': (0, 13, -1)}[m.name]
            v = [m.render(tex, a, p, sc, (560, 560), center=ce) for a, p in ((35, 20), (0, 5), (90, 5))]
        s = Image.new('RGB', (sum(i.width for i in v), 560)); x = 0
        for i in v: s.paste(i, (x, 0)); x += i.width
        s.save(f'{prev}/{m.name}.png')
