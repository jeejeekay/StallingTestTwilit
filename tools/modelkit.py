"""Small model tool: one description of a model gives its UV layout, texture, Java geometry and a preview picture.

Units are Minecraft model pixels: y points DOWN, the ground is y = 24, the front is -z. Rotations are degrees.
"""
import math, random, zlib
import numpy as np
from PIL import Image

RAMPS = {  # dark -> light, hue shifted (shadows cooler, lights toward cream)
    'bone':  ['#2b2230', '#4a3b44', '#6f5a58', '#96806f', '#b9a689', '#d6c8a6', '#ece3c6'],
    'mask':  ['#33262f', '#574347', '#806a5f', '#a99379', '#cdbb97', '#e6dab6', '#f8f1d8'],
    'old':   ['#1f1a26', '#362c38', '#51434a', '#6e5d5b', '#8b7970', '#a69584', '#bfb09a'],
    'brass': ['#3a2016', '#643a1c', '#8f5a24', '#b87e31', '#d9a648', '#f0cc6d', '#fdebaa'],
    'iron':  ['#1d1b24', '#312f3a', '#484753', '#62626e', '#7f808a', '#9fa1a6', '#c3c4c4'],
    'wood':  ['#24150f', '#3b2318', '#553422', '#6f472d', '#8a5d3b', '#a3754c', '#ba8e62'],
    'dark':  ['#0b0810', '#120d18', '#181120', '#1e1628', '#251b30', '#2c2138', '#342841'],
    'glow':  ['#8a2f12', '#b84a15', '#e0701d', '#f79a35', '#ffbf5a', '#ffdc8c', '#fff4cf'],
    'blued': ['#0d1018', '#171d2b', '#232d40', '#334057', '#475870', '#64778c', '#8fa1ae'],
    'verd':  ['#12302e', '#1d4a44', '#2c675c', '#438676', '#63a490', '#8dc2aa', '#bfdfc8'],
    'hot':   ['#b03a10', '#dc5f16', '#f88c2c', '#ffb655', '#ffd98a', '#fff0c4', '#fffdf2'],
    'moon':  ['#1c1b28', '#302f3f', '#4a495a', '#696877', '#8b8a95', '#aeadb3', '#d3d1cf'],
    'dusk':  ['#0f0c1b', '#19142d', '#261e40', '#372b59', '#4c3d74', '#665491', '#8874b2'],
    'star':  ['#33217e', '#5239b8', '#7a5fe6', '#a18fff', '#c3c4ff', '#e0ecff', '#ffffff'],
    'rose':  ['#6e1a52', '#a82a74', '#d94c97', '#ff7fb8', '#ffb0d2', '#ffd8e9', '#fff5fa'],
    'gunmetal': ['#0b0a0d', '#161418', '#242126', '#353035', '#494245', '#615857', '#83776f'],
    'bronzed':  ['#150f10', '#231819', '#352425', '#4b3431', '#64473f', '#836053', '#a68271'],
    'ember':    ['#5a0b0d', '#961515', '#d0261c', '#f64c2f', '#ff855a', '#ffc4a0', '#fff1e4'],
    'wither':   ['#0d0c0f', '#18161a', '#262329', '#37333a', '#4d474c', '#6a6161', '#93877e'],
    'ash':      ['#231f24', '#3b353a', '#585056', '#7a7071', '#9d918c', '#bfb3a7', '#ddd2c2'],
    'fur':      ['#0b0a0f', '#14131a', '#1f1d26', '#2c2934', '#3b3745', '#4e4958', '#676170'],
    'cairn':    ['#262a29', '#393f3c', '#505753', '#69716b', '#858d84', '#a3aa9f', '#c3c9bc'],
    'echo':     ['#033a48', '#05626f', '#0a8f9b', '#13bcc6', '#29dfeb', '#8ff6f7', '#e4ffff'],
    'sculk':    ['#04070c', '#07111a', '#0a1c28', '#0d2a37', '#113b49', '#17515e', '#1f6d78'],
    'pelt':     ['#0f0d12', '#1b181e', '#29242b', '#393239', '#4b4348', '#61575a', '#7c7170'],
    'skin':     ['#2f1f29', '#4b3039', '#6b454b', '#8c6060', '#ab7f79', '#c79f94', '#dfc2b2'],
    'amber':    ['#7a2c0a', '#a8480f', '#d9701a', '#f79a35', '#ffbf5a', '#ffdf96', '#fff6da'],
    'soul':     ['#0c4650', '#127079', '#1da2a2', '#41cec3', '#86ead9', '#c6f8eb', '#f2fffb'],
    'eye':   ['#3c1f63', '#57308c', '#7746b5', '#9a66d6', '#bb8cef', '#d9b8ff', '#f3e6ff'],
}
RAMPS = {k: np.array([[int(c[i:i+2], 16) for i in (1, 3, 5)] for c in v], float) for k, v in RAMPS.items()}
EMISSIVE = {'glow', 'eye', 'hot', 'star', 'rose', 'ember', 'soul', 'echo', 'amber'}
SHINE = {'star': .42, 'rose': .8}      # how much of a glowing material's colour the glow layer adds (the rest: all of it)


class Part:
    def __init__(self, name, parent=None, at=(0, 0, 0), rot=(0, 0, 0)):
        self.name, self.parent, self.at, self.rot, self.cubes, self.kids = name, parent, at, rot, [], []
        if parent: parent.kids.append(self)

    def box(self, x, y, z, w, h, d, mat='bone', style=None):
        self.cubes.append(dict(o=(x, y, z), s=(int(w), int(h), int(d)), mat=mat, style=style))
        return self

    def part(self, name, at=(0, 0, 0), rot=(0, 0, 0)):
        return Part(name, self, at, rot)

    def walk(self):
        yield self
        for k in self.kids: yield from k.walk()


class Model:
    def __init__(self, name, size):
        self.name, self.size, self.root = name, size, Part('root')

    def cubes(self):
        for p in self.root.walk():
            for c in p.cubes: yield p, c

    def pack(self):
        W, H = self.size
        items = sorted((c for _, c in self.cubes()), key=lambda c: (-(c['s'][1] + c['s'][2]), -(c['s'][0] + c['s'][2])))
        shelves, y = [], 0
        for c in items:
            w, h, d = c['s']; bw, bh = 2 * (w + d), h + d
            for s in shelves:
                if s[1] >= bh and s[2] + bw <= W:
                    c['uv'] = (s[2], s[0]); s[2] += bw; break
            else:
                assert y + bh <= H, f'{self.name}: texture too small'
                shelves.append([y, bh, bw]); c['uv'] = (0, y); y += bh
        self.used = y

    def faces(self, c):
        w, h, d = c['s']; u, v = c['uv']
        return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'minx': (u, v + d, d, h),
                'front': (u + d, v + d, w, h), 'maxx': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}

    # ---- texture
    def paint(self, cracks=0):
        W, H = self.size
        img, glow = np.zeros((H, W, 4), np.uint8), np.zeros((H, W, 4), np.uint8)
        for n, (p, c) in enumerate(self.cubes()):
            for face, (x, y, w, h) in self.faces(c).items():
                if w == 0 or h == 0: continue
                seed = zlib.crc32(f'{self.name}/{p.name}/{n}/{face}'.encode())
                tone = paint_face(w, h, c['mat'], c['style'], face, seed, cracks)
                rgb = shade(c['mat'], tone)
                img[y:y+h, x:x+w, :3] = rgb; img[y:y+h, x:x+w, 3] = 255
                if c['mat'] in EMISSIVE:
                    glow[y:y+h, x:x+w, :3] = rgb * SHINE.get(c['mat'], 1); glow[y:y+h, x:x+w, 3] = 255
                elif cracks and c['mat'] == 'mask':
                    hot = tone < -50
                    img[y:y+h, x:x+w][hot] = (247, 154, 53, 255); glow[y:y+h, x:x+w][hot] = (184, 84, 24, 255)
        return Image.fromarray(img), Image.fromarray(glow)

    # ---- java
    def java(self, pkg, cls):
        out = [f'package {pkg};', '', 'import net.minecraft.client.model.geom.PartPose;',
               'import net.minecraft.client.model.geom.builders.*;', '',
               f'/** Written by tools/make_models.py; change the model there, not here. */',
               f'public final class {cls} {{', f'    private {cls}() {{}}', '',
               '    public static LayerDefinition create() {', '        MeshDefinition mesh = new MeshDefinition();',
               '        PartDefinition root = mesh.getRoot();']
        for p in self.root.walk():
            if p.parent is None: continue
            par = 'root' if p.parent.parent is None else 'p_' + p.parent.name
            f = lambda v: f'{v:.4g}F' if '.' in f'{v:.4g}' or 'e' in f'{v:.4g}' else f'{v:.4g}.0F'
            b = 'CubeListBuilder.create()'
            for c in p.cubes:
                b += f"\n                .texOffs({c['uv'][0]}, {c['uv'][1]}).addBox({', '.join(f(v) for v in c['o'] + c['s'])})"
            r = ', '.join(f(math.radians(a)) for a in p.rot); a = ', '.join(f(v) for v in p.at)
            pose = f'PartPose.offsetAndRotation({a}, {r})' if any(p.rot) else f'PartPose.offset({a})'
            lhs = f'PartDefinition p_{p.name} = ' if p.kids else ''
            out.append(f'        {lhs}{par}.addOrReplaceChild("{p.name}", {b}, {pose});')
        out += [f'        return LayerDefinition.create(mesh, {self.size[0]}, {self.size[1]});', '    }', '}', '']
        return '\n'.join(out)

    # ---- preview
    def render(self, tex, yaw=30, pitch=15, scale=4, size=(700, 600), pose=None, hide=(), center=(0, -20, 0), bg=(38, 34, 44)):
        tex = np.asarray(tex.convert('RGBA')); W, H = size
        img = np.empty((H, W, 3), np.uint8); img[:] = bg; zb = np.full((H, W), 1e9)
        cam = rx(math.radians(pitch)) @ ry(math.radians(yaw)); pose = pose or {}; quads = []

        def rec(p, M):
            if p.name in hide: return
            r = [math.radians(a + b) for a, b in zip(p.rot, pose.get(p.name, (0, 0, 0)))]
            T = np.eye(4); T[:3, 3] = p.at; T[:3, :3] = rz(r[2]) @ ry(r[1]) @ rx(r[0]); M = M @ T
            for c in p.cubes:
                x0, y0, z0 = c['o']; w, h, d = c['s']; x1, y1, z1 = x0 + w, y0 + h, z0 + d; F = self.faces(c)
                V = lambda *a: (M @ np.array([*a, 1.0]))[:3]
                q = {'top': ((x0, y0, z1), (x1, y0, z1), (x0, y0, z0)), 'bottom': ((x0, y1, z0), (x1, y1, z0), (x0, y1, z1)),
                     'minx': ((x0, y0, z1), (x0, y0, z0), (x0, y1, z1)), 'front': ((x0, y0, z0), (x1, y0, z0), (x0, y1, z0)),
                     'maxx': ((x1, y0, z0), (x1, y0, z1), (x1, y1, z0)), 'back': ((x1, y0, z1), (x0, y0, z1), (x1, y1, z1))}
                for k, (a, b, e) in q.items():
                    if F[k][2] and F[k][3]: quads.append((V(*a), V(*b), V(*e), F[k]))
            for k in p.kids: rec(k, M)
        rec(self.root, np.eye(4))
        light = np.array([-0.4, -0.8, -0.55]); light /= np.linalg.norm(light)
        for a, b, e, (fu, fv, fw, fh) in quads:
            n = np.cross(b - a, e - a); ln = np.linalg.norm(n)
            if ln < 1e-6: continue
            n = n / ln; br = 0.62 + 0.38 * abs(n @ light)
            A, B, E = (cam @ (q - np.array(center)) for q in (a, b, e))
            P = lambda q: (W / 2 + q[0] * scale, H / 2 + q[1] * scale)
            (ax, ay), (bx, by), (ex, ey) = P(A), P(B), P(E)
            ux, uy, vx, vy = bx - ax, by - ay, ex - ax, ey - ay; det = ux * vy - uy * vx
            if abs(det) < 1e-6: continue
            xs, ys = [ax, bx, ex, bx + vx], [ay, by, ey, by + vy]
            X0, X1, Y0, Y1 = max(0, int(min(xs))), min(W, int(max(xs)) + 2), max(0, int(min(ys))), min(H, int(max(ys)) + 2)
            if X0 >= X1 or Y0 >= Y1: continue
            gy, gx = np.mgrid[Y0:Y1, X0:X1] + 0.5; gx = gx - ax; gy = gy - ay
            s, t = (gx * vy - gy * vx) / det, (ux * gy - uy * gx) / det
            z = A[2] + s * (B[2] - A[2]) + t * (E[2] - A[2]); m = (s >= 0) & (s < 1) & (t >= 0) & (t < 1) & (z < zb[Y0:Y1, X0:X1])
            if not m.any(): continue
            tx = tex[fv + (t[m] * fh).astype(int), fu + (s[m] * fw).astype(int)]
            ok = tx[:, 3] > 0; yy, xx = np.nonzero(m); yy, xx = yy[ok] + Y0, xx[ok] + X0
            img[yy, xx] = np.clip(tx[ok, :3] * br, 0, 255); zb[yy, xx] = z[m][ok]
        return Image.fromarray(img)


def rx(a): c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
def ry(a): c, s = math.cos(a), math.sin(a); return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
def rz(a): c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


def smooth_noise(rng, w, h, cell):
    g = rng.random((h // cell + 3, w // cell + 3)); y, x = np.mgrid[0:h, 0:w] / cell
    yi, xi = y.astype(int), x.astype(int); fy, fx = y - yi, x - xi
    return (g[yi, xi] * (1 - fx) + g[yi, xi + 1] * fx) * (1 - fy) + (g[yi + 1, xi] * (1 - fx) + g[yi + 1, xi + 1] * fx) * fy


def shade(mat, tone):
    r = RAMPS[mat]; return r[np.clip(np.round(tone), 0, len(r) - 1).astype(int)].astype(np.uint8)


def paint_face(w, h, mat, style, face, seed, cracks):
    rng = np.random.default_rng(seed); y, x = np.mgrid[0:h, 0:w]
    base = {'top': 4.6, 'front': 4.1, 'back': 3.5, 'minx': 3.7, 'maxx': 3.7, 'bottom': 2.4}[face]
    t = np.full((h, w), base) + (smooth_noise(rng, w, h, 5) - .5) * 1.9 + (rng.random((h, w)) - .5) * .45
    if face not in ('top', 'bottom'): t += .7 - 1.5 * y / max(h - 1, 1)
    edge = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y))
    if mat in ('moon', 'dusk'):                                  # pocked moon rock: craters with a lit far rim
        t += (smooth_noise(rng, w, h, 3) - .5) * 1.3
        for _ in range(max(1, w * h // 120) if min(w, h) >= 5 else 0):
            cx, cy, cr = rng.integers(1, w - 1), rng.integers(1, h - 1), .6 + rng.random() * min(2.0, min(w, h) / 6)
            d = np.hypot(x - cx, y - cy); t[d <= cr] -= 1.5; t[(d > cr) & (d <= cr + 1) & (y >= cy)] += .9
        if min(w, h) >= 5: t[edge == 0] -= .9; t[(edge == 1) & (y <= 1)] += 1.1
    elif mat == 'star':                                           # cut crystal: slanting facets, bright edges
        a = rng.random() * 1.2 + .4; band = np.floor((x * math.cos(a) + y * math.sin(a)) / max(2.0, min(w, h) / 2.2)).astype(int)
        t = 2.6 + (rng.random(64)[band % 64] - .5) * 2.6 + (1 - y / max(h - 1, 1)) * 1.1
        if min(w, h) >= 3: t[edge == 0] += 1.5
    elif mat in ('fur', 'pelt'):                                          # rough coat: broken strands, darker at the roots
        a = x if h >= w else y; b = y if h >= w else x
        t = base - 1.0 + (rng.random((max(w, h) + 1, 7))[a, (b // 3) % 7] - .5) * 3.0 + (rng.random((h, w)) - .5) * .8 - (b % 3 == 2) * .7
    elif mat == 'cairn':                                          # knapped stone: flat scars with a bright lip
        cell = rng.integers(0, 5, (h // 4 + 2, w // 4 + 2)); sk = (x + (y // 3)) // 4, (y + (x // 5)) // 4
        t = base - .4 + (cell[sk[1] % cell.shape[0], sk[0] % cell.shape[1]] - 2) * .75 + (rng.random((h, w)) - .5) * .6
        t[((x + y // 3) % 4 == 0)] += .55
        if min(w, h) >= 4: t[edge == 0] += .9; t[(y == h - 1)] -= 1.6
    elif mat == 'sculk':                                          # dark mat with a scatter of lit specks
        t = 2.2 + (smooth_noise(rng, w, h, 4) - .5) * 2.4 + (rng.random((h, w)) - .5) * 1.2
        t[rng.random((h, w)) > .965] = 6
    elif mat == 'skin':                                           # naked hide: rings across it, paler on top
        t = base - .3 + (rng.random((h, w)) - .5) * .7 - ((y if h >= w else x) % 3 == 2) * 1.2
    elif mat in ('bone', 'old', 'mask', 'wither', 'ash'):
        long_v = h >= w
        streak = rng.random(w if long_v else h) - .5
        t += (streak[None, :] if long_v else streak[:, None]) * 1.1
        for _ in range(max(1, w * h // 170)):                     # pits
            px, py = rng.integers(0, w), rng.integers(0, h); t[py, px] -= 2.2
            if py + 1 < h: t[py + 1, px] += .8
        if min(w, h) >= 6: t[edge == 0] -= 1.0; t[(edge == 1) & (y <= 1)] += .8
        elif min(w, h) >= 3: t[edge == 0] -= .5
        if mat == 'mask' and min(w, h) >= 12 and face == 'front':   # worn, carved bands following the plate's edge
            t[(edge == 4)] -= 1.7; t[(edge == 5)] += .7
            if min(w, h) >= 24: t[(edge == 9)] -= 1.4; t[(edge == 10)] += .6
        n = cracks * max(1, w * h // 260) if mat == 'mask' and min(w, h) >= 8 else 0
        for _ in range(n):                                       # broken plate: glowing cracks
            px, py = rng.integers(0, w), rng.integers(0, h); a = rng.random() * 6.28
            for _ in range(int(max(w, h) * .7)):
                if 0 <= int(px) < w and 0 <= int(py) < h: t[int(py), int(px)] = -100
                a += (rng.random() - .5) * 1.3; px += math.cos(a); py += math.sin(a)
    elif mat in ('brass', 'iron', 'blued', 'verd', 'gunmetal', 'bronzed'):
        if min(w, h) >= 3: t[edge == 0] += .9; t[(y == h - 1) | (x == w - 1)] -= 1.7
        t += ((x + y) % 7 == 0) * .5
        if min(w, h) >= 8:
            for cx, cy in ((2, 2), (w - 3, 2), (2, h - 3), (w - 3, h - 3)): t[cy, cx] = 6; t[min(cy + 1, h - 1), cx] = 1.2
    elif mat == 'wood':
        t += (((x if w >= h else y) % 5) == 0) * -1.8 + (rng.random(h if w >= h else w)[(y if w >= h else x)] - .5) * 1.2
    elif mat in EMISSIVE:
        cx, cy = (w - 1) / 2, (h - 1) / 2; r = np.hypot((x - cx) / max(cx, 1), (y - cy) / max(cy, 1))
        t = (6.4 - 4.2 * r if max(w, h) > 1 else 3.2 + 0 * r) + (rng.random((h, w)) - .5) * .8
    return t


def lowest(model):
    """The largest y (lowest point) of the model as it stands."""
    low = [-1e9]
    def rec(p, M):
        T = np.eye(4); r = [math.radians(a) for a in p.rot]; T[:3, 3] = p.at; T[:3, :3] = rz(r[2]) @ ry(r[1]) @ rx(r[0]); M = M @ T
        for c in p.cubes:
            for i in range(8):
                v = [c['o'][k] + (c['s'][k] if i >> k & 1 else 0) for k in range(3)]; low[0] = max(low[0], (M @ np.array([*v, 1]))[1])
        for k in p.kids: rec(k, M)
    rec(model.root, np.eye(4)); return low[0]
