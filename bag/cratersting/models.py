# out of tools/make_models.py; needs modelkit
def shard(part, name, at, rot, w, h, mat='star'):
    """A crystal standing on a surface: a square prism turned 45 degrees with a smaller one for its point."""
    q = part.part(name, at, rot).part(name + '_p', rot=(0, 45, 0)); q.box(-w/2, -h, -w/2, w, h + 1, w, mat)
    t = max(1, w - 2); q.box(-t/2, -h - t, -t/2, t, t, t, mat)


def cratersting(kind='b'):
    """Loose pieces, each built round its own joint: -z runs along the bone, -y is its back. The game places them (Pieces).
    a: the shape of 0.7.0 with its joints, rims and growths back. b: a geode, split along the back, crystal inside. c: rock grown over in cut diamond plates."""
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



# the trophy, out of tools/make_art.py
    item('lodestar_sting', ['..............6.', '.............65.', '............643.', '...........542..', '..5.......543...', '..64.....klj4...', '...53..ddkmk....', '....42dfedlj....', '.....dfgfedc3...', '.....cefedcb42..', '......cdedcb.53.', '.....24ccbb...4.', '....34.bba......', '...45...........', '..56............', '................'], {**K, **Z, **Q})
