"""Every model of the mod. Run: python3 tools/make_models.py  (previews go to tools/preview)"""
import os, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(__file__))
from modelkit import Model
import bestiary
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
TEX = os.path.join(ROOT, 'src/main/resources/assets/forlornfossil/textures/entity')
JAVA = os.path.join(ROOT, 'src/main/java/IGoByJake/forlornfossil/client/model')
SIDES = ((1, 'l'), (-1, 'r'))


def octa(part, name, r, z, d, mat):
    """An eight-sided barrel: two boxes, one turned 45 degrees."""
    w = round(r * 1.53)
    part.box(-w/2, -w/2, z, w, w, d, mat).part(name, rot=(0, 0, 45)).box(-w/2, -w/2, z + .15, w, w, d, mat)


def smelt_head():
    """Built round 0,0,0, facing -z. Three drill petals close to a point and open on a furnace."""
    m = Model('smeltcoil_head', (256, 256)); h = m.root.part('head')
    octa(h, 'skull', 13, -8, 20, 'gunmetal'); octa(h, 'collar', 15, 8, 5, 'bronzed'); octa(h, 'brow', 14.5, -11, 4, 'bronzed')
    h.box(-6, -6, -13, 12, 12, 4, 'ember').part('throat', rot=(0, 0, 45)).box(-6, -6, -12.6, 12, 12, 4, 'ember')
    for i in range(3):
        q = h.part(f'arm{i}', rot=(0, 0, i*120)).part(f'petal{i}', (0, -9, -11), (17, 0, 0))
        q.box(-8, -3, -10, 16, 6, 11, 'gunmetal')
        q.part(f'blade{i}', (0, .5, -10), (0, 45, 0)).box(-6, -3, -6, 12, 5, 12, 'gunmetal')
        q.part(f'point{i}', (0, 4, -18), (24, 45, 0)).box(-4, -2, -4, 8, 4, 8, 'iron')
        q.box(-1.5, -5, -13, 3, 3, 13, 'bronzed').box(-5, 3, -8, 10, 1, 7, 'ember')
    for s, n in SIDES:
        for i in range(3): h.box(s*10.6 - .5, -6 + i*4, -6 + i*3, 1, 2, 6, 'ember')
        f = h.part(f'fin_{n}', (s*8, -9, 4), (28, s*22, s*38)); f.box(-1.5, -16, -1, 3, 18, 8, 'bronzed').part(f'fin_tip_{n}', (0, -15, 3), (45, 0, 0)).box(-1, -5, -5, 2, 10, 10, 'gunmetal')
    return m


def smelt_segment():
    m = Model('smeltcoil_segment', (128, 128)); b = m.root.part('segment')
    octa(b, 'barrel', 10, -10, 20, 'gunmetal'); octa(b, 'band', 11.5, -3, 6, 'bronzed')
    octa(b, 'seam', 8.5, -12, 3, 'ember')
    p = b.part('stack', (0, -9, 2), (-26, 0, 0)); p.box(-2, -9, -3, 4, 10, 7, 'iron').box(-1, -9.6, -2, 2, 1, 5, 'ember')
    for s, n in SIDES: b.part(f'vane_{n}', (s*8.5, 3, 1), (0, s*24, s*20)).box(0 if s > 0 else -7, -1, -4, 7, 2, 9, 'bronzed')
    return m


def smelt_tail():
    m = Model('smeltcoil_tail', (128, 128)); b = m.root.part('tail')
    octa(b, 'barrel', 8, -10, 10, 'gunmetal'); octa(b, 'mid', 6, 0, 9, 'bronzed'); octa(b, 'seam', 6.5, -12, 3, 'ember')
    for i in range(3):
        q = b.part(f'hook_arm{i}', rot=(0, 0, i*120)).part(f'hook{i}', (0, -3, 7), (-34, 0, 0)); q.box(-2, -2, 0, 4, 4, 13, 'gunmetal')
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


def triceratops():
    """The Forlorn Fossil, in loose pieces, each built round its own joint: -z runs along it, -y is its back."""
    m = Model('forlorn_fossil', (512, 512)); r = m.root
    q = r.part('chest'); q.box(-5, -13, -18, 10, 10, 40, 'old').box(-4, 15, -13, 8, 5, 24, 'old').part('ch_keel', (0, 17, -13), (0, 45, 0)).box(-3.5, -3, -3.5, 7, 6, 7, 'bone')
    for i in range(5): q.part(f'ch_fin{i}', (0, -11, -13 + i*8), (-22, 0, 0)).box(-1.5, -12 + abs(i-2), -3, 3, 13, 6, 'old')
    for s, n in SIDES:
        for i, (up, lo) in enumerate(((17, 15), (20, 18), (21, 20), (20, 18), (17, 14))):
            u = q.part(f'rib_{n}{i}', (s*4, -11, -14 + i*8.4), (0, 0, s*-58)).box(-2, 0, -2, 4, up, 4, 'bone')
            u.part(f'rib_low_{n}{i}', (0, up-1, 0), (0, 0, s*60)).box(-1.5, 0, -1.5, 3, lo, 3, 'bone')
        q.part(f'blade_{n}', (s*13, -9, -12), (22, 0, s*-14)).box(-2, -6, -6, 4, 24, 12, 'old')
    q = r.part('vertebra'); q.box(-4.5, -4.5, -8, 9, 9, 16, 'old').part('vt_fin', (0, -4, 0), (-20, 0, 0)).box(-1.5, -10, -3, 3, 11, 6, 'old')
    for s, n in SIDES: q.part(f'vt_rib_{n}', (s*4, -2, 0), (0, 0, s*-62)).box(-1.5, 0, -1.5, 3, 15, 3, 'bone').part(f'vt_rib_low_{n}', (0, 14, 0), (0, 0, s*52)).box(-1.5, 0, -1.5, 3, 9, 3, 'bone')
    q = r.part('hips'); q.box(-6, -9, -14, 12, 12, 28, 'old')
    for i in range(3): q.part(f'hp_fin{i}', (0, -7, -9 + i*8), (-20, 0, 0)).box(-1.5, -11, -3, 3, 12, 6, 'old')
    for s, n in SIDES: q.part(f'hp_{n}', (s*7, -6, 0), (0, s*8, s*-24)).box(-2, -6, -17, 5, 17, 32, 'bone')
    q = r.part('neck'); q.box(-6, -6, -17, 12, 12, 19, 'old')
    for i in range(2): q.part(f'nk_fin{i}', (0, -5, -4 - i*7), (-24, 0, 0)).box(-1.5, -8, -2.5, 3, 9, 5, 'old')
    # the bare skull: a long wedge down to a hooked beak, turned boxes so it narrows instead of stepping
    q = r.part('skull'); q.box(-10, -10, -16, 20, 15, 20, 'bone').part('sk_snout', (0, -2, -17), (0, 45, 0)).box(-9, -6, -9, 18, 11, 18, 'bone')
    q.part('sk_beak', (0, -1, -27), (0, 45, 0)).box(-5.5, -5, -5.5, 11, 11, 11, 'old').part('sk_hook', (-3, 6, -3), (0, 0, 0)).box(-2, 0, -2, 4, 5, 4, 'old')
    q.part('sk_crest', (0, -9, 1), (-38, 0, 0)).box(-13, -15, -2, 26, 16, 4, 'old').part('sk_crest_top', (0, -13, 0), (0, 0, 45)).box(-8, -8, -2.5, 16, 16, 5, 'bone')
    for s, n in SIDES:
        q.box(8 if s > 0 else -11, -7, -13, 3, 7, 8, 'dark').box(9.4 if s > 0 else -11.4, -5, -11, 2, 3, 4, 'amber')
        q.part(f'sk_stump_{n}', (s*7, -9, -9), (-46, s*-10, 0)).box(-3, -9, -3, 6, 10, 6, 'old').part(f'sk_stump_tip_{n}', (0, -8, 0), (24, 45, 0)).box(-2, -4, -2, 4, 5, 4, 'bone')
        for i in range(4): q.part(f'sk_tooth_{n}{i}', (s*(8 - i*1.1), 4.5, -4 - i*4.4), (0, 45, 0)).box(-1, 0, -1, 2, 4, 2, 'mask')
    q = r.part('jaw'); q.box(-8, 0, -20, 16, 5, 22, 'old').part('jw_tip', (0, 1.5, -20), (0, 45, 0)).box(-6, -2, -6, 12, 6, 12, 'old').part('jw_hook', (-3, -2, -3)).box(-2, -4, -2, 4, 5, 4, 'bone')
    for s, n in SIDES:
        for i in range(4): q.part(f'jw_tooth_{n}{i}', (s*6.6, 0, -3 - i*4.4), (0, 45, 0)).box(-1, -4, -1, 2, 4, 2, 'mask')
    # what someone hung in its gullet: a string of amber, one great bead in the middle
    q = r.part('gorget'); import math
    for i in range(9):
        a = math.radians(-120 + i*30); q.part(f'bead{i}', (math.sin(a)*8.5, math.cos(a)*8.5, 0), (0, 0, 45)).box(-1.5, -1.5, -1.5, 3, 3, 3, 'amber')
    q.part('bead_big', (0, 9.5, -1), (0, 0, 45)).box(-3.5, -3.5, -2.5, 7, 7, 5, 'amber'); q.part('bead_core', (0, 0, 2), (0, 0, 45)).box(-5, -5, -1, 10, 10, 2, 'amber')
    q = r.part('humerus'); q.box(-4.5, -5, -23, 9, 10, 24, 'bone').box(-6, -7, -6, 12, 13, 10, 'bone')
    q = r.part('ulna'); q.box(-4, -4.5, -22, 8, 9, 23, 'bone').part('ul_spur', (0, 3, 0), (-30, 0, 0)).box(-2.5, -2, -2, 5, 8, 5, 'old')
    q = r.part('thigh'); q.box(-5, -6, -24, 10, 12, 26, 'bone').box(-6.5, -7.5, -5, 13, 14, 9, 'bone')
    q = r.part('shin'); q.box(-4.5, -5, -21, 9, 10, 22, 'bone')
    q = r.part('hock'); q.box(-4.5, -4.5, -10, 9, 9, 12, 'old')
    q = r.part('foot'); q.box(-7, -7, -6, 14, 7, 13, 'old')
    for i in (-1, 0, 1): q.part(f'ft_toe{i+1}', (i*4.6, -2, -6), (0, i*-14, 0)).box(-2.2, -3, -4, 4, 5, 6, 'bone').box(-1.5, -1.5, -6, 3, 3, 3, 'mask')
    q = r.part('tailbone'); q.box(-4.5, -4.5, -14, 9, 9, 15, 'old').part('tb_fin', (0, -4, -5), (-24, 0, 0)).box(-1.5, -7, -2.5, 3, 8, 5, 'old')
    q = r.part('tailtip'); q.box(-3, -3, -12, 6, 6, 13, 'old')
    for i, (z, a) in enumerate(((-7, 34), (-12, 30))):
        for s, n in SIDES: q.part(f'tt_spike_{n}{i}', (s*2, -1, z), (0, s*-24, s*(90 - a))).box(-1.5, -12, -1.5, 3, 13, 3, 'mask')
    # its face: plates turned 45 degrees make one wide face that narrows to the beak, under two brow horns and a frill
    k = r.part('face').part('mask', (0, -15, -20), (-10, 0, 0))
    k.part('plate_main', (0, 0, 0), (0, 0, 45)).box(-19, -19, -4, 38, 38, 8, 'mask')
    k.part('plate_brow', (0, -14, -1), (10, 0, 0)).box(-25, -8, -4, 50, 15, 9, 'mask')
    k.part('plate_chin', (0, 17, -4), (-20, 0, 45)).box(-7, -7, -5, 14, 14, 9, 'mask')
    k.part('ridge', (0, -2, -3), (0, 45, 0)).box(-5, -17, -5, 10, 34, 10, 'mask')
    k.part('ridge_low', (0, 17, -4), (14, 45, 0)).box(-3.5, -3, -3.5, 7, 13, 7, 'bone')
    k.part('nose_horn', (0, 5, -8), (28, 45, 0)).box(-3, -12, -3, 6, 13, 6, 'old').part('nose_horn2', (0, -11, 0), (8, 0, 0)).box(-2, -8, -2, 4, 8, 4, 'mask')
    for s, n in SIDES:
        c = k.part(f'cheek_{n}', (s*21, -1, 3), (0, s*-26, 0))
        c.part(f'cheek_plate_{n}', rot=(0, 0, 45)).box(-11, -11, -3, 22, 22, 6, 'mask')
        c.part(f'cheek_spur_{n}', (s*13, 5, 1), (0, 0, s*-38)).box(-3, 0, -2, 6, 13, 5, 'old')
        k.box(12 if s > 0 else -20, -10, -5.6, 8, 5, 2, 'dark').box(14 if s > 0 else -18, -9, -6.2, 4, 2, 1, 'amber')
        hn = k.part(f'horn_{n}', (s*17, -20, -2), (-52, s*-14, 0)).box(-4.5, -4, -4.5, 9, 7, 9, 'old')
        hb = hn.part(f'horn_b_{n}', (0, -3, 0), (14, s*45, 0)).box(-3.5, -15, -3.5, 7, 15, 7, 'bone')
        hb.part(f'horn_c_{n}', (0, -14, 0), (12, 0, s*8)).box(-2.5, -13, -2.5, 5, 13, 5, 'mask').part(f'horn_d_{n}', (0, -12, 0), (10, 0, s*8)).box(-1.5, -9, -1.5, 3, 9, 3, 'mask')
    fr = k.part('frill', (0, -10, 8), (-24, 0, 0))
    for i, a in enumerate((-74, -37, 0, 37, 74)):
        L = (27, 30, 31, 30, 27)[i]
        q = fr.part(f'frill{i}', rot=(0, 0, a)).box(-10, -L, -2, 20, L, 4, 'bone')
        q.part(f'scute{i}', (0, -L, 0), (0, 0, 45)).box(-6.5, -6.5, -2.5, 13, 13, 5, 'mask')
    return m


def face_pieces():
    """What it breaks into: five great shards that stand in the ground. The ground is y = 24."""
    m = Model('face_pieces', (256, 128)); r = m.root
    for s, n, i in ((1, 'l', 0), (-1, 'r', 1)):
        q = r.part(f'piece{i}', (0, 24, 0)).part(f'fp_horn{i}', (0, 2, 0), (-10, 0, s*14)); q.box(-6, -12, -6, 12, 14, 12, 'old').part(f'fp_hb{i}', (0, -11, 0), (12, 45, 0)).box(-4, -15, -4, 8, 16, 8, 'bone').part(f'fp_hc{i}', (0, -14, 0), (14, 0, 0)).box(-2.5, -13, -2.5, 5, 14, 5, 'mask')
        q = r.part(f'piece{i+2}', (0, 24, 0)).part(f'fp_frill{i}', (0, 2, 0), (-8, 0, s*-10)); q.box(-14, -30, -3, 28, 32, 6, 'mask').part(f'fp_fs{i}', (s*6, -30, 0), (0, 0, 45)).box(-7, -7, -3.5, 14, 14, 7, 'mask'); q.part(f'fp_fe{i}', (s*-9, -24, 0), (0, 0, 45)).box(-5, -5, -2.5, 10, 10, 5, 'bone')
    q = r.part('piece4', (0, 24, 0)).part('fp_beak', (0, 0, 0), (-14, 0, 0)); q.part('fp_bk', (0, -10, 0), (0, 0, 45)).box(-12, -12, -4, 24, 24, 8, 'mask'); q.part('fp_ridge', (0, -12, -4), (0, 45, 0)).box(-4, -14, -4, 8, 26, 8, 'mask')
    return m


def herd_beast():
    """One of the herd: dust and bone, running. The ground is y = 24."""
    m = Model('herd_beast', (256, 128)); b = m.root.part('body', (0, 4, 2)); b.box(-3, -6, -12, 6, 6, 26, 'old')
    for s, n in SIDES:
        for i in range(4): b.part(f'hb_rib_{n}{i}', (s*2, -4, -9 + i*6), (0, 0, s*-52)).box(-1, 0, -1.5, 2, 9, 3, 'bone').part(f'hb_rib_low_{n}{i}', (0, 8, 0), (0, 0, s*62)).box(-1, 0, -1.5, 2, 8, 3, 'bone')
        for f, z in (('f', -9), ('h', 10)):
            l = b.part(f'leg_{f}{n}', (s*6, 0, z)); l.box(-2, 0, -2.5, 4, 10, 5, 'bone').part(f'low_{f}{n}', (0, 9, 0)).box(-1.5, 0, -2, 3, 9, 4, 'old').box(-2.5, 8, -4, 5, 3, 7, 'old')
    h = b.part('head', (0, -4, -13), (12, 0, 0)); h.box(-5, -5, -10, 10, 9, 12, 'bone').part('hb_snout', (0, 0, -10), (0, 45, 0)).box(-4.5, -3, -4.5, 9, 7, 9, 'old')
    h.part('hb_frill', (0, -4, 0), (-34, 0, 0)).box(-11, -13, -1.5, 22, 14, 3, 'mask').part('hb_frill_top', (0, -12, 0), (0, 0, 45)).box(-6, -6, -2, 12, 12, 4, 'mask')
    for s, n in SIDES:
        h.box(3.5 if s > 0 else -5.5, -3, -9, 2, 2, 3, 'amber'); h.part(f'hb_horn_{n}', (s*4, -4, -6), (58, s*-8, 0)).box(-1.5, -14, -1.5, 3, 15, 3, 'mask')
    h.part('hb_nose', (0, -2, -12), (30, 45, 0)).box(-1.5, -6, -1.5, 3, 7, 3, 'mask')
    b.part('tail', (0, -4, 14), (-14, 0, 0)).box(-2, -2, 0, 4, 4, 14, 'old')
    return m


def rib_spike():
    """A rib breaking out of the ground, curving inward. The ground is y = 24."""
    m = Model('rib_spike', (64, 64)); b = m.root.part('rib', (0, 25, 3), (20, 0, 0)); b.box(-2.5, -13, -2.5, 5, 14, 5, 'old').part('rb_mid', (0, -12, 0), (-24, 0, 0)).box(-2, -12, -2, 4, 13, 4, 'bone').part('rb_top', (0, -11, 0), (-26, 0, 0)).box(-1.5, -9, -1.5, 3, 10, 3, 'mask')
    return m


def rat_king():
    """Loose pieces like the fossil's. A fat old rat gone over to the sculk: it grows through the pelt and stands up as a crown."""
    m = Model('rat_king', (256, 256)); r = m.root
    q = r.part('chest'); q.box(-8, -8, -13, 16, 15, 25, 'pelt').part('ch_round', (0, 0, -1), (0, 0, 45)).box(-8, -8, -12, 16, 16, 22, 'pelt'); q.box(-5, 6, -11, 10, 4, 18, 'skin')
    q.part('ch_moss', (0, -8, 0), (0, 0, 0)).box(-6, -2, -10, 12, 4, 20, 'sculk'); q.box(-4, -1, -15, 8, 7, 4, 'echo')
    for i in range(3): q.part(f'ch_spine{i}', (0, -9, -7 + i*8), (-28, 0, 0)).box(-1.5, -8 + i, -1.5, 3, 9, 3, 'ash')
    q = r.part('vertebra'); q.box(-7, -7, -5, 14, 13, 10, 'pelt').part('vt_round', rot=(0, 0, 45)).box(-7, -7, -4, 14, 14, 8, 'pelt'); q.box(-4, -9, -3, 8, 3, 6, 'sculk').part('vt_spine', (0, -8, 0), (-24, 0, 0)).box(-1, -6, -1, 2, 7, 2, 'ash')
    q = r.part('hips'); q.box(-9, -9, -11, 18, 17, 23, 'pelt').part('hp_round', (0, -1, 1), (0, 0, 45)).box(-9, -9, -9, 18, 18, 19, 'pelt'); q.box(-6, -12, -8, 12, 4, 15, 'sculk')
    for s, n in SIDES: q.part(f'hp_bloom_{n}', (s*8, -7, 3), (0, 0, s*38)).box(-3, -2, -4, 6, 3, 8, 'sculk').box(-2, -3, -2, 4, 2, 4, 'echo')
    q = r.part('neck'); q.box(-5.5, -5.5, -13, 11, 11, 15, 'pelt')
    q = r.part('ruff'); q.part('rf', rot=(0, 0, 45)).box(-7, -7, -7, 14, 14, 8, 'pelt'); q.part('rf_b').box(-7.5, -7.5, -5, 15, 15, 6, 'pelt')
    # long wedge of a head; the snout is turned boxes so it runs to a point
    q = r.part('head'); q.box(-7, -7, -10, 14, 12, 13, 'pelt').box(-5, -4, -19, 10, 8, 10, 'pelt').part('hd_snout', (0, 0, -19), (0, 45, 0)).box(-4.5, -3.5, -4.5, 9, 7, 9, 'pelt').part('hd_nose', (-4.5, -1, -4.5)).box(-1.5, -1.5, -1.5, 4, 4, 4, 'skin')
    q.box(-5, -8.5, -8, 10, 2, 10, 'sculk')
    for s, n in SIDES:
        q.box(4 if s > 0 else -7.6, -4, -11, 4, 3, 3, 'dark').box(5 if s > 0 else -7.9, -3.4, -11.6, 3, 2, 2, 'echo')
        e = q.part(f'hd_ear_{n}', (s*6, -6, 0), (-14, s*-24, s*34)); e.box(-4, -9, -1, 8, 10, 2, 'pelt').box(-3, -8, -1.5, 6, 8, 1, 'skin')
        for i in range(3): q.part(f'hd_whisk_{n}{i}', (s*3.5, 1 + i*.8, -20), (0, s*(16 + i*14), s*(-12 + i*12))).box(0 if s > 0 else -11, 0, 0, 11, 1, 1, 'ash')
    q = r.part('jaw'); q.box(-3.5, -1, -17, 7, 3, 18, 'pelt').box(-2.5, -4, -18, 2, 5, 2, 'ash').box(.5, -4, -18, 2, 5, 2, 'ash')
    q = r.part('incisor'); q.box(-2, -1.5, -13, 4, 3, 14, 'ash').part('in_edge', (0, 0, -13), (0, 45, 0)).box(-1.4, -1, -1.4, 3, 2, 3, 'ash')
    # the crown: ribs of a shrieker, with an echo shard burning between them
    q = r.part('crown')
    for i in range(7): q.part(f'cr_{i}', rot=(0, i*360/7, 0)).part(f'cr_rib{i}', (0, 0, -6), (18, 0, 0)).box(-1.5, -9 - (i % 2)*3, -1, 3, 10 + (i % 2)*3, 2, 'ash')
    q.box(-5, -2, -5, 10, 3, 10, 'sculk').part('cr_shard', (0, -8, 0), (0, 45, 20)).box(-1.5, -5, -1.5, 3, 10, 3, 'echo')
    q = r.part('humerus'); q.box(-3, -4, -15, 6, 8, 16, 'pelt').box(-4, -5, -5, 8, 10, 8, 'pelt')
    q = r.part('ulna'); q.box(-2.5, -2.5, -15, 5, 5, 16, 'pelt')
    q = r.part('thigh'); q.box(-4, -6, -16, 8, 12, 17, 'pelt'); q = r.part('shin'); q.box(-2.5, -3, -16, 5, 6, 17, 'pelt'); q = r.part('hock'); q.box(-2, -2, -11, 4, 4, 13, 'skin')
    for nm, w, d in (('hand', 5, 6), ('foot', 6, 12)):
        q = r.part(nm); q.box(-w/2, -3, -d/2, w, 3, d, 'skin')
        for i in range(4): q.part(f'{nm}_toe{i}', ((i - 1.5)*1.7, -1, -d/2), (0, (i - 1.5)*-13, 0)).box(-.7, -1, -5, 1, 2, 5, 'skin').box(-.7, -.5, -7.5, 1, 1, 3, 'ash')
    r.part('tailbone').box(-2, -2, -7, 4, 4, 8, 'skin'); r.part('tailmoss').box(-2, -2, -7, 4, 4, 8, 'skin').box(-2.5, -3, -6, 5, 2, 5, 'sculk')
    r.part('tailtip').box(-1, -1, -7, 2, 2, 8, 'skin')
    return m


def sculk_rat():
    m = Model('sculk_rat', (128, 64)); b = m.root.part('body', (0, 16, 1)); b.box(-3.5, -4, -6, 7, 7, 13, 'pelt').box(-4.5, -4.5, -1, 9, 8, 8, 'pelt').box(-3, -5.5, -3, 6, 2, 9, 'sculk')
    b.part('back', (0, -1, 2), (0, 0, 45)).box(-3, -3, -6, 6, 6, 11, 'pelt'); b.part('bloom', (1, -5, 3), (0, 20, 12)).box(-1.5, -2, -1.5, 3, 2, 3, 'echo')
    h = b.part('head', (0, -2, -7)).box(-3, -3, -5, 6, 6, 6, 'pelt').box(-2, -1, -9, 4, 3, 4, 'pelt'); h.part('nose', (0, .4, -9), (0, 45, 0)).box(-1, -1, -1, 2, 2, 2, 'skin')
    for s, n in SIDES:
        h.box(1.5 if s > 0 else -3.5, -1.5, -5.4, 2, 1, 1, 'echo'); h.part(f'ear_{n}', (s*2.4, -2.2, -1), (-10, s*-20, s*22)).box(-2, -4, -.5, 4, 4, 1, 'skin')
        for f, z in (('f', -4), ('h', 5)):
            l = b.part(f'leg_{f}{n}', (s*3, 1, z)); l.box(-1.5, 0, -1.5, 3, 4, 3, 'pelt').part(f'low_{f}{n}', (0, 3.5, 0)).box(-1, 0, -1, 2, 3, 2, 'skin').box(-1, 2.5, -3, 2, 1, 4, 'skin')
    h.part('jaw', (0, 2, -4), (8, 0, 0)).box(-1.5, 0, -4, 3, 1, 5, 'pelt'); h.box(-1, 1.5, -8.8, 2, 3, 1, 'ash')
    b.part('tail', (0, 0, 7), (-8, 0, 0)).box(-1, -1, 0, 2, 2, 8, 'skin').part('tail2', (0, 0, 8), (14, 0, 0)).box(-.5, -.5, 0, 1, 1, 9, 'skin')
    return m


def sculk_spur():
    """What its bite drags up. The ground is y = 24."""
    m = Model('sculk_spur', (64, 64)); b = m.root.part('blade', (0, 24, 0), (-14, 0, 0)); b.box(-3, -11, -3, 6, 13, 6, 'sculk').part('sp_mid', (0, -10, 0), (8, 45, 0)).box(-2, -9, -2, 4, 10, 4, 'sculk').part('sp_tip', (0, -8, 0), (6, 0, 0)).box(-1.5, -6, -1.5, 3, 7, 3, 'echo')
    for i, (x, a, h) in enumerate(((-4, -26, 9), (4, 30, 7))): b.part(f'sp_side{i}', (x, 0, 1), (8, 0, a)).box(-1.5, -h, -1.5, 3, h + 2, 3, 'ash')
    return m


if __name__ == '__main__':
    prev = os.path.join(ROOT, 'tools/preview')
    for d in (TEX, JAVA, prev): os.makedirs(d, exist_ok=True)
    for fn, cls in ((triceratops, 'FossilGeometry'), (face_pieces, 'FacePieceGeometry'), (herd_beast, 'HerdBeastGeometry'), (rib_spike, 'RibSpikeGeometry'),
                    (smelt_head, 'SmeltHeadGeometry'), (smelt_segment, 'SmeltSegmentGeometry'), (smelt_tail, 'SmeltTailGeometry'),
                    (rat_king, 'RatKingGeometry'), (sculk_rat, 'SculkRatGeometry'), (sculk_spur, 'SculkSpurGeometry'),
                    (cratersting, 'CraterstingGeometry'), (star_spike, 'StarSpikeGeometry'), (star_seed, 'StarSeedGeometry'), (star_mite, 'StarMiteGeometry')) + tuple(bestiary.ALL.items()):
        m = fn(); m.pack(); tex, glow = m.paint()
        tex.save(f'{TEX}/{m.name}.png')
        if m.name not in ('face_pieces', 'rib_spike'): glow.save(f'{TEX}/{m.name}_glow.png')
        if fn in bestiary.DARK:
            a = tex.copy(); px = a.convert('RGB').point(lambda v: int(v * .16)); px.putalpha(tex.getchannel('A')); px.save(f'{TEX}/{m.name}_dark.png'); glow.save(f'{TEX}/{m.name}_dark_glow.png')
        for end, swap in bestiary.SKINS.get(fn, {}).items():
            n = fn()
            for _, c in n.cubes(): c['mat'] = swap.get(c['mat'], c['mat'])
            n.pack(); a, g = n.paint(); a.save(f'{TEX}/{m.name}{end}.png'); g.save(f'{TEX}/{m.name}{end}_glow.png')
        if fn is triceratops:
            for c in (1, 2):
                a, g = m.paint(c); a.save(f'{TEX}/{m.name}_cracked{c}.png'); g.save(f'{TEX}/{m.name}_cracked{c}_glow.png')
        open(f'{JAVA}/{cls}.java', 'w').write(m.java('IGoByJake.forlornfossil.client.model', cls))
        print(m.name, 'texture rows used', m.used, 'of', m.size[1], 'cubes', sum(1 for _ in m.cubes()))
        if fn in (cratersting, rat_king, triceratops) or fn in bestiary.ALL: continue                # loose pieces: the game puts them together
        sc, ce = {'star_spike': (16, (0, 13, 0)), 'star_seed': (18, (0, 12, 0)), 'star_mite': (20, (0, 20, 0)), 'smeltcoil_head': (9, (0, 0, -4)), 'smeltcoil_segment': (11, (0, 0, 0)), 'smeltcoil_tail': (10, (0, 0, 6)),
                  'sculk_rat': (17, (0, 17, 1)), 'sculk_spur': (15, (0, 12, 0)), 'rib_spike': (13, (0, 10, 0)), 'herd_beast': (9, (0, 6, 0)), 'face_pieces': (8, (0, 10, 0))}[m.name]
        if fn is face_pieces: v = [m.render(tex, 30, 12, sc, (340, 560), center=ce, hide=[f'piece{k}' for k in range(5) if k != q]) for q in range(5)]
        else: v = [m.render(tex, a, p, sc, (560, 560), center=ce) for a, p in ((35, 20), (0, 5), (90, 5))]
        s = Image.new('RGB', (sum(i.width for i in v), 560)); x = 0
        for i in v: s.paste(i, (x, 0)); x += i.width
        s.save(f'{prev}/{m.name}.png')
