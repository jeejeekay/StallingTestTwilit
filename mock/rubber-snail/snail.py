"""The Rubber Snail out of the fish mod's own snail: body in the colours of the pack's rubber ball, shell a tyre."""
import sys, colorsys
from PIL import Image
SRC, OUT = sys.argv[1], sys.argv[2]
hx = lambda s: tuple(int(s[i:i+2], 16) for i in (0, 2, 4)) + (255,)
BODY = [hx(c) for c in ('44464f', '626772', '777e96', '9097b4', 'b4b9d6')]
TYRE = [hx(c) for c in ('121316', '1d1f24', '2b2d34', '3b3e47', '555964')]
FOOT = [hx(c) for c in ('3a3c45', '4c4f5a', '626772', '777e96', '9097b4')]
lum = lambda p: .3 * p[0] + .59 * p[1] + .11 * p[2]
def kind(p):
    h, s, v = colorsys.rgb_to_hsv(*(c / 255 for c in p[:3]))
    return 'eye' if v < .15 else 'foot' if s < .2 else 'body' if s > .58 and v > .4 else 'shell'
def ranks(im, k):
    return sorted({lum(p) for p in im.get_flattened_data() if p[3] and kind(p) == k})
def recolour(im):
    R = {k: ranks(im, k) for k in ('body', 'foot', 'shell')}; o = im.copy()
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y))
            if not p[3]: continue
            k = kind(p)
            if k == 'eye': o.putpixel((x, y), hx('0c0d10')); continue
            r = R[k]; t = (lum(p) - r[0]) / max(1, r[-1] - r[0]); pal = {'body': BODY, 'foot': FOOT, 'shell': TYRE}[k]
            o.putpixel((x, y), pal[min(4, int(t * 4.99))])
    return o
load = lambda n: Image.open(f'{SRC}/{n}.png').convert('RGBA')

# the one in the hand: the shell's rim gets its treads
item = recolour(load('debris_snail')); base = load('debris_snail')
rim = [(x, y) for y in range(16) for x in range(5, 16) if base.getpixel((x, y))[3] and kind(base.getpixel((x, y))) in ('shell', 'eye') and y < 12
       and any(not (0 <= x + a < 16 and 0 <= y + b < 16) or not base.getpixel((x + a, y + b))[3] for a, b in ((1, 0), (0, -1), (-1, 0)))]
for x, y in rim: item.putpixel((x, y), TYRE[3 if (x + y) % 2 else 0])
item.save(f'{OUT}/rubber_snail.png')
part = recolour(load('fish_bucket_fish/debris_snail')); part.save(f'{OUT}/fish_bucket_fish/rubber_snail.png')
b = load('fish_bucket/slime_snail'); s = load('fish_bucket_fish/slime_snail'); d = part
for y in range(16):
    for x in range(16):
        if d.getpixel((x, y))[3]: b.putpixel((x, y), d.getpixel((x, y)))
b.save(f'{OUT}/fish_bucket/rubber_snail.png')

# the living one: 64 by 64, painted face by face
t = Image.new('RGBA', (64, 64))
def box(x0, y0, x1, y1, f):
    for y in range(y0, y1):
        for x in range(x0, x1): t.putpixel((x, y), f(x - x0, y - y0, x1 - x0, y1 - y0))
flat = lambda pal, v: lambda x, y, w, h: pal[v]
skin = lambda x, y, w, h: BODY[3 if y == 0 else 2 if y < h - 1 else 1]
box(0, 0, 20, 6, flat(BODY, 2)); box(20, 0, 40, 6, lambda x, y, w, h: BODY[3 if x % 4 else 2]); box(40, 0, 60, 3, skin)
for a in ((22, 16, 28, 19), (7, 28, 13, 31), (33, 19, 38, 24), (13, 28, 18, 33), (18, 29, 23, 34), (23, 29, 28, 34), (28, 29, 33, 34), (33, 24, 38, 26), (60, 0, 64, 2), (41, 33, 45, 35), (7, 31, 12, 35), (12, 33, 17, 37)): pass
def tread(along):                      # blocks of rubber with deep grooves, a groove down the middle
    def f(x, y, w, h):
        a, c = (x, y) if along == 'x' else (y, x); n = h if along == 'x' else w
        mid = abs(c + .5 - n / 2) < 1
        return TYRE[0] if mid or (a + (1 if c < n / 2 else 0)) % 4 == 3 else TYRE[3 if (a + (1 if c < n / 2 else 0)) % 4 == 0 else 2]
    return f
def wall(x, y, w, h):                  # side of the tyre
    e = min(x, y, w - 1 - x, h - 1 - y)
    return TYRE[3 if e == 0 and (x + y) % 3 else 1 if e < 2 else 2]
def spiral(x, y, w, h):                # the rolled-up side, wound like the fish mod's own
    p = SIDE.getpixel((22 + x, 19 + y)); lo, hi = SL
    return TYRE[1] if (lum(p) - lo) / (hi - lo) < .45 else TYRE[3]
SIDE = load('fish/debris_snail'); L = [lum(SIDE.getpixel((x, y))) for x in range(22, 33) for y in range(19, 29)]; SL = (min(L), max(L))
box(40, 3, 54, 16, wall); box(54, 3, 64, 16, tread('y')); box(28, 6, 38, 19, tread('y')); box(0, 6, 14, 16, tread('x')); box(14, 6, 28, 16, tread('x'))
box(38, 16, 50, 26, tread('y')); box(50, 16, 62, 26, tread('y')); box(0, 16, 11, 28, tread('x')); box(11, 16, 22, 28, tread('x')); box(22, 19, 33, 29, spiral)
box(33, 26, 64, 34, flat(TYRE, 1)); box(0, 28, 7, 36, flat(TYRE, 1))
for a in ((22, 16, 28, 19), (7, 28, 13, 31), (33, 19, 38, 24), (23, 29, 28, 34), (28, 29, 33, 34), (33, 24, 38, 26), (60, 0, 64, 2), (41, 33, 45, 35), (38, 6, 40, 11), (38, 11, 39, 16)): box(*a, skin)
box(13, 28, 18, 33, flat(BODY, 3)); box(18, 29, 23, 34, flat(BODY, 3)); box(7, 31, 12, 35, flat(BODY, 2)); box(12, 33, 17, 37, flat(BODY, 3)); box(60, 2, 62, 3, flat(BODY, 3))
box(62, 16, 64, 26, flat([hx('0c0d10')], 0))
for y in (16, 22, 24): t.putpixel((62, y), BODY[4])
t.save(f'{OUT}/fish/rubber_snail.png')
