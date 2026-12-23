"""The loose pieces of the later bosses, and of everything they throw and plant ("things"). make_models.py builds them.

A piece is modelled with its length along -z, its back toward -y and x to its left; the body's own maths puts it into the world.
Few and large: a creature here is about as many boxes as a warden or a sniffer has, and its shape has to be plain from its
outline alone. What was here before (and six more creatures) is in bag/shared/bestiary.py."""
from modelkit import Model
SIDES = ((1, 'l'), (-1, 'r'))


def things():
    m = Model('things', (256, 256)); r = m.root
    # ---- thrown
    r.part('cannonball').box(-5, -5, -5, 10, 10, 10, 'iron')
    r.part('anchor').box(-2, -2, -14, 4, 4, 26, 'iron').box(-10, -2, -16, 20, 4, 4, 'iron').box(-6, -2, 8, 12, 4, 3, 'iron')
    r.part('harpoon').box(-1, -1, -16, 2, 2, 34, 'plank').box(-3, -1, -20, 6, 2, 6, 'iron')
    r.part('claw').box(-4, -3, -9, 8, 7, 18, 'chitin')
    r.part('bubble').box(-7, -7, -7, 14, 14, 14, 'ice')
    r.part('mote').box(-4, -4, -4, 8, 8, 8, 'moonlit')
    r.part('slab').box(-8, -5, -8, 16, 10, 16, 'strata')
    r.part('acid').box(-4, -4, -4, 8, 8, 8, 'toxic')
    r.part('filing').box(-1.5, -1.5, -12, 3, 3, 24, 'iron')
    r.part('clinker').box(-6, -6, -6, 12, 12, 12, 'forge')
    # ---- planted: these point up, so their height is along -z
    r.part('egg').box(-7, -6, -16, 14, 12, 16, 'eggshell').box(-5, -4, -18, 10, 8, 2, 'eggshell')
    r.part('vent').box(-12, -12, -4, 24, 24, 4, 'iron').box(-7, -7, -6, 14, 14, 2, 'frost'); r.part('vent_lid').box(-9, -9, -2, 18, 18, 3, 'iron')
    # ---- small fry
    r.part('crablet').box(-5, -7, -4, 10, 5, 8, 'chitin').box(-8, -6, -8, 4, 4, 5, 'chitin').box(4, -6, -8, 4, 4, 5, 'chitin'); r.part('crablet_limb').box(-.5, -.5, -5, 1, 1, 6, 'chitin')
    r.part('mothling').box(-2, -2, -5, 4, 4, 10, 'chalk').box(-2, -2, -7, 4, 3, 2, 'moonlit'); r.part('mothling_limb').box(-4, -.5, -9, 9, 1, 9, 'dustwing')
    r.part('batling').box(-3, -3, -4, 6, 6, 8, 'velvet').box(-4, -7, -3, 3, 5, 1, 'membrane').box(1, -7, -3, 3, 5, 1, 'membrane'); r.part('batling_limb').box(-4, -.5, -12, 9, 1, 12, 'membrane')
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


def vesper():
    """A bat: barrel of a chest, small face, very large ears and wings. 29 boxes."""
    m = Model('vesper', (512, 256)); r = m.root
    r.part('chest').box(-10, -10, -13, 20, 20, 24, 'velvet').box(-5, 7, -14, 10, 5, 6, 'blood')
    r.part('belly').box(-7, -7, -20, 14, 14, 21, 'velvet')
    r.part('neck').box(-6, -6, -7, 12, 12, 9, 'velvet')
    q = r.part('head'); q.box(-6, -6, -8, 12, 11, 14, 'velvet').box(-4, -2, -13, 8, 6, 6, 'velvet').box(-3, -9, -13, 6, 8, 1, 'membrane')      # the leaf on her nose
    for s, n in SIDES: q.box(1.6 if s > 0 else -2.6, 4, -13, 1, 5, 1, 'ivory')
    r.part('jaw').box(-3.5, -1, -11, 7, 3, 13, 'velvet').box(-2.5, -1.5, -10, 5, 1, 9, 'blood')
    for s, n in SIDES:
        r.part(f'ear_{n}').box(-6, -1, -20, 12, 2, 21, 'velvet').box(-4, -2, -18, 8, 1, 17, 'membrane')
        q = r.part(f'arm_{n}'); q.box(-3, -3, -28, 6, 6, 30, 'velvet'); wing(q, s, 28, 27, 'membrane', 'spars')
        q = r.part(f'fore_{n}'); q.box(-2, -2, -40, 4, 4, 41, 'velvet'); wing(q, s, 42, 40, 'membrane', 'spars')
        q = r.part(f'hand_{n}'); q.box(-1, -1, -46, 2, 2, 47, 'velvet'); wing(q, s, 34, 22, 'membrane', 'spars'); q.box(0 if s > 0 else -17, 0, -42, 17, 1, 20, 'membrane', 'spars')
        r.part(f'web_{n}').box(-9, 0, -31, 18, 1, 32, 'membrane')
    r.part('tail').box(-2, -2, -10, 4, 4, 11, 'velvet').box(-7, 0, -10, 14, 1, 10, 'membrane'); r.part('tail_tip').box(-1.5, -1.5, -12, 3, 3, 13, 'velvet')
    r.part('leg').box(-2.5, -2.5, -13, 5, 5, 14, 'velvet'); r.part('claw').box(-3, -1.5, -8, 6, 3, 10, 'ivory')
    return m


def limb(r, name, long, w1, w2, mat, over=1):
    """A bone, with one block of muscle at the top if it has any."""
    n = round(long*16); q = r.part(name); q.box(-w2/2, -w2/2, -n - over, w2, w2, n + over*2, mat)
    if w1 > w2 + 2: k = round(n*.6); q.box(-w1/2, -w1/2, -k, w1, w1, k + 2, mat)
    return q


def halflife():
    """A flat black salamander with one bright stripe and a frill. 33 boxes."""
    m = Model('halflife', (256, 256)); r = m.root; S, T = 'slime', 'toxic'
    r.part('chest').box(-10, -7, -12, 20, 13, 25, S).box(-3, -8, -11, 6, 1, 23, T)
    r.part('hips').box(-9, -6.5, -13, 18, 12, 25, S).box(-3, -7.5, -12, 6, 1, 23, T)
    r.part('spine').box(-9.5, -6.8, -5, 19, 12, 10, S).box(-3, -7.8, -5, 6, 1, 10, T)
    r.part('neck').box(-8, -5.5, -11, 16, 10, 13, S)
    q = r.part('head'); q.box(-11, -5, -15, 22, 7, 22, S)
    for s, n in SIDES: q.box(5 if s > 0 else -10, -8, -9, 5, 4, 6, T)
    r.part('jaw').box(-10, -1, -19, 20, 4, 21, S).box(-8, -2, -17, 16, 1, 16, T)
    r.part('frond').box(-1, -1, -15, 2, 2, 16, S).box(-4, 0, -19, 8, 1, 14, T)
    r.part('gland').box(-3, -4, -3, 6, 6, 6, T)
    r.part('tongue').box(-1.5, -1, -16, 3, 2, 17, 'cap'); r.part('tongue_tip').box(-1.5, -1, -16, 3, 2, 17, 'cap').box(-3.5, -2, -19, 7, 4, 6, 'cap')
    limb(r, 'arm', .75, 6, 6, S); limb(r, 'forearm', .72, 5, 5, S); limb(r, 'thigh', .8, 7, 7, S); limb(r, 'shin', .75, 5, 5, S)
    for nm in ('hoof', 'hind_hoof'): r.part(nm).box(-3, -3.5, -3, 6, 4, 6, S).box(-5, -1, -10, 10, 1, 8, T)
    r.part('tail').box(-4.5, -5, -9, 9, 9, 10, S).box(-1, -10, -9, 2, 5, 10, T)
    r.part('tail_tip').box(-3, -5, -14, 6, 9, 15, S).box(-1, -9, -17, 2, 15, 16, T)
    r.part('charm').box(-4, -6, -4, 8, 12, 8, T).box(-7, 4, -6, 14, 4, 12, S)
    return m


def ferrox_azur():
    """A block of wool on four posts behind a very large pair of horns. 34 boxes."""
    m = Model('ferrox_azur', (256, 256)); r = m.root; H, W = 'ferro', 'filing'
    r.part('chest').box(-9, -10, -11, 18, 19, 21, W)
    r.part('hips').box(-8, -9, -10, 16, 17, 19, W)
    r.part('spine').box(-8.5, -9.5, -5, 17, 17, 10, W)
    r.part('neck').box(-6, -7, -8, 12, 14, 11, W)
    q = r.part('head'); q.box(-4, -4, -7, 8, 9, 11, H).box(-3, -2, -13, 6, 6, 7, H).box(-5, -6, -7, 10, 3, 9, 'gunmetal')
    for s, n in SIDES: q.box(3.4 if s > 0 else -4.4, -2, -5, 1, 2, 3, 'poleN')
    r.part('jaw').box(-2.4, -.5, -11, 5, 3, 12, H); r.part('ear').box(-1.5, -.5, -7, 3, 1, 8, H)
    # a horn: four lengths round a curl, like half a horseshoe, the end of it bare pole
    for s, n in SIDES:
        q = r.part(f'horn_{n}').part(f'hr_0{n}', (0, 0, 0), (-34, 0, s*74))
        for i, (w, L, a) in enumerate(((8, 12, 62), (7, 11, 68), (6, 11, 60), (5, 8, 0))):
            q.box(-w/2, -L, -w/2, w, L + 1, w, 'poleN' if i == 3 else 'gunmetal')
            if i < 3: q = q.part(f'hr_{i+1}{n}', (0, -L + 1, 0), (a, 0, s*(-22, -8, 16)[i]))
    r.part('bristle').box(-1, -1, -9, 2, 2, 10, 'gunmetal')
    limb(r, 'arm', 1.05, 8, 5, W); limb(r, 'forearm', 1.0, 4, 4, H); limb(r, 'thigh', 1.0, 9, 6, W); limb(r, 'shin', .95, 4, 4, H); limb(r, 'hock', .62, 4, 4, H)
    for nm, h in (('hoof', 5), ('hind_hoof', 2)): r.part(nm).box(-3, -4, -4, 6, 4, 7, 'gunmetal').box(-2, -h - 1, -2, 4, h, 4, H)
    r.part('tail').box(-2, -2, -5, 4, 4, 6, W); r.part('tail_tip').box(-2.5, -2, -5, 5, 5, 6, W)
    q = r.part('charm'); q.box(-8, -2, -2, 16, 5, 5, 'gunmetal').box(-8, -9, -2, 5, 7, 5, 'poleN').box(3, -9, -2, 5, 7, 5, 'poleS')
    return m


def kilnback():
    """A slug, and on it a furnace like a great snail's shell. 25 boxes."""
    m = Model('kilnback', (512, 256)); r = m.root; F, B = 'slug', 'basalt'
    r.part('foot').box(-15, -4, -8, 30, 8, 16, F); r.part('foot_tip').box(-11, -3, -8, 22, 7, 16, F)
    r.part('scar').box(-9, -1, -7, 18, 2, 14, 'forge')
    r.part('nape').box(-7, -7, -8, 14, 13, 9, F)
    r.part('head').box(-7, -5, -10, 14, 9, 16, F); r.part('jaw').box(-6, -.6, -13, 12, 4, 14, F).box(-4, -1.6, -12, 8, 1, 11, 'forge')
    r.part('stalk').box(-1.5, -1.5, -16, 3, 3, 17, F); r.part('eye').box(-2.5, -2.5, -3.5, 5, 5, 6, 'forge'); r.part('feeler').box(-1, -1, -11, 2, 2, 12, F)
    # the shell: one drum, a smaller drum on each side of it, a hot line round the coil
    q = r.part('shell'); q.box(-17, -25, -25, 34, 50, 50, B).box(-22, -17, -18, 44, 34, 36, 'gunmetal').box(-25, -9, -10, 50, 18, 20, B).box(-26, -4, -5, 52, 8, 10, 'forge').box(-14, -8, -29, 28, 26, 5, 'gunmetal')
    r.part('spire').box(-9, -34, -5, 18, 12, 18, 'gunmetal').box(-6, -35, -2, 12, 1, 12, 'forge')
    for nm, core in (('vent_hot', 'forge'), ('vent_cold', 'obsidian')): r.part(nm).box(-8, -8, -4, 16, 16, 8, 'gunmetal').box(-5, -5, -5.4, 10, 10, 3, core)
    r.part('heart').box(-9, -9, -9, 18, 18, 18, 'forge')
    r.part('charm').box(-6, -6, -6, 12, 12, 12, 'forge').box(-7, 2, -7, 14, 5, 14, B)
    return m


def driftback():
    """The ends of a turtle the size of an island, drawn twice as large as made; and the whole of one, for when it is only passing. 40 boxes."""
    m = Model('driftback', (512, 256)); r = m.root; T, S = 'turtle', 'shellrock'
    q = r.part('head'); q.box(-11, -10, -13, 22, 17, 27, T).box(-9, -8, -25, 18, 13, 13, T).box(-5, -7, -29, 10, 14, 5, 'ivory')      # a hooked beak
    for s, n in SIDES: q.box(3 if s > 0 else -13, -13, -17, 10, 5, 16, S).box(9.6 if s > 0 else -11.6, -7, -11, 2, 5, 6, 'lantern')
    r.part('jaw').box(-9, -1, -25, 18, 6, 32, T).box(-7, -2.4, -24, 14, 2, 24, 'blood')
    r.part('lure').box(-2, -2, -6, 4, 4, 8, 'lantern')
    r.part('neck').box(-9, -9, -15, 18, 18, 17, T).box(-4, -13, -11, 8, 5, 8, S)
    r.part('flipper_arm').box(-8, -8, -40, 16, 16, 43, T)
    for s, n in SIDES: r.part(f'flipper_{n}').box(-7 if s > 0 else -13, -3.5, -38, 20, 7, 40, T).box(-6 if s > 0 else -10, -2, -74, 16, 4, 38, T)
    r.part('tail').box(-6, -6, -13, 12, 12, 15, T).box(-1.5, -14, -9, 3, 9, 8, S); r.part('tail_tip').box(-5, -4, -16, 10, 8, 18, T).box(-8, -7, -26, 16, 14, 12, S)
    r.part('scute').box(-24, -4, -46, 48, 8, 52, S).box(-15, -9, -34, 30, 6, 34, S); r.part('scute_horn').box(-24, -4, -46, 48, 8, 52, S).box(-9, -18, -30, 18, 15, 18, S)
    # passing by: a hump with a green top, a head, four paddles
    r.part('hump').box(-30, -13, -34, 60, 15, 68, S).box(-20, -20, -23, 40, 8, 46, 'grass')
    r.part('charm').box(-9, -9, -4, 18, 18, 5, S).box(-6, -6, -7, 12, 12, 4, S).box(-3, -3, -9, 6, 6, 3, 'lantern')
    return m


def wreckhermit():
    """A crab. What it wears is not here: those are real blocks, put together in earth/Wrecks. 29 boxes."""
    m = Model('wreckhermit', (256, 256)); r = m.root; C = 'chitin'
    r.part('carapace').box(-18, -8, -20, 36, 13, 34, C)
    r.part('coil').box(-8, -8, -12, 16, 16, 13, 'slug'); r.part('coil_tip').box(-5, -5, -12, 10, 10, 13, 'slug')
    r.part('face').box(-8, -5, -7, 16, 10, 10, C); r.part('stalk').box(-1.5, -1.5, -12, 3, 3, 13, C).box(-3, -3, -17, 6, 6, 6, 'lantern')
    r.part('feeler').box(-.5, -.5, -26, 1, 1, 27, C); r.part('palp').box(-1.5, -1.5, -10, 3, 3, 11, C)
    limb(r, 'femur', 1.7, 6, 6, C); r.part('tibia').box(-2.5, -2.5, -22, 5, 5, 23, C).box(-1.5, -1.5, -32, 3, 3, 11, 'ivory')
    limb(r, 'arm', 1.5, 8, 8, C); limb(r, 'wrist', 1.4, 9, 9, C)
    # the crusher and the cutter
    r.part('claw_l').box(-11, -9, -17, 22, 18, 21, C).box(1, -7, -38, 9, 14, 22, C).box(0, -4, -34, 2, 8, 17, 'ivory'); r.part('finger_l').box(-5, -5, -24, 8, 10, 26, C).box(2, -3, -21, 2, 6, 17, 'ivory')
    r.part('claw_r').box(-6, -5, -14, 12, 11, 17, C).box(-7, -4, -36, 6, 8, 23, C).box(-2, -2, -33, 2, 4, 18, 'ivory'); r.part('finger_r').box(-2, -4, -23, 5, 7, 25, C).box(-3, -2, -20, 2, 4, 16, 'ivory')
    r.part('link').box(-1.5, -.5, -7, 3, 1, 8, 'iron')
    r.part('anchor').box(-2, -2, -16, 4, 4, 30, 'iron').box(-11, -2, -18, 22, 4, 5, 'iron').box(-9, -2, 8, 18, 4, 3, 'wood')
    r.part('charm').box(-4, -4, -14, 8, 8, 20, 'iron').box(-6, 0, -6, 12, 6, 10, 'wood')
    return m


ALL = {things: 'ThingsGeometry', selenmoth: 'SelenmothGeometry', vesper: 'VesperGeometry', halflife: 'HalflifeGeometry', ferrox_azur: 'FerroxAzurGeometry', kilnback: 'KilnbackGeometry', driftback: 'DriftbackGeometry', wreckhermit: 'WreckhermitGeometry'}
SKINS = {ferrox_azur: {'_azur': {'ferro': 'azur', 'poleN': 'poleS'}}}      # and these in other materials

# the piece of each that makes its trophy's picture: which piece, how it is turned, how large, its middle, and a turn in the picture
CHARMS = {'wreckhermit': (58, 22, .58, (0, 1, -3), 0), 'driftback': (24, -62, .62, (0, 0, -4), 0), 'kilnback': (35, 24, .8, (0, 0, 0), 0), 'ferrox_azur': (0, 4, .66, (0, -2, 0), 0), 'halflife': (35, 24, .82, (0, 0, 0), 0)}
