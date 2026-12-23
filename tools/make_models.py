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
    """Moon rock grown through with amethyst, and with diamond wherever it cuts. Loose pieces, each built round its own joint:
    -z runs along the bone, -y is its back. The game places them (Pieces). 58 boxes."""
    m = Model('cratersting', (512, 256)); r = m.root; K, D, A, X = 'moon', 'dusk', 'star', 'diamond'
    p = r.part('shield'); p.box(-15, -8, -22, 30, 12, 38, K).box(-11, 4, -19, 22, 4, 34, D).box(-9, -12, -14, 18, 5, 26, K).box(-12, -5, -30, 24, 9, 9, K)
    for s, n in SIDES: p.box(2 if s > 0 else -7, -9, -28, 5, 4, 4, 'rose'); shard(p, f'rim_{n}', (s*14, -5, 0), (0, 0, s*48), 6, 11, A)
    for i, (w, h, d) in enumerate(((32, 13, 16), (28, 12, 16), (22, 11, 15))): q = r.part(f'plate{i}'); q.box(-w/2, -h + 5, -12, w, h, d, K).box(-w/2 + 3, 4, -11, w - 6, 4, d - 2, D); shard(q, f'pl_shard{i}', (0, -h + 6, -4), (-20, 0, 0), 6 - i, 8 - i, A)
    r.part('heart').box(-8, -5, -8, 16, 8, 16, 'rose')
    r.part('petal').box(-6, -4, -20, 12, 3, 21, K).box(-5, -1, -19, 10, 2, 20, X)
    q = r.part('tail'); q.box(-6, -6, -17, 12, 12, 17, K).box(-3, -9, -13, 6, 4, 8, A)
    q = r.part('sting'); q.box(-7, -7, -10, 14, 14, 13, D).box(-4, -4, -20, 8, 8, 11, X).box(-2, -2, -31, 4, 4, 12, X)
    r.part('hip').box(-5, -5, -5, 10, 10, 10, D)
    q = r.part('femur'); q.box(-4, -5, -32, 8, 9, 34, K); shard(q, 'fm_knee', (0, -3, -28), (30, 0, 0), 4, 6, A)
    r.part('tibia').box(-3, -3.5, -33, 6, 7, 36, K); r.part('tarsus').box(-2, -2, -15, 4, 4, 17, D).box(-1.5, -1.5, -23, 3, 3, 9, X)
    r.part('upper').box(-4, -4, -23, 8, 8, 25, K); r.part('fore').box(-5, -5, -20, 10, 10, 22, K)
    # the hammer: one great block with a diamond edge; the shear: two long diamond blades
    q = r.part('maul'); q.box(-11, -9, -21, 22, 18, 22, K).box(-11, -6, -38, 11, 12, 18, K).box(0, -3, -34, 2, 6, 14, X); shard(q, 'ml_growth', (2, -8, -10), (-8, 0, 14), 7, 9, A)
    r.part('maul_finger').box(-4, -5, -22, 8, 10, 25, K).box(-6, -3, -19, 2, 6, 15, X)
    r.part('shear').box(-7, -6, -18, 14, 12, 19, K).box(1, -4, -30, 6, 8, 13, K).box(1, -2, -42, 4, 4, 13, X)
    r.part('shear_finger').box(-3, -4, -13, 6, 8, 16, K).box(-2, -2, -27, 4, 4, 15, X)
    r.part('fang').box(-3, -2, -3, 6, 9, 6, D).box(-1, 6, -1, 2, 5, 2, X)
    return m


def star_spike():
    """What breaks out of the ground when it strikes it. The ground is y = 24."""
    m = Model('star_spike', (64, 64)); b = m.root.part('cluster', (0, 24, 0)); shard(b, 'spike0', (0, 1, 0), (0, 0, 0), 7, 18); shard(b, 'spike1', (-4, 1, 2), (8, 0, -20), 5, 11, 'diamond')
    return m


def star_seed():
    """A diamond it has thrown: where one stands, the scorpion is about to come down."""
    m = Model('star_seed', (64, 64)); b = m.root.part('seed', (0, 12, 0)); b.box(-5, -5, -5, 10, 10, 10, 'diamond').part('sd_turn', rot=(45, 0, 45)).box(-4, -4, -4, 8, 8, 8, 'star')
    return m


def star_mite():
    """Its young: a silverfish with a scorpion's tail."""
    m = Model('star_mite', (64, 32)); b = m.root.part('body', (0, 20, 0)); b.box(-3, -2, -4, 6, 5, 6, 'moon')
    h = b.part('head', (0, 1, -4)); h.box(-2, -2, -4, 4, 4, 4, 'moon')
    for s, n in SIDES: h.box(1 if s > 0 else -4, -1, -8, 3, 2, 5, 'diamond')
    t = b.part('tail0', (0, 0, 2)); t.box(-2, -1, 0, 4, 4, 4, 'moon'); u = t.part('tail1', (0, 0, 4)); u.box(-1.5, -1, 0, 3, 3, 4, 'moon'); v = u.part('tail2', (0, 0, 4)); v.box(-1, -1, 0, 2, 2, 5, 'dusk').box(-1, -3, 4, 2, 3, 2, 'diamond')
    return m


def triceratops():
    """The Forlorn Fossil, in loose pieces, each built round its own joint: -z runs along it, -y is its back. 52 boxes."""
    m = Model('forlorn_fossil', (512, 256)); r = m.root
    q = r.part('chest'); q.box(-5, -13, -18, 10, 10, 40, 'old').box(-4, 15, -13, 8, 5, 24, 'old')
    for s, n in SIDES:
        for i in range(3): u = q.part(f'rib_{n}{i}', (s*4, -11, -12 + i*13), (0, 0, s*-52)).box(-2, 0, -3, 4, 19, 6, 'bone'); u.part(f'rib_low_{n}{i}', (0, 18, 0), (0, 0, s*56)).box(-2, 0, -3, 4, 17, 6, 'bone')
        q.part(f'blade_{n}', (s*13, -9, -12), (22, 0, s*-14)).box(-2, -6, -6, 4, 24, 12, 'old')
    r.part('vertebra').box(-4.5, -4.5, -8, 9, 9, 16, 'old').box(-1.5, -12, -4, 3, 8, 8, 'old')
    q = r.part('hips'); q.box(-6, -9, -14, 12, 12, 28, 'old').box(-1.5, -16, -10, 3, 8, 20, 'old')
    for s, n in SIDES: q.part(f'hp_{n}', (s*7, -6, 0), (0, s*8, s*-24)).box(-2, -6, -17, 5, 17, 32, 'bone')
    r.part('neck').box(-6, -6, -17, 12, 12, 19, 'old')
    # the bare skull: a wedge down to a hooked beak
    q = r.part('skull'); q.box(-10, -10, -16, 20, 15, 20, 'bone').box(-7, -7, -28, 14, 12, 13, 'bone').box(-3, -5, -34, 6, 14, 7, 'old'); q.part('sk_crest', (0, -9, 1), (-38, 0, 0)).box(-13, -17, -2, 26, 18, 4, 'old')
    for s, n in SIDES: q.box(8.4 if s > 0 else -10.4, -7, -12, 2, 5, 6, 'amber'); q.part(f'sk_stump_{n}', (s*7, -9, -9), (-46, s*-10, 0)).box(-3, -10, -3, 6, 11, 6, 'old')
    # the jaw is a fork, open in the middle: what hangs behind it has to be seen from in front
    q = r.part('jaw'); q.box(-8, 0, -3, 16, 5, 5, 'old').box(-8, 0, -20, 4, 5, 18, 'old').box(4, 0, -20, 4, 5, 18, 'old')
    # what someone hung in its gullet: a string of amber, one great bead in the middle. Large and bright: this is where to strike
    q = r.part('gorget'); q.box(-6, 3, -4, 12, 12, 8, 'glow').box(-10, -9, -1.5, 3, 14, 3, 'amber').box(7, -9, -1.5, 3, 14, 3, 'amber')
    r.part('humerus').box(-4.5, -5, -23, 9, 10, 24, 'bone').box(-6, -7, -6, 12, 13, 10, 'bone'); r.part('ulna').box(-4, -4.5, -22, 8, 9, 23, 'bone')
    r.part('thigh').box(-5, -6, -24, 10, 12, 26, 'bone'); r.part('shin').box(-4.5, -5, -21, 9, 10, 22, 'bone'); r.part('hock').box(-4.5, -4.5, -10, 9, 9, 12, 'old')
    r.part('foot').box(-7, -7, -6, 14, 7, 13, 'old').box(-6, -4, -10, 12, 4, 5, 'mask')
    r.part('tailbone').box(-4.5, -4.5, -14, 9, 9, 15, 'old'); q = r.part('tailtip'); q.box(-3, -3, -12, 6, 6, 13, 'old')
    for s, n in SIDES: q.part(f'tt_spike_{n}', (s*2, -1, -9), (0, s*-24, s*60)).box(-1.5, -12, -1.5, 3, 13, 3, 'mask')
    # its face: one great plate turned 45 degrees, a brow over it, two horns and a frill
    k = r.part('face').part('mask', (0, -15, -20), (-10, 0, 0))
    k.part('plate_main', (0, 0, 0), (0, 0, 45)).box(-19, -19, -4, 38, 38, 8, 'mask'); k.part('plate_brow', (0, -14, -1), (10, 0, 0)).box(-25, -8, -4, 50, 15, 9, 'mask')
    k.part('ridge', (0, -2, -3), (0, 45, 0)).box(-5, -17, -5, 10, 34, 10, 'mask'); k.part('nose_horn', (0, 5, -8), (28, 45, 0)).box(-3, -16, -3, 6, 17, 6, 'old')
    for s, n in SIDES:
        k.box(12 if s > 0 else -20, -10, -6, 8, 5, 3, 'amber')
        hb = k.part(f'horn_{n}', (s*17, -20, -2), (-46, s*-14, 0)).box(-4.5, -16, -4.5, 9, 19, 9, 'old').part(f'horn_b_{n}', (0, -15, 0), (18, 0, s*10)).box(-3, -20, -3, 6, 21, 6, 'mask')
    fr = k.part('frill', (0, -10, 8), (-24, 0, 0))
    for i, a in enumerate((-62, 0, 62)): fr.part(f'frill{i}', rot=(0, 0, a)).box(-15, -30, -2, 30, 30, 4, 'bone')
    return m


def face_pieces():
    """What it breaks into: five shards that fly, tumble and go to dust. The ground is y = 24."""
    m = Model('face_pieces', (256, 64)); r = m.root
    for s, i in ((1, 0), (-1, 1)):
        r.part(f'piece{i}', (0, 24, 0)).part(f'fp_horn{i}', (0, 2, 0), (-10, 0, s*14)).box(-5, -26, -5, 10, 28, 10, 'mask')
        r.part(f'piece{i+2}', (0, 24, 0)).part(f'fp_frill{i}', (0, 2, 0), (-8, 0, s*-10)).box(-14, -26, -3, 28, 28, 6, 'mask')
    r.part('piece4', (0, 24, 0)).part('fp_beak', (0, 0, 0), (-14, 0, 0)).box(-11, -22, -4, 22, 24, 8, 'mask')
    return m


def rib_spike():
    """A bone breaking out of the ground: three blocks, each smaller. The ground is y = 24."""
    m = Model('rib_spike', (64, 64)); m.root.part('rib', (0, 25, 0)).box(-4, -11, -4, 8, 12, 8, 'mask').box(-3, -20, -3, 6, 9, 6, 'mask').box(-1.5, -28, -1.5, 3, 8, 3, 'bone')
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
    for fn, cls in ((triceratops, 'FossilGeometry'), (face_pieces, 'FacePieceGeometry'), (rib_spike, 'RibSpikeGeometry'),
                    (smelt_head, 'SmeltHeadGeometry'), (smelt_segment, 'SmeltSegmentGeometry'), (smelt_tail, 'SmeltTailGeometry'),
                    (rat_king, 'RatKingGeometry'), (sculk_rat, 'SculkRatGeometry'), (sculk_spur, 'SculkSpurGeometry'),
                    (cratersting, 'CraterstingGeometry'), (star_spike, 'StarSpikeGeometry'), (star_seed, 'StarSeedGeometry'), (star_mite, 'StarMiteGeometry')) + tuple(bestiary.ALL.items()):
        m = fn(); m.pack(); tex, glow = m.paint()
        tex.save(f'{TEX}/{m.name}.png')
        if m.name not in ('face_pieces', 'rib_spike'): glow.save(f'{TEX}/{m.name}_glow.png')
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
        sc, ce = {'star_spike': (16, (0, 13, 0)), 'star_seed': (18, (0, 12, 0)), 'star_mite': (20, (0, 20, 2)), 'smeltcoil_head': (9, (0, 0, -4)), 'smeltcoil_segment': (11, (0, 0, 0)), 'smeltcoil_tail': (10, (0, 0, 6)),
                  'sculk_rat': (17, (0, 17, 1)), 'sculk_spur': (15, (0, 12, 0)), 'rib_spike': (13, (0, 10, 0)), 'face_pieces': (8, (0, 10, 0))}[m.name]
        if fn is face_pieces: v = [m.render(tex, 30, 12, sc, (340, 560), center=ce, hide=[f'piece{k}' for k in range(5) if k != q]) for q in range(5)]
        else: v = [m.render(tex, a, p, sc, (560, 560), center=ce) for a, p in ((35, 20), (0, 5), (90, 5))]
        s = Image.new('RGB', (sum(i.width for i in v), 560)); x = 0
        for i in v: s.paste(i, (x, 0)); x += i.width
        s.save(f'{prev}/{m.name}.png')
