"""Midrange shapes, to be compared."""
import math
from modelkit import Model
SIDES = ((1, 'l'), (-1, 'r'))

def octa(part, name, r, z, d, mat, sq=1.0):
    w = round(r * 1.53); h = round(w * sq)
    part.box(-w/2, -h/2, z, w, h, d, mat).part(name, rot=(0, 0, 45)).box(-w/2, -w/2, z + .15, w, w, d, mat)

def shard(part, name, at, rot, w, h, mat='star'):
    q = part.part(name, at, rot).part(name + '_p', rot=(0, 45, 0)); q.box(-w/2, -h, -w/2, w, h + 1, w, mat)
    t = max(1, w - 2); q.box(-t/2, -h - t, -t/2, t, t, t, mat)

def triceratops():
    m = Model('forlorn_fossil', (512, 256)); r = m.root
    q = r.part('chest'); q.box(-5, -13, -18, 10, 10, 40, 'old').box(-4, 15, -14, 8, 5, 26, 'old')
    for i in range(3): q.part(f'ch_fin{i}', (0, -12, -11 + i*12), (-22, 0, 0)).box(-1.5, -11 + abs(i-1)*2, -3, 3, 12, 6, 'old')
    for s, n in SIDES:
        for i, (up, lo) in enumerate(((17, 15), (20, 19), (20, 19), (17, 15))):
            u = q.part(f'rib_{n}{i}', (s*4, -11, -13 + i*10.5), (0, 0, s*-56)).box(-2, 0, -2.5, 4, up, 5, 'bone'); u.part(f'rib_low_{n}{i}', (0, up-1, 0), (0, 0, s*60)).box(-1.5, 0, -2, 3, lo, 4, 'bone')
        q.part(f'blade_{n}', (s*13, -9, -12), (22, 0, s*-14)).box(-2, -6, -6, 4, 24, 12, 'old')
    q = r.part('vertebra'); q.box(-4.5, -4.5, -8, 9, 9, 16, 'old').part('vt_fin', (0, -4, 0), (-20, 0, 0)).box(-1.5, -9, -3, 3, 10, 6, 'old')
    for s, n in SIDES: q.part(f'vt_rib_{n}', (s*4, -2, 0), (0, 0, s*-62)).box(-1.5, 0, -2, 3, 14, 4, 'bone')
    q = r.part('hips'); q.box(-6, -9, -14, 12, 12, 28, 'old')
    for i in range(2): q.part(f'hp_fin{i}', (0, -8, -6 + i*11), (-20, 0, 0)).box(-1.5, -10, -3, 3, 11, 7, 'old')
    for s, n in SIDES: q.part(f'hp_{n}', (s*7, -6, 0), (0, s*8, s*-24)).box(-2, -6, -17, 5, 17, 32, 'bone')
    q = r.part('neck'); q.box(-6, -6, -17, 12, 12, 19, 'old').part('nk_fin', (0, -5, -7), (-24, 0, 0)).box(-1.5, -8, -3, 3, 9, 6, 'old')
    q = r.part('skull'); q.box(-10, -10, -16, 20, 15, 20, 'bone').part('sk_snout', (0, -2, -17), (0, 45, 0)).box(-8, -5, -8, 16, 10, 16, 'bone')
    q.part('sk_beak', (0, -1, -26), (0, 45, 0)).box(-5, -4, -5, 10, 12, 10, 'old'); q.part('sk_crest', (0, -9, 1), (-38, 0, 0)).box(-13, -17, -2, 26, 18, 4, 'old').box(-8, -21, -1.5, 16, 5, 3, 'bone')
    for s, n in SIDES:
        q.box(8 if s > 0 else -11, -7, -13, 3, 7, 8, 'dark').box(9.6 if s > 0 else -11.6, -5, -11, 2, 3, 4, 'amber'); q.part(f'sk_stump_{n}', (s*7, -9, -9), (-46, s*-10, 0)).box(-3, -10, -3, 6, 11, 6, 'old')
        for i in range(2): q.part(f'sk_tooth_{n}{i}', (s*(7.6 - i*1.6), 4.5, -6 - i*6), (0, 45, 0)).box(-1.5, 0, -1.5, 3, 4, 3, 'mask')
    q = r.part('jaw'); q.box(-8, 0, -3, 16, 5, 5, 'old').box(-8, 0, -20, 4, 5, 18, 'old').box(4, 0, -20, 4, 5, 18, 'old')
    for s, n in SIDES: q.part(f'jw_hook_{n}', (s*6, 0, -18), (18, s*20, 0)).box(-1.5, -5, -1.5, 3, 7, 3, 'mask')
    q = r.part('gorget'); q.box(-6, 3, -4, 12, 12, 8, 'glow').box(-10, -9, -1.5, 3, 14, 3, 'amber').box(7, -9, -1.5, 3, 14, 3, 'amber'); q.part('gg_c', (0, 9, 0), (0, 0, 45)).box(-6, -6, -3, 12, 12, 6, 'amber')
    r.part('humerus').box(-4.5, -5, -23, 9, 10, 24, 'bone').box(-6, -7, -6, 12, 13, 10, 'bone'); r.part('ulna').box(-4, -4.5, -22, 8, 9, 23, 'bone').part('ul_spur', (0, 3, 0), (-30, 0, 0)).box(-2.5, -2, -2, 5, 8, 5, 'old')
    r.part('thigh').box(-5, -6, -24, 10, 12, 26, 'bone').box(-6.5, -7.5, -5, 13, 14, 9, 'bone'); r.part('shin').box(-4.5, -5, -21, 9, 10, 22, 'bone'); r.part('hock').box(-4.5, -4.5, -10, 9, 9, 12, 'old')
    q = r.part('foot'); q.box(-7, -7, -6, 14, 7, 13, 'old')
    for i in (-1, 0, 1): q.part(f'ft_toe{i+1}', (i*4.7, -2, -6), (0, i*-14, 0)).box(-2, -2.6, -5, 4, 5, 7, 'mask')
    q = r.part('tailbone'); q.box(-4.5, -4.5, -14, 9, 9, 15, 'old').part('tb_fin', (0, -4, -6), (-24, 0, 0)).box(-1.5, -6, -2.5, 3, 7, 6, 'old')
    q = r.part('tailtip'); q.box(-3, -3, -12, 6, 6, 13, 'old')
    for i, (z, a) in enumerate(((-6, 34), (-11, 30))):
        for s, n in SIDES: q.part(f'tt_spike_{n}{i}', (s*2, -1, z), (0, s*-24, s*(90 - a))).box(-1.5, -12, -1.5, 3, 13, 3, 'mask')
    # its face: turned plates that narrow to a beak, under two brow horns and a frill of three with a worn plate on each
    k = r.part('face').part('mask', (0, -15, -20), (-10, 0, 0))
    k.part('plate_main', (0, 0, 0), (0, 0, 45)).box(-19, -19, -4, 38, 38, 8, 'mask'); k.part('plate_brow', (0, -14, -1), (10, 0, 0)).box(-25, -8, -4, 50, 15, 9, 'mask')
    k.part('plate_chin', (0, 17, -4), (-20, 0, 45)).box(-7, -7, -5, 14, 14, 9, 'old')
    k.part('ridge', (0, -2, -3), (0, 45, 0)).box(-5, -17, -5, 10, 34, 10, 'mask'); k.part('nose_horn', (0, 5, -8), (28, 45, 0)).box(-3, -12, -3, 6, 13, 6, 'old').part('nose_horn2', (0, -11, 0), (8, 0, 0)).box(-2, -8, -2, 4, 8, 4, 'mask')
    for s, n in SIDES:
        c = k.part(f'cheek_{n}', (s*21, -1, 3), (0, s*-26, 0)); c.part(f'cheek_plate_{n}', rot=(0, 0, 45)).box(-10, -10, -3, 20, 20, 6, 'mask'); c.part(f'cheek_spur_{n}', (s*13, 5, 1), (0, 0, s*-38)).box(-3, 0, -2, 6, 13, 5, 'old')
        k.box(11 if s > 0 else -21, -10.4, -5.6, 10, 6, 2, 'dark').box(13 if s > 0 else -19, -9.4, -6.4, 6, 4, 2, 'amber')
        hb = k.part(f'horn_{n}', (s*17, -20, -2), (-46, s*-14, 0)).box(-4.5, -12, -4.5, 9, 15, 9, 'old').part(f'horn_b_{n}', (0, -11, 0), (16, 0, s*8)).box(-3.5, -13, -3.5, 7, 14, 7, 'bone'); hb.part(f'horn_c_{n}', (0, -12, 0), (12, 0, s*8)).box(-2, -11, -2, 4, 12, 4, 'mask')
    fr = k.part('frill', (0, -10, 8), (-24, 0, 0))
    for i, a in enumerate((-66, -33, 0, 33, 66)): L = (27, 30, 32, 30, 27)[i]; q = fr.part(f'frill{i}', rot=(0, 0, a)).box(-10, -L, -2, 20, L, 4, 'bone'); q.part(f'scute{i}', (0, -L + 1, 0), (0, 0, 45)).box(-5.5, -5.5, -3, 11, 11, 6, 'mask')
    return m

def sting(kind):
    """a: the shape of 0.7.0 with its joints, rims and growths back. b: a geode, split along the back, crystal inside. c: rock grown over in cut diamond plates."""
    m = Model('cratersting', (512, 256)); r = m.root; K, D, A, X = 'moon', 'dusk', 'star', 'diamond'; geo, cut = kind == 'b', kind == 'c'
    if geo: K, D = 'geode', 'moon'
    if cut: D = 'geode'
    p = r.part('shield'); p.box(-15, -7, -20, 30, 11, 36, K).box(-11, 4, -19, 22, 5, 34, D)
    p.part('sh_star', (0, -1, -5), (0, 45, 0)).box(-14, -7, -14, 28, 9, 28, K)
    b = p.part('sh_brow', (0, -3, -20), (12, 0, 0)); b.box(-12, -5, -8, 24, 9, 10, K).part('sh_nose', (0, 0, -7), (0, 45, 0)).box(-7, -4, -7, 14, 7, 14, K)
    for s, n in SIDES:
        e = p.part(f'eye_{n}', (s*5, -9.5, -18), (18, s*-14, 0)); e.box(-3, -3, -3, 6, 6, 5, D).box(-2, -2, -4, 4, 4, 2, 'rose'); b.box(s*10 - 1.5, -3, -8.6, 3, 3, 2, 'rose')
        p.part(f'sh_cheek_{n}', (s*13, 0, -15), (0, s*-28, s*8)).box(-4, -5, -9, 8, 9, 18, X if cut else K)
    if geo:                                                      # two halves of rock stand open on a bed of crystal
        p.box(-6, -13, -15, 12, 7, 29, A)
        for s, n in SIDES: p.part(f'sh_lid_{n}', (s*7, -7, 0), (0, 0, s*34)).box(-3 if s > 0 else -8, -7, -15, 11, 9, 29, K)
        for i, (x, z, a, c, w, h, mt) in enumerate(((-2, -9, -12, -10, 5, 11, A), (3, -3, 6, 14, 6, 14, X), (-3, 4, -8, -16, 6, 12, A), (2, 10, 14, 8, 5, 9, X))): shard(p, f'sh_gem{i}', (x, -11, z), (a, 0, c), w, h, mt)
    else:
        p.box(-8, -12, -13, 16, 6, 27, X if cut else K)
        if cut: p.part('sh_crown', (0, -11, -3), (0, 45, 0)).box(-7, -4, -7, 14, 5, 14, X)
        else: shard(p, 'sh_gem0', (0, -11, -4), (-14, 0, 0), 7, 9, A); shard(p, 'sh_gem1', (-5, -10, 6), (-6, 0, -22), 5, 7, X); shard(p, 'sh_gem2', (5, -10, 7), (-6, 0, 20), 5, 6, A)
    for s, n in SIDES:
        for i, (z, h) in enumerate(((-8, 8), (6, 10))): shard(p, f'rim_{n}{i}', (s*13, -5, z), (0, 0, s*52), 5, h, X if (i == 1) != cut else A)
    for i, (w, h, d) in enumerate(((32, 13, 16), (28, 12, 16), (22, 11, 15))):
        q = r.part(f'plate{i}'); q.box(-w/2, -h + 5, -12, w, h, d, K).box(-w/2 + 3, 4, -11, w - 6, 5, d - 2, D)
        if geo: q.box(-5, -h + 2, -10, 10, 5, 12, A); shard(q, f'pl_g{i}', (0, -h + 3, -4), (-16, 0, 8 - i*8), 6 - i, 9 - i, X if i == 1 else A)
        elif cut: q.part(f'pl_lip{i}', (0, -h + 5, -1), (9, 0, 0)).box(-w/2 + 3, -2, -9, w - 6, 4, 10, X)
        else: q.part(f'pl_keel{i}', (0, -h + 4, -5), (0, 45, 0)).box(-5, -3, -5, 10, 5, 10, K)
        for s, n in SIDES: q.part(f'pl_side_{n}{i}', (s*(w/2 - 1), 0, -5), (0, s*34, s*14)).box(-3, -4, -7, 7, 8, 12, K); shard(q, f'pl_shard_{n}{i}', (s*(w/2 - 4), -h + 6, -4), (-14, 0, s*36), 4, 7 - i, A if (i + (s > 0)) % 2 else X)
    h = r.part('heart'); h.box(-6, -5, -6, 12, 6, 12, 'rose').part('ht_turn', rot=(0, 45, 0)).box(-6, -4, -6, 12, 5, 12, 'rose'); h.box(-9, -1, -9, 18, 3, 18, D)
    q = r.part('petal'); q.box(-6, -4, -12, 12, 3, 13, X if cut else K).box(-5, -1, -12, 10, 2, 13, A).part('pt_mid', (0, 0, -12), (0, 45, 0)).box(-4.2, -3.6, -4.2, 8, 3, 8, X if cut else K).box(-3.5, -.8, -3.5, 7, 2, 7, A); q.part('pt_tip', (0, -1, -17), (0, 45, 0)).box(-3, -2, -3, 6, 3, 6, X)
    q = r.part('tail'); q.box(-6, -6, -16, 12, 12, 15, K).box(-4, -4, -19, 8, 8, 7, D)
    if cut: q.box(-7, -7.4, -13, 14, 6, 10, X)
    shard(q, 'tl_fin', (0, -6, -7), (24, 0, 0), 5, 8, A if not cut else X)
    q = r.part('sting'); q.box(-6, -6, -10, 12, 12, 12, D).part('st_turn', rot=(0, 0, 45)).box(-6, -6, -9, 12, 12, 10, D); q.box(-3.5, -3.5, -20, 7, 7, 11, X).box(-2, -2, -29, 4, 4, 10, X)
    for i in range(4): q.part(f'st_arm{i}', rot=(0, 0, 45 + i*90)).part(f'st_blade{i}', (0, -6, -5), (-38, 0, 0)).box(-2, -10, -2, 4, 11, 4, A)
    r.part('hip').box(-5, -5, -5, 10, 10, 10, D).part('hp_turn', rot=(0, 45, 0)).box(-4.5, -4, -4.5, 9, 8, 9, K)
    q = r.part('femur'); q.box(-4, -5, -18, 8, 10, 20, K).box(-3, -4, -32, 6, 8, 15, X if cut else K); q.box(-1.5, -6.5, -20, 3, 3, 16, K); shard(q, 'fm_knee', (0, -3, -30), (34, 0, 0), 5, 8, A)
    q = r.part('tibia'); q.box(-4, -4, -4, 8, 8, 8, D).box(-3, -3.5, -33, 6, 7, 31, K); 
    q = r.part('tarsus'); q.box(-3, -3, -3, 6, 6, 6, D).box(-2, -2, -14, 4, 4, 13, K).box(-1.5, -1.5, -23, 3, 3, 10, X)
    r.part('upper').box(-4.5, -4.5, -4, 9, 9, 8, D).box(-3.5, -4, -23, 7, 8, 22, K)
    q = r.part('fore'); q.box(-4, -4, -4, 8, 8, 8, D).box(-5, -5, -20, 10, 10, 17, K); shard(q, 'fr_spike', (0, -5, -11), (22, 0, 0), 5, 7, A)
    # the hammer: one block with a finger in two steps and a beak; the shear: two long curved blades, toothed on the inside
    q = r.part('maul'); q.box(-5, -5, -4, 10, 10, 7, D).box(-11, -9, -21, 22, 18, 18, K).part('ml_turn', (0, 0, -11), (0, 45, 0)).box(-9, -7, -9, 18, 14, 18, X if cut else K)
    f = q.part('ml_jaw', (-6, 0, -18), (0, 6, 0)); f.box(-5, -7, -15, 10, 14, 17, K).box(-3, -5, -24, 8, 10, 10, K).box(4, -3, -21, 2, 6, 17, X); f.part('ml_beak', (1, 0, -23), (0, 28, 0)).box(-3, -4, -8, 5, 8, 9, X)
    for i, (x, z, w, h, a, c) in enumerate(((-5, -12, 7, 11, -8, -24), (3, -8, 6, 9, 10, 14), (4, -15, 5, 7, -20, 28))): shard(q, f'ml_growth{i}', (x, -8, z), (a, 0, c), w, h, A if i != 1 else X)
    q = r.part('maul_finger'); q.box(-4, -5, -3, 8, 10, 8, D).box(-4, -6, -14, 8, 12, 13, K).box(-3.5, -4, -22, 6, 8, 9, K).box(-5.4, -3, -19, 2, 6, 15, X).part('mf_beak', (-1, 0, -21), (0, -30, 0)).box(-2, -3, -7, 4, 6, 8, X)
    q = r.part('shear'); q.box(-4, -4, -4, 8, 8, 7, D).box(-6, -6, -17, 12, 12, 14, K).part('sr_turn', (0, 0, -10), (0, 45, 0)).box(-6, -5, -6, 12, 10, 12, X if cut else K)
    f = q.part('sr_jaw', (4, 0, -15), (0, 7, 0)); f.box(-3, -4, -14, 6, 8, 15, K); g = f.part('sr_blade', (0, 0, -13), (0, -16, 0)); g.box(-2.5, -3, -15, 5, 6, 16, K).part('sr_point', (0, 0, -14), (0, 14, 0)).box(-1.5, -2, -9, 4, 4, 10, X)
    for i in range(3): f.part(f'sr_tooth{i}', (-3, 0, -4 - i*5), (0, 45, 0)).box(-1.5, -1.5, -1.5, 3, 3, 3, X)
    shard(q, 'sr_growth', (3, -5, -9), (16, 0, 24), 5, 7, A)
    q = r.part('shear_finger'); q.box(-3, -4, -3, 6, 8, 7, D).box(-2.5, -3, -13, 5, 6, 11, K); g = q.part('sf_blade', (0, 0, -12), (0, 14, 0)); g.box(-2, -2.5, -12, 4, 5, 13, K).part('sf_point', (0, 0, -11), (0, -14, 0)).box(-1.5, -1.5, -9, 3, 3, 10, X)
    for i in range(2): q.part(f'sf_tooth{i}', (2.4, 0, -5 - i*5), (0, 45, 0)).box(-1.5, -1.5, -1.5, 3, 3, 3, X)
    q = r.part('fang'); q.box(-3, -2, -3, 6, 9, 6, D).part('fg_tip', (0, 7, 0), (-20, 0, 0)).box(-1.5, -1, -1.5, 3, 7, 3, X)
    return m

def sting_a(): return sting('a')
def sting_b(): return sting('b')
def sting_c(): return sting('c')

def limb(r, name, long, w1, w2, mat, over=1):
    n = round(long*16); q = r.part(name); q.box(-w2/2, -w2/2, -n - over, w2, w2, n + over*2, mat)
    if w1 > w2 + 2: k = round(n*.6); q.box(-w1/2, -w1/2, -k, w1, w1, k + 2, mat)
    return q

def dire_mole(fur='mole', plate='guano'):
    m = Model('dire_mole', (512, 256)); r = m.root; F = fur
    q = r.part('chest'); q.box(-14, -12, -13, 28, 23, 26, F).part('ch_o', (0, -1, 0), (0, 0, 45)).box(-12, -12, -11, 24, 24, 23, F); q.box(-9, -16, -9, 18, 5, 20, plate)
    for i in range(3): q.part(f'ch_q{i}', (0, -15, -7 + i*7), (-34, 0, 0)).box(-3 + i*.5, -7, -1.5, 6 - i, 8, 3, plate)
    q = r.part('hips'); q.box(-12, -10, -12, 24, 20, 24, F).part('hp_o', (0, -1, 1), (0, 0, 45)).box(-10, -10, -10, 20, 20, 21, F); q.box(-7, -14, -8, 14, 5, 16, plate)
    q = r.part('spine'); q.box(-13, -12, -8, 26, 22, 16, F).part('sp_o', (0, -1, 0), (0, 0, 45)).box(-11, -11, -7, 22, 22, 14, F); q.box(-6, -15, -6, 12, 4, 12, plate)
    r.part('neck').box(-10, -9, -9, 20, 18, 12, F)
    # a wedge of a head with no eyes in it, all snout
    q = r.part('head'); q.box(-9, -8, -7, 18, 14, 15, F).part('hd_a', (0, -1, -5), (0, 45, 0)).box(-6.5, -5, -6.5, 13, 10, 13, F); q.box(-5, -4, -16, 10, 7, 8, F).box(-6, -10, -5, 12, 3, 11, plate)
    for s, n in SIDES: q.part(f'hd_scar{n}', (s*8, -4, -3), (0, 0, s*8)).box(-1, -1, -3, 2, 2, 6, 'membrane')     # skin has grown over where the eyes were
    for s, n in SIDES: q.box(s*3 - 1, 2, -15, 2, 5, 2, 'ivory')
    q = r.part('jaw'); q.box(-5, -1, -15, 10, 4, 17, F).box(-3.5, -1.8, -14, 7, 1, 13, 'blood')
    for s, n in SIDES: q.box(s*3 - 1, -4, -14, 2, 4, 2, 'ivory')
    r.part('nose').box(-4, -4, -3, 8, 8, 5, 'nose').box(-2.6, -1, -4, 2, 2, 2, 'dark').box(.6, -1, -4, 2, 2, 2, 'dark')
    r.part('feeler').box(-1, -1, -7, 2, 2, 8, 'nose')
    limb(r, 'arm', .75, 11, 9, F); limb(r, 'forearm', .7, 10, 10, F); limb(r, 'thigh', .7, 9, 8, F); limb(r, 'shin', .65, 7, 6, F)
    # the spades: a palm as broad as a shield and five digging nails
    q = r.part('hoof'); q.box(-8, -5, -7, 16, 6, 14, 'membrane')
    for i in range(5): q.part(f'hf_{i}', ((i - 2)*3.5, -2, -6), (6, (i - 2)*-9, 0)).box(-1.5, -2, -11 + abs(i - 2)*2, 3, 4, 13 - abs(i - 2)*2, 'ivory')
    q = r.part('hind_hoof'); q.box(-4, -4, -6, 8, 4, 10, 'membrane')
    for i in range(3): q.part(f'hh_{i}', ((i - 1)*2.6, -1, -5), (4, (i - 1)*-12, 0)).box(-1, -1.5, -5, 2, 3, 6, 'ivory')
    r.part('tail').box(-3, -3, -5, 6, 6, 7, 'membrane'); r.part('tail_tip').box(-2, -2, -6, 4, 4, 8, 'membrane')
    return m

def mole_a(): return dire_mole()
def mole_b(): return dire_mole('fur', 'moonlitrock')
