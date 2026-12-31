"""Three ways to draw the Rat King's court, each the same five: front, scream, side, bite, young. Rows of 32 or 40 square pictures, under them what glows.
A cleaned up by hand; B out of boxes, seen straight on, as a face in the game is; C the same boxes, seen a little from the side and above. python3 rats2.py <folder>"""
import sys, math, random
from PIL import Image, ImageDraw
H = lambda s: tuple(int(s[i:i+2], 16) for i in (0, 2, 4)) + (255,)
LINE = H('0a080c'); FUR = [H(c) for c in ('7d6e76', '5f5058', '473b43', '30272d')]; SK = [H(c) for c in ('e0aca2', 'c08880', '9a625f', '6e4246')]
TE = [H('fbf4de'), H('d8c8a4')]; MO = [H('3a0f1c'), H('b04a5c')]; SC = [H('0b2c36'), H('14596a')]; EY = [H('e8ffff'), H('29dfeb'), H('0f8fa0')]

# ================================================================ B and C: boxes
def rot(v, r):
    x, y, z = v; a, b, c = (math.radians(q) for q in r)                    # pitch (x), yaw (y), roll (z)
    y, z = y*math.cos(a) - z*math.sin(a), y*math.sin(a) + z*math.cos(a)
    x, z = x*math.cos(b) + z*math.sin(b), -x*math.sin(b) + z*math.cos(b)
    return (x*math.cos(c) - y*math.sin(c), x*math.sin(c) + y*math.cos(c), z)
class Node:                                                                  # x right, y up, z towards us
    def __init__(s, at=(0, 0, 0), r=(0, 0, 0), up=None): s.at, s.r, s.up = at, r, up
    def out(s, v):
        v = rot(v, s.r); v = tuple(a+b for a, b in zip(v, s.at)); return s.up.out(v) if s.up else v
class Box:
    def __init__(s, n, x0, y0, z0, w, h, d, paint, part): s.n, s.b, s.s, s.paint, s.part = n, (x0, y0, z0), (w, h, d), paint, part
def fur(seed, dots=()):
    r = random.Random(seed); t = {}
    def f(face, u, v, w, h):
        k = (face, u//2, v//2)
        if k not in t: t[k] = r.random()
        c = {'top': 0, 'front': 1, 'left': 1, 'right': 2, 'back': 2, 'low': 3}[face]
        if t[k] < .09: c = min(3, c+1)
        elif t[k] > .94: c = max(0, c-1)
        for F, x, y in dots:
            if F == face and 0 <= u-x < 4 and 0 <= v-y < 3: return (SC[1] if u-x == 2 and v == y else SC[0]) if (u-x, v-y) not in ((1, 1), (3, 2)) else ('glow', EY[1])
        return FUR[c]
    return f
def flat(c, sides=1):
    return lambda face, u, v, w, h: c[0] if face == 'top' else c[min(len(c)-1, 1 if face in ('front', 'left') else 2)] if len(c) > 2 else c[0 if face in ('front', 'top', 'left') else 1]
def headp(seed, x=1, y=3, side=None, e=2):
    base = fur(seed)
    def f(face, u, v, w, h):
        if face == 'front' and side is None:
            for ex in (x, w-x-e):
                if ex <= u < ex+e and y <= v < y+e: return ('glow', EY[0] if (u-ex, v-y) == (0, 0) else EY[1])
                if ex-1 <= u < ex+e+1 and y-1 <= v < y+e+1: return LINE
        if side and face == side:
            ex = w-e-2 if side == 'left' else 2
            if ex <= u < ex+e and y <= v < y+e: return ('glow', EY[0] if (u-ex, v-y) == (0, 0) else EY[1])
            if ex-1 <= u < ex+e+1 and y-1 <= v < y+e+1: return LINE
        return base(face, u, v, w, h)
    return f
def ear(face, u, v, w, h):
    if face in ('front', 'back') and 1 <= u < w-1 and 1 <= v < h-1: return SK[1] if v > 1 and u > 1 else SK[2]
    return FUR[1 if face in ('top', 'front', 'left') else 2]
def render(boxes, view, size, mid):
    img = Image.new('RGBA', (size, size)); glow = Image.new('RGBA', (size, size)); P, G = img.load(), glow.load(); ids = {}
    B = []
    cam = Node(r=view)
    for b in boxes:
        o = cam.out(b.n.out((0, 0, 0))); ax = [tuple(p-q for p, q in zip(cam.out(b.n.out(e)), o)) for e in ((1, 0, 0), (0, 1, 0), (0, 0, 1))]; B.append((b, o, ax))
    for py in range(size):
        for px in range(size):
            X, Y = px + .5 - mid[0], mid[1] - (py + .5); best = None
            for b, o, ax in B:                                               # a ray along -z from the front
                p = (X-o[0], Y-o[1], 200-o[2]); lp = [sum(p[i]*a[i] for i in range(3)) for a in ax]; ld = [-a[2] for a in ax]
                t0, t1, f0 = -1e9, 1e9, None
                for i in range(3):
                    lo, hi = b.b[i], b.b[i]+b.s[i]
                    if abs(ld[i]) < 1e-6:
                        if not lo <= lp[i] <= hi: t0 = 1e9
                        continue
                    a, c = (lo-lp[i])/ld[i], (hi-lp[i])/ld[i]; F = (i, 0)
                    if a > c: a, c, F = c, a, (i, 1)
                    if a > t0: t0, f0 = a, F
                    t1 = min(t1, c)
                if t0 < t1 and f0 and (best is None or t0 < best[0]): best = (t0, b, f0, [lp[i]+ld[i]*t0 - b.b[i] for i in range(3)])
            if not best: continue
            t, b, (i, up), q = best; w, h, d = b.s
            face = {(0, 0): 'left', (0, 1): 'right', (1, 0): 'low', (1, 1): 'top', (2, 0): 'back', (2, 1): 'front'}[(i, up)]
            U, V, fw, fh = (q[0], h-q[1], w, h) if i == 2 else (q[0], d-q[2], w, d) if i == 1 else ((q[2] if face == 'left' else d-q[2]), h-q[1], d, h)
            c = b.paint(face, min(int(U), int(fw)-1), min(int(V), int(fh)-1), int(fw), int(fh))
            if c is None: continue
            if c[0] == 'glow': G[px, py] = c[1]; c = c[1]
            P[px, py] = c; ids[px, py] = (b.part, t)
    for y in range(size):                                                    # a line round the whole and where one part stands before another
        for x in range(size):
            me = ids.get((x, y))
            for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                o = ids.get((x+i, y+j))
                if o and (me is None or me[0] != o[0] and me[1] > o[1] + 1.7): P[x, y] = LINE; G[x, y] = (0, 0, 0, 0); break
    return img, glow
def rat(kind, e=2, prof=90):
    B = []; seed = hash(kind) % 1000 if 0 else {'front': 1, 'scream': 2, 'side': 3, 'bite': 4, 'young': 5}[kind]
    add = lambda n, x, y, z, w, h, d, p, part: B.append(Box(n, x, y, z, w, h, d, p, part))
    turn = prof if kind in ('side', 'bite') else 0; small = kind == 'young'
    body = Node((0, -14, 0), (-6 if kind == 'scream' else 0, turn*.8, 0)); W = 10 if small else 14
    add(body, -W/2, -14, -5, W, 24 if not small else 20, 9, fur(seed, [('front', 8 if not small else 6, 5), ('front', 1, 13), ('left', 3, 8)]), 'body')
    neck = Node((0, (9 if not small else 5), 2), ({'scream': -9, 'bite': -5, 'young': -6}.get(kind, 0), turn*.2, {'young': 5 if prof < 90 else 0}.get(kind, 0)), body)
    w = 11 if small else 12; h = 9 if small else 10
    add(neck, -w/2, 0, -5, w, h, 10, headp(seed+9, 1 if e == 2 else 0, 2, None, e), 'head')
    if turn: B[-1].paint = headp(seed+9, 1, 2, 'left' if turn > 0 else 'right', e)
    e = 8 if small else 6; ey = h-3 if small else h-2
    for s in (-1, 1): add(Node((s*(w/2), ey, -1 + (s if turn else 0)*2), (0, s*-14 - turn*.72, s*-14 if not turn else 0), neck), -e/2, 0, -1, e, e, 2, ear, 'ear%d' % s)
    sn = Node((0, 1.5 if kind != 'scream' else 3, 5), (0, 0, 0), neck); L = 4 if small else 5 if not turn else 9; sw = 4 if small else 6
    add(sn, -sw/2, 0, 0, sw, 4 if not small else 3, L, fur(seed+20), 'snout'); add(sn, -1.5, 1.6 if turn else 2.5, L-1, 3, 3 if turn else 2, 2, flat(SK), 'snout')
    if turn: add(sn, -sw/2 - .5, -1, 0, sw+1, 6, 4, fur(seed+21), 'snout')
    openj = {'scream': 40, 'bite': 34}.get(kind, 0)
    if openj:
        add(neck, -3 if turn else -4, -3 if kind == 'scream' else 0, 4.6, 6 if turn else 8, 6, 1, lambda *a: MO[0], 'mouth')
        j = Node((0, -1.5 if kind == 'scream' else .8, 4), (openj, 0, 0), neck)
        add(j, -3, -2, 0, 6, 2, L, lambda f, u, v, a, b: MO[1] if f == 'top' and 1 <= u < 5 else FUR[2 if f != 'low' else 3], 'jaw'); add(j, -1, 0, L-2, 2, 2, 2, flat(TE), 'low teeth')
        add(sn, -2, -4, L-(2.6 if turn else 1.4), 4, 4, 2 if turn else 1, lambda f, u, v, a, b: TE[0] if u != 2 else TE[1], 'teeth')
    else: add(sn, -1.5, (-3.4 if turn else -2.6) if not small else -2, L-(2.6 if turn else 1.4), 3, (3.4 if turn else 2.6) if not small else 2, 2 if turn else 1, lambda f, u, v, a, b: TE[0] if u != 1 else TE[1], 'teeth')
    def arm(s, r, l=9):
        a = Node((s*(W/2-1), (5 if kind in ('front', 'scream') else 2) if not small else 2, 2), r, body); add(a, -2, -l, -2, 4, l, 4, fur(seed+30+s), 'arm%d' % s); add(a, -2, -l-3, -2, 4, 3, 5, lambda f, u, v, w, h: SK[0] if f == 'top' else SK[1] if u % 2 == 0 or v == 0 else SK[2], 'paw%d' % s)
    if kind == 'front': arm(-1, (-62, 0, 26)); arm(1, (-62, 0, -26))
    if kind == 'scream': arm(-1, (0, 0, -158), 8); arm(1, (0, 0, 156), 8)
    if kind == 'side': arm(-1, (-72, 0, 0), 9)
    if kind == 'bite': arm(-1, (-62, 0, 0), 9)
    if small: arm(-1, (-100, 0, 14), 5); arm(1, (-100, 0, -14), 5)
    return B
KINDS = ('front', 'scream', 'side', 'bite', 'young')
def boxes(view, size, mid, e=2, prof=90):
    o = Image.new('RGBA', (size*5, size*2))
    for n, k in enumerate(KINDS):
        dx = {'side': -5, 'bite': -5}.get(k, 0); i, g = render(rat(k, e, prof), view, size, (mid[0]+dx, mid[1] + (1 if k == 'young' else 3 if k == 'scream' else 0))); o.paste(i, (n*size, 0)); o.paste(g, (n*size, size))
    return o

# ================================================================ A: by hand, cleaned up
class R:
    def __init__(s): s.i = Image.new('RGBA', (32, 32)); s.g = Image.new('RGBA', (32, 32)); s.d = ImageDraw.Draw(s.i); s.e = ImageDraw.Draw(s.g)
    def part(s, f):
        t = Image.new('RGBA', (32, 32)); f(ImageDraw.Draw(t)); a = t.load(); o = s.i.load()
        for y in range(32):
            for x in range(32):
                if a[x, y][3] == 0 and any(0 <= x+i < 32 and 0 <= y+j < 32 and a[x+i, y+j][3] for i, j in ((1,0),(-1,0),(0,1),(0,-1))): o[x, y] = LINE
        s.i.alpha_composite(t); return s
    def rows(s, x, y, rows, pal):
        """drawn row by row: . nothing"""
        def f(d):
            for j, r in enumerate(rows):
                for i, c in enumerate(r):
                    if c != '.': d.point((x+i, y+j), fill=pal[c])
        return s.part(f)
    def eye(s, x, y): s.d.rectangle([x-1, y-1, x+2, y+2], fill=LINE); s.e.rectangle([x, y, x+1, y+1], fill=EY[1]); s.e.point((x, y), fill=EY[0]); return s
    def sculk(s, x, y): s.d.rectangle([x, y, x+3, y+2], fill=SC[0]); s.d.point([(x+1, y+3), (x+4, y+1)], fill=SC[0]); s.e.point([(x+1, y+1), (x+3, y)], fill=EY[1]); return s
PAL = {'l': FUR[0], 'm': FUR[1], 'd': FUR[2], 'k': FUR[3], 'p': SK[0], 'q': SK[1], 'r': SK[2], 't': TE[0], 'u': TE[1], 'o': MO[0], 'n': MO[1]}
EAR = ['.lmmm.', 'lmqqmm', 'mqqqqm', 'mqqqrm', 'mmqrmm', '.mmmm.']; BIG = ['..lmmm..', '.lmqqmm.', 'lmqqqqmm', 'mqqqqqrm', 'mqqqqqrm', 'mmqqqrmm', '.mmqrmm.', '..mmmm..']
flip = lambda r: [q[::-1] for q in r]
PAW = ['pqqq', 'qqqr', 'q.q.']; PAWU = ['p.q.', 'pqqr', 'qqrr']
def torso(r, x0, x1, y): return r.part(lambda d: (d.rounded_rectangle([x0, y, x1, 40], 4, fill=FUR[2]), d.rounded_rectangle([x0, y, x1-4, 40], 4, fill=FUR[1]), d.line([(x0, y+4), (x0, 31)], fill=FUR[0]), d.line([(x0+1, y+2), (x0+1, 31)], fill=FUR[0]), d.rectangle([x0+5, y+7, x1-5, 31], fill=FUR[1])))
HEAD = ['...llllllll...', '..llllllllmm..', '.llllmmmmmmmm.', 'lllmmmmmmmmmmd', 'llmmmmmmmmmmdd', 'lmmmmmmmmmmmdd', 'lmmmmmmmmmmmdd', 'mmmmmmmmmmmmdd', 'mmmmmmmmmmmddd', '.mmmmmmmmmddd.', '..mmmmmmdddd..', '...mmmddddd...']
def cleaned():
    P = []
    r = torso(R(), 7, 24, 17).sculk(8, 25).sculk(19, 21); r.rows(3, 2, EAR, PAL).rows(23, 2, flip(EAR), PAL).rows(9, 4, HEAD, PAL)
    r.rows(12, 11, ['.llllll.', 'lllllllm', 'llllllmm', '.lllmmm.'], PAL).rows(14, 9, ['pqqr', 'qqrr'], PAL); r.rows(14, 15, ['tutt', 'tutt', 'tuut'], PAL); r.eye(10, 8).eye(20, 8); r.rows(10, 24, PAW, PAL).rows(18, 24, PAW, PAL); P.append(r)
    r = torso(R(), 8, 23, 19).sculk(16, 26)
    for x in (3, 25): r.part(lambda d: d.rectangle([x, 11, x+3, 24], fill=FUR[1])); r.d.line([(x, 11), (x, 24)], fill=FUR[0])
    r.rows(3, 7, PAWU, PAL).rows(25, 7, PAWU, PAL).rows(5, 3, EAR, PAL).rows(21, 3, flip(EAR), PAL).rows(9, 3, HEAD+['.mmmmmmmmdddd.', '.mmmmmmmddddd.', '..mmmmmddddd..', '...mmmmdddd...'], PAL)
    r.rows(11, 10, ['.oooooooo.', 'oooooooooo', 'oooooooooo', 'oooooooooo', 'ooonnnnooo', 'oonnnnnnoo', '.onnnnnno.'], PAL); r.rows(14, 10, ['tutt', 'tutt', 'tuut', 'tuut'], PAL); r.d.point([(12, 15), (19, 15)], fill=TE[0]); r.rows(14, 6, ['pqqr', 'qqrr'], PAL); r.eye(10, 7).eye(20, 7); P.append(r)
    side = ['...llllll..........', '..lllllllll........', '.llllllllllll......', 'lllmmmmmmmmllllll..', 'llmmmmmmmmmmmlllll.', 'lmmmmmmmmmmmmmmmmll', 'mmmmmmmmmmmmmmmmmmm', 'mmmmmmmmmmmmmmmmmmd', 'dmmmmmmmmmmmmmmddd.', '.ddddddddddddddd...', '..dddddddddd.......']
    r = torso(R(), 4, 19, 15).sculk(6, 21).sculk(12, 27); r.rows(6, 1, EAR, PAL).rows(7, 5, side, PAL).rows(12, 1, EAR, PAL).rows(25, 8, ['pq', 'qr'], PAL).rows(22, 14, ['tt', 'tu', 'uu'], PAL); r.eye(17, 8)
    r.part(lambda d: d.rectangle([13, 23, 23, 26], fill=FUR[1])); r.d.line([(13, 23), (23, 23)], fill=FUR[0]); r.rows(23, 23, ['pqqq', 'qqqr', 'qrq.', 'q.q.'], PAL); P.append(r)
    r = torso(R(), 1, 17, 14).sculk(3, 19).sculk(9, 26); low = ['ddddddd........', '.nnnnnnnnnn....', '.dddddddddddd..', '..dddddddddd...']
    r.rows(6, 1, EAR, PAL).rows(9, 15, ['doooooooooo....', 'dooooooooooo...', '.ooooooooooo...'], PAL).rows(9, 17, low, PAL).rows(6, 5, [q.replace('d', 'm') if j < 8 else q for j, q in enumerate(side)], PAL).rows(12, 1, EAR, PAL).rows(24, 8, ['pq', 'qr'], PAL).rows(21, 14, ['tt', 'tu', 'tu', 'uu'], PAL).rows(18, 16, ['tt', 'tu'], PAL); r.eye(16, 8)
    r.part(lambda d: d.rectangle([9, 25, 19, 28], fill=FUR[1])); r.d.line([(9, 25), (19, 25)], fill=FUR[0]); r.rows(19, 25, ['pqqq', 'qqqr', 'qrq.', 'q.q.'], PAL); P.append(r)
    r = torso(R(), 10, 21, 21).sculk(12, 28); r.rows(2, 5, BIG, PAL).rows(22, 5, flip(BIG), PAL).rows(9, 9, HEAD, PAL).rows(13, 15, ['.lllm.', 'llllmm', '.llmm.'], PAL).rows(15, 14, ['pq'], PAL).rows(15, 18, ['tt', 'tu'], PAL); r.eye(10, 12).eye(20, 12); r.rows(10, 25, PAWU, PAL).rows(18, 25, PAWU, PAL); P.append(r)
    o = Image.new('RGBA', (160, 64))
    for n, q in enumerate(P): o.paste(q.i, (32*n, 0)); o.paste(q.g, (32*n, 32))
    return o
if __name__ == '__main__':
    cleaned().save(sys.argv[1] + '/rats_a.png'); boxes((0, 0, 0), 32, (16, 11)).save(sys.argv[1] + '/rats_b.png'); boxes((10, 22, 0), 36, (18, 14), 3, 48).save(sys.argv[1] + '/rats_c.png')
