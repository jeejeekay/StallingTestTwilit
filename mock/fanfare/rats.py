"""The Rat King's court: five upper bodies, each drawn for itself, 32 by 32; the lower row holds what glows. python3 rats.py out.png"""
import sys
from PIL import Image, ImageDraw
H = lambda s: tuple(int(s[i:i+2], 16) for i in (0, 2, 4)) + (255,)
LINE, D, M, L, X = map(H, ('0b090d', '2c2429', '463b42', '65565d', '84727a'))
SD, SM, SL = map(H, ('7a4a4e', 'a87270', 'd39c94'))
TEETH, MOUTH, TONGUE = map(H, ('f3ead2', '35101c', 'a8485a'))
SC, SCL, EYE, EYEW = map(H, ('0b2c36', '14596a', '29dfeb', 'e8ffff'))

class Rat:
    def __init__(s):
        s.i = Image.new('RGBA', (32, 32)); s.g = Image.new('RGBA', (32, 32)); s.d = ImageDraw.Draw(s.i); s.e = ImageDraw.Draw(s.g)
    def part(s, f):
        """one piece with a line of its own round it, laid over what is there"""
        t = Image.new('RGBA', (32, 32)); f(ImageDraw.Draw(t)); a = t.load(); o = s.i.load()
        for y in range(32):
            for x in range(32):
                if a[x, y][3] == 0 and any(0 <= x+i < 32 and 0 <= y+j < 32 and a[x+i, y+j][3] for i, j in ((1,0),(-1,0),(0,1),(0,-1))): o[x, y] = LINE
        s.i.alpha_composite(t); return s
    def torso(s, x0, x1, y, lean=0):
        def f(d):
            d.polygon([(x0+3+lean, y), (x1-3+lean, y), (x1, y+7), (x1, 31), (x0, 31), (x0, y+7)], fill=M)
            d.polygon([(x0+3+lean, y), (x0+6+lean, y), (x0+3, 31), (x0, 31), (x0, y+7)], fill=L)
            d.polygon([(x1-5+lean, y), (x1-3+lean, y), (x1, y+7), (x1, 31), (x1-4, 31)], fill=D)
            for k in range(y+4, 32, 4):
                for q in range(x0+5, x1-4, 4): d.line([(q + k % 3, k), (q + k % 3, k+1)], fill=L if (q+k) % 3 else D)
        return s.part(f)
    def sculk(s, *spots):
        for x, y in spots:
            s.d.rectangle([x, y, x+3, y+2], fill=SC); s.d.point([(x+1, y+3), (x+4, y+1)], fill=SC); s.d.point((x+2, y), fill=SCL); s.e.point([(x+1, y+1), (x+3, y+2)], fill=EYE)
        return s
    def ear(s, x, y, r=3, inner=None):
        inner = inner or (x, y)
        return s.part(lambda d: (d.ellipse([x-r, y-r, x+r, y+r], fill=M), d.ellipse([inner[0]-r+2, inner[1]-r+2, inner[0]+r-1, inner[1]+r-1], fill=SM), d.point((inner[0]-1, inner[1]-1), fill=SL)))
    def eye(s, x, y, w=2):
        s.d.rectangle([x-1, y-1, x+w, y+2], fill=LINE); s.e.rectangle([x, y, x+w-1, y+1], fill=EYE); s.e.point((x, y), fill=EYEW); return s
    def paw(s, x, y, up=True, flip=1):
        k = -1 if up else 1
        def f(d):
            d.rectangle([x, y, x+3, y+2], fill=SM); d.line([(x, y), (x+3, y)], fill=SL)
            for q in (0, 2, 4): d.line([(x-0+q-(q == 4), y+(0 if up else 2)), (x+q-(q == 4), y+(0 if up else 2)+2*k)], fill=SL if q < 3 else SM)
        return s.part(f)
    def arm(s, *p, w=4):
        return s.part(lambda d: (d.line(p, fill=M, width=w), d.line([(a-1, b) for a, b in p], fill=L, width=1)))

def front():                                     # upright, paws together on its chest, teeth out
    r = Rat().torso(7, 25, 15).sculk((9, 25), (20, 20)); r.ear(8, 7, 4).ear(24, 7, 4)
    r.part(lambda d: (d.ellipse([8, 5, 24, 19], fill=M), d.polygon([(10, 8), (15, 5), (17, 5), (14, 11), (10, 14)], fill=L), d.polygon([(22, 10), (24, 13), (21, 18), (18, 18)], fill=D)))
    r.part(lambda d: (d.ellipse([12, 12, 20, 19], fill=L), d.rectangle([14, 11, 18, 13], fill=SM), d.point([(15, 11), (16, 11)], fill=SL)))
    r.d.line([(13, 17), (19, 17)], fill=LINE); r.d.rectangle([15, 17, 17, 20], fill=TEETH); r.d.point((16, 19), fill=SD)
    r.eye(10, 10).eye(20, 10); r.d.line([(5, 14), (10, 15)], fill=X); r.d.line([(22, 15), (27, 14)], fill=X)
    return r.arm((8, 27), (13, 25)).arm((24, 27), (19, 25)).paw(12, 23, False).paw(17, 23, False)

def scream():                                    # head thrown up, mouth wide open, both paws in the air
    r = Rat().torso(8, 24, 17).sculk((17, 26)); r.arm((9, 24), (4, 18), (4, 12)).arm((23, 24), (28, 18), (28, 11)).paw(2, 9).paw(26, 8)
    r.ear(8, 9, 3).ear(24, 9, 3)
    r.part(lambda d: (d.ellipse([8, 4, 24, 21], fill=M), d.polygon([(10, 7), (15, 4), (17, 5), (13, 10), (9, 13)], fill=L), d.polygon([(22, 8), (24, 12), (22, 18), (20, 18)], fill=D)))
    r.part(lambda d: (d.rectangle([14, 6, 18, 8], fill=SM), d.point([(15, 6), (16, 6)], fill=SL)))
    r.part(lambda d: (d.ellipse([11, 11, 21, 21], fill=MOUTH), d.ellipse([13, 17, 19, 21], fill=TONGUE)))
    r.d.rectangle([14, 11, 15, 14], fill=TEETH); r.d.rectangle([17, 11, 18, 14], fill=TEETH); r.d.point([(14, 19), (18, 19)], fill=TEETH)
    return r.eye(10, 8).eye(20, 8)

def side():                                      # long snout to the right, one paw stretched out over whoever is before it
    r = Rat().torso(4, 20, 14, 2).sculk((6, 20), (12, 27)); r.ear(8, 5, 4, (9, 6))
    r.part(lambda d: (d.polygon([(6, 9), (9, 5), (16, 5), (22, 9), (29, 12), (30, 14), (28, 16), (20, 18), (11, 18), (6, 14)], fill=M), d.polygon([(9, 6), (16, 5), (22, 9), (28, 12), (20, 11), (12, 9)], fill=L), d.polygon([(8, 16), (20, 16), (27, 15), (20, 18), (11, 18)], fill=D)))
    r.part(lambda d: (d.rectangle([29, 11, 30, 13], fill=SM), d.point((29, 11), fill=SL)))
    r.d.line([(20, 15), (28, 15)], fill=LINE); r.d.rectangle([25, 16, 26, 18], fill=TEETH)
    r.d.line([(25, 13), (22, 16)], fill=X); r.d.line([(27, 14), (26, 18)], fill=X); r.ear(12, 5, 3); r.eye(18, 9)
    return r.arm((14, 24), (22, 22), (26, 24)).paw(25, 23, False)

def bite():                                      # from the side as well, jaws apart, its back up
    r = Rat(); r.part(lambda d: (d.ellipse([0, 11, 22, 40], fill=M), d.arc([1, 12, 21, 39], 180, 290, fill=L, width=2), d.polygon([(16, 20), (22, 24), (21, 31), (14, 31)], fill=D)))
    for x in (3, 6, 9, 12): r.d.line([(x, 14 - (x > 4)), (x-1, 11 - (x > 4))], fill=LINE)
    r.sculk((4, 18), (9, 25)); r.ear(9, 8, 4)
    r.part(lambda d: d.polygon([(10, 15), (17, 17), (25, 22), (23, 24), (15, 22), (9, 19)], fill=D))
    r.part(lambda d: (d.polygon([(8, 11), (12, 7), (18, 7), (25, 9), (30, 10), (30, 13), (24, 15), (15, 16), (9, 16)], fill=M), d.polygon([(12, 8), (18, 7), (25, 9), (29, 10), (20, 11), (13, 11)], fill=L)))
    r.d.polygon([(16, 16), (27, 15), (22, 20), (16, 18)], fill=MOUTH); r.d.rectangle([26, 14, 27, 18], fill=TEETH); r.d.rectangle([22, 19, 23, 21], fill=TEETH); r.d.line([(17, 18), (21, 20)], fill=TONGUE)
    r.part(lambda d: d.rectangle([29, 9, 30, 11], fill=SM)); r.ear(13, 7, 3); r.eye(18, 10)
    return r.arm((13, 29), (20, 28)).paw(20, 27, False)

def young():                                     # a small one, all ears, looking up between the others
    r = Rat().torso(10, 22, 20).sculk((17, 27)); r.ear(8, 11, 5).ear(24, 10, 5)
    r.part(lambda d: (d.ellipse([9, 9, 23, 22], fill=L), d.polygon([(11, 12), (15, 9), (17, 10), (13, 14)], fill=X), d.polygon([(21, 13), (23, 16), (20, 21), (18, 21)], fill=M)))
    r.part(lambda d: (d.rectangle([15, 15, 17, 16], fill=SL)))
    r.d.line([(14, 19), (18, 19)], fill=LINE); r.d.rectangle([15, 19, 17, 20], fill=TEETH); r.d.point((16, 20), fill=SD); r.d.line([(7, 18), (11, 18)], fill=X); r.d.line([(21, 18), (25, 17)], fill=X)
    return r.eye(11, 13).eye(19, 13).paw(10, 25).paw(19, 25)

if __name__ == '__main__':
    o = Image.new('RGBA', (160, 64))
    for n, r in enumerate((front(), scream(), side(), bite(), young())):
        o.paste(r.i, (32*n, 0)); o.paste(r.g, (32*n, 32))
    o.save(sys.argv[1])
