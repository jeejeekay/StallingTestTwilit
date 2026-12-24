# The Radamander as it was until 0.13.0: black with bright patches, six stiff fronds and a row of glands (see tools/bestiary.py).
def radamander():
    """The Radamander: a broad, wet, black salamander with a coat of bright patches, a fan of gills and a keel of a tail."""
    m = Model('radamander', (512, 256)); r = m.root; S, T, P = 'slime', 'toxic', 'patched'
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
