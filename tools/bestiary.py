"""The loose pieces of the thirteen later bosses, and of everything they throw and plant ("things"). make_models.py builds them.

A piece is modelled with its length along -z, its back toward -y and x to its left; the body's own maths puts it into the world."""
import math
from modelkit import Model
SIDES = ((1, 'l'), (-1, 'r'))


def eight(part, name, r, z, d, mat, sq=1.0):
    """An eight-sided barrel lying along z."""
    w = round(r * 1.53); h = round(w * sq)
    part.box(-w/2, -h/2, z, w, h, d, mat).part(name, rot=(0, 0, 45)).box(-w/2, -w/2, z + .15, w, w, d, mat)


def frost_spike():
    """A blade of ice out of the ground. The ground is y = 24."""
    m = Model('frost_spike', (64, 64)); b = m.root.part('blade', (0, 24, 0), (-12, 0, 0)); b.box(-3, -13, -3, 6, 15, 6, 'ice').part('fs_mid', (0, -12, 0), (6, 45, 0)).box(-2, -10, -2, 4, 11, 4, 'ice').part('fs_tip', (0, -9, 0)).box(-1, -7, -1, 2, 8, 2, 'frost')
    for i, (x, a, h) in enumerate(((-4, -24, 10), (4, 28, 8), (0, 10, 6))): b.part(f'fs_s{i}', (x, 0, 1), (8, i*40, a)).box(-1.5, -h, -1.5, 3, h + 2, 3, 'ice')
    return m


def hoodoo_strider():
    m = Model('hoodoo_strider', (512, 256)); r = m.root
    q = r.part('trunk'); q.box(-11, -9, -20, 22, 18, 40, 'quill'); q.part('tk_round', (0, 0, 0), (0, 0, 45)).box(-10, -10, -18, 20, 20, 35, 'quill'); q.part('tk_keel', (0, 6, -10), (26, 0, 0)).box(-7, -4, -12, 14, 12, 20, 'quill')
    q.box(-7, -11, -14, 14, 3, 26, 'strata'); q.part('tk_heart', (0, 12, -13), (0, 45, 0)).box(-2.5, -2, -2.5, 5, 4, 5, 'glow')
    q = r.part('plume'); q.box(-4, -1, -30, 8, 2, 32, 'quill'); q.part('pl_tip', (0, 0, -30), (0, 45, 0)).box(-3, -.9, -3, 6, 2, 6, 'quill')
    r.part('cervical').box(-4, -4, -10, 8, 8, 11, 'quill').part('cv_ring', (0, 0, -5), (0, 0, 45)).box(-4.4, -4.4, -2, 9, 9, 4, 'cream')
    q = r.part('head'); q.box(-6, -6, -9, 12, 10, 15, 'quill').part('hd_top', (0, -3, -1), (0, 0, 45)).box(-4, -4, -8, 8, 8, 14, 'quill')
    q.part('hd_bill', (0, -1, -8), (3, 0, 0)).box(-3, -3, -20, 6, 5, 21, 'strata').part('hd_bill2', (0, -.4, -19)).box(-2, -2, -17, 4, 4, 18, 'cream')
    for s, n in SIDES: q.box(4.2 if s > 0 else -6.4, -4, -6, 2, 3, 4, 'glow'); q.part(f'hd_crest_{n}', (s*2, -5, 4), (-24, s*-10, s*14)).box(-1, -1.5, 0, 2, 3, 24, 'quill')
    q = r.part('bill'); q.box(-2.5, -.5, -20, 5, 3, 22, 'strata').box(-1.5, -.3, -33, 3, 2, 14, 'cream')
    q = r.part('drumstick'); q.box(-6, -7, -24, 12, 14, 26, 'quill').part('ds_low', (0, 0, -22)).box(-4, -4, -9, 8, 8, 11, 'quill')
    for nm, w, mat in (('drum', 11, 'strata'), ('drum_pale', 10, 'cream'), ('drum_thin', 8, 'strata')):
        q = r.part(nm); q.box(-w/2, -w/2, -10, w, w, 10, mat).part(f'{nm}_o', rot=(0, 0, 45)).box(-w/2, -w/2, -9, w, w, 7, mat)
    q = r.part('knee'); q.part('kn', rot=(45, 0, 0)).box(-6, -6, -6, 12, 12, 12, 'strata'); q.part('kn2', rot=(0, 0, 45)).box(-5.5, -5.5, -5, 11, 11, 10, 'cream')
    q = r.part('claw'); q.box(-5, -5, -5, 10, 5, 11, 'strata')
    for i, a in enumerate((-28, 0, 28)): q.part(f'cl_{i}', (0, -2, -3), (0, a, 0)).box(-2, -2, -17, 4, 4, 16, 'strata').part(f'cl_n{i}', (0, 0, -17), (18, 0, 0)).box(-1, -1, -6, 2, 2, 7, 'cream')
    q.part('cl_b', (0, -2, 4)).box(-1.5, -1.5, 0, 3, 3, 10, 'strata')
    q = r.part('wing'); q.box(-3, -5, -37, 5, 9, 39, 'quill')
    for i in range(5): q.part(f'wg_f{i}', (0, 2, -5 - i*7), (-74 + i*3, 0, 0)).box(-1, -4, -19 - i, 2, 8, 20 + i, 'quill')
    q = r.part('pinion')
    for i in range(6): q.part(f'pn_{i}', (0, 1, -2 - i*3), (-62 + i*12, 0, 0)).box(-1, -3, -34 + i, 2, 6, 34 - i, 'quill')
    return m


def things():
    m = Model('things', (512, 512)); r = m.root
    # ---- thrown
    r.part('cannonball').box(-5, -5, -5, 10, 10, 10, 'iron')
    q = r.part('anchor'); q.box(-2, -2, -14, 4, 4, 26, 'iron').box(-7, -2, 7, 14, 4, 3, 'iron'); q.part('an_ring', (0, 0, 13), (0, 45, 0)).box(-3, -1, -3, 6, 2, 6, 'iron')
    for s, n in SIDES: q.part(f'an_{n}', (s*1, 0, -13), (0, s*48, 0)).box(-1.5, -2, -2, 3, 4, 14, 'iron').box(-3, -2.5, 9, 6, 5, 4, 'iron')
    r.part('harpoon').box(-1, -1, -16, 2, 2, 34, 'plank').part('hp_tip', (0, 0, -15), (0, 45, 0)).box(-3, -1, -3, 6, 2, 6, 'iron')
    r.part('claw').box(-4, -3, -9, 8, 7, 18, 'chitin')
    r.part('bubble').box(-7, -7, -7, 14, 14, 14, 'ice')
    q = r.part('mote'); q.part('mt_a', rot=(0, 45, 0)).box(-3, -3, -3, 6, 6, 6, 'moonlit'); q.part('mt_b', rot=(45, 0, 45)).box(-3, -3, -3, 6, 6, 6, 'moonlit')
    r.part('panel').box(-5, -1, -14, 10, 1, 28, 'cell').box(-1, -.5, -18, 2, 1, 36, 'foil')
    q = r.part('scrap'); q.box(-6, -5, -7, 12, 9, 13, 'hull').part('sc_a', (3, -4, 2), (20, 30, 40)).box(-2, -2, -11, 4, 4, 18, 'foil')
    q = r.part('slab'); q.box(-8, -5, -8, 16, 10, 16, 'strata').part('sl_a', (0, 1, 0), (0, 40, 14)).box(-7, -5, -7, 14, 9, 14, 'cream')
    q = r.part('gale'); q.box(-2, -2, -22, 4, 4, 40, 'storm')
    for i in range(4): q.part(f'gl_{i}', (0, 0, -14 + i*8), (0, 0, i*50)).box(-5, -.5, -3, 10, 1, 6, 'straw')
    r.part('spore').box(-4, -4, -4, 8, 8, 8, 'gill').part('sp_o', rot=(45, 45, 0)).box(-4, -4, -4, 8, 8, 8, 'cap')
    r.part('acid').part('ac_o', rot=(30, 30, 0)).box(-4, -4, -4, 8, 8, 8, 'toxic')
    r.part('splinter').box(-1.5, -.5, -11, 3, 1, 22, 'sun').part('sn_o', rot=(0, 0, 90)).box(-1.5, -.5, -8, 3, 1, 16, 'plating')
    r.part('filing').box(-1.5, -1.5, -12, 3, 3, 24, 'iron').part('fl_o', (0, 0, -8), (0, 45, 0)).box(-3, -1, -3, 6, 2, 6, 'iron')
    q = r.part('clinker'); q.box(-6, -6, -6, 12, 12, 12, 'basalt').part('ck_o', rot=(20, 45, 10)).box(-5.5, -5.5, -5.5, 11, 11, 11, 'forge')
    q = r.part('berg'); q.box(-8, -8, -8, 16, 16, 16, 'ice').part('bg_o', rot=(35, 30, 0)).box(-7, -7, -7, 14, 14, 14, 'ice')
    r.part('icicle').box(-2, -2, -9, 4, 4, 16, 'ice').box(-1, -1, -16, 2, 2, 8, 'frost')
    # ---- planted: these point up, so their height is along -z
    q = r.part('toadstool'); q.box(-4, -4, -12, 8, 8, 12, 'chalk').box(-14, -14, -20, 28, 28, 7, 'cap').box(-10, -10, -24, 20, 20, 5, 'cap').box(-11, -11, -13.2, 22, 22, 1, 'gill')
    for nm, face in (('mirror', 'plating'), ('mirror_lit', 'sun')):
        q = r.part(nm); q.box(-7, -7, -4, 14, 14, 4, 'bronzed').box(-2, -2, -12, 4, 4, 9, 'bronzed'); q.box(-12, -2, -42, 24, 4, 32, 'bronzed').box(-10, -3, -40, 20, 1, 28, face)
    q = r.part('knot')
    for i in range(3): q.part(f'kt_{i}', rot=(i*60, i*50, i*40)).box(-10, -2, -10, 20, 4, 20, 'straw')
    q.box(-4, -4, -4, 8, 8, 8, 'storm')
    q = r.part('iceblock'); q.box(-13, -13, -6, 26, 26, 6, 'ice').box(-13, -13, -40, 26, 26, 8, 'ice').part('ib_o', (0, 0, -38), (12, 0, 24)).box(-8, -8, -8, 16, 16, 10, 'ice')      # open at the sides, so that one sees who is in it
    for x, y, w in ((-13, -13, 6), (8, -13, 5), (-13, 8, 5), (7, 7, 6)): q.box(x, y, -33, w, w, 28, 'ice')
    q = r.part('stilt')
    for i, (w, mat) in enumerate(((22, 'strata'), (19, 'cream'), (21, 'strata'), (17, 'strata'))): q.part(f'st_{i}', (0, 0, -i*9), (0, 0, i*31)).box(-w/2, -w/2, -9, w, w, 9, mat)
    q = r.part('cocoon'); q.box(-8, -8, -26, 16, 16, 24, 'chalk').part('co_o', (0, 0, -14), (0, 0, 45)).box(-8, -8, -14, 16, 16, 27, 'chalk'); q.box(-3, -9, -18, 6, 1, 8, 'moonlit')
    q = r.part('satellite'); q.box(-9, -9, -11, 18, 18, 22, 'foil').box(-4, -4, -16, 8, 8, 5, 'hull').box(-2, -2, 11, 4, 4, 3, 'signal')
    for s, n in SIDES: q.part(f'sa_{n}', (s*9, 0, 0)).box(0 if s > 0 else -26, -7, -1, 26, 14, 1, 'cell')
    q = r.part('lodestone'); q.box(-12, -12, -10, 24, 24, 10, 'basalt').box(-9, -9, -40, 18, 18, 30, 'iron').part('lo_o', (0, 0, -42), (0, 0, 45)).box(-8, -8, -4, 16, 16, 8, 'iron')
    q = r.part('vent'); q.box(-12, -12, -6, 24, 24, 6, 'iron').box(-8, -8, -8, 16, 16, 3, 'frost')
    r.part('vent_lid').box(-9, -9, -2, 18, 18, 3, 'iron')
    # ---- frozen inside the ice
    q = r.part('frozen1'); q.box(-5, -6, -3, 10, 14, 6, 'gunmetal').box(-4, -14, -4, 8, 8, 8, 'chalk').box(-3, -11, -4.6, 2, 2, 1, 'frost').box(1, -11, -4.6, 2, 2, 1, 'frost').box(-8, -6, -3, 3, 12, 5, 'chalk').box(5, -6, -3, 3, 12, 5, 'chalk')
    r.part('frozen2').box(-6, -4, -9, 12, 12, 18, 'wool').box(-4, -8, -14, 8, 9, 7, 'wool')
    r.part('frozen3').box(-6, -6, -4, 12, 14, 8, 'hide').box(-4, -14, -4, 8, 8, 8, 'sand').box(-5, -16, -5, 10, 5, 10, 'wool').box(-9, -6, -3, 3, 12, 5, 'hide').box(6, -6, -3, 3, 12, 5, 'hide')
    # ---- small fry
    q = r.part('crablet'); q.box(-5, -7, -4, 10, 5, 8, 'chitin').box(-3, -9, -4, 2, 3, 2, 'dark').box(1, -9, -4, 2, 3, 2, 'dark').box(-8, -6, -8, 4, 4, 5, 'chitin').box(4, -6, -8, 4, 4, 5, 'chitin'); r.part('crablet_limb').box(-.5, -.5, -5, 1, 1, 6, 'chitin')
    r.part('mothling').box(-2, -2, -4, 4, 4, 9, 'chalk').box(-2, -2, -6, 4, 3, 2, 'moonlit'); r.part('mothling_limb').box(-4, -.5, -9, 9, 1, 9, 'dustwing')
    r.part('dustlet').box(-3, -11, -3, 6, 6, 6, 'storm').box(-4, -5, -4, 8, 5, 8, 'straw'); r.part('dustlet_limb').box(-1, -1, -6, 2, 2, 6, 'straw')
    q = r.part('batling'); q.box(-3, -3, -4, 6, 6, 8, 'velvet').box(-2, -2, -5, 4, 2, 1, 'blood').box(-4, -7, -3, 3, 5, 1, 'membrane').box(1, -7, -3, 3, 5, 1, 'membrane'); r.part('batling_limb').box(-4, -.5, -12, 9, 1, 12, 'membrane')
    q = r.part('sporeling'); q.box(-3, -9, -3, 6, 7, 6, 'chalk').box(-6, -14, -6, 12, 5, 12, 'cap').box(-2, -7, -3.5, 1, 2, 1, 'dark').box(1, -7, -3.5, 1, 2, 1, 'dark'); r.part('sporeling_limb').box(-1, -1, -5, 2, 2, 5, 'chalk')
    q = r.part('newt'); q.box(-3, -5, -8, 6, 4, 16, 'slime').box(-3.5, -5.5, -13, 7, 4, 6, 'slime').box(-1, -5.5, -6, 2, 1, 12, 'toxic').box(-1.5, -4, 8, 3, 3, 10, 'slime'); r.part('newt_limb').box(-1, -1, -5, 2, 2, 5, 'slime')
    q = r.part('coat'); q.box(-6, -25, -4, 12, 15, 8, 'hide').box(-4, -33, -4, 8, 8, 8, 'sand').box(-5, -35, -5, 10, 5, 10, 'wool').box(-9, -24, -9, 3, 4, 10, 'hide').box(6, -24, -9, 3, 4, 10, 'hide').box(-9, -26, -11, 2, 9, 2, 'iron').box(-9, -30, -14, 2, 4, 8, 'iron'); r.part('coat_limb').box(-2, -2, -12, 4, 4, 13, 'hide')      # with his ice axe
    q = r.part('icebound'); q.box(-5, -24, -3, 10, 13, 6, 'gunmetal').box(-4, -32, -4, 8, 8, 8, 'chalk').box(-2.5, -29, -4.5, 2, 2, 1, 'frost').box(.5, -29, -4.5, 2, 2, 1, 'frost').box(-8, -24, -9, 3, 3, 9, 'ice').box(5, -24, -9, 3, 3, 9, 'ice'); r.part('icebound_limb').box(-2, -2, -12, 4, 4, 13, 'plank')
    q = r.part('snowcalf'); q.box(-7, -19, -9, 14, 12, 19, 'wool').box(-5, -20, -16, 10, 11, 9, 'wool').box(-1.5, -14, -18, 3, 9, 3, 'wool'); r.part('snowcalf_limb').box(-2.5, -2.5, -8, 5, 5, 9, 'wool')
    for s, n in SIDES: q.part(f'sn_{n}', (s*3, -11, -16), (0, s*-10, 0)).box(-1, -1, -5, 2, 2, 6, 'ivory')
    return m


def panel(q, s, front, back, z0, z1, mat, h=1, y=0):
    """A flat piece of wing: from its leading edge to its trailing edge (the way it trails is +x on the left wing, -x on the right)."""
    a, b = (-front, back) if s > 0 else (-back, front); q.box(a, y, z1, b - a, h, z0 - z1, mat)


def selenmoth():
    m = Model('selenmoth', (512, 512)); r = m.root
    q = r.part('thorax'); eight(q, 'tx', 13, -13, 26, 'chalk'); q.part('tx_top', (0, -9, 0), (0, 0, 45)).box(-6, -6, -9, 12, 12, 19, 'dustwing')
    q = r.part('ruff'); eight(q, 'rf', 15, -7, 9, 'chalk')
    for i in range(10): q.part(f'rf_{i}', rot=(0, 0, i*36)).part(f'rf_t{i}', (0, -11, -3), (-38, 0, 0)).box(-2.5, -7, -1, 5, 9, 2, 'chalk')
    q = r.part('head'); q.box(-6, -6, -7, 12, 11, 12, 'chalk').part('hd_r', (0, 0, -1), (0, 0, 45)).box(-6, -6, -5, 12, 12, 10, 'chalk')
    for s, n in SIDES: q.box(4 if s > 0 else -9, -5, -6, 5, 8, 7, 'moonlit').part(f'hd_palp{n}', (s*2, 4, -6), (30, s*8, 0)).box(-1.5, -1.5, -7, 3, 3, 8, 'dustwing')
    q.part('hd_tongue', (0, 5, -6), (60, 0, 0)).box(-.5, -.5, -11, 1, 1, 12, 'dark')
    for s, n in SIDES:
        q = r.part(f'antenna_{n}'); q.box(-.5, -.5, -28, 1, 1, 29, 'chalk')
        for i in range(8): L = [5, 8, 10, 11, 10, 8, 6, 4][i]; q.box(-L, 0, -4 - i*3, 2*L + 1, 1, 1, 'dustwing')
    q = r.part('belly'); eight(q, 'bl', 11, -17, 18, 'chalk')
    q = r.part('ring'); eight(q, 'rg', 11.5, -9, 9, 'chalk'); eight(q, 'rg_b', 12, -4, 3, 'dustwing')
    q = r.part('ring_tip'); eight(q, 'rt', 9, -9, 9, 'chalk'); q.part('rt_t', (0, 0, -8), (0, 45, 0)).box(-4, -4, -4, 8, 8, 8, 'chalk')
    r.part('leg').box(-1.5, -1.5, -12, 3, 3, 13, 'dustwing'); r.part('tarsus').box(-1, -1, -7, 2, 2, 8, 'dark')
    for s, n in SIDES:
        q = r.part(f'fore_arm_{n}'); q.box(-2, -2, -26, 4, 4, 27, 'chalk'); panel(q, s, 1, 34, 0, -26, 'dustwing'); panel(q, s, -34, 38, -4, -24, 'chalk')
        q = r.part(f'fore_mid_{n}'); q.box(-1.5, -1.5, -34, 3, 3, 35, 'chalk'); panel(q, s, 1, 40, 0, -34, 'dustwing'); panel(q, s, -40, 44, -3, -30, 'chalk')
        c = q.part(f'fm_eye_{n}', (s*22, -.6, -19), (0, 45, 0)); c.box(-9, -.2, -9, 18, 1, 18, 'dark').box(-6, -.6, -6, 12, 2, 12, 'moonlit').part(f'fm_pup_{n}', rot=(0, 45, 0)).box(-3, -1, -3, 6, 3, 6, 'dark')
        q = r.part(f'fore_tip_{n}'); q.box(-1, -1, -35, 2, 2, 36, 'chalk'); panel(q, s, 1, 34, 0, -12, 'dustwing'); panel(q, s, 1, 25, -12, -23, 'dustwing'); panel(q, s, 1, 14, -23, -32, 'dustwing'); panel(q, s, -34, 37, -1, -11, 'chalk'); panel(q, s, -25, 28, -12, -22, 'chalk')
        q = r.part(f'hind_{n}'); q.box(-1, 0, -44, 2, 1, 45, 'chalk'); panel(q, s, 12, 22, 0, -14, 'dustwing'); panel(q, s, 18, 26, -14, -32, 'dustwing'); panel(q, s, 12, 20, -32, -44, 'dustwing'); panel(q, s, 6, 10, -44, -62, 'chalk')
        q.part(f'hn_eye_{n}', (s*6, -.6, -24), (0, 45, 0)).box(-5, -.4, -5, 10, 2, 10, 'moonlit')
    return m


def vesper():
    m = Model('vesper', (512, 256)); r = m.root
    q = r.part('chest'); eight(q, 'ch', 13, -12, 22, 'velvet'); q.part('ch_mane', (0, 2, -11), (24, 0, 0)).box(-8, -6, -5, 16, 14, 9, 'velvet'); q.part('ch_heart', (0, 8, -9), (30, 45, 0)).box(-3.5, -2, -3.5, 7, 4, 7, 'blood')
    for i in range(3): q.box(-9 + i*1.5, 7 - i*.2, -4 + i*5, 18 - i*3, 3, 2, 'membrane')
    q = r.part('belly'); eight(q, 'bl', 10, -20, 21, 'velvet')
    r.part('neck').box(-5, -5, -7, 10, 10, 9, 'velvet').part('nk_r', rot=(0, 0, 45)).box(-5, -5, -6, 10, 10, 7, 'velvet')
    q = r.part('head'); q.box(-6, -6, -7, 12, 10, 13, 'velvet').part('hd_r', (0, -2, 0), (0, 0, 45)).box(-5, -5, -6, 10, 10, 11, 'velvet')
    q.box(-4, -3, -12, 8, 6, 6, 'velvet'); q.part('hd_leaf', (0, -4, -11), (-20, 0, 0)).box(-3, -6, -1, 6, 8, 2, 'membrane').box(-1, -10, -1, 2, 5, 1, 'membrane')
    for s, n in SIDES: q.box(4 if s > 0 else -6.2, -3.5, -6.6, 2, 2, 2, 'dark'); q.part(f'hd_fang_{n}', (s*2.6, 3, -11), (8, 0, s*-5)).box(-.7, 0, -.7, 1, 6, 1, 'ivory')
    r.part('jaw').box(-3.5, -1, -11, 7, 3, 13, 'velvet').box(-3, -2.4, -10.6, 1, 2, 1, 'ivory').box(2, -2.4, -10.6, 1, 2, 1, 'ivory').box(-2, -1.4, -9, 4, 1, 8, 'blood')
    for s, n in SIDES:
        q = r.part(f'ear_{n}'); q.box(-5, -1, -18, 10, 2, 19, 'velvet').box(-3.5, -1.6, -17, 7, 1, 16, 'membrane').part(f'er_t{n}', (0, 0, -18), (0, 45, 0)).box(-3.5, -.9, -3.5, 7, 2, 7, 'velvet')
        q = r.part(f'arm_{n}'); q.box(-3, -3, -28, 6, 6, 30, 'velvet'); panel(q, s, 0, 26, 0, -27, 'membrane')
        q = r.part(f'fore_{n}'); q.box(-2, -2, -40, 4, 4, 41, 'velvet'); panel(q, s, 0, 40, 0, -14, 'membrane'); panel(q, s, 0, 46, -13, -27, 'membrane'); panel(q, s, 0, 40, -26, -40, 'membrane')
        q.part(f'fr_thumb{n}', (0, -1, -39), (-30, s*-50, 0)).box(-1, -1, -9, 2, 2, 10, 'ivory')
        q = r.part(f'hand_{n}'); q.box(-1, -1, -46, 2, 2, 47, 'velvet'); panel(q, s, 0, 40, 0, -11, 'membrane'); panel(q, s, 0, 32, -11, -22, 'membrane'); panel(q, s, 0, 22, -22, -33, 'membrane'); panel(q, s, 0, 11, -33, -43, 'membrane')
        for k, a in enumerate((78, 52)): q.part(f'hn_f{n}{k}', (0, -.4, 0), (0, s*a, 0)).box(-.7, -.7, -40 + k*4, 1, 1, 40 - k*4, 'velvet')
        r.part(f'web_{n}').box(-9, 0, -31, 18, 1, 32, 'membrane')
    r.part('tail').box(-2, -2, -10, 4, 4, 11, 'velvet').box(-7, 0, -10, 14, 1, 10, 'membrane'); r.part('tail_tip').box(-1.5, -1.5, -12, 3, 3, 13, 'velvet')
    r.part('leg').box(-2.5, -2.5, -13, 5, 5, 14, 'velvet'); q = r.part('claw'); q.box(-2, -1.5, -3, 4, 3, 5, 'velvet')
    for i in range(3): q.part(f'cl_{i}', ((i - 1)*1.6, 0, -2), (20, (i - 1)*-14, 0)).box(-.7, -.7, -7, 1, 1, 7, 'ivory')
    return m


def gustwright():
    m = Model('gustwright', (512, 256)); r = m.root
    q = r.part('breast'); eight(q, 'br', 11, -11, 21, 'straw'); q.box(-6, 5, -10, 12, 6, 16, 'storm'); q.part('br_mantle', (0, -8, -1), (0, 45, 0)).box(-6, -2, -6, 12, 4, 12, 'quill')
    q = r.part('rump'); eight(q, 'rp', 9, -20, 20, 'straw')
    r.part('neck').box(-4.5, -4.5, -8, 9, 9, 10, 'straw').part('nk_r', rot=(0, 0, 45)).box(-4.5, -4.5, -7, 9, 9, 8, 'storm')
    q = r.part('head'); q.box(-5, -5, -6, 10, 9, 11, 'straw').part('hd_r', (0, -1, 0), (0, 0, 45)).box(-4.5, -4.5, -5, 9, 9, 9, 'straw'); q.box(-5.4, -4.4, -5, 11, 3, 8, 'quill')
    for s, n in SIDES: q.box(4.2 if s > 0 else -6.2, -2.6, -4.6, 2, 3, 3, 'storm')
    q.part('hd_bill', (0, 0, -5), (4, 0, 0)).box(-1.5, -1.5, -14, 3, 3, 15, 'ivory').box(-.7, -.7, -27, 1, 1, 14, 'ivory')
    r.part('bill').box(-1.2, -.4, -13, 2, 1, 14, 'ivory').box(-.5, -.2, -24, 1, 1, 12, 'ivory')
    r.part('crest').box(-1.5, -.5, -20, 3, 1, 21, 'storm').box(-2.5, -.4, -26, 5, 1, 7, 'quill')
    for s, n in SIDES:
        q = r.part(f'arm_{n}'); q.box(-3, -3, -19, 6, 6, 21, 'straw'); panel(q, s, 1, 20, 0, -19, 'quill'); panel(q, s, 0, 12, 0, -19, 'straw', 1, -1)
        q = r.part(f'fore_{n}'); q.box(-2, -2, -27, 4, 4, 28, 'straw'); panel(q, s, 0, 12, 0, -27, 'straw', 1, -1)
        for k in range(4): panel(q, s, 0, 25 - (k % 2)*3, -k*7, -k*7 - 6, 'quill')
        q = r.part(f'hand_{n}'); q.box(-1.5, -1.5, -20, 3, 3, 21, 'straw')
        for k in range(6): q.part(f'pf_{n}{k}', (0, 0, -2 - k*3), (0, s*(78 - k*14), 0)).box(-2.2, -.3, -27 - k*1.6, 4, 1, 27 + int(k*1.6), 'quill').box(-1.2, -.6, -31 - k*1.6, 2, 1, 5, 'storm')
    r.part('ribbon').box(-2.5, -.4, -34, 5, 1, 35, 'quill').box(-3.5, -.6, -40, 7, 1, 8, 'storm'); r.part('ribbon_long').box(-2, -.4, -46, 4, 1, 47, 'storm').box(-3, -.6, -54, 6, 1, 9, 'quill')
    r.part('leg').box(-3, -3, -12, 6, 6, 13, 'straw'); r.part('shank').box(-1, -1, -14, 2, 2, 15, 'ivory'); q = r.part('claw'); q.box(-1.5, -1, -2, 3, 2, 4, 'ivory')
    for i in range(3): q.part(f'cl_{i}', ((i - 1)*1.2, 0, -1), (10, (i - 1)*-24, 0)).box(-.6, -.6, -9, 1, 1, 9, 'ivory')
    r.part('twig').box(-1, -1, -16, 2, 2, 32, 'straw').part('tw_o', rot=(0, 24, 30)).box(-.6, -.6, -12, 1, 1, 26, 'storm')
    return m


def perigee():
    m = Model('perigee', (512, 512)); r = m.root
    q = r.part('bus'); q.box(-11, -10, -14, 22, 20, 26, 'foil').box(-12, -11, -9, 24, 22, 4, 'hull').box(-12, -11, 3, 24, 22, 4, 'hull'); q.part('bs_r', rot=(0, 0, 45)).box(-10, -10, -12, 20, 20, 22, 'foil'); q.box(-4, 9.4, -12, 8, 3, 8, 'signal')
    for s, n in SIDES: q.part(f'bs_tank{n}', (s*10, 7, 2)).box(-4, -4, -9, 8, 8, 18, 'hull'); q.box(s*6 - 2, -13, -6, 4, 4, 12, 'hull')
    q = r.part('truss')
    for s, n in SIDES: q.box(s*7 - 1, -7, -20, 2, 2, 21, 'hull').box(s*7 - 1, 5, -20, 2, 2, 21, 'hull')
    q.box(-4, -4, -20, 8, 8, 21, 'foil')
    for k in range(3): q.part(f'ts_{k}', (0, 0, -3 - k*7), (0, 0, 45)).box(-7, -1, -1, 14, 2, 2, 'hull').part(f'ts_b{k}', rot=(0, 0, 90)).box(-7, -1, -1, 14, 2, 2, 'hull')
    q = r.part('engine'); q.box(-7, -7, -7, 14, 14, 13, 'hull').box(-9, -9, 6, 18, 18, 3, 'gunmetal').box(-6, -6, 8, 12, 12, 2, 'signal')
    r.part('joint').box(-4, -4, -6, 8, 8, 5, 'hull').box(-2.5, -2.5, -7, 5, 5, 9, 'foil')
    # a dish for a face, with one eye on a stalk in front of it
    q = r.part('dish'); q.box(-6, -6, -4, 12, 12, 9, 'hull').box(-9, -9, -6, 18, 18, 2, 'hull')
    for k in range(4): q.part(f'ds_{k}', (0, 0, -6), (0, 0, k*90)).part(f'ds_r{k}', (0, -9, 0), (38, 0, 0)).box(-9, -8, -1, 18, 9, 2, 'hull').part(f'ds_c{k}', (9, 0, 0), (0, 0, 45)).box(-4, -9, -.8, 8, 10, 2, 'hull')
    q.box(-1, -1, -15, 2, 2, 10, 'gunmetal').part('ds_eye', (0, 0, -16), (45, 45, 0)).box(-2.5, -2.5, -2.5, 5, 5, 5, 'signal'); q.part('ds_beak', (0, 5, -6), (50, 0, 0)).box(-2, -2, -14, 4, 4, 15, 'gunmetal').part('ds_beak2', (0, 0, -13), (40, 0, 0)).box(-1.5, -1.5, -7, 3, 3, 8, 'gunmetal')
    for s, n in SIDES:
        q = r.part(f'arm_{n}'); q.box(-3, -3, -24, 6, 6, 26, 'hull'); panel(q, s, 2, 22, -3, -23, 'cell')
        q = r.part(f'fore_{n}'); q.box(-2, -2, -37, 4, 4, 38, 'foil'); panel(q, s, 3, 26, -1, -12, 'cell'); panel(q, s, 3, 29, -13, -24, 'cell'); panel(q, s, 3, 26, -25, -36, 'cell')
        q = r.part(f'hand_{n}'); q.box(-1.5, -1.5, -43, 3, 3, 44, 'foil'); panel(q, s, 2, 25, -1, -11, 'cell'); panel(q, s, 2, 22, -12, -21, 'cell'); panel(q, s, 2, 17, -22, -31, 'cell'); panel(q, s, 1, 10, -32, -41, 'cell'); q.box(-1, -1, -46, 2, 2, 3, 'signal')
    r.part('vane').box(-5, -.5, -30, 10, 1, 28, 'cell').box(-1, -1, -32, 2, 2, 34, 'foil')
    r.part('strut').box(-1.5, -1.5, -15, 3, 3, 16, 'hull').box(-2.5, -2.5, -5, 5, 5, 4, 'gunmetal'); q = r.part('clamp'); q.box(-3, -2, -3, 6, 4, 6, 'gunmetal')
    for i in range(3): q.part(f'cm_{i}', ((i - 1)*2, 0, -2), (26, (i - 1)*-16, 0)).box(-1, -1, -11, 2, 2, 11, 'hull').part(f'cm_t{i}', (0, 0, -11), (46, 0, 0)).box(-1, -1, -5, 2, 2, 6, 'gunmetal')
    r.part('flake').box(-3, -.5, -4, 6, 1, 8, 'foil')
    return m



def limb(r, name, long, w1, w2, mat, over=1, style=None):
    """A bone with some muscle at the top: w1 wide there, w2 at the end."""
    n = round(long*16); q = r.part(name); q.box(-w2/2, -w2/2, -n - over, w2, w2, n + over*2, mat)
    if w1 > w2: k = round(n*.62); q.part(name + '_m', (0, 0, -1), (0, 0, 0)).box(-w1/2, -w1/2, -k, w1, w1, k + 2, mat); q.part(name + '_r', rot=(0, 0, 45)).box(-w1*.42, -w1*.42, -k + 1, w1*.84, w1*.84, k, mat)
    return q


def sporestag():
    m = Model('sporestag', (512, 256)); r = m.root
    q = r.part('chest'); eight(q, 'ch', 14, -14, 25, 'hide', 1.18); q.part('ch_keel', (0, 9, -9), (24, 0, 0)).box(-6, -5, -7, 12, 12, 16, 'hide'); q.box(-7, -16, -9, 14, 3, 18, 'moss').part('ch_shelf', (8, -9, 2), (0, 0, 38)).box(-1, -2, -5, 9, 2, 10, 'cap')
    q.part('ch_shelf2', (-8, -11, -4), (0, 180, 34)).box(-1, -2, -4, 7, 2, 8, 'cap')
    q = r.part('hips'); eight(q, 'hp', 11.5, -12, 23, 'hide', 1.05); q.box(-6, -14, -8, 12, 3, 14, 'moss').part('hp_shelf', (-7, -8, 5), (0, 180, 42)).box(-1, -2, -4, 8, 2, 8, 'cap')
    q = r.part('spine'); q.part('sp_o', rot=(0, 0, 45)).box(-6.5, -6.5, -5, 13, 13, 10, 'hide'); q.box(-8, -8, -4.5, 16, 14, 9, 'hide').box(-5, -11, -4, 10, 4, 8, 'moss')
    q = r.part('neck'); q.box(-5, -6, -10, 10, 12, 11, 'hide').part('nk_o', rot=(0, 0, 45)).box(-5, -5, -9, 10, 10, 9, 'hide'); q.box(-3, -8, -9, 6, 3, 8, 'moss')
    r.part('beard').box(-2.5, -.5, -14, 5, 1, 15, 'moss').box(-1.5, -.5, -18, 3, 1, 5, 'moss')
    q = r.part('head'); q.box(-5, -5, -8, 10, 10, 13, 'hide').part('hd_o', (0, -.5, -1), (0, 0, 45)).box(-4.6, -4.6, -6, 9, 9, 10, 'hide'); q.part('hd_nose', (0, -.5, -7), (7, 0, 0)).box(-3.5, -3.5, -12, 7, 7, 13, 'hide').box(-3, -3.9, -13.4, 6, 4, 2, 'dark')
    for s, n in SIDES: q.box(4 if s > 0 else -6, -3, -7, 2, 3, 3, 'gill'); q.part(f'hd_brow{n}', (s*4.4, -4, -5), (0, 0, s*22)).box(-1.5, -1.5, -4, 3, 2, 8, 'ivory')
    q = r.part('jaw'); q.box(-3, -.5, -17, 6, 3, 18, 'hide').part('jw_b', (0, 2.4, -12), (18, 0, 0)).box(-1.5, 0, -2, 3, 6, 3, 'moss')
    r.part('ear').box(-2.5, -.5, -11, 5, 2, 12, 'hide').box(-1.5, -.9, -9, 3, 1, 7, 'gill')
    for s, n in SIDES:
        # out and up, each length turned a little further in, tines forward
        q = r.part(f'antler_{n}'); a = q.part(f'an_a{n}', (0, 0, 0), (22, 0, s*48)); a.box(-2.5, -17, -2.5, 5, 19, 5, 'hornwood'); a.part(f'an_t1{n}', (0, -7, -1), (72, 0, s*-10)).box(-1.5, -12, -1.5, 3, 13, 3, 'hornwood').part(f'an_t1b{n}', (0, -11, 0), (-34, 0, 0)).box(-1, -7, -1, 2, 8, 2, 'ivory')
        b = a.part(f'an_b{n}', (0, -16, 0), (-14, 0, s*-20)); b.box(-2, -18, -2, 4, 20, 4, 'hornwood'); b.part(f'an_t2{n}', (0, -5, 0), (60, 0, s*18)).box(-1.5, -12, -1.5, 3, 13, 3, 'hornwood').part(f'an_t2b{n}', (0, -11, 0), (-36, 0, 0)).box(-1, -8, -1, 2, 9, 2, 'ivory')
        c = b.part(f'an_c{n}', (0, -17, 0), (-12, 0, s*-26)); c.box(-1.5, -16, -1.5, 3, 18, 3, 'hornwood'); c.part(f'an_t3{n}', (0, -4, 0), (48, 0, s*30)).box(-1, -12, -1, 2, 13, 2, 'hornwood'); c.part(f'an_t4{n}', (0, -10, 0), (-30, 0, s*34)).box(-1, -11, -1, 2, 12, 2, 'hornwood'); c.part(f'an_t5{n}', (0, -15, 0), (10, 0, s*-14)).box(-.7, -8, -.7, 1, 9, 1, 'ivory')
        b.part(f'an_sh{n}', (s*1, -12, 1), (0, s*90, s*20)).box(-5, -1, -8, 10, 2, 9, 'cap').box(-4, .6, -7, 8, 1, 7, 'gill')
    q = r.part('crown'); q.box(-5, -5, -10, 10, 10, 12, 'chalk').box(-17, -17, -17, 34, 34, 8, 'cap').box(-13, -13, -22, 26, 26, 6, 'cap').box(-7, -7, -25, 14, 14, 4, 'cap').box(-15, -15, -9.6, 30, 30, 1, 'gill')
    q.part('cr_skirt', (0, 0, -4), (0, 0, 45)).box(-7, -7, -1, 14, 14, 2, 'gill')
    for i, (x, y) in enumerate(((-9, 6), (8, -8), (3, 9), (-6, -10))): q.box(x - 2, y - 2, -22.8 if abs(x) < 9 and abs(y) < 9 else -17.8, 4, 4, 2, 'chalk')
    q = r.part('crowncap'); q.box(-2, -2, -6, 4, 4, 8, 'chalk').box(-9, -9, -10, 18, 18, 5, 'cap').box(-6, -6, -13, 12, 12, 4, 'cap').box(-7, -7, -5.4, 14, 14, 1, 'gill')
    limb(r, 'arm', 1.5, 9, 6, 'hide'); limb(r, 'forearm', 1.45, 5, 4, 'hide').part('fa_moss', (0, 0, -4), (0, 0, 0)).box(-3, 1, -9, 6, 2, 9, 'moss'); limb(r, 'thigh', 1.3, 12, 7, 'hide'); limb(r, 'shin', 1.35, 6, 4, 'hide'); limb(r, 'hock', .95, 4, 4, 'hide')
    for nm, h in (('hoof', 7), ('hind_hoof', 3)): q = r.part(nm); q.box(-3, -4, -5, 6, 4, 8, 'hornwood').box(-2, -h - 1, -2, 4, h, 4, 'hide'); q.part(nm + '_c', (0, -4, 3), (-30, 0, 0)).box(-1, -1, 0, 2, 2, 4, 'hornwood')
    r.part('tail').box(-3, -2, -7, 6, 4, 9, 'hide').box(-3, 1, -8, 6, 3, 9, 'chalk'); r.part('tail_tip').box(-2, -1.5, -8, 4, 4, 9, 'chalk')
    # what it leaves behind
    q = r.part('charm'); q.box(-3, -3, -8, 6, 6, 10, 'chalk').box(-12, -12, -14, 24, 24, 7, 'cap').box(-8, -8, -18, 16, 16, 5, 'cap').box(-10, -10, -7.4, 20, 20, 1, 'gill').box(-3, -7, -18.8, 4, 4, 2, 'chalk').box(3, 2, -18.8, 3, 3, 2, 'chalk')
    return m



def halflife():
    m = Model('halflife', (512, 256)); r = m.root
    q = r.part('chest'); q.box(-11, -7, -11, 22, 13, 24, 'slime').part('ch_o', (0, -1, 0), (0, 0, 45)).box(-8, -8, -10, 16, 16, 22, 'slime'); q.box(-8, 5.2, -9, 16, 1, 20, 'toxic').box(-11.4, -4, -8, 1, 5, 9, 'toxic').box(10.4, -2, -2, 1, 5, 11, 'toxic').box(-7, -7.4, -8, 6, 1, 7, 'toxic').box(2, -7.4, 0, 5, 1, 9, 'toxic')
    q = r.part('hips'); q.box(-10, -6.5, -12, 20, 12, 23, 'slime').part('hp_o', (0, -1, 0), (0, 0, 45)).box(-7.5, -7.5, -10, 15, 15, 20, 'slime'); q.box(-7, 4.8, -9, 14, 1, 18, 'toxic').box(-10.4, -3, 0, 1, 5, 9, 'toxic').box(9.4, -4, -8, 1, 5, 9, 'toxic').box(1, -6.9, -9, 6, 1, 6, 'toxic').box(-7, -6.9, 1, 5, 1, 8, 'toxic')
    q = r.part('spine'); q.box(-10, -6.5, -4.5, 20, 12, 9, 'slime').part('sp_o', (0, -1, 0), (0, 0, 45)).box(-7.6, -7.6, -4.4, 15, 15, 9, 'slime'); q.box(-7, 4.8, -4, 14, 1, 8, 'toxic').box(-10.4, -3, -3, 1, 4, 5, 'toxic').box(9.4, -4, -1, 1, 5, 4, 'toxic')
    q = r.part('neck'); q.box(-9, -5.5, -11, 18, 10, 13, 'slime')
    # a wide flat head, all mouth, eyes on top
    q = r.part('head'); q.box(-11, -5, -10, 22, 7, 17, 'slime').box(-9, -4.4, -15, 18, 6, 6, 'slime'); q.box(-9, -5.4, -2, 5, 1, 8, 'toxic').box(4, -5.4, 0, 5, 1, 6, 'toxic').box(-3, -5.4, -12, 5, 1, 5, 'toxic'); q.part('hd_nose', (0, 0, -9), (0, 45, 0)).box(-7, -4.8, -7, 14, 6, 14, 'slime'); q.box(-8, 1.6, -13, 16, 1, 2, 'ivory')
    for s, n in SIDES: q.part(f'hd_eye{n}', (s*7, -5, -5), (0, s*20, s*14)).box(-2.5, -3, -3, 5, 5, 6, 'slime').box(-3 if s < 0 else -1, -2.2, -2, 4, 3, 4, 'toxic').box(-3.3 if s < 0 else 1.7, -1.4, -1, 2, 2, 2, 'dark')
    q = r.part('jaw'); q.box(-10, -1, -19, 20, 4, 21, 'slime').box(-8, -1.7, -18, 16, 1, 17, 'toxic').part('jw_o', (0, 0, -17), (0, 45, 0)).box(-7, -.6, -7, 14, 3, 14, 'slime')
    r.part('frond').box(-1, -1, -15, 2, 2, 16, 'slime').box(-4, -.4, -15, 8, 1, 11, 'toxic').box(-2.5, -.6, -19, 5, 1, 5, 'toxic')
    q = r.part('gland'); q.part('gl_o', rot=(0, 45, 0)).box(-3, -3, -3, 6, 5, 6, 'toxic'); q.box(-2.5, -4.6, -2.5, 5, 6, 5, 'toxic')
    r.part('tongue').box(-1.5, -1, -16, 3, 2, 17, 'gill'); q = r.part('tongue_tip'); q.box(-1.5, -1, -16, 3, 2, 17, 'gill').box(-3.5, -2, -19, 7, 4, 6, 'gill')
    limb(r, 'arm', .75, 7, 6, 'slime'); limb(r, 'forearm', .72, 6, 5, 'slime'); limb(r, 'thigh', .8, 8, 7, 'slime'); limb(r, 'shin', .75, 6, 5, 'slime')
    for nm in ('hoof', 'hind_hoof'):
        q = r.part(nm); q.box(-3, -3.5, -3, 6, 4, 6, 'slime')
        for i in range(4): q.part(f'{nm}_{i}', ((i - 1.5)*1.5, -1.6, -2), (0, (i - 1.5)*-26, 0)).box(-1, -.5, -8, 2, 2, 8, 'slime').box(-1.5, -.7, -10, 3, 2, 3, 'toxic')
    q = r.part('tail'); q.box(-5, -5.5, -9, 10, 10, 10, 'slime').box(-5.4, -3, -7, 1, 5, 5, 'toxic').box(4.4, -2, -5, 1, 4, 5, 'toxic').box(-1, -10, -9, 2, 5, 10, 'toxic').box(-1, 4, -9, 2, 3, 10, 'toxic'); q = r.part('tail_tip'); q.box(-3, -5, -12, 6, 9, 13, 'slime').box(-1, -9, -15, 2, 15, 15, 'toxic')
    q = r.part('charm'); q.part('cm_a', rot=(0, 45, 0)).box(-4, -5, -4, 8, 9, 8, 'toxic'); q.box(-3.5, -7, -3.5, 7, 13, 7, 'toxic').box(-7, 3, -5, 14, 4, 10, 'slime').box(-5, 6, -7, 10, 3, 14, 'slime')
    return m



def meridian():
    """Black glass under mirror plates, with a sundial on its back."""
    m = Model('meridian', (512, 256)); r = m.root; D, P, S = 'obsidian', 'plating', 'sun'
    q = r.part('thorax'); q.box(-6, -5, -37, 12, 10, 40, D).part('tx_o', rot=(0, 0, 45)).box(-5.4, -5.4, -35, 11, 11, 37, D); q.box(-2, 5, -34, 4, 1, 30, S)
    q = r.part('plate_thorax')
    for i in range(4): q.part(f'pt_{i}', (0, -5.2, -5 - i*9), (-12, 0, 0)).box(-7 + i*.4, -2, -9, 14 - i, 2, 10, P)
    for s, n in SIDES: q.part(f'pt_s{n}', (s*6.4, -1, -18), (0, s*5, s*-8)).box(-1, -4, -16, 2, 9, 30, P)
    q = r.part('ring'); eight(q, 'rg', 11, -13, 14, D); q.box(-6, 8, -11, 12, 1, 9, S); q = r.part('ring_tip'); eight(q, 'rt', 9, -11, 12, D); q.part('rt_t', (0, 0, -10), (0, 45, 0)).box(-4, -4, -4, 8, 8, 8, D); q.box(-1.5, -1.5, -20, 3, 3, 10, S)
    q = r.part('plate_ring'); q.box(-11, -11, -13, 22, 3, 12, P)
    for s, n in SIDES: q.part(f'pr_{n}', (s*9.5, -9, -7), (0, 0, s*32)).box(-2 if s > 0 else -12, -1.4, -6, 14, 3, 12, P).part(f'pr_b{n}', (s*11, 0, 0), (0, 0, s*42)).box(-1 if s > 0 else -8, -1.4, -6, 9, 3, 12, P)
    q = r.part('plate_tip'); q.box(-8, -9, -11, 16, 3, 11, P).part('pq_t', (0, -7, -10), (24, 0, 0)).box(-5, -1, -9, 10, 2, 10, P)
    for s, n in SIDES: q.part(f'pq_{n}', (s*7.5, -7, -5), (0, 0, s*38)).box(-2 if s > 0 else -9, -1.2, -5, 11, 2, 10, P)
    r.part('neck').box(-2.5, -2.5, -9, 5, 5, 11, D)
    # a wide triangle of a head, two lenses for eyes
    q = r.part('head'); q.box(-4, -4, -5, 8, 9, 9, D).part('hd_chin', (0, 4, -2), (0, 0, 45)).box(-3.4, -3.4, -3, 7, 7, 6, D); q.box(-3, -5.6, -4, 6, 2, 7, P).part('hd_brow', (0, -4, -5), (30, 0, 0)).box(-2, -3, -1, 4, 5, 2, P)
    for s, n in SIDES: q.part(f'hd_eye{n}', (s*6, -2.5, -1), (0, s*-16, s*28)).box(-3.5, -4, -4.5, 7, 7, 8, S).box(-4 if s > 0 else -4, -4.8, -4, 8, 1, 8, P)
    r.part('mandible').box(-1, -1, -5, 2, 2, 6, P).part('md_t', (0, 0, -5), (20, 0, 0)).box(-.6, -.6, -3, 1, 1, 4, S); r.part('feeler').box(-.5, -.5, -22, 1, 1, 23, P)
    limb(r, 'femur', 1.75, 5, 4, D).box(-3, -3.4, -20, 6, 2, 15, P)
    q = r.part('tibia'); q.box(-1.5, -1.5, -36, 3, 3, 37, D).box(-2, -2.6, -16, 4, 2, 14, P).box(-1, -1, -40, 2, 2, 6, P)
    for i in range(3): q.part(f'tb_{i}', (0, -1.5, -10 - i*8), (-50, 0, 0)).box(-.5, -4, -.5, 1, 4, 1, P)
    q = limb(r, 'arm', 1.5, 7, 5, D); q.box(-4, -4.6, -20, 8, 2, 16, P).part('ar_s', (0, 0, -2), (0, 45, 0)).box(-4, -5, -4, 8, 9, 8, P)
    q = r.part('scythe'); q.box(-2, -3, -26, 4, 6, 28, D).box(-2.6, -4.4, -24, 5, 2, 23, P).box(-.6, 3, -25, 1, 4, 23, P)
    q.part('sy_a', (0, 0, -25), (-24, 0, 0)).box(-1.5, -2.5, -14, 3, 6, 15, P).box(-.5, 3, -13, 1, 3, 13, S).part('sy_b', (0, 0, -13), (-28, 0, 0)).box(-1, -2, -12, 2, 5, 13, P).box(-.5, 2.4, -11, 1, 2, 11, S).part('sy_c', (0, 0, -11), (-24, 0, 0)).box(-.6, -1.4, -9, 1, 3, 10, P)
    for i in range(5): q.part(f'sy_t{i}', (0, 6, -4 - i*4.4), (-18, 0, 0)).box(-.5, -1, -.8, 1, 4, 2, S)
    q = r.part('disc'); q.box(-6, -6, -1.6, 12, 12, 3, S).part('dc_o', rot=(0, 0, 45)).box(-6, -6, -1.4, 12, 12, 3, S); q.box(-2, -2, -3, 4, 4, 5, P)
    q = r.part('disc_ring')
    for i in range(8): q.part(f'dr_{i}', rot=(0, 0, i*45)).box(-6.4, -15, -1, 13, 4, 2, P).box(-1, -12, -1.4, 2, 7, 1, P)
    r.part('hand_long').box(-1.2, -.6, -14, 2, 1, 15, S).part('hl_t', (0, 0, -13), (0, 45, 0)).box(-2, -.8, -2, 4, 2, 4, S); r.part('hand_short').box(-1, -.6, -8, 2, 1, 9, P)
    return m



def ferrox_azur():
    m = Model('ferrox_azur', (512, 256)); r = m.root; H, W = 'ferro', 'filing'
    q = r.part('chest'); eight(q, 'ch', 9.5, -10, 19, W, 1.1); q.part('ch_mane', (0, -1, -7), (-10, 0, 0)).box(-9, -9, -4, 18, 19, 8, W); q.box(-5, -13, -8, 10, 3, 16, 'gunmetal')
    for s, n in SIDES: q.part(f'ch_pl{n}', (s*8.4, -1, -3), (0, s*8, s*-6)).box(-1, -6, -7, 2, 12, 13, H)
    q = r.part('hips'); eight(q, 'hp', 8.5, -9, 17, W, 1.05); q.box(-4, -11, -7, 8, 3, 13, 'gunmetal')
    for s, n in SIDES: q.part(f'hp_pl{n}', (s*7.6, 0, 0), (0, s*-6, s*-6)).box(-1, -5, -6, 2, 11, 12, H)
    q = r.part('spine'); q.box(-7, -7, -5, 14, 14, 10, W).part('sp_o', rot=(0, 0, 45)).box(-6.4, -6.4, -4.6, 13, 13, 9, W); q.box(-3, -10, -4, 6, 3, 8, 'gunmetal')
    q = r.part('neck'); q.box(-5.5, -6, -8, 11, 13, 10, W).part('nk_o', rot=(0, 0, 45)).box(-5.4, -5.4, -7, 11, 11, 8, W)
    q = r.part('head'); q.box(-4, -4, -7, 8, 9, 11, H).part('hd_nose', (0, .5, -6), (14, 0, 0)).box(-3, -3.2, -7, 6, 6, 8, H).box(-2.5, -3.6, -8, 5, 3, 2, 'gunmetal'); q.part('hd_brow', (0, -4, -4), (32, 0, 0)).box(-4.5, -2, -4, 9, 3, 8, 'gunmetal')
    for s, n in SIDES: q.box(3.2 if s > 0 else -5.2, -2.4, -5.4, 2, 2, 3, 'poleN')
    r.part('jaw').box(-2.4, -.5, -11, 5, 3, 12, H).part('jw_b', (0, 2, -8), (14, 0, 0)).box(-1.5, 0, -2, 3, 5, 4, W)
    r.part('ear').box(-1.5, -.5, -7, 3, 1, 8, H)
    # a horn: seven lengths round a curl, like half a horseshoe, the end of it bare pole
    for s, n in SIDES:
        q = r.part(f'horn_{n}'); q = q.part(f'hr_0{n}', (0, 0, 0), (-34, 0, s*74))
        for i in range(7):
            w = [8, 8, 7.4, 7, 6.4, 6, 5][i]; L = [7, 7, 7, 6, 6, 6, 5][i]; q.box(-w/2, -L, -w/2, round(w), L + 1, round(w), 'poleN' if i > 4 else 'iron')
            if i < 5: q.box(-w/2 - .5, -L + 1, -w/2 - .5, round(w) + 1, 2, round(w) + 1, 'gunmetal')
            if i < 6: q = q.part(f'hr_{i+1}{n}', (0, -L + .5, 0), (43 if i else 30, 0, s*[-16, -14, -8, 4, 10, 12][i]))
    r.part('bristle').box(-1, -1, -8, 2, 2, 9, 'gunmetal').box(-.5, -.5, -11, 1, 1, 4, 'iron')
    limb(r, 'arm', 1.05, 8, 5, W); limb(r, 'forearm', 1.0, 5, 4, H).box(-3, -3.4, -9, 6, 3, 8, 'gunmetal'); limb(r, 'thigh', 1.0, 10, 6, W); limb(r, 'shin', .95, 6, 4, H); limb(r, 'hock', .62, 4, 4, H)
    for nm, h in (('hoof', 5), ('hind_hoof', 2)): q = r.part(nm); q.box(-3, -4, -4, 6, 4, 7, 'gunmetal').box(-3.4, -1.6, -4.4, 7, 2, 8, 'poleN'); q.box(-2, -h - 1, -2, 4, h, 4, H)
    r.part('tail').box(-2, -2, -5, 4, 4, 6, W); r.part('tail_tip').box(-2.5, -2, -5, 5, 5, 6, W)
    q = r.part('charm'); q.box(-9, -10, -2, 5, 12, 5, 'iron').box(4, -10, -2, 5, 12, 5, 'iron').part('cm_a', (0, 2, .5), (0, 0, 45)).box(-6, -6, -2.5, 12, 12, 5, 'gunmetal'); q.box(-9, -16, -2, 5, 6, 5, 'poleN').box(4, -16, -2, 5, 6, 5, 'poleS')
    return m



def kilnback():
    """A slug in slag, and on its back a furnace grown in a coil."""
    m = Model('kilnback', (512, 512)); r = m.root; F, B = 'slug', 'basalt'
    q = r.part('foot'); q.box(-15, -4, -8, 30, 7, 16, F).box(-18, 1, -8, 36, 3, 16, F).box(-10, -7, -8, 20, 5, 16, F)
    for i, x in enumerate((-12, -5, 3, 10)): q.box(x, -5.4 - (2.6 if abs(x + 1) < 8 else 0), -5 + i*3 % 7, 4, 2, 4, B)
    q = r.part('foot_tip'); q.box(-13, -3, -8, 26, 6, 16, F).part('ft_t', (0, 0, 7), (0, 45, 0)).box(-7, -2, -7, 14, 5, 14, F)
    r.part('scar').box(-9, -1, -7, 18, 2, 14, 'forge').box(-6, -2, -6, 12, 2, 12, 'forge')
    q = r.part('nape'); q.box(-7, -7, -8, 14, 13, 9, F).part('np_o', rot=(0, 0, 45)).box(-6.4, -6.4, -7.6, 13, 13, 8, F); q.box(-4, -9, -7, 8, 3, 6, B)
    q = r.part('head'); q.box(-7, -5, -7, 14, 9, 13, F).part('hd_o', (0, 0, -6), (0, 45, 0)).box(-5, -4.6, -5, 10, 8, 10, F); q.box(-5, -7, -5, 10, 3, 9, B).box(-4, 1, -12.4, 8, 2, 2, 'forge')
    q = r.part('jaw'); q.box(-6, -.6, -13, 12, 4, 14, F).box(-4, -1.2, -12, 8, 1, 11, 'forge')
    for i in range(4): q.box(-5 + i*3, -2, -13.4, 1, 2, 1, B)
    r.part('stalk').box(-1.5, -1.5, -16, 3, 3, 17, F); q = r.part('eye'); q.box(-2.5, -2.5, -2.5, 5, 5, 5, F).box(-1.6, -1.6, -3.4, 3, 3, 2, 'forge'); r.part('feeler').box(-1, -1, -11, 2, 2, 12, F)
    # the shell: whorls, each smaller and further round, like a ram's horn seen from both sides
    q = r.part('shell'); eight(q, 'sh', 27, -22, 44, B, 1.0); q.part('sh_band', rot=(0, 0, 22)).box(-22, -22, -13, 44, 44, 5, 'gunmetal').part('sh_band2', rot=(0, 0, 45)).box(-22, -22, 0, 44, 44, 5, 'gunmetal'); q.part('sh_band3', (0, 0, 13), (0, 0, 10)).box(-21, -21, 0, 42, 42, 5, 'gunmetal')
    q.part('sh_front', (0, 4, -21), (10, 0, 0)).box(-15, -16, -7, 30, 32, 9, B).part('sh_lip', (0, 4, -6), (0, 0, 0)).box(-12, -12, -3, 24, 24, 4, 'gunmetal')
    q.part('sh_back', (0, 0, 20), (0, 0, 45)).box(-13, -13, 0, 26, 26, 8, B)
    for s, n in SIDES:
        a = q.part(f'sh_w1{n}', (s*20, -2, 0), (s*0, 0, 0)); a.part(f'sh_w1a{n}', rot=(20, 0, 0)).box(-5, -15, -15, 10, 30, 30, B); a.part(f'sh_w1b{n}', rot=(65, 0, 0)).box(-4.6, -15, -15, 9, 30, 30, B)
        b = q.part(f'sh_w2{n}', (s*25.5, -4, -2), (40, 0, 0)); b.box(-3, -9, -9, 6, 18, 18, 'gunmetal').part(f'sh_w2b{n}', rot=(45, 0, 0)).box(-3, -9, -9, 6, 18, 18, B); q.part(f'sh_c{n}', (s*28, -6, -4), (22, 0, 0)).box(-1.5, -4, -4, 3, 8, 8, 'forge').part(f'sh_c2{n}', rot=(45, 0, 0)).box(-1.4, -4, -4, 3, 8, 8, 'forge')
        for k in range(9): t = k*34 + 200; R = 17.5 - k*.95; q.part(f'sh_g{n}{k}', (s*24.6, -2 - R*math.cos(math.radians(t)), R*math.sin(math.radians(t))), (-t, 0, 0)).box(-1, -1, -5, 2, 2, 10, 'forge')
    q = r.part('spire'); q.part('sr_a', (0, -22, 4), (-14, 0, 0)).box(-9, -10, -9, 18, 14, 18, B).part('sr_b', (0, -9, 0), (-6, 45, 0)).box(-7, -10, -7, 14, 12, 14, B).box(-8, -12, -8, 16, 3, 16, 'gunmetal').box(-5, -12.6, -5, 10, 2, 10, 'forge')
    for i, (x, z, a) in enumerate(((-13, -8, 24), (12, -10, -22), (-11, 14, 20), (13, 12, -24))): q.part(f'sr_s{i}', (x, -22, z), (0, 0, -a)).box(-2.5, -7, -2.5, 5, 9, 5, B)
    for nm, core in (('vent_hot', 'forge'), ('vent_cold', 'dark')):
        q = r.part(nm); q.box(-8, -8, -4, 16, 16, 8, 'gunmetal').part(nm + '_o', rot=(0, 0, 45)).box(-7.6, -7.6, -3, 15, 15, 7, 'gunmetal'); q.box(-5, -5, -5.4, 10, 10, 3, core).box(-6, -1, -6, 12, 2, 2, B).box(-1, -6, -6, 2, 12, 2, B)
    q = r.part('heart'); q.box(-9, -9, -9, 18, 18, 18, 'forge').part('ht_o', rot=(45, 0, 45)).box(-9, -9, -9, 18, 18, 18, 'forge')
    for i in range(4): q.part(f'ht_{i}', rot=(0, i*90 + 20, 0)).part(f'ht_c{i}', (0, 6, -10), (-26, 0, 0)).box(-5, -9, -2, 10, 14, 3, B)
    q = r.part('charm'); q.box(-6, -6, -6, 12, 12, 12, 'forge').part('cm_o', rot=(20, 45, 20)).box(-5.6, -5.6, -5.6, 11, 11, 11, B); q.box(-7, 2, -7, 14, 5, 14, B).box(-7, -8, -2, 5, 6, 5, B).box(3, -8, 1, 4, 5, 4, B)
    return m



def tuskfall():
    """A mammoth, and the glacier it has been carrying since before there were people to be frozen into it."""
    m = Model('tuskfall', (1024, 512)); r = m.root; W = 'wool'
    q = r.part('chest'); eight(q, 'ch', 22, -20, 38, W, 1.12); q.part('ch_hump', (0, -17, -3), (0, 0, 45)).box(-13, -13, -14, 26, 26, 28, W); q.part('ch_breast', (0, 12, -13), (22, 0, 0)).box(-12, -9, -9, 24, 22, 18, W)
    q = r.part('hips'); eight(q, 'hp', 20, -19, 36, W, 1.08); q.part('hp_top', (0, -13, 0), (0, 0, 45)).box(-10, -10, -14, 20, 20, 28, W)
    q = r.part('spine'); eight(q, 'sp', 20, -9, 18, W, 1.1); q.part('sp_top', (0, -14, 0), (0, 0, 45)).box(-10, -10, -8, 20, 20, 16, W)
    q = r.part('neck'); q.box(-13, -13, -22, 26, 28, 24, W).part('nk_o', rot=(0, 0, 45)).box(-13, -13, -20, 26, 26, 21, W)
    # a high head: brow, cheeks, small eyes, the roots of the tusks
    q = r.part('head'); q.box(-11, -10, -12, 22, 22, 24, W).part('hd_o', (0, -1, 0), (0, 0, 45)).box(-10.5, -10.5, -10, 21, 21, 20, W); q.part('hd_face', (0, 2, -11), (-14, 0, 0)).box(-7, -8, -7, 14, 18, 9, W)
    for s, n in SIDES: q.part(f'hd_root{n}', (s*7, 8, -9), (20, s*6, 0)).box(-4, -4, -8, 8, 8, 12, W); q.box(9.4 if s > 0 else -11.4, -3, -9, 2, 3, 4, 'frost').box(8.6 if s > 0 else -11.6, -5.4, -10, 3, 2, 6, W)
    q = r.part('dome'); q.part('dm_a', (0, -10, 0), (-10, 0, 0)).box(-9, -9, -9, 18, 11, 17, W).part('dm_b', (0, -8, 0), (0, 45, 0)).box(-6.5, -5, -6.5, 13, 7, 13, W); q.part('dm_fringe', (0, -8, -11), (14, 0, 0)).box(-7, -2, -3, 14, 10, 4, W)
    r.part('jaw').box(-5, -2, -13, 10, 6, 16, W).part('jw_b', (0, 3, -8), (10, 0, 0)).box(-4, 0, -4, 8, 9, 7, W)
    q = r.part('ear'); q.box(-1, -1, -13, 12, 2, 14, W).box(0, -.6, -16, 9, 1, 4, W)
    for s, n in SIDES:
        for nm, k in (('tusk', 7), ('stub', 3)):
            q = r.part(f'{nm}_{n}'); q = q.part(f'{nm}0{n}', rot=(34, s*-14, 0))
            for i in range(k):
                w = [6, 6, 5.4, 5, 4.4, 3.6, 2.6][i]; L = [12, 12, 12, 11, 10, 9, 8][i]; q.box(-w/2, -w/2, -L, round(w), round(w), L + 2, 'ivory')
                if i in (2, 4): q.box(-w/2 - .6, -w/2 - .6, -L + 2, round(w) + 1, round(w) + 1, 4, 'ice')
                if i < k - 1: q = q.part(f'{nm}{i+1}{n}', (0, 0, -L + 1), (-19 - i*1.6, s*[-9, -6, 4, 14, 18, 16][i], 0))
            if nm == 'stub': q.part(f'stub_c{n}', (0, 0, -12), (0, 45, 0)).box(-2.5, -2, -2.5, 5, 4, 5, 'ice')
    r.part('trunk').box(-4, -4, -9, 8, 8, 10, W).part('tr_o', (0, 0, -4), (0, 0, 45)).box(-4, -4, -2, 8, 8, 4, W); q = r.part('trunk_tip'); q.box(-3.5, -3.5, -9, 7, 7, 10, W).box(-1.5, -3.5, -12, 3, 3, 4, W).box(-1.5, 1.5, -11, 3, 2, 3, W)
    q = r.part('skirt'); q.box(-9, -1, -17, 18, 3, 18, W).box(-7, -1.6, -23, 5, 2, 7, W).box(0, -.8, -25, 6, 2, 9, W)
    limb(r, 'arm', 2.05, 17, 12, W); limb(r, 'forearm', 1.95, 13, 11, W); limb(r, 'thigh', 1.95, 19, 12, W); limb(r, 'shin', 1.75, 13, 10, W); limb(r, 'hock', .75, 10, 10, W)
    for nm, h in (('hoof', 9), ('hind_hoof', 3)):
        q = r.part(nm); q.box(-7, -5, -7, 14, 5, 13, W).box(-5.5, -h - 3, -5, 11, h, 10, W)
        for i in range(3): q.box(-6 + i*4.4, -3, -9, 3, 3, 3, 'ivory')
    r.part('tail').box(-3, -3, -11, 6, 6, 12, W); r.part('tail_tip').box(-2, -2, -11, 4, 4, 12, W).box(-3, -3, -16, 6, 6, 7, W)
    # the glacier, in lumps that stand up out of its back: length = height
    for i, (w, h) in enumerate(((22, 26), (17, 32), (19, 20))):
        q = r.part(f'glacier{i}'); q.box(-w/2, -w/2, -h, w, w, h + 6, 'ice').part(f'gc_a{i}', (0, 0, -h + 5), (14, 10, 38)).box(-w*.36, -w*.36, -9, round(w*.72), round(w*.72), 14, 'ice').part(f'gc_b{i}', (0, 0, -8), (8, -14, 20)).box(-w*.2, -w*.2, -8, round(w*.4), round(w*.4), 12, 'frost')
        q.part(f'gc_c{i}', (w*.42, 2, -4), (-6, 34, 16)).box(-5, -5, -12, 10, 10, 14, 'ice'); q.part(f'gc_d{i}', (-w*.4, -4, -3), (12, -40, -10)).box(-4, -4, -14, 8, 8, 16, 'ice')
        if i == 0: q.box(-4, -w/2 - .6, -20, 8, 2, 12, 'plank')     # somebody's sledge
    r.part('frostbite').box(-9, -2, -8, 18, 4, 16, 'frost')
    q = r.part('charm'); q = q.part('cm0', (-6, 7, 0), (0, 0, 0))
    q.box(-3, -8, -3, 6, 10, 6, 'ice').part('cm1', (0, -7, 0), (0, 0, 22)).box(-2.5, -8, -2.5, 5, 9, 5, 'ivory').part('cm2', (0, -7, 0), (0, 0, 24)).box(-2, -7, -2, 4, 8, 4, 'ivory').part('cm3', (0, -6, 0), (0, 0, 22)).box(-1, -6, -1, 2, 7, 2, 'ivory')
    return m



def driftback():
    """The ends of a turtle the size of an island. Drawn twice as large as it is made."""
    m = Model('driftback', (512, 512)); r = m.root; T, S = 'turtle', 'shellrock'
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
    for i in range(3): q.box(-6, -9.6, -34 + i*12, 12, 3, 9, S)
    for s, n in SIDES:
        q = r.part(f'flipper_{n}'); q.box(-6, -4, -30, 12, 8, 32, T); q.box(-5, -2.5, -74, 10, 5, 46, T)
        a = (5, 16) if s > 0 else (-16, -5)      # the blade trails behind the bone
        q.box(a[0], -2, -36, 11, 4, 34, T).box(a[0], -1.5, -60, 9, 3, 25, T).box(a[0] if s > 0 else -11, -1, -72, 6, 2, 13, T)
        for i in range(5): q.box(-4, -5.4 + i*.4, -10 - i*12, 8, 2, 9, S)
        for i in range(3): q.part(f'fl_c{n}{i}', (s*-5, 0, -40 - i*14), (0, s*36, 0)).box(-1.5, -1.5, -9, 3, 3, 10, 'ivory')
    q = r.part('tail'); q.box(-6, -5, -13, 12, 10, 15, T).part('tl_o', rot=(0, 0, 45)).box(-5.4, -5.4, -12, 11, 11, 13, T); q.part('tl_s', (0, -6, -5), (-26, 0, 0)).box(-1.5, -9, -3, 3, 11, 7, S)
    for s, n in SIDES: q.part(f'tl_s{n}', (s*5, -4, -6), (-20, 0, s*46)).box(-1, -5, -2, 2, 7, 4, S)
    q = r.part('tail_tip'); q.box(-5, -4, -16, 10, 8, 18, T).part('tt_c', (0, 0, -16), (0, 45, 0)).box(-6, -5, -6, 12, 10, 12, S)
    for i in range(4): q.part(f'tt_{i}', (0, 0, -16), (0, 0, i*90 + 45)).part(f'tt_a{i}', (0, -6, 0), (-24, 0, 0)).box(-1.5, -8, -1.5, 3, 9, 3, 'ivory')
    # the rim: each plate laps the next
    q = r.part('scute'); q.box(-24, -4, -38, 48, 7, 44, S).box(-19, -7, -30, 38, 4, 32, S).box(-13, -9, -22, 26, 3, 20, S).part('sc_e', (0, 0, -36), (14, 0, 0)).box(-20, -3, -10, 40, 6, 12, S)
    q = r.part('scute_horn'); q.box(-24, -4, -38, 48, 7, 44, S).box(-19, -7, -30, 38, 4, 32, S).part('sh_a', (0, -6, -16), (-34, 0, 0)).box(-9, -14, -8, 18, 17, 16, S).part('sh_b', (0, -13, 0), (-14, 0, 0)).box(-6, -11, -5, 12, 13, 11, S).part('sh_c', (0, -10, 0), (-14, 0, 0)).box(-3, -9, -3, 6, 11, 6, 'ivory')
    q.part('sh_e', (0, 0, -36), (14, 0, 0)).box(-20, -3, -10, 40, 6, 12, S)
    q = r.part('charm'); q.box(-9, -9, -4, 18, 18, 5, S).box(-6, -6, -7, 12, 12, 4, S).box(-3, -3, -9, 6, 6, 3, 'lantern')
    for i in range(6): q.part(f'cm_{i}', rot=(0, 0, i*60)).box(-4, -13, -2, 8, 6, 3, T)
    return m



def ribs(q, name, n, z0, dz, w, h, mat='plank'):
    """The frame of a hull, sticking out where the planks have gone."""
    for i in range(n):
        for s, k in SIDES: q.part(f'{name}{i}{k}', (s*w, h, z0 + i*dz), (0, 0, s*-16)).box(-1, -13, -1, 2, 14, 2, mat)


def wreckhermit():
    m = Model('wreckhermit', (1024, 512)); r = m.root; C, P = 'chitin', 'plank'
    q = r.part('carapace'); q.box(-20, -7, -19, 40, 12, 24, C).box(-16, -10, -16, 32, 5, 20, C).part('cp_f', (0, -2, -17), (0, 45, 0)).box(-11, -5, -11, 22, 10, 22, C); q.box(-13, 4, -17, 26, 3, 24, C); q.box(-14, -6, 4, 28, 11, 12, C)
    for i, (x, z) in enumerate(((-14, -14), (-6, -20), (6, -20), (14, -14))): q.part(f'cp_s{i}', (x, -8, z), (-24, x*1.6, 0)).box(-2, -5, -2, 4, 6, 4, C)
    for i, (x, y, z) in enumerate(((-15, -10.6, -6), (9, -11.6, -9), (2, -11.6, -2))): q.box(x, y, z, 5, 2, 5, 'chalk')      # barnacles
    q = r.part('coil'); eight(q, 'cl', 10, -12, 13, 'slug'); q = r.part('coil_tip'); eight(q, 'ct', 8, -9, 10, 'slug'); q.part('ct_h', (0, 0, -8), (0, 45, 0)).box(-4, -4, -4, 8, 8, 8, 'slug')
    q = r.part('face'); q.box(-8, -5, -6, 16, 10, 9, C).part('fc_p', (0, -4, -5), (18, 0, 0)).box(-5, -2, -7, 10, 4, 9, C)
    r.part('stalk').box(-1.5, -1.5, -12, 3, 3, 13, C).box(-3, -3, -17, 6, 6, 6, 'lantern'); r.part('feeler').box(-.5, -.5, -26, 1, 1, 27, C); r.part('palp').box(-1.5, -1.5, -8, 3, 3, 9, C).box(-1, -1, -11, 2, 2, 4, 'ivory')
    limb(r, 'femur', 1.7, 8, 6, C).part('fe_s', (0, -3, -14), (-30, 0, 0)).box(-1, -5, -1, 2, 6, 2, C); q = r.part('tibia'); q.box(-2.5, -2.5, -22, 5, 5, 23, C).box(-1.5, -1.5, -32, 3, 3, 11, 'ivory')
    q = limb(r, 'arm', 1.5, 9, 7, C); limb(r, 'wrist', 1.4, 10, 8, C).part('wr_s', (0, -5, -12), (-24, 0, 0)).box(-2, -6, -2, 4, 7, 4, C)
    # the crusher and the cutter
    q = r.part('claw_l'); q.box(-10, -8, -16, 20, 16, 20, C).part('cw_o', (0, 0, -6), (0, 0, 45)).box(-8.6, -8.6, -8, 17, 17, 15, C); q.box(1, -6, -34, 9, 12, 20, C).box(0, -4, -32, 2, 8, 16, 'ivory').part('cw_t', (5, 0, -33), (0, 28, 0)).box(-3, -4, -9, 6, 8, 11, 'ivory')
    q = r.part('finger_l'); q.box(-5, -5, -20, 8, 10, 22, C).box(2, -3, -18, 2, 6, 14, 'ivory').part('fn_t', (-1, 0, -19), (0, -30, 0)).box(-3, -3, -9, 5, 6, 11, 'ivory')
    q = r.part('claw_r'); q.box(-6, -5, -14, 12, 11, 17, C).box(-7, -4, -32, 6, 8, 19, C).box(-2, -2, -30, 2, 4, 15, 'ivory').part('cr_t', (-4, 0, -31), (0, -20, 0)).box(-2, -2, -9, 4, 5, 10, 'ivory')
    q = r.part('finger_r'); q.box(-2, -4, -18, 5, 7, 20, C).box(-3, -2, -17, 2, 4, 13, 'ivory').part('fr_t', (1, 0, -17), (0, 22, 0)).box(-2, -2, -8, 4, 4, 9, 'ivory')
    # ---- the wrecks. Each opens toward the front and down, where the crab comes out
    q = r.part('galleon')
    for s, n in SIDES:
        q.part(f'gl_s{n}', (s*17, 0, 0), (0, 0, s*-13)).box(-2, -22, -18, 4, 34, 50, P).box(-3, -24, -18, 6, 4, 50, 'wood').box(-2.8, -7, -18, 5.6, 3, 50, 'wood')
        for i in range(4): q.part(f'gl_p{n}{i}', (s*18.6, -11, -10 + i*11), (0, 0, s*-13)).box(-3, -3.5, -3.5, 5, 7, 7, 'dark').part(f'gl_c{n}{i}', (0, 0, 0), (0, s*-90, 0)).box(-2.5, -2.5, -11, 5, 5, 14, 'iron').box(-3, -3, -12, 6, 6, 3, 'iron')
    q.box(-15, 9, -10, 30, 4, 40, P).part('gl_k', (0, 12, 10), (0, 0, 45)).box(-7, -7, -18, 14, 14, 40, P)
    q.box(-15, -13, -6, 30, 3, 38, P).box(-16, -22, 28, 32, 34, 4, P).box(-13, -30, 28, 26, 9, 4, 'wood')
    for i, x in enumerate((-8, 0, 8)): q.box(x - 2.5, -17, 31.4, 5, 7, 1, 'lantern')
    ribs(q, 'gl_r', 3, -26, 5, 15, 4, 'wood')
    q = r.part('galleon_rig'); q.part('gr_m', (0, -12, 6), (-7, 0, 9)).box(-3, -46, -3, 6, 48, 6, 'wood').part('gr_y', (0, -36, 0), (0, 0, -12)).box(-24, -1.5, -1.5, 48, 3, 3, 'wood').box(-21, 1, -.5, 17, 20, 1, 'sail').box(-1, 1, -.5, 14, 13, 1, 'sail').box(15, 1, -.5, 6, 24, 1, 'sail')
    q.part('gr_s', (0, -20, 30), (-22, 0, 0)).box(-3, -5, -3, 6, 7, 6, 'iron').box(-2, -4, 2.6, 4, 5, 1, 'lantern'); q.part('gr_b', (10, -14, 24), (0, 24, 0)).box(-4, -8, -4, 8, 8, 8, 'wood'); q.part('gr_b2', (-9, -14, 20), (0, -14, 0)).box(-3.5, -7, -3.5, 7, 7, 7, 'wood')
    q = r.part('whaler')
    for s, n in SIDES: q.part(f'wh_s{n}', (s*14, 0, 0), (0, 0, s*-24)).box(-2, -15, -20, 4, 27, 54, 'sail').box(-3, -17, -20, 6, 4, 54, P).box(-2.6, 4, -20, 5, 3, 54, P)
    q.box(-11, 8, -14, 22, 4, 44, P).box(-12, -9, -8, 24, 3, 40, P); q.part('wh_st', (0, 0, 33), (24, 0, 0)).box(-13, -19, -2, 26, 30, 5, 'sail'); q.part('wh_k', (0, 11, 6), (0, 0, 45)).box(-5, -5, -22, 10, 10, 48, P)
    ribs(q, 'wh_r', 3, -28, 5, 13, 3, P)
    for i in range(3): q.box(-9, -11, 0 + i*9, 18, 2, 3, 'wood')
    q = r.part('whaler_rig'); q.box(-3, -21, -20, 6, 13, 6, 'iron').part('wr_g', (0, -23, -17), (6, 0, 0)).box(-3, -3, -10, 6, 6, 20, 'iron').box(-1, -1, -22, 2, 2, 14, 'wood').box(-2.5, -.5, -25, 5, 1, 4, 'iron')
    q.part('wr_w', (0, -13, 8), (0, 0, 90)).box(-6, -8, -6, 12, 16, 12, 'wood').box(-5, -10, -5, 10, 2, 10, 'iron').box(-5, 8, -5, 10, 2, 10, 'iron'); q.part('wr_t', (0, -9, 24), (-9, 0, 0)).box(-7, -16, -5, 14, 17, 10, 'iron').box(-5, -18, -3, 10, 3, 6, 'forge')      # the try-pots, still hot
    q = r.part('lightship')
    for s, n in SIDES: q.part(f'ls_s{n}', (s*15, 0, 0), (0, 0, s*-10)).box(-2, -18, -18, 4, 30, 50, 'ferro').box(-3, -20, -18, 6, 3, 50, 'iron').box(-2.7, -5, -18, 5, 7, 50, 'chalk')
    q.box(-13, 9, -10, 26, 4, 40, 'ferro').box(-13, -10, -6, 26, 3, 36, 'iron').box(-14, -19, 28, 28, 31, 4, 'ferro').part('ls_k', (0, 12, 8), (0, 0, 45)).box(-6, -6, -18, 12, 12, 40, 'ferro')
    ribs(q, 'ls_r', 3, -26, 5, 14, 4, 'iron')
    q = r.part('lightship_rig'); q.box(-7, -28, 3, 14, 19, 14, 'chalk').box(-8, -30, 2, 16, 3, 16, 'iron').part('lr_t', (0, -30, 10)).box(-5, -10, -5, 10, 11, 10, 'ferro').box(-8, -12, -8, 16, 2, 16, 'iron').box(-5, -23, -5, 10, 11, 10, 'lantern').box(-7, -26, -7, 14, 3, 14, 'iron').part('lr_c', (0, -26, 0), (0, 45, 0)).box(-4, -5, -4, 8, 5, 8, 'ferro')
    for i, (x, z) in enumerate(((-6, 4), (5, 4), (-6, 15), (5, 15))): q.box(x, -53, z, 1, 12, 1, 'iron')
    q.part('lr_h', (-9, -13, -2), (0, -20, 0)).box(-3, -3, -9, 6, 6, 12, 'brass').box(-5, -5, -12, 10, 10, 3, 'brass')
    r.part('link').box(-1.5, -.5, -5, 3, 1, 6, 'iron').box(-.5, -1.5, -8, 1, 3, 6, 'iron')
    q = r.part('anchor'); q.box(-2, -2, -16, 4, 4, 30, 'iron').box(-9, -2, 8, 18, 4, 3, 'wood'); q.part('an_ring', (0, 0, 15), (0, 45, 0)).box(-3, -1, -3, 6, 2, 6, 'iron')
    for s, n in SIDES: q.part(f'an_{n}', (s*1, 0, -15), (0, s*48, 0)).box(-1.5, -2, -2, 3, 4, 17, 'iron').box(-4, -2.5, 11, 8, 5, 5, 'iron')
    q = r.part('charm'); q.box(-3, -3, -12, 6, 6, 18, 'iron').box(-4, -4, -14, 8, 8, 4, 'iron').box(-3.6, -3.6, 0, 7, 7, 3, 'iron').box(-1, -1, 6, 2, 2, 3, 'iron')
    for s, n in SIDES: q.box(3 if s > 0 else -5, 0, -6, 2, 7, 10, 'wood').part(f'gn_{n}', (s*5, 6, 2), (0, 0, 0)).box(-1, -3, -3, 2, 6, 6, 'wood').part(f'gn2_{n}', (0, 0, 0), (45, 0, 0)).box(-1, -3, -3, 2, 6, 6, 'wood')
    return m


ALL = {things: 'ThingsGeometry', frost_spike: 'FrostSpikeGeometry', hoodoo_strider: 'HoodooStriderGeometry', selenmoth: 'SelenmothGeometry', vesper: 'VesperGeometry', gustwright: 'GustwrightGeometry', perigee: 'PerigeeGeometry', sporestag: 'SporestagGeometry', halflife: 'HalflifeGeometry', meridian: 'MeridianGeometry', ferrox_azur: 'FerroxAzurGeometry', kilnback: 'KilnbackGeometry', tuskfall: 'TuskfallGeometry', driftback: 'DriftbackGeometry', wreckhermit: 'WreckhermitGeometry'}
DARK = (selenmoth,)      # these also come in the dark
SKINS = {ferrox_azur: {'_azur': {'ferro': 'azur', 'poleN': 'poleS'}}}      # and these in other materials

# the piece of each that makes its trophy's picture: which piece, how it is turned, how large, its middle, and a turn in the picture
CHARMS = {'wreckhermit': (58, 22, .58, (0, 1, -3), 0), 'driftback': (24, -62, .62, (0, 0, -4), 0), 'kilnback': (35, 24, .8, (0, 0, 0), 0), 'ferrox_azur': (0, 4, .66, (0, -6, 0), 0), 'halflife': (35, 24, .82, (0, 0, 0), 0), 'sporestag': (30, -62, .5, (0, 0, -9), 0)}
