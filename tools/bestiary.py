"""The loose pieces of the thirteen later bosses, and of everything they throw and plant ("things"). make_models.py builds them.

A piece is modelled with its length along -z, its back toward -y and x to its left; the body's own maths puts it into the world."""
from modelkit import Model
SIDES = ((1, 'l'), (-1, 'r'))


def eight(part, name, r, z, d, mat, sq=1.0):
    """An eight-sided barrel lying along z."""
    w = round(r * 1.53); h = round(w * sq)
    part.box(-w/2, -h/2, z, w, h, d, mat).part(name, rot=(0, 0, 45)).box(-w/2, -w/2, z + .15, w, w, d, mat)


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
    q = r.part('iceblock'); q.box(-13, -13, -38, 26, 26, 38, 'ice').part('ib_o', (0, 0, -30), (12, 0, 24)).box(-9, -9, -14, 18, 18, 16, 'ice')
    q = r.part('stilt')
    for i, (w, mat) in enumerate(((22, 'strata'), (19, 'cream'), (21, 'strata'), (17, 'strata'))): q.part(f'st_{i}', (0, 0, -i*9), (0, 0, i*31)).box(-w/2, -w/2, -9, w, w, 9, mat)
    q = r.part('cocoon'); q.box(-8, -8, -26, 16, 16, 24, 'chalk').part('co_o', (0, 0, -14), (0, 0, 45)).box(-8, -8, -14, 16, 16, 27, 'chalk'); q.box(-3, -9, -18, 6, 1, 8, 'moonlit')
    q = r.part('satellite'); q.box(-9, -9, -11, 18, 18, 22, 'foil').box(-4, -4, -16, 8, 8, 5, 'hull').box(-2, -2, 11, 4, 4, 3, 'signal')
    for s, n in SIDES: q.part(f'sa_{n}', (s*9, 0, 0)).box(0 if s > 0 else -26, -7, -1, 26, 14, 1, 'cell')
    q = r.part('lodestone'); q.box(-12, -12, -10, 24, 24, 10, 'basalt').box(-9, -9, -40, 18, 18, 30, 'iron').part('lo_o', (0, 0, -42), (0, 0, 45)).box(-8, -8, -4, 16, 16, 8, 'iron')
    q = r.part('vent'); q.box(-12, -12, -6, 24, 24, 6, 'iron').box(-8, -8, -8, 16, 16, 3, 'frost')
    r.part('vent_lid').box(-9, -9, -2, 18, 18, 3, 'iron')
    # ---- frozen inside the ice
    r.part('frozen1').box(-5, -6, -3, 10, 14, 6, 'frost').box(-4, -14, -4, 8, 8, 8, 'chalk')
    r.part('frozen2').box(-6, -4, -9, 12, 12, 18, 'wool').box(-4, -8, -14, 8, 9, 7, 'wool')
    r.part('frozen3').box(-5, -6, -3, 10, 14, 6, 'plank').box(-4, -14, -4, 8, 8, 8, 'sand')
    # ---- small fry
    q = r.part('crablet'); q.box(-5, -7, -4, 10, 5, 8, 'chitin').box(-3, -9, -4, 2, 3, 2, 'dark').box(1, -9, -4, 2, 3, 2, 'dark').box(-8, -6, -8, 4, 4, 5, 'chitin').box(4, -6, -8, 4, 4, 5, 'chitin'); r.part('crablet_limb').box(-.5, -.5, -5, 1, 1, 6, 'chitin')
    r.part('mothling').box(-2, -2, -4, 4, 4, 9, 'chalk').box(-2, -2, -6, 4, 3, 2, 'moonlit'); r.part('mothling_limb').box(-4, -.5, -9, 9, 1, 9, 'dustwing')
    r.part('dustlet').box(-3, -11, -3, 6, 6, 6, 'storm').box(-4, -5, -4, 8, 5, 8, 'straw'); r.part('dustlet_limb').box(-1, -1, -6, 2, 2, 6, 'straw')
    q = r.part('batling'); q.box(-3, -3, -4, 6, 6, 8, 'velvet').box(-2, -2, -5, 4, 2, 1, 'blood').box(-4, -7, -3, 3, 5, 1, 'membrane').box(1, -7, -3, 3, 5, 1, 'membrane'); r.part('batling_limb').box(-4, -.5, -12, 9, 1, 12, 'membrane')
    q = r.part('sporeling'); q.box(-3, -9, -3, 6, 7, 6, 'chalk').box(-6, -14, -6, 12, 5, 12, 'cap').box(-2, -7, -3.5, 1, 2, 1, 'dark').box(1, -7, -3.5, 1, 2, 1, 'dark'); r.part('sporeling_limb').box(-1, -1, -5, 2, 2, 5, 'chalk')
    q = r.part('newt'); q.box(-3, -5, -8, 6, 4, 16, 'slime').box(-3.5, -5.5, -13, 7, 4, 6, 'slime').box(-1, -5.5, -6, 2, 1, 12, 'toxic').box(-1.5, -4, 8, 3, 3, 10, 'slime'); r.part('newt_limb').box(-1, -1, -5, 2, 2, 5, 'slime')
    q = r.part('icebound'); q.box(-5, -24, -3, 10, 13, 6, 'frost').box(-4, -32, -4, 8, 8, 8, 'chalk').box(-2.5, -29, -4.5, 2, 2, 1, 'frost').box(.5, -29, -4.5, 2, 2, 1, 'frost').box(-8, -24, -9, 3, 3, 9, 'ice').box(5, -24, -9, 3, 3, 9, 'ice'); r.part('icebound_limb').box(-2, -2, -12, 4, 4, 13, 'plank')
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


ALL = {things: 'ThingsGeometry', hoodoo_strider: 'HoodooStriderGeometry', selenmoth: 'SelenmothGeometry'}
DARK = (selenmoth,)      # these also come in the dark
