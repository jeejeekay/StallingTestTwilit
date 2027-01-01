"""The rat's hoard, three ways: boxes with their own painted faces, one pixel a unit. Writes models, pictures and a sheet."""
import json, math, random, sys, zlib
import numpy as np
from PIL import Image
hx = lambda s: tuple(int(s[i:i+2], 16) for i in (0, 2, 4)) + (255,)
WOOD = [hx(c) for c in ('3b2616', '5a3b21', '7a5230', '946840', 'ab7e50')]
NEST = [hx(c) for c in ('2a1c12', '4a3320', '6b4c2e', '8a673f', 'a88454')]
CLOTH = [hx(c) for c in ('4a3a2a', '6a543b', '8a7050', 'a58a64', 'bda27a')]
GOLD = [hx(c) for c in ('8a4b12', 'c9821c', 'f0b22c', 'ffdc55', 'fff3a8')]
COPPER = [hx(c) for c in ('6b3420', '994d2f', 'c16b44', 'e08d63', 'f3b48c')]
CHEESE = [hx(c) for c in ('b87818', 'dd9f2a', 'f4c542', 'ffdf74', 'ffefac')]
SHARD = [hx(c) for c in ('4b2e83', '7448b3', '9a68d8', 'c49af2', 'f0ddff')]
DESH = [hx(c) for c in ('7a3212', 'a84c1c', 'd06c2c', 'ea9348', 'f9bf80')]
SCULK = [hx(c) for c in ('050d12', '0a1c24', '0f2c36', '12505c', '29dfeb')]
ROPE = [hx(c) for c in ('5e4a2c', '8c7044', 'b6965e', 'd2b67c', 'e6d0a0')]
GLOW = [hx(c) for c in ('0a2c36', '0f7a88', '29dfeb', '9af6ff', 'f0ffff')]
DARK = [hx(c) for c in ('060a0d', '0a1014', '0e161b', '121c22', '1a272f')]

def solid(pal, mid=2):                 # a clean lump: light edge above, dark edge below
    def f(face, w, h, r):
        g = [[mid] * w for _ in range(h)]
        for x in range(w):
            for y in range(h):
                if face == 'up': g[y][x] = mid + 1 if (x in (0,) or y in (0,)) else mid
                elif y == 0 and h > 1: g[y][x] = mid + 1
                elif y == h - 1 and h > 2: g[y][x] = mid - 1
                if face in ('east', 'west') : g[y][x] = max(0, g[y][x] - (1 if h > 2 else 0))
        return [[pal[min(4, v)] for v in row] for row in g]
    return f
def cheese(face, w, h, r):
    p = solid(CHEESE)(face, w, h, r)
    for x, y in ((1, 1), (w - 2, h - 2)):
        if 0 <= x < w and 0 <= y < h and w > 2 and h > 1: p[y][x] = CHEESE[0]
    return p
def shard(face, w, h, r):
    return [[SHARD[4 if y == 0 and face != 'up' else 3 if x == 0 else 2 if y < h * .7 else 1] for x in range(w)] for y in range(h)]
def planks(face, w, h, r):
    p = []
    for y in range(h):
        row = []
        for x in range(w):
            if face == 'up' or face == 'down': b = y % 4; v = 1 if b == 3 else 3 if b == 0 else 2
            else: b = y % 4; v = 1 if b == 3 else 3 if b == 0 else 2
            if b != 3 and (x * 7 + (y // 4) * 5) % 13 == 4: v -= 1
            row.append(WOOD[v])
        p.append(row)
    return p
def framed(face, w, h, r):
    p = planks(face, w, h, r)
    if face in ('up', 'down'): return p
    for y in range(h):
        for x in (0, 1, w - 2, w - 1): p[y][x] = WOOD[4 if x in (0, w - 2) else 3]
    for x in range(w): p[h - 1][x] = WOOD[1]
    return p
def gnawed(eyes):
    def f(face, w, h, r):
        p = framed(face, w, h, r)
        if face == 'north':
            hole = ['..1111..', '.111111.', '11111111', '11111111', '11111111', '.111111.']
            for j, line in enumerate(hole):
                for i, c in enumerate(line):
                    if c == '1': p[h - 7 + j][3 + i] = DARK[1]
            for i, line in enumerate(hole):
                for k, c in enumerate(line):
                    if c == '1' and (i == 0 or hole[i - 1][k] == '.'): p[h - 7 + i][3 + k] = WOOD[0]
            for x in (5, 8):
                p[h - 4][x] = GLOW[3 if eyes else 2]
                if eyes: p[h - 5][x] = GLOW[2]
        return p
    return f
def twigs(face, w, h, r):              # woven rim
    p = []
    for y in range(h):
        row = []
        for x in range(w):
            k = (x + (y // 1) * 2) % 6
            v = 3 if k < 2 else 2 if k < 5 else 1
            if y == h - 1 and face != 'up': v = max(0, v - 1)
            if y == 0 and face != 'up': v = min(4, v + 1)
            row.append(NEST[v])
        p.append(row)
    return p
def coins(pal2=COPPER, glow=False):    # round pieces, each with a bright side, laid like tiles
    def f(face, w, h, r):
        p = [[(GLOW[1] if glow else GOLD[0])] * w for _ in range(h)]
        for j in range(-1, h // 2 + 1):
            for i in range(-1, w // 3 + 2):
                x, y = i * 3 + (j % 2), j * 2
                pal = pal2 if (i * 5 + j * 3) % 7 == 2 else GOLD
                for dx, dy, v in ((0, 0, 4), (1, 0, 3), (0, 1, 3), (1, 1, 2), (2, 0, 2)):
                    if 0 <= x + dx < w and 0 <= y + dy < h: p[y + dy][x + dx] = pal[v]
        return p
    return f
def cloth(face, w, h, r):
    p = []
    for y in range(h):
        row = []
        for x in range(w):
            v = 2
            if face != 'up':
                if y == 0: v = 3
                if y >= h - 2: v = 1
                if x in (3, w - 4) and 1 < y < h - 1: v = 1
                if x == w - 1: v = 1
                if x == 0: v = 3
            elif x == 0 or y == 0: v = 3
            row.append(CLOTH[v])
        p.append(row)
    if face == 'north' and h >= 8:      # a patch, sewn on
        for y in range(3, 7):
            for x in range(6, 10): p[y][x] = COPPER[1 if (x + y) % 2 and (x in (6, 9) or y in (3, 6)) else 2]
    return p
def sculky(face, w, h, r):
    return [[SCULK[4 if (x * 5 + y * 3) % 17 == 7 else 1 if (x + y * 2) % 5 else 2] for x in range(w)] for y in range(h)]
def lit(face, w, h, r):
    return [[GLOW[2 if min(x, y, w - 1 - x, h - 1 - y) < 1 else 3 if min(x, y, w - 1 - x, h - 1 - y) < 3 else 4] for x in range(w)] for y in range(h)]

B = lambda a, b, paint, rot=None, glow=False: dict(a=a, b=b, paint=paint, rot=rot, glow=glow)
def sack(open_):
    e = [B((2, 0, 2), (14, 8, 14), cloth), B((3, 8, 3), (13, 10, 13), cloth)]
    if open_: e += [B((4, 10, 4), (12, 11, 12), cloth), B((5, 11, 5), (11, 11.5, 11), lit, glow=True)]
    else: e += [B((6, 10, 6), (10, 12, 10), solid(ROPE)), B((5, 12, 5), (11, 14, 11), cloth)]
    return e + [B((0, 0, 9), (4, 3, 13), cheese, ('y', 22.5)), B((11, 0, 0), (15, 2, 3), solid(GOLD), ('y', -22.5)), B((13, 0, 11), (15, 5, 13), shard, ('y', 22.5)), B((1, 0, 1), (4, 2, 4), solid(DESH), ('y', 22.5))]
def crate(open_):
    e = [B((1, 0, 1), (15, 9, 15), gnawed(open_))]
    if open_: e += [B((3, 9, 3), (13, 9.5, 13), lit, glow=True), B((0, 9, 11), (16, 11, 15), planks, ('x', -22.5))]
    else: e += [B((0, 9, 0), (16, 11, 16), planks), B((9, 11, 8), (14, 14, 13), cheese, ('y', 22.5)), B((2, 11, 3), (6, 13, 6), solid(GOLD), ('y', -22.5)), B((4, 11, 10), (6, 16, 12), shard, ('y', 22.5))]
    return e + [B((11, 0, 11), (15.4, 4, 15.4), sculky)]
def heap(open_):
    e = [B((1, 0, 1), (15, 4, 3), twigs), B((1, 0, 13), (15, 4, 15), twigs), B((1, 0, 3), (3, 4, 13), twigs), B((13, 0, 3), (15, 4, 13), twigs)]
    if open_: return e + [B((3, 1, 3), (13, 3, 13), lit, glow=True), B((4, 3, 9), (8, 5, 12), solid(GOLD), ('y', 22.5))]
    return e + [B((3, 0, 3), (13, 7, 13), coins()), B((5, 7, 5), (11, 10, 11), coins(), ('y', 22.5)),
                B((1.5, 4, 9), (6.5, 8, 13), cheese, ('y', 22.5)), B((11, 5, 9), (13, 13, 11), shard, ('z', -22.5)), B((9, 4, 11), (11, 10, 13), shard, ('x', 22.5)), B((9, 4, 1.5), (13, 6, 4), solid(DESH), ('y', -22.5))]
# --- what Jake asked for: A, but a pile of sculk, diamonds and amethyst
DIA = [hx(c) for c in ('14625f', '23a39b', '4fe3d5', 'a4fdf0', 'ffffff')]
def noise(x, y, seed):                 # soft patches, no speckle
    def at(i, j): return (zlib.crc32(f'{i},{j},{seed}'.encode()) & 1023) / 1023
    S = 3.0; i, j = math.floor(x / S), math.floor(y / S); u, v = x / S - i, y / S - j; u, v = u * u * (3 - 2 * u), v * v * (3 - 2 * v)
    return (at(i, j) * (1 - u) + at(i + 1, j) * u) * (1 - v) + (at(i, j + 1) * (1 - u) + at(i + 1, j + 1) * u) * v
SK = [hx(c) for c in ('040b10', '081820', '0d2630', '143844', '1e5563')]
def crust(seed, gems=()):
    def f(face, w, h, r):
        s = seed * 31 + zlib.crc32(face.encode()) % 997
        p = []
        for y in range(h):
            row = []
            for x in range(w):
                n = noise(x, y, s); v = 1 if n < .42 else 2 if n < .68 else 3
                if face == 'up' and (x in (0, w - 1) or y in (0, h - 1)): v = min(4, v + 1)
                if face != 'up' and y == 0: v = min(4, v + 1)
                if face != 'up' and y == h - 1: v = max(0, v - 1)
                row.append(SK[v])
            p.append(row)
        for g, x, y, kind in gems:     # pieces lying in it, cut off by the crust
            if g != face: continue
            pal = DIA if kind == 'd' else SHARD
            for j, line in enumerate(('.43.', '4321', '3211', '.10.') if kind == 'd' else ('.4.', '43.', '321', '.21')):
                for i, c in enumerate(line):
                    if c != '.' and 0 <= x + i < w and 0 <= y + j < h: p[y + j][x + i] = pal[int(c)]
        return p
    return f
def diamond(face, w, h, r):            # a cut stone: bright upper left, dark lower right
    return [[DIA[4 if x + y == 0 else 3 if x + y < w - 1 else 2 if x + y < w + 1 else 1] for x in range(w)] for y in range(h)]
def crystal(face, w, h, r):
    if face in ('up', 'down'): return [[SHARD[4 if x + y == 0 else 3] for x in range(w)] for y in range(h)]
    return [[SHARD[4 if y == 0 else 3 if x == 0 and y < h - 2 else 0 if y == h - 1 else 1 if x == w - 1 and w > 1 else 2] for x in range(w)] for y in range(h)]
def pile(open_):
    e = [B((1, 0, 3), (15, 4, 13), crust(1, (('east', 2, 0, 'd'), ('west', 6, 1, 'a'), ('up', 0, 6, 'd'), ('south', 9, 0, 'a')))),
         B((3, 0, 1), (13, 3.5, 15), crust(2, (('north', 1, 0, 'a'), ('north', 6, 1, 'd'), ('south', 2, 0, 'd'), ('up', 6, 0, 'a')))),
         B((3, 4, 4), (13, 7, 11), crust(3, (('east', 1, 0, 'a'), ('west', 2, 0, 'd'), ('up', 0, 2, 'a'))))]
    if open_: e += [B((5, 7, 5), (11, 7.5, 10), lit, glow=True)]
    else: e += [B((4, 4, 3), (12, 8, 12), crust(4, (('north', 1, 0, 'd'), ('south', 4, 0, 'd'), ('up', 5, 5, 'd')))), B((5, 8, 5), (11, 11, 10), crust(5, (('north', 2, 0, 'a'), ('east', 0, 0, 'd'), ('south', 1, 0, 'a')))),
                B((6.5, 10, 6), (9.5, 13, 9), diamond, ('z', 45)), B((9.5, 7, 3.5), (11.5, 14, 5.5), crystal, ('z', -22.5)), B((4, 7, 8.5), (6, 14, 10.5), crystal, ('z', 22.5))]
    return e + [B((3, 3, 1.5), (6, 6, 4.5), diamond, ('z', 45)), B((12, 3, 9), (15, 6, 12), diamond, ('x', 45)), B((12.5, 2, 4), (14, 8, 5.5), crystal, ('z', -22.5)),
                B((1.5, 2, 5), (3, 7, 6.5), crystal, ('z', 22.5)), B((8, 2, .5), (9.5, 7, 2), crystal, ('x', -22.5)), B((9, 2, 12.5), (11, 8, 14.5), crystal, ('x', 22.5)), B((4, 2, 12), (7, 5, 15), diamond, ('y', 22.5))]
LOOKS = {'pile': pile, 'heap': heap, 'crate': crate, 'sack': sack}

FACES = ('north', 'south', 'east', 'west', 'up', 'down')
def size(e, f):
    w, h, d = (max(1, math.ceil(e['b'][i] - e['a'][i])) for i in range(3))
    return (w, d) if f in ('up', 'down') else (w, h) if f in ('north', 'south') else (d, h)
def build(elements):
    atlas = Image.new('RGBA', (64, 64)); x = y = row = 0; out = []
    items = sorted(((size(e, f)[1], i, f) for i, e in enumerate(elements) for f in FACES if not (f == 'down' and e['a'][1] > 0)), reverse=True)
    uv = {}
    for _, i, f in items:
        w, h = size(elements[i], f)
        if x + w > 64: x, y, row = 0, y + row, 0
        assert y + h <= 64, 'full'
        px = elements[i]['paint'](f, w, h, random.Random(i))
        for j in range(h):
            for k in range(w): atlas.putpixel((x + k, y + j), px[j][k])
        uv[i, f] = (x, y, w, h); x += w; row = max(row, h)
    js = []
    for i, e in enumerate(elements):
        d = {'from': list(e['a']), 'to': list(e['b'])}
        if e['rot']: d['rotation'] = {'origin': [(e['a'][k] + e['b'][k]) / 2 for k in range(3)], 'axis': e['rot'][0], 'angle': e['rot'][1]}
        if e['glow']: d['forge_data'] = {'block_light': 15, 'sky_light': 15}
        d['faces'] = {f: {'uv': [v / 4 for v in (u[0], u[1], u[0] + u[2], u[1] + u[3])], 'texture': '#all'} for f in FACES if (u := uv.get((i, f)))}
        js.append(d)
    return js, atlas

def render(js, atlas, S=18, yaw=225, pitch=30):
    N = S * 26; im = np.zeros((N, N, 4)); zb = np.full((N, N), -1e9); T = np.array(atlas).astype(float)
    cy, sy, cp, sp = math.cos(math.radians(yaw)), math.sin(math.radians(yaw)), math.cos(math.radians(pitch)), math.sin(math.radians(pitch))
    def view(p):
        x, y, z = p[0] - 8, p[1] - 7, p[2] - 8
        x, z = x * cy + z * sy, -x * sy + z * cy
        return np.array([x, y * cp - z * sp, y * sp + z * cp])
    L = {'up': 1, 'down': .5, 'north': .8, 'south': .8, 'east': .6, 'west': .6}
    for e in js:
        a, b = e['from'], e['to']; r = e.get('rotation')
        def rot(p):
            if not r: return p
            q = [p[i] - r['origin'][i] for i in range(3)]; t = math.radians(r['angle']); c, s = math.cos(t), math.sin(t)
            if r['axis'] == 'y': q = [q[0] * c + q[2] * s, q[1], -q[0] * s + q[2] * c]
            elif r['axis'] == 'x': q = [q[0], q[1] * c - q[2] * s, q[1] * s + q[2] * c]
            else: q = [q[0] * c - q[1] * s, q[0] * s + q[1] * c, q[2]]
            return [q[i] + r['origin'][i] for i in range(3)]
        x0, y0, z0 = a; x1, y1, z1 = b
        C = {'north': ((x1, y1, z0), (x0, y1, z0), (x1, y0, z0)), 'south': ((x0, y1, z1), (x1, y1, z1), (x0, y0, z1)), 'west': ((x0, y1, z0), (x0, y1, z1), (x0, y0, z0)),
             'east': ((x1, y1, z1), (x1, y1, z0), (x1, y0, z1)), 'up': ((x0, y1, z0), (x1, y1, z0), (x0, y1, z1)), 'down': ((x0, y0, z1), (x1, y0, z1), (x0, y0, z0))}
        for f, d in e['faces'].items():
            o, u, v = (view(rot(list(p))) for p in C[f]); u, v = u - o, v - o
            det = u[0] * v[1] - u[1] * v[0]
            if det > -1e-6: continue
            pts = [o, o + u, o + v, o + u + v]; xs = [p[0] * S + N / 2 for p in pts]; ys = [N / 2 - p[1] * S for p in pts]
            X, Y = np.meshgrid(np.arange(max(0, int(min(xs))), min(N, int(max(xs)) + 2)), np.arange(max(0, int(min(ys))), min(N, int(max(ys)) + 2)))
            px, py = (X + .5 - N / 2) / S - o[0], (N / 2 - Y - .5) / S - o[1]
            s, t = (px * v[1] - py * v[0]) / det, (u[0] * py - u[1] * px) / det
            ok = (s >= 0) & (s < 1) & (t >= 0) & (t < 1); z = o[2] + s * u[2] + t * v[2]; ok &= z > zb[Y, X]
            c = [q * 4 for q in d['uv']]; tx = (c[0] + s * (c[2] - c[0])).clip(0, 63).astype(int); ty = (c[1] + t * (c[3] - c[1])).clip(0, 63).astype(int)
            col = T[ty, tx].copy(); col[..., :3] *= 1 if 'forge_data' in e else L[f]; ok &= col[..., 3] > 0
            im[Y[ok], X[ok]] = col[ok]; zb[Y[ok], X[ok]] = z[ok]
    return Image.fromarray(im.astype('uint8'), 'RGBA')

if __name__ == '__main__':
    from PIL import ImageDraw, ImageFont
    F = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 30); W = 468
    sheet = Image.new('RGBA', (W * 4, W * 2 + 50), (62, 72, 82, 255)); d = ImageDraw.Draw(sheet)
    R = '/home/claude/quicreate/src/main/resources/assets/'
    import subprocess
    cols = [('', None), ('A  Nest of coins', 'heap'), ('B  Gnawed crate', 'crate'), ('C  Sack', 'sack')]
    for i, (name, k) in enumerate(cols):
        d.text((i * W + W // 2, 28), name, font=F, fill='white', anchor='mm')
        if k:
            for j, o in enumerate((False, True)):
                js, at = build(LOOKS[k](o)); sheet.alpha_composite(render(js, at), (i * W, 40 + j * W))
        elif len(sys.argv) > 1:
            m = json.load(open(sys.argv[1])); t = Image.new('RGBA', (64, 64)); q = Image.open(sys.argv[2]).convert('RGBA'); t = q.crop((0, 0, 16, 16)).resize((64, 64), 0)
            sheet.alpha_composite(render(m['elements'], t), (0, 40))
    d.text((W // 2, W * 1.5 + 40), 'as it opens:', font=F, fill='white', anchor='mm')
    sheet.convert('RGB').save('/tmp/hoard.png')
