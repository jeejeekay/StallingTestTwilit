"""The loose pieces of the later bosses, and of everything they throw and plant ("things"). make_models.py builds them.

A piece is modelled with its length along -z, its back toward -y and x to its left; the body's own maths puts it into the world.
Few and large: a creature here is about as many boxes as a warden or a sniffer has, and its shape has to be plain from its
outline alone. What was here before (and six more creatures) is in bag/shared/bestiary.py."""
import math
from modelkit import Model
SIDES = ((1, 'l'), (-1, 'r'))


def things():
    m = Model('things', (256, 256)); r = m.root
    # ---- thrown
    r.part('cannonball').box(-5, -5, -5, 10, 10, 10, 'iron')
    r.part('anchor').box(-2, -2, -14, 4, 4, 26, 'iron').box(-10, -2, -16, 20, 4, 4, 'iron').box(-6, -2, 8, 12, 4, 3, 'iron')
    r.part('harpoon').box(-1, -1, -16, 2, 2, 34, 'plank').box(-3, -1, -20, 6, 2, 6, 'iron')
    r.part('claw').box(-4, -3, -9, 8, 7, 18, 'chitin')
    r.part('froth').box(-6, -6, -6, 12, 12, 12, 'frost').part('fr_a', rot=(38, 24, 20)).box(-6, -6, -6, 12, 12, 12, 'frost').box(2, -9, 0, 7, 7, 7, 'frost').box(-9, 1, -3, 7, 7, 7, 'frost')
    q = r.part('reef'); q.box(-11, -9, -11, 22, 18, 22, 'shellrock').part('rf_a', rot=(30, 40, 12)).box(-10, -10, -10, 20, 20, 20, 'shellrock'); q.box(-6, -13, -6, 9, 5, 9, 'turtle').box(7, -3, -13, 6, 8, 7, 'turtle')
    r.part('mote').box(-4, -4, -4, 8, 8, 8, 'moonlit')
    r.part('earth').box(-8, -6, -8, 16, 12, 16, 'soil').part('er_turn', (1, -1, 1), (24, 38, 16)).box(-7, -7, -7, 14, 14, 14, 'soil').box(4, -9, -4, 6, 6, 7, 'mars')
    r.part('acid').box(-4, -4, -4, 8, 8, 8, 'toxic')
    r.part('filing').box(-1.5, -1.5, -12, 3, 3, 24, 'iron')
    # ---- planted: these point up, so their height is along -z
    r.part('egg').box(-7, -6, -16, 14, 12, 16, 'eggshell').box(-5, -4, -18, 10, 8, 2, 'eggshell')
    # ---- small fry
    q = r.part('crablet'); q.box(-5, -7, -4, 10, 5, 8, 'chitin').box(-3, -9, -4, 2, 3, 2, 'dark').box(1, -9, -4, 2, 3, 2, 'dark').box(-8, -6, -8, 4, 4, 5, 'chitin').box(4, -6, -8, 4, 4, 5, 'chitin'); r.part('crablet_limb').box(-.5, -.5, -5, 1, 1, 6, 'chitin')
    for n in ('crablet', 'crablet_limb'): next(k for k in r.kids if k.name == n).old = True
    r.part('mothling').box(-2, -2, -5, 4, 4, 10, 'chalk').box(-2, -2, -7, 4, 3, 2, 'moonlit'); r.part('mothling_limb').box(-4, -.5, -9, 9, 1, 9, 'dustwing')
    r.part('newt').box(-3, -5, -10, 6, 4, 18, 'slime').box(-1, -6, -6, 2, 1, 12, 'toxic').box(-1.5, -4, 8, 3, 3, 9, 'slime'); r.part('newt_limb').box(-1, -1, -5, 2, 2, 5, 'slime')
    return m


def wing(q, s, back, long, mat, style=None, y=0):
    """A flat piece of wing: from its bone to its trailing edge (the way it trails is +x on the left wing, -x on the right)."""
    q.box(0 if s > 0 else -back, y, -long, back, 1, long, mat, style)


def selenmoth():
    """A ball of down with two lamps for eyes, between four wings. 31 boxes."""
    m = Model('selenmoth', (512, 256)); r = m.root
    r.part('thorax').box(-10, -9, -13, 20, 18, 26, 'chalk')
    r.part('ruff').box(-12, -11, -5, 24, 22, 7, 'chalk')
    q = r.part('head'); q.box(-6, -5, -7, 12, 11, 12, 'chalk')
    for s, n in SIDES: q.box(3 if s > 0 else -9, -4, -8, 6, 8, 7, 'moonlit')
    for s, n in SIDES: r.part(f'antenna_{n}').box(-5, 0, -28, 11, 1, 26, 'dustwing', 'bands').box(-.5, -.5, -28, 1, 1, 29, 'chalk')
    r.part('belly').box(-8, -8, -17, 16, 16, 18, 'chalk')
    r.part('ring').box(-9, -9, -9, 18, 18, 9, 'dustwing'); r.part('ring_tip').box(-6, -6, -13, 12, 12, 13, 'chalk')
    r.part('leg').box(-1.5, -1.5, -12, 3, 3, 13, 'dustwing'); r.part('tarsus').box(-1, -1, -7, 2, 2, 8, 'dustwing')
    for s, n in SIDES:
        q = r.part(f'fore_arm_{n}'); q.box(-2, -2, -26, 4, 4, 27, 'chalk'); wing(q, s, 36, 26, 'dustwing')
        q = r.part(f'fore_mid_{n}'); q.box(-1.5, -1.5, -34, 3, 3, 35, 'chalk'); wing(q, s, 42, 34, 'dustwing', 'eyespot')
        q = r.part(f'fore_tip_{n}'); q.box(-1, -1, -35, 2, 2, 36, 'chalk'); wing(q, s, 34, 16, 'dustwing'); q.box(0 if s > 0 else -20, 0, -32, 20, 1, 16, 'dustwing')
        q = r.part(f'hind_{n}'); q.box(-20 if s < 0 else -12, 0, -44, 32, 1, 44, 'dustwing', 'eyespot').box(-8 if s < 0 else -2, 0, -62, 10, 1, 18, 'chalk')
    return m


def dire_mole():
    """A mole as big as a cart, upright, sunk to the waist: a barrel in three rounds, no neck, a face as flat as a wall with a
    star in the middle of it, and hands that are shovels. The three rounds run up its spine; their backs are its back."""
    m = Model('dire_mole', (512, 512)); r = m.root; F, S, B = 'mole', 'paw', 'spade'
    def drum(name, w, d, l, cut):                                 # a round: three boxes through each other, so that no corner is square
        q = r.part(name); q.box(-w/2 + 3, -d/2 + 3, -l, w - 6, d - 6, l + 3, F).box(-w/2 + cut, -d/2, -l + 1, w - cut*2, d, l + 1, F).box(-w/2, -d/2 + cut, -l + 1, w, d - cut*2, l + 1, F); return q
    q = drum('base', 56, 50, 30, 11); q.box(-14, 23, -29, 28, 3, 30, 'molebelly')
    q = drum('belly', 53, 46, 23, 10); q.box(-15, 21, -22, 30, 3, 23, 'molebelly')
    q = drum('chest', 46, 38, 15, 9); q.box(-13, 17, -14, 26, 3, 15, 'molebelly')
    q.part('ch_hump', (0, -8, -12), (-22, 0, 0)).box(-18, -9, -9, 36, 20, 17, F)      # the muscle it digs with, over its shoulders
    for s, n in SIDES: q.part(f'ch_pad_{n}', (s*19, 0, -8), (0, s*16, s*6)).box(-8, -11, -9, 16, 22, 17, F)
    # folds of loose fur over the joins, so that it is a pelt and not a pile of drums
    for part, w, d, z, n in ((r.kids[2], 46, 38, 1, 'cf'), (r.kids[1], 53, 46, 1, 'bf')):
        for i in range(10):
            a = i * 36 + (18 if n == 'bf' else 0); x, y = math.sin(math.radians(a)) * (w/2 - 5), math.cos(math.radians(a)) * (d/2 - 5)
            if abs(x) < 9 and y > 0: continue
            part.part(f'{n}{i}', (x, y, z - 8), (0, 0, -a)).part(f'{n}_f{i}', (0, 4, 0), (-9 - i % 3 * 2, 0, 0)).box(-7, -1, 0, 14, 2, 11 + i % 2 * 3, F)
    # earth and stones caked into its back
    for i, (x, y, z, a, w, h) in enumerate(((-8, -19, -7, 12, 12, 9), (7, -20, -11, -18, 9, 8), (2, -19, 1, 30, 13, 7))): q.part(f'ch_crust{i}', (x, y, z), (0, a, a / 2)).box(-w/2, -3, -h/2, w, 6, h, 'mars' if i != 1 else 'soil')
    for i, (x, z, a, w, h) in enumerate(((-11, -13, -14, 13, 10), (9, -7, 20, 10, 11), (-2, -4, 34, 8, 7))): r.kids[1].part(f'bl_crust{i}', (x, -24, z), (0, a, -a / 2)).box(-w/2, -3, -h/2, w, 6, h, 'soil' if i != 1 else 'mars')
    # the head: broad, low, flat in front; the fur stands round the face like a hood
    q = r.part('head'); q.box(-18, -10, -8, 36, 18, 20, F).box(-15, -13, -7, 30, 5, 18, F).box(-14, 6, -7, 28, 5, 15, F)
    q.box(-16, -8, -10, 32, 15, 3, 'moleface').box(-11, -5, -11, 22, 11, 2, 'moleface')
    for s, n in SIDES:
        q.part(f'hd_cheek_{n}', (s*17, 0, 1), (0, s*-18, s*8)).box(-4, -8, -8, 8, 17, 16, F)
        e = q.part(f'hd_eye_{n}', (s*12.5, -4, -10), (0, 0, s*12)); e.box(-2, -1.5, -1, 4, 3, 2, 'dark').box(-1, -1, -1.6, 2, 2, 2, 'blindeye')     # two drops of milk
        for i in range(3): q.part(f'hd_bristle_{n}{i}', (s*10, 1 + i*1.7, -11), (8 - i*9, s*-62, 0)).box(-.5, -.5, -9 + i, 1, 1, 9 - i, 'ivory')
    q.box(-10, 5, -10.8, 20, 3, 3, 'dark')
    for s, n in SIDES: q.box(s*2.2 - 1.8, 5, -12.6, 3.9, 7, 2, 'ivory').box(s*7 - 1, 5, -12, 2, 3, 2, 'ivory')      # the digging teeth, side by side
    q = r.part('jaw'); q.box(-11, 0, -10, 22, 5, 13, F).box(-9, -.6, -9.4, 18, 1, 10, 'blood')
    for s, n in SIDES: q.box(s*2 - 1, -4, -10.6, 2, 5, 2, 'ivory').box(s*7 - 1, -2, -10.4, 2, 3, 2, 'ivory')
    q = r.part('nose'); q.box(-4, -3.5, -3, 8, 7, 6, 'nose').part('ns_turn', rot=(0, 0, 45)).box(-3.5, -3.5, -2.4, 7, 7, 5, 'nose'); q.box(-3, -1.4, -3.6, 2, 3, 2, 'dark').box(1, -1.4, -3.6, 2, 3, 2, 'dark')
    q = r.part('feeler'); q.box(-1.5, -1, -5, 3, 2, 6, 'nose').box(-1, -.8, -8, 2, 2, 4, 'feeler')
    q = r.part('upper'); q.box(-7.5, -7.5, -21, 15, 15, 24, F).box(-9.5, -6.5, -14, 19, 13, 15, F)
    q = r.part('fore'); q.box(-7.5, -7.5, -14, 15, 15, 17, F).box(-9, -6, -10, 18, 12, 10, F).box(-6, -6, -20, 12, 12, 8, S)
    # a hand: a slab of a palm and four great claws that lie edge over edge like the blade of one shovel, hollow on the inside
    q = r.part('hand'); q.box(-11, -5, -11, 22, 10, 13, S).box(-8.5, -6.4, -8, 17, 3, 8, S).box(-9, 3.4, -9, 18, 3, 9, 'pawpad')
    for i, (x, L, w, a, c) in enumerate(((-9.6, 15, 8, 13, 24), (-3.3, 22, 9, 4, 8), (3.3, 20, 9, -4, -8), (9.6, 14, 8, -13, -24))):
        k = q.part(f'hn_{i}', (x, -1 + (abs(i - 1.5) > 1)*1.6, -9), (-4, a, c)); k.box(-w/2 - .5, -3.4, -4, w + 1, 6, 6, S)
        k.box(-w/2, -2.6 + i % 2, -L + 3, w, 4, L - 5, B).box(-w/2 + 1, -2.1 + i % 2, -L - 2, w - 2, 3, 5, B).part(f'hn_tip{i}', (0, -.6 + i % 2, -L - 2), (0, 45, 0)).box(-(w - 3)/2/1.2, -1, -(w - 3)/2/1.2, round((w - 3)/1.2), 2, round((w - 3)/1.2), B)
    q.part('hn_spur', (0, 4, -2), (38, 0, 0)).box(-3, -1, -9, 6, 3, 10, B)
    r.part('clod_a').box(-8, -5, -7, 16, 10, 14, 'soil').part('ca_turn', (2, -2, 1), (20, 40, 14)).box(-6, -5, -6, 12, 10, 12, 'soil')
    r.part('clod_b').box(-7, -4, -8, 14, 9, 16, 'soil').part('cb_turn', (-3, -3, -2), (-16, 34, -20)).box(-5, -4, -5, 10, 8, 10, 'mars')
    return m


def limb(r, name, long, w1, w2, mat, over=1):
    """A bone, with one block of muscle at the top if it has any."""
    n = round(long*16); q = r.part(name); q.box(-w2/2, -w2/2, -n - over, w2, w2, n + over*2, mat)
    if w1 > w2 + 2: k = round(n*.6); q.box(-w1/2, -w1/2, -k, w1, w1, k + 2, mat)
    return q


def halflife():
    """The Radamander: a broad, wet, black salamander with a coat of bright patches, a fan of gills and a keel of a tail."""
    m = Model('halflife', (512, 256)); r = m.root; S, T, P = 'slime', 'toxic', 'patched'
    q = r.part('chest'); q.box(-10, -7, -12, 20, 13, 25, S, P).box(-7, -9, -10, 14, 4, 22, S).box(-2, -10, -9, 4, 2, 20, T); q.box(-8, 5, -11, 16, 2, 22, 'membrane')
    for s, n in SIDES: q.part(f'ch_s{n}', (s*9, -1, -6), (0, s*12, s*18)).box(-3, -4, -5, 6, 9, 11, S, P)
    q = r.part('hips'); q.box(-9, -6.5, -13, 18, 12, 25, S, P).box(-6, -8.5, -11, 12, 4, 21, S).box(-2, -9.5, -10, 4, 2, 19, T)
    for s, n in SIDES: q.part(f'hp_s{n}', (s*8, -1, 3), (0, s*-12, s*18)).box(-3, -4, -5, 6, 9, 11, S, P)
    q = r.part('spine'); q.box(-9.5, -6.8, -5, 19, 12, 10, S, P).box(-6.5, -8.8, -5, 13, 4, 10, S).box(-2, -9.6, -4, 4, 2, 8, T)
    r.part('neck').box(-8, -5.5, -11, 16, 10, 13, S, P).box(-6, 4, -9, 12, 2, 10, 'membrane')
    q = r.part('head'); q.box(-11, -5, -11, 22, 7, 18, S, P).box(-9, -4, -17, 18, 6, 8, S).box(-6, -7, -9, 12, 3, 13, S, P)
    for s, n in SIDES:
        q.part(f'hd_e{n}', (s*8, -6, -7), (0, s*-14, s*14)).box(-3, -4, -4, 6, 6, 7, S).box(-2.4, -3.2, -4.7, 5, 4, 2, T).box(-.8, -3, -5.2, 2, 4, 1, 'dark')
        q.part(f'hd_c{n}', (s*10, -1, 2), (0, s*18, 0)).box(-2.5, -4, -6, 5, 7, 12, S, P); q.box(s*2 - .5, -3.6, -17.6, 1, 1, 1, 'dark')
    q = r.part('jaw'); q.box(-10, -1, -15, 20, 4, 17, S).box(-8, -1, -20, 16, 3, 6, S).box(-8, -2, -17, 16, 1, 16, 'membrane')
    for s, n in SIDES:
        for i in range(3): q.box(s*(7.4 - i*1.8) - .5, -3, -17.5 + (0 if i else 5), 1, 2, 1, 'ivory')
    q = r.part('frond'); q.box(-1.5, -1.5, -13, 3, 3, 14, S).box(-1, -1, -21, 2, 2, 9, 'membrane')
    for i in range(4):
        for s, n in SIDES: q.part(f'fr_{n}{i}', (s*1, 0, -5 - i*4), (0, s*-38, 0)).box(-.5, -.5, -8 + i, 1, 1, 8 - i, T)
    q = r.part('gland'); q.box(-3, -4, -3, 6, 6, 6, T).box(-4, -2, -4, 8, 4, 8, S)
    r.part('tongue').box(-1.5, -1, -16, 3, 2, 17, 'cap'); r.part('tongue_tip').box(-1.5, -1, -16, 3, 2, 17, 'cap').box(-3.5, -2, -19, 7, 4, 6, 'cap')
    limb(r, 'arm', .75, 8, 6, S); limb(r, 'forearm', .72, 6, 6, S); limb(r, 'thigh', .8, 9, 7, S); limb(r, 'shin', .75, 6, 6, S)
    for nm in ('hoof', 'hind_hoof'):
        q = r.part(nm); q.box(-3.5, -3.5, -4, 7, 4, 8, S)
        for i in range(4): q.part(f'{nm}_t{i}', ((i - 1.5)*2, -1, -3), (0, (i - 1.5)*-24, 0)).box(-1, -.8, -7, 2, 2, 8, S).box(-1.5, -1.3, -8.6, 3, 2, 3, T)
    q = r.part('tail'); q.box(-4.5, -5, -9, 9, 9, 10, S, P).box(-1, -9, -9, 2, 5, 10, 'membrane').box(-1, -10, -9, 2, 1, 10, T)
    q = r.part('tail_tip'); q.box(-3, -5, -14, 6, 9, 15, S, P).box(-1, -9, -20, 2, 15, 19, 'membrane').box(-1, -10, -17, 2, 1, 16, T)
    r.part('charm').box(-4, -6, -4, 8, 12, 8, T).box(-7, 4, -6, 14, 4, 12, S)
    return m


def ferrox_azur():
    """All shoulder: a fleece of iron filings on four posts, plated in front, behind a very large pair of horns."""
    m = Model('ferrox_azur', (512, 256)); r = m.root; H, W, G = 'ferro', 'filing', 'gunmetal'
    q = r.part('chest'); q.box(-15, -15, -16, 30, 28, 30, W).box(-11, -20, -13, 22, 7, 24, W).box(-11, -7, -20, 22, 17, 6, G)
    for s, n in SIDES:
        p = q.part(f'ch_p{n}', (s*14, -11, -3), (0, 0, s*-14)); p.box(-3, -5, -12, 7, 17, 23, G).box(-1 if s > 0 else -2, 9, -9, 4, 6, 17, H)
        for i in range(2): p.part(f'ch_s{n}{i}', (s*3, -2, -7 + i*11), (0, 0, s*66)).box(-2.5, -9, -2.5, 5, 10, 5, G)
    q = r.part('hips'); q.box(-12, -12, -13, 24, 23, 25, W).box(-9, -15, -10, 18, 5, 19, W)
    for s, n in SIDES: q.part(f'hp_p{n}', (s*11, -7, 1), (0, 0, s*-12)).box(-2, -4, -9, 5, 13, 18, G)
    r.part('spine').box(-13, -13, -7, 26, 24, 14, W).box(-5, -15, -6, 10, 4, 12, G)
    r.part('neck').box(-9, -11, -10, 18, 21, 14, W)
    q = r.part('head'); q.box(-8, -8, -9, 16, 14, 16, H).box(-6, -4, -18, 12, 10, 10, H).box(-9, -11, -11, 18, 6, 14, G).box(-4, -7, -17, 8, 4, 8, G).part('hd_b', (0, 5, -12), (16, 0, 0)).box(-4, 0, -3, 8, 11, 6, W)
    for s, n in SIDES: q.box(6.4 if s > 0 else -9.4, -4.6, -8, 3, 3, 5, 'poleN').box(1.5 if s > 0 else -4.5, -1, -18.6, 3, 3, 2, 'dark')
    r.part('jaw').box(-5, -1, -15, 10, 5, 17, H); r.part('ear').box(-2.5, -1, -10, 5, 2, 11, H)
    # a horn: five lengths round a curl, ribbed, the end of it bare pole
    for s, n in SIDES:
        q = r.part(f'horn_{n}').part(f'hr_0{n}', (0, 0, 0), (-30, 0, s*78))
        for i, (w, L, a) in enumerate(((13, 13, 46), (12, 13, 54), (10, 13, 58), (8, 12, 54), (6, 10, 0))):
            q.box(-w/2, -L, -w/2, w, L + 2, w, 'poleN' if i == 4 else G)
            if i < 4: q.box(-w/2 - 1, -L*.6, -w/2 - 1, w + 2, 3, w + 2, H)
            if i < 4: q = q.part(f'hr_{i+1}{n}', (0, -L + 1.5, 0), (a, 0, s*(-16, -10, 6, 20)[i]))
    r.part('bristle').box(-1.5, -1.5, -10, 3, 3, 12, G).box(-1, -1, -15, 2, 2, 6, 'poleN')
    q = limb(r, 'arm', 1.0, 14, 11, W); q = limb(r, 'forearm', .95, 9, 9, H); q.box(-5.5, -7, -5, 11, 5, 9, G)
    limb(r, 'thigh', .98, 15, 11, W); limb(r, 'shin', .92, 9, 8, H); limb(r, 'hock', .6, 7, 7, H)
    for nm, h in (('hoof', 5), ('hind_hoof', 2)): r.part(nm).box(-6, -5, -7, 5, 5, 12, G).box(1, -5, -7, 5, 5, 12, G).box(-5, -7, -5, 10, 4, 10, H).box(-3.5, -h - 5, -3, 7, h + 1, 7, H)
    r.part('tail').box(-3, -3, -5, 6, 6, 6, W); r.part('tail_tip').box(-4, -3, -6, 8, 7, 7, W)
    q = r.part('charm'); q.box(-8, -2, -2, 16, 5, 5, G).box(-8, -9, -2, 5, 7, 5, 'poleN').box(3, -9, -2, 5, 7, 5, 'poleS')
    return m


def eight(part, name, r, z, d, mat, sq=1.0):
    """An eight-sided barrel lying along z."""
    w = round(r * 1.53); h = round(w * sq)
    part.box(-w/2, -h/2, z, w, h, d, mat).part(name, rot=(0, 0, 45)).box(-w/2, -w/2, z + .15, w, w, d, mat)


def driftback():
    """The ends of a turtle the size of an island. Drawn larger than it is made; and the whole of one, for when it is only passing."""
    m = Model('driftback', (1024, 512)); r = m.root; r.old = True; T, S = 'turtle', 'shellrock'
    # a snapping turtle: hooked beak, heavy brows, spikes under the chin
    q = r.part('head'); q.box(-11, -9, -12, 22, 15, 26, T).part('hd_o', (0, -1, 0), (0, 0, 45)).box(-10, -10, -9, 20, 20, 20, T); q.box(-9, -8, -24, 18, 12, 14, T).part('hd_beak', (0, -4, -22), (16, 0, 0)).box(-7, -4, -8, 14, 9, 10, 'ivory').part('hd_hook', (0, 3, -6), (34, 0, 0)).box(-3, -2, -5, 6, 9, 5, 'ivory')
    q.box(-8, 3.4, -23, 16, 2, 12, 'ivory')
    for s, n in SIDES:
        q.part(f'hd_brow{n}', (s*9, -9, -9), (6, s*8, s*24)).box(-4, -3, -9, 8, 5, 16, S).part(f'hd_sp{n}', (0, -2, 4), (-40, 0, 0)).box(-1.5, -7, -1.5, 3, 8, 3, S)
        q.box(9.6 if s > 0 else -11.6, -6, -12, 2, 5, 6, 'lantern'); q.part(f'hd_cheek{n}', (s*11, 1, 3), (0, s*-14, 0)).box(-2, -5, -6, 4, 11, 12, T)
    for i in range(3): q.part(f'hd_cr{i}', (0, -11, -2 + i*7), (-30, 0, 0)).box(-2, -6 + i, -2, 4, 8, 4, S)
    q = r.part('jaw'); q.box(-9, -1, -25, 18, 6, 32, T).box(-7, -2.4, -24, 14, 2, 24, 'blood').part('jw_hook', (0, -1, -24), (-26, 0, 0)).box(-3, -5, -3, 6, 7, 5, 'ivory')
    for s, n in SIDES: q.box(6.6 if s > 0 else -8.6, -3.4, -24, 2, 3, 18, 'ivory'); q.part(f'jw_b{n}', (s*5, 5, -8), (30, 0, s*-12)).box(-1, 0, -1, 2, 8, 2, T)
    r.part('lure').box(-2, -2, -6, 4, 4, 8, 'lantern')
    q = r.part('neck'); q.box(-8, -8, -15, 16, 16, 17, T).part('nk_o', rot=(0, 0, 45)).box(-8, -8, -14, 16, 16, 15, T); q.box(-5, -11, -12, 10, 4, 9, S).part('nk_s', (0, -10, -7), (-28, 0, 0)).box(-2, -7, -2, 4, 8, 4, S)
    for s, n in SIDES: q.part(f'nk_f{n}', (s*8, 4, -7), (0, 0, s*-20)).box(-2, 0, -4, 4, 8, 7, T)
    q = r.part('flipper_arm'); q.box(-7, -7, -40, 14, 14, 43, T).part('fa_o', rot=(0, 0, 45)).box(-7, -7, -38, 14, 14, 40, T)
    for i in range(3): q.part(f'fa_p{i}', (0, -8, -2 - i*12), (8, 0, 0)).box(-10, -3, -14, 20, 5, 16, S).box(-2.5, -7, -11, 5, 5, 9, S)
    for s, n in SIDES:
        q = r.part(f'flipper_{n}'); q.box(-6, -4, -30, 12, 8, 32, T); q.box(-5, -2.5, -74, 10, 5, 46, T)
        a = (5, 16) if s > 0 else (-16, -5)      # the blade trails behind the bone
        q.box(a[0], -2, -36, 11, 4, 34, T).box(a[0], -1.5, -60, 9, 3, 25, T).box(a[0] if s > 0 else -11, -1, -72, 6, 2, 13, T)
        for i in range(5): q.part(f'fl_p{n}{i}', (0, -4.4 + i*.4, -4 - i*13), (7, 0, 0)).box(-8 + i*.6, -3, -14, 16 - i, 4, 16, S).box(-2, -6, -10, 4, 4, 8, S)
        for i in range(3): q.part(f'fl_b{n}{i}', (s*10, -1.6, -20 - i*14), (0, s*-8, 0)).box(-6, -2, -7, 12, 5, 13, S)
        for i in range(3): q.part(f'fl_c{n}{i}', (s*-5, 0, -40 - i*14), (0, s*36, 0)).box(-1.5, -1.5, -9, 3, 3, 10, 'ivory')
    q = r.part('tail'); q.box(-6, -5, -13, 12, 10, 15, T).part('tl_o', rot=(0, 0, 45)).box(-5.4, -5.4, -12, 11, 11, 13, T); q.box(-8, -8, -12, 16, 5, 12, S); q.part('tl_s', (0, -6, -5), (-26, 0, 0)).box(-1.5, -9, -3, 3, 11, 7, S)
    for s, n in SIDES: q.part(f'tl_s{n}', (s*5, -4, -6), (-20, 0, s*46)).box(-1, -5, -2, 2, 7, 4, S)
    q = r.part('tail_tip'); q.box(-5, -4, -16, 10, 8, 18, T).part('tt_c', (0, 0, -16), (0, 45, 0)).box(-6, -5, -6, 12, 10, 12, S)
    for i in range(4): q.part(f'tt_{i}', (0, 0, -16), (0, 0, i*90 + 45)).part(f'tt_a{i}', (0, -6, 0), (-24, 0, 0)).box(-1.5, -8, -1.5, 3, 9, 3, 'ivory')
    # the rim: each plate laps the next
    q = r.part('scute'); q.box(-24, -4, -38, 48, 7, 44, S).box(-19, -7, -30, 38, 4, 32, S).box(-13, -9, -22, 26, 3, 20, S).part('sc_e', (0, 0, -36), (14, 0, 0)).box(-20, -3, -10, 40, 6, 12, S)
    q = r.part('scute_horn'); q.box(-24, -4, -38, 48, 7, 44, S).box(-19, -7, -30, 38, 4, 32, S).part('sh_a', (0, -6, -16), (-34, 0, 0)).box(-9, -14, -8, 18, 17, 16, S).part('sh_b', (0, -13, 0), (-14, 0, 0)).box(-6, -11, -5, 12, 13, 11, S).part('sh_c', (0, -10, 0), (-14, 0, 0)).box(-3, -9, -3, 6, 11, 6, 'ivory')
    q.part('sh_e', (0, 0, -36), (14, 0, 0)).box(-20, -3, -10, 40, 6, 12, S)
    r.part('hump').box(-30, -13, -34, 60, 15, 68, S).box(-20, -20, -23, 40, 8, 46, 'grass')
    q = r.part('charm'); q.box(-9, -9, -4, 18, 18, 5, S).box(-6, -6, -7, 12, 12, 4, S).box(-3, -3, -9, 6, 6, 3, 'lantern')
    for i in range(6): q.part(f'cm_{i}', rot=(0, 0, i*60)).box(-4, -13, -2, 8, 6, 3, T)
    return m


def wreckhermit():
    """A crab, broad and heavy even where it is not a shipwreck. What it wears is not here: those are real blocks, put together in earth/Wrecks."""
    m = Model('wreckhermit', (512, 256)); r = m.root; C, I = 'chitin', 'ivory'
    q = r.part('carapace'); q.box(-23, -9, -24, 46, 15, 40, C).box(-18, -13, -20, 36, 6, 30, C).box(-19, 5, -22, 38, 6, 36, I)
    q.part('cp_f', (0, -2, -21), (0, 45, 0)).box(-14, -6, -14, 28, 12, 28, C); q.box(-16, -8, 14, 32, 18, 12, C)
    for i, (x, z) in enumerate(((-18, -17), (-7, -29), (7, -29), (18, -17))): q.part(f'cp_s{i}', (x, -8, z), (-30, x*1.6, 0)).box(-3, -8, -3, 6, 10, 6, C).box(-1.5, -12, -1.5, 3, 5, 3, I)
    for s, n in SIDES:
        q.part(f'cp_w{n}', (s*22, -4, -4), (0, 0, s*24)).box(-5, -5, -16, 10, 9, 32, C)
        for i in range(3): q.part(f'cp_t{n}{i}', (s*27, -3, -14 + i*10), (0, 0, s*70)).box(-2, -7, -2.5, 4, 8, 5, I)
    for i, (x, y, z) in enumerate(((-14, -14.6, -8), (9, -15, -12), (2, -14.4, 2))): q.box(x, y, z, 6, 3, 6, 'shellrock')
    q = r.part('coil'); eight(q, 'cl', 12, -13, 15, 'slug'); q.box(-9, -11, -9, 18, 3, 7, 'membrane'); q = r.part('coil_tip'); eight(q, 'ct', 9, -9, 11, 'slug'); q.part('ct_h', (0, 0, -8), (0, 45, 0)).box(-5, -5, -5, 10, 10, 10, 'slug')
    q = r.part('face'); q.box(-10, -7, -8, 20, 13, 12, C).part('fc_p', (0, -6, -7), (20, 0, 0)).box(-7, -3, -9, 14, 5, 12, C); q.box(-7, 2, -11, 14, 5, 5, I)
    r.part('stalk').box(-2, -2, -13, 4, 4, 14, C).box(-4, -4, -19, 8, 8, 7, 'lantern').box(-4.4, -4.6, -17, 9, 4, 6, C); r.part('feeler').box(-.5, -.5, -30, 1, 1, 31, C); r.part('palp').box(-2, -2, -10, 4, 5, 11, C).box(-1.5, -1, -14, 3, 3, 5, I)
    limb(r, 'femur', 2.1, 10, 8, C).part('fe_s', (0, -4, -16), (-34, 0, 0)).box(-2, -6, -2, 4, 8, 4, I)
    q = r.part('tibia'); q.box(-3.5, -4, -20, 7, 8, 22, C).box(-2.5, -3, -32, 5, 6, 13, C).box(-1.5, -1.5, -42, 3, 3, 11, I)
    for i in range(2): q.part(f'tb_s{i}', (0, -3, -8 - i*10), (-40, 0, 0)).box(-1.5, -5, -1.5, 3, 6, 3, I)
    limb(r, 'arm', 1.7, 11, 9, C); limb(r, 'wrist', 1.5, 13, 10, C).part('wr_s', (0, -6, -12), (-24, 0, 0)).box(-3, -7, -3, 6, 8, 6, C)
    # the crusher: short, and as wide as a door. It is what it hides behind
    q = r.part('claw_l'); q.box(-17, -14, -24, 34, 28, 28, C).part('cw_o', (0, 0, -8), (0, 0, 45)).box(-15, -15, -12, 30, 30, 22, C); q.box(-13, -17, -20, 26, 4, 20, C)
    q.box(2, -11, -42, 15, 22, 20, C).box(0, -8, -40, 4, 16, 17, I)
    for i, (x, z) in enumerate(((-10, -18), (0, -20), (10, -18), (-6, -7), (6, -7))): q.box(x - 3, -20, z, 6, 5, 6, I)
    for i in range(3): q.part(f'cw_k{i}', (17, -7 + i*7, -28 + i*2), (0, 0, 90)).box(-2, -5, -2.5, 4, 7, 5, I)
    q = r.part('finger_l'); q.box(-9, -9, -23, 13, 18, 26, C).box(2, -7, -21, 4, 14, 17, I).box(-7, -12, -18, 9, 4, 16, C)
    # the cutter: long, thin, and toothed on the inside like a trap
    q = r.part('claw_r'); q.box(-7, -6, -22, 14, 12, 26, C).box(-5, -9, -17, 10, 4, 18, C)
    q.part('cr_a', (-5, 0, -20), (0, 5, 0)).box(-3, -5, -24, 6, 10, 26, C).part('cr_b', (0, 0, -23), (0, -9, 0)).box(-2.5, -4, -20, 5, 8, 22, C).part('cr_c', (0, 0, -19), (0, -14, 0)).box(-1.5, -2.5, -13, 3, 5, 15, I)
    for i in range(5): q.part(f'cr_t{i}', (-2.6 + (i > 2)*.6, 0, -25 - i*8), (0, 45, 0)).box(-1.5, -2, -5.5 if i % 2 else -4.5, 3, 4, 6, I)
    q = r.part('finger_r'); q.box(-3, -4, -22, 6, 8, 25, C).part('fr_b', (0, 0, -21), (0, 8, 0)).box(-2.5, -3, -20, 5, 6, 22, C).part('fr_c', (0, 0, -19), (0, 14, 0)).box(-1.5, -2, -12, 3, 4, 14, I)
    for i in range(4): q.part(f'fr_t{i}', (-2.4, 0, -10 - i*8), (0, -45, 0)).box(-1.5, -1.5, -5, 3, 3, 6, I)
    r.part('link').box(-1.5, -.5, -7, 3, 1, 8, 'iron')
    r.part('anchor').box(-2, -2, -16, 4, 4, 30, 'iron').box(-11, -2, -18, 22, 4, 5, 'iron').box(-9, -2, 8, 18, 4, 3, 'wood')
    r.part('charm').box(-4, -4, -14, 8, 8, 20, 'iron').box(-6, 0, -6, 12, 6, 10, 'wood')
    return m


ALL = {things: 'ThingsGeometry', selenmoth: 'SelenmothGeometry', dire_mole: 'DireMoleGeometry', halflife: 'HalflifeGeometry', ferrox_azur: 'FerroxAzurGeometry', driftback: 'DriftbackGeometry', wreckhermit: 'WreckhermitGeometry'}
SKINS = {ferrox_azur: {'_azur': {'ferro': 'azur', 'poleN': 'poleS'}}}      # and these in other materials

# the piece of each that makes its trophy's picture: which piece, how it is turned, how large, its middle, and a turn in the picture
CHARMS = {'wreckhermit': (58, 22, .58, (0, 1, -3), 0), 'driftback': (24, -62, .62, (0, 0, -4), 0), 'ferrox_azur': (0, 4, .66, (0, -2, 0), 0), 'halflife': (35, 24, .82, (0, 0, 0), 0)}
