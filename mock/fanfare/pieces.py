"""Pieces for the frames of the fights, each drawn for itself with a line round it. python3 pieces.py <folder>"""
import sys, math, random
from PIL import Image, ImageDraw
H = lambda s: tuple(int(s[i:i+2], 16) for i in (0, 2, 4)) + (255,)

class P:
    def __init__(s, w, h, line='0b090d'):
        s.w, s.h, s.line = w, h, H(line); s.i = Image.new('RGBA', (w, h)); s.d = ImageDraw.Draw(s.i)
    def part(s, f, line=True):
        t = Image.new('RGBA', (s.w, s.h)); f(ImageDraw.Draw(t)); a = t.load(); o = s.i.load()
        if line:
            for y in range(s.h):
                for x in range(s.w):
                    if a[x, y][3] == 0 and any(0 <= x+i < s.w and 0 <= y+j < s.h and a[x+i, y+j][3] for i, j in ((1,0),(-1,0),(0,1),(0,-1))): o[x, y] = s.line
        s.i.alpha_composite(t); return s
def sheet(name, ps, cols):
    w, h = ps[0].w, ps[0].h; o = Image.new('RGBA', (w*cols, h*math.ceil(len(ps)/cols)))
    for n, p in enumerate(ps): o.paste(p.i, (n % cols * w, n // cols * h))
    o.save(sys.argv[1] + '/' + name + '.png')

# ---- the Dire Mole's fingers: from below, knuckles, and on each a great curved spade of a claw
def finger(long_, bend, seed):
    r = random.Random(seed); p = P(24, 48, '1c0a10'); S = [H(c) for c in ('e8a8a0', 'c87c7c', '9a5560', '6e3644')]; C = [H(c) for c in ('fff4dc', 'ecdab4', 'c8ac80', '94785a')]
    top = 48 - long_; CL = 25; mid = lambda y: 11.5 + bend * math.sin((48 - y) / long_ * 1.6)
    def flesh(d):
        for y in range(top + CL - 5, 48):
            q = (y - top - CL + 5) / (long_ - CL + 5); w = 4.3 + 1.2*q + (1.1 if abs(q-.2) < .1 or abs(q-.7) < .1 else 0); c = mid(y)
            for x in range(24):
                o = (x + .5 - c) / w
                if abs(o) <= 1: d.point((x, y), fill=S[0] if o < -.45 else S[1] if o < .25 else S[2] if o < .75 else S[3])
        for q in (.2, .7):
            y = int(top + CL - 5 + q*(long_-CL+5)); c = mid(y); d.line([(c-3, y-1), (c+2, y-1)], fill=S[2]); d.line([(c-3, y+1), (c+2, y+1)], fill=S[3])
    p.part(flesh)
    def claw(d):                                  # thick at the root, bent over to one side at the point, a ridge down the middle
        for y in range(top, top + CL):
            q = (y - top) / CL; w = .7 + 5.3*q**.62; c = mid(top + CL) + bend * 1.5 * (1-q)**1.7
            for x in range(24):
                o = (x + .5 - c) / w
                if abs(o) <= 1: d.point((x, y), fill=C[3] if q > .9 and abs(o) > .5 else C[0] if o < -.35 else C[1] if o < .1 else C[2] if o < .7 else C[3])
    p.part(claw); y = top + CL; c = mid(y); p.d.line([(c-4, y), (c+4, y)], fill=S[3]); p.d.line([(c-4, y+1), (c+3, y+1)], fill=S[0]); return p

# ---- the Captive Fossil's backbone: in blocks and with the grain of its own bones, and the gold and lapis it is held together with. 20 from one to the next
F = [H(c) for c in ('dbd0aa', 'c4ba9a', 'a69b85', '847267', '69524b', '4d3932')]; GO = [H(c) for c in ('ffdf96', 'dab668', 'b7883b', '7c5420')]; LA = [H(c) for c in ('7c80c8', '54589c', '3a3c72', '24244c')]; EM = [H(c) for c in ('ffeab8', 'f8ad48', 'de780f', '8f390c')]
def block(p, r, x0, y0, x1, y1, c, grain=True):   # lit from above, shaded below and on the right, streaks from top to bottom
    p.part(lambda d: d.rectangle([x0, y0, x1, y1], fill=c[2]))
    for x in range(x0, x1+1):
        k = r.choice((1, 2, 2, 2, 3)) if grain else 2; a = r.randint(y0, y1); b = min(y1, a + r.randint(2, 6)); p.d.line([(x, a), (x, b)], fill=c[min(k, len(c)-1)])
    p.d.line([(x0, y0), (x1, y0)], fill=c[0]); p.d.line([(x0, y0), (x0, y1)], fill=c[1]); p.d.line([(x0+1, y1), (x1, y1)], fill=c[-2 if len(c) < 6 else 3]); p.d.line([(x1, y0+1), (x1, y1)], fill=c[-2 if len(c) < 6 else 3])
def link(seed, tall, held=None):
    r = random.Random(seed); p = P(28, 36, '1a0f0a')
    p.part(lambda d: d.rectangle([0, 23, 27, 27], fill=F[4])); p.d.line([(0, 23), (27, 23)], fill=F[3])      # what goes on into the next one
    for x in (2, 25): p.d.rectangle([x-1, 24, x+1, 26], fill=EM[2]); p.d.point((x, 25), fill=EM[1])
    h = tall // 3                                                                                              # the spine on it leans back, step by step, and thins out
    block(p, r, 16, 17-3*h, 19, 17-2*h, F); block(p, r, 14, 17-2*h, 18, 17-h, F); block(p, r, 11, 17-h, 17, 18, F)
    block(p, r, 18, 16, 22, 19, F[1:]); p.part(lambda d: d.rectangle([21, 14, 24, 17], fill=F[2])); p.d.line([(21, 14), (24, 14)], fill=F[1])
    block(p, r, 10, 28, 13, 33, F[1:]); block(p, r, 13, 30, 15, 34, F[2:])                                         # and what hangs from it
    block(p, r, 8, 20, 19, 28, F)                                                                                  # narrow in the middle, wide at both ends
    block(p, r, 4, 18, 8, 30, F); block(p, r, 19, 18, 23, 30, F)
    p.d.rectangle([13, 23, 14, 24], fill=F[4])
    if held:
        block(p, r, 10, 18, 17, 30, held, False)
        if held is GO: p.d.rectangle([13, 23, 14, 25], fill=EM[2]); p.d.point((13, 23), fill=EM[0])
        else: p.d.line([(10, 20), (17, 20)], fill=GO[1]); p.d.line([(10, 28), (17, 28)], fill=GO[1])
    return p

# ---- bones
B = [H(c) for c in ('fff6dc', 'e6d6ae', 'c2aa7c', '8e7650', '5c4830')]; DARK = H('1a0f06'); AMB = H('ffa030'); AMBL = H('ffe2a0')
def bone(p, a, b, w=3, k=4):
    (x0, y0), (x1, y1) = a, b; n = math.hypot(x1-x0, y1-y0); ux, uy = (x1-x0)/n, (y1-y0)/n; vx, vy = -uy, ux
    def f(d):
        d.line([a, b], fill=B[1], width=w)
        for x, y in (a, b):
            for s in (-1, 1): d.ellipse([x+vx*s*k*.6-k/2, y+vy*s*k*.6-k/2, x+vx*s*k*.6+k/2, y+vy*s*k*.6+k/2], fill=B[1])
    p.part(f)
    px = p.i.load()
    for y in range(p.h):
        for x in range(p.w):
            if px[x, y] == B[1]:
                if y and px[x, y-1] == p.line or x and px[x-1, y] == p.line: px[x, y] = B[0]
                elif y+1 < p.h and px[x, y+1] == p.line or x+1 < p.w and px[x+1, y] == p.line: px[x, y] = B[2]
    return p
def femur(): return bone(P(32, 32, '1a0f06'), (6, 23), (25, 8), 5, 7)
def small(): return bone(P(32, 32, '1a0f06'), (8, 12), (24, 20), 3, 5)
def shin(): return bone(P(32, 32, '1a0f06'), (15, 5), (17, 27), 4, 6)
def horned():                                     # from the front: two horns, amber in the sockets
    p = P(32, 32, '1a0f06')
    for s in (-1, 1): p.part(lambda d: (d.polygon([(16+s*6, 13), (16+s*10, 9), (16+s*13, 1), (16+s*15, 6), (16+s*13, 13), (16+s*8, 17)], fill=B[1]), d.line([(16+s*10, 10), (16+s*13, 3)], fill=B[0])))
    p.part(lambda d: (d.polygon([(8, 9), (12, 6), (20, 6), (24, 9), (25, 16), (21, 21), (20, 28), (17, 30), (15, 30), (12, 28), (11, 21), (7, 16)], fill=B[1]), d.polygon([(9, 10), (12, 7), (16, 7), (15, 14), (9, 15)], fill=B[0]), d.polygon([(23, 11), (25, 16), (21, 21), (20, 28), (17, 30), (19, 20)], fill=B[2])))
    for s in (-1, 1): p.d.polygon([(16+s*3, 14), (16+s*8, 12), (16+s*7, 17), (16+s*4, 18)], fill=DARK); p.d.rectangle([16+s*5-(s < 0), 14, 16+s*5+(s > 0), 15], fill=AMB)
    p.d.line([(14, 23), (14, 25)], fill=DARK); p.d.line([(18, 23), (18, 25)], fill=DARK); p.d.line([(16, 8), (16, 12)], fill=B[3]); return p
def rex():                                        # from the side, its teeth apart
    p = P(32, 32, '1a0f06')
    p.part(lambda d: (d.polygon([(4, 20), (12, 21), (27, 22), (26, 25), (12, 27), (3, 25)], fill=B[2]), d.line([(5, 21), (26, 23)], fill=B[1])))
    p.part(lambda d: (d.polygon([(2, 9), (8, 5), (17, 6), (27, 10), (30, 14), (29, 18), (16, 18), (12, 20), (4, 20), (1, 14)], fill=B[1]), d.polygon([(3, 9), (8, 6), (17, 7), (27, 11), (16, 10), (4, 12)], fill=B[0]), d.line([(5, 19), (12, 19), (16, 17), (28, 17)], fill=B[3])))
    p.d.ellipse([7, 9, 13, 14], fill=DARK); p.d.rectangle([9, 11, 10, 12], fill=AMB); p.d.polygon([(16, 12), (20, 12), (18, 15)], fill=DARK); p.d.point([(26, 13), (27, 13)], fill=DARK)
    for x in (17, 20, 23, 26): p.d.polygon([(x, 18), (x+2, 18), (x+1, 21)], fill=B[0])
    for x in (18, 21, 24): p.d.point([(x, 21), (x, 20)], fill=B[0])
    return p
def rib():
    p = P(32, 32, '1a0f06'); p.part(lambda d: (d.arc([4, 5, 34, 40], 180, 275, fill=B[1], width=4), d.ellipse([15, 3, 21, 9], fill=B[1]), d.arc([4, 5, 34, 40], 185, 270, fill=B[0], width=1))); return p
def vertebra():                                   # from the side, to be strung in a row: 16 from one to the next
    p = P(32, 32, '1a0f06')
    p.part(lambda d: d.polygon([(12, 14), (15, 2), (20, 3), (20, 14)], fill=B[1])); p.d.line([(14, 11), (16, 3)], fill=B[0]); p.d.line([(19, 5), (19, 13)], fill=B[3])
    p.part(lambda d: d.polygon([(20, 13), (27, 9), (28, 12), (22, 17)], fill=B[2]))
    p.part(lambda d: (d.rounded_rectangle([8, 13, 23, 24], 3, fill=B[1]), d.line([(10, 14), (21, 14)], fill=B[0]), d.line([(9, 15), (9, 21)], fill=B[0]), d.rectangle([11, 21, 21, 23], fill=B[2]), d.line([(22, 16), (22, 22)], fill=B[3])))
    p.part(lambda d: d.polygon([(12, 24), (18, 24), (16, 28)], fill=B[2])); p.d.rectangle([14, 17, 17, 19], fill=B[3]); p.d.point((15, 18), fill=AMB); return p

# ---- galena, in lumps one on the other and thinner step by step; and magnet, in blocks
G = [H(c) for c in ('7a6c84', '5a4d64', '42384c', '2e2637', '1e1826')]
RED = [H(c) for c in ('ffb0a0', 'ff2a30', 'b01420', '5a0a18')]; BLU = [H(c) for c in ('a8d8ff', '1468ff', '1438b8', '101c5c')]
def spire(steps, seed, vein=None):
    r = random.Random(seed); p = P(20, 40, '0c0a10'); y = 40; c = 10
    lumps = []
    for w, h in steps: y -= h; c += r.choice((-1, 0, 1)); lumps.append((w, h, y, c))
    for w, h, y, c in lumps:
        x0 = c - w//2
        p.part(lambda d: d.rectangle([x0, y, x0+w-1, y+h+1], fill=G[2]))
        k = y
        while k < y+h:                            # each step is a few knobs, lit from the left above
            hh = r.choice((3, 4, 4, 5)); x = x0 + r.choice((-1, 0))
            while x < x0+w:
                ww = r.choice((3, 4, 5)); a, b = max(x, x0), min(x+ww, x0+w)
                if b > a:
                    p.d.rectangle([a, k, b-1, min(k+hh, y+h)-1], fill=r.choice((G[1], G[2], G[2], G[3]))); p.d.line([(a, k), (b-1, k)], fill=r.choice((G[0], G[1])))
                    if b - a > 2: p.d.line([(b-1, k+1), (b-1, min(k+hh, y+h)-1)], fill=G[4])
                x += ww
            k += hh
        if vein and w > 4:                        # the light in its cracks
            yy = y + h//2
            for x in range(x0, x0+w): yy += r.choice((-1, 0, 0, 1)); yy = min(max(yy, y+1), y+h-1); p.d.point((x, yy), fill=vein[1] if r.random() < .6 else vein[2])
            p.d.point((x0 + w//2, yy), fill=vein[0])
    return p
def magnet(steps, seed, c4):
    r = random.Random(seed); p = P(20, 40, '0a0812'); y = 40; c = 10
    for w, h in steps:
        y -= h; c += r.choice((-1, 0, 1)); x0 = c - w//2
        p.part(lambda d: d.rectangle([x0, y, x0+w-1, y+h+1], fill=c4[2])); 
        for k in range(y, y+h):
            for x in range(x0, x0+w):
                v = (x + k*2 + r.choice((0, 1))) % 7
                p.d.point((x, k), fill=c4[1] if k == y or x == x0 or v == 0 else c4[3] if v in (3, 4) or x == x0+w-1 else c4[2])
        p.d.point((x0, y), fill=c4[0])
    return p

# ---- the Toxolotl
T = [H(c) for c in ('b6f06a', '6ec83a', '3f8f2c', '235c24', '123418')]; GL = [H(c) for c in ('f4ffb0', 'b8ff3c', '6adc1e')]
def frond(seed, bend):                            # one stalk of its gills with all its fringes
    r = random.Random(seed); p = P(32, 40, '08180a'); pts = [(16 + bend*math.sin(q*1.5)*9*q, 39 - 34*q) for q in [i/14 for i in range(15)]]
    for i, (x, y) in enumerate(pts[2:], 2):
        for s in (-1, 1):
            l = (9 - 5*i/14) * (.8 + .4*r.random()); e = (x + s*l, y - l*.75)
            p.part(lambda d: (d.line([(x, y), e], fill=GL[2], width=2), d.point(e, fill=GL[0]), d.point((e[0]-s, e[1]+1), fill=GL[1])))
    p.part(lambda d: (d.line(pts, fill=T[2], width=5), d.line([(x-1, y) for x, y in pts], fill=T[1], width=2)))
    for i in range(1, 14, 3): p.d.point((pts[i][0]+1, pts[i][1]), fill=T[3])
    return p
def hand():                                       # laid over the edge from below: four fingers, skin between them, round tips
    p = P(32, 40, '08180a'); tips = [(4, 13), (12, 6), (21, 6), (28, 14)]
    p.part(lambda d: d.polygon([(10, 39), (4, 17), (12, 14), (16, 16), (21, 14), (28, 18), (23, 39)], fill=T[3]))
    for x, y in tips: p.part(lambda d: d.line([(16 + (x-16)*.35, 30), (x, y)], fill=T[2], width=4)); p.d.line([(15 + (x-16)*.35, 30), (x-1, y)], fill=T[1])
    for x, y in tips: p.part(lambda d: (d.ellipse([x-3, y-3, x+2, y+2], fill=T[1]), d.ellipse([x-2, y-2, x, y], fill=T[0])))
    p.part(lambda d: d.polygon([(10, 39), (9, 28), (16, 25), (23, 28), (23, 39)], fill=T[2]), False); p.d.line([(10, 28), (15, 26)], fill=T[1])
    for x, y in ((13, 32), (19, 35), (12, 37), (20, 30)): p.d.rectangle([x, y, x+1, y+1], fill=T[3])
    return p
def face():                                       # a wide flat head with small eyes far apart and a mouth that goes all the way round
    p = P(32, 40, '08180a')
    p.part(lambda d: (d.rounded_rectangle([1, 19, 30, 60], 8, fill=T[2]), d.rounded_rectangle([3, 20, 26, 27], 5, fill=T[1]), d.line([(8, 20), (20, 20)], fill=T[0], width=2)))
    for x in (6, 25): p.part(lambda d: d.rectangle([x-1, 25, x+1, 27], fill=GL[1])); p.d.point((x-1, 25), fill=GL[0]); p.d.point((x, 26), fill=H('08180a'))
    p.d.line([(3, 32), (8, 34), (23, 34), (28, 32)], fill=H('08180a')); p.d.line([(9, 35), (22, 35)], fill=H('d8607a')); p.d.point([(14, 29), (17, 29)], fill=T[4])
    for x, y in ((11, 24), (18, 23), (21, 29), (10, 38), (20, 38)): p.d.rectangle([x, y, x+1, y], fill=T[3])
    return p

# ---- the Dredge, from the side
S = [H(c) for c in ('a8b8c0', '74868f', '4c5c66', '2f3b43', '1a2228')]; O = [H(c) for c in ('fff0a8', 'ffa030', 'f0501c', '96201a')]
def segment():
    p = P(32, 32, '0b0e10'); p.part(lambda d: (d.rectangle([2, 10, 29, 22], fill=O[2]), d.line([(2, 14), (29, 14)], fill=O[1], width=3), d.line([(2, 14), (29, 14)], fill=O[0])))
    p.part(lambda d: d.polygon([(14, 6), (18, 1), (23, 6)], fill=S[1])); p.part(lambda d: d.polygon([(14, 26), (18, 31), (23, 26)], fill=S[3]))
    p.part(lambda d: (d.polygon([(6, 8), (9, 5), (25, 5), (26, 8), (26, 24), (25, 27), (9, 27), (6, 24)], fill=S[2]), d.polygon([(6, 8), (9, 5), (25, 5), (26, 8), (26, 11), (6, 11)], fill=S[1]), d.line([(9, 5), (25, 5)], fill=S[0]), d.rectangle([7, 22, 25, 26], fill=S[3])))
    for x in (12, 19): p.d.line([(x, 6), (x, 26)], fill=S[3]); p.d.line([(x+1, 7), (x+1, 21)], fill=S[1])
    for x, y in ((9, 9), (16, 9), (23, 9), (9, 24), (16, 24), (23, 24)): p.d.point((x, y), fill=S[0])
    return p
def head():                                       # three claws open to the right, and it glows between them
    p = P(32, 32, '0b0e10'); p.part(lambda d: (d.ellipse([10, 8, 24, 24], fill=O[2]), d.ellipse([12, 10, 23, 22], fill=O[1]), d.ellipse([15, 13, 22, 19], fill=O[0])))
    p.part(lambda d: (d.polygon([(8, 12), (12, 3), (21, 1), (30, 6), (31, 10), (23, 7), (16, 9), (12, 14)], fill=S[2]), d.line([(12, 4), (21, 2), (29, 6)], fill=S[0]), d.polygon([(27, 6), (31, 10), (28, 9)], fill=S[0])))
    p.part(lambda d: (d.polygon([(8, 20), (12, 29), (21, 31), (30, 26), (31, 22), (23, 25), (16, 23), (12, 18)], fill=S[3]), d.line([(14, 24), (22, 26), (29, 24)], fill=S[1])))
    p.part(lambda d: (d.polygon([(0, 8), (8, 6), (13, 10), (13, 22), (8, 26), (0, 24)], fill=S[2]), d.polygon([(0, 8), (8, 6), (12, 10), (0, 11)], fill=S[1]), d.line([(4, 8), (4, 24)], fill=S[3]))); p.d.rectangle([7, 14, 9, 17], fill=O[1]); return p

if __name__ == '__main__':
    sheet('fingers', [finger(43, 2.6, 1), finger(47, 1.6, 2), finger(46, 1, 3), finger(40, -1.4, 4)], 4)
    sheet('spine', [link(1, 14), link(2, 11), link(3, 16), link(4, 14, GO), link(5, 12, LA)], 5)
    sheet('bones', [femur(), small(), shin(), horned(), rex(), rib(), vertebra()], 7)
    A = [((14, 8), (10, 8), (7, 9), (4, 7), (2, 5)), ((12, 6), (8, 7), (5, 8), (2, 6)), ((16, 7), (12, 7), (8, 6), (6, 7), (3, 6), (2, 3)), ((10, 6), (6, 6), (3, 6))]
    M = [((12, 9), (9, 8), (6, 6)), ((14, 7), (8, 6), (5, 6), (3, 3))]
    sheet('spires', [q for v in (RED, BLU) for q in [spire(s, 11+n, v if n != 1 else None) for n, s in enumerate(A)] + [magnet(s, 21+n, v) for n, s in enumerate(M)]], 6)
    sheet('toxolotl', [frond(1, .6), frond(2, -.3), hand(), face()], 4)
    sheet('dredge', [segment(), head()], 2)
