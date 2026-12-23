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
    'strata':   ['#3a1a18', '#5e2a20', '#86402a', '#ad5a35', '#cb7645', '#e2975f', '#f3bd88'],   # canyon rock, red
    'cream':    ['#4a3026', '#745040', '#a07a5c', '#c69f78', '#dfc096', '#f0dab4', '#fbeed3'],   # its pale bands
    'quill':    ['#14161f', '#252a38', '#3b4356', '#566178', '#76829a', '#9ba6ba', '#c6cdd8'],   # a heron's slate
    'chalk':    ['#3a3a4c', '#5d5e74', '#85879c', '#adb0c0', '#ced1da', '#e6e8ec', '#fafbfa'],   # pale down
    'dustwing': ['#232338', '#3a3a5a', '#59597f', '#7d7da3', '#a3a4c4', '#c8cae0', '#eceef8'],
    'moonlit':  ['#4356a0', '#6078c8', '#83a0ea', '#abc6fb', '#d0e2ff', '#eaf3ff', '#ffffff'],
    'foil':     ['#3b2408', '#6b4310', '#a06a1a', '#d2962e', '#f0bd4e', '#fbdd86', '#fff4cc'],   # gold foil
    'hull':     ['#15171d', '#272b34', '#3e444f', '#5b626e', '#7f8791', '#a9b0b7', '#d6dadd'],   # white-grey spacecraft skin
    'cell':     ['#050a24', '#0a1440', '#10205e', '#183080', '#2446a6', '#3c66cc', '#86a8f0'],   # solar cells
    'signal':   ['#0a2a7a', '#1848b8', '#2f70f0', '#5e9cff', '#96c2ff', '#cbe2ff', '#ffffff'],
    'straw':    ['#33200f', '#573a1b', '#825a2a', '#ad8240', '#cfa65e', '#e6c786', '#f7e4b6'],
    'storm':    ['#7a3a10', '#b0601c', '#e08c34', '#f6b45c', '#ffd48c', '#ffeabf', '#fffaf0'],
    'velvet':   ['#1a1116', '#2f1f29', '#4a313d', '#694953', '#886066', '#a87f7e', '#c9a59c'],
    'membrane': ['#1c0b14', '#36121f', '#571e2e', '#7c2f3f', '#a14a54', '#c26e70', '#de9b94'],
    'blood':    ['#4a0a1c', '#7e1230', '#b8264a', '#e4506c', '#f98a98', '#ffc0c4', '#fff0ee'],
    'moss':     ['#141c10', '#24331a', '#3a4f25', '#557035', '#75924a', '#9cb56a', '#c8d89a'],
    'cap':      ['#4a1410', '#7a2416', '#ae3c1e', '#da5c2c', '#f28444', '#fdb273', '#ffdfb4'],
    'gill':     ['#8a3c0c', '#c4600f', '#f08a20', '#ffb03a', '#ffcf6e', '#ffe7a8', '#fffbe6'],
    'hide':     ['#1e1612', '#34261e', '#50392b', '#70513b', '#92704f', '#b4936c', '#d6ba92'],
    'hornwood': ['#1a100c', '#2e1c14', '#472d1e', '#64422b', '#83593a', '#a5764e', '#c89a6c'],   # antler and hoof
    'slime':    ['#0a100d', '#14201a', '#21332a', '#32493a', '#48624c', '#658062', '#8fa87e'],
    'toxic':    ['#2c7a08', '#4ea80e', '#7ad61c', '#9cff3a', '#c2ff78', '#e2ffb4', '#fbfff0'],
    'obsidian': ['#07060b', '#100e18', '#1c1927', '#2a2738', '#3d394d', '#5a5568', '#8a8596'],   # black glass
    'plating':  ['#1a1c26', '#333744', '#565c6a', '#828998', '#b0b7c2', '#d8dde4', '#fafcff'],   # mirror platinum
    'sun':      ['#a85a08', '#dc8a14', '#ffb830', '#ffd860', '#ffec9a', '#fff8d0', '#ffffff'],
    'ferro':    ['#1c080c', '#360f16', '#58191f', '#80262a', '#a63a3a', '#c86258', '#e6a08f'],
    'filing':   ['#101116', '#1d1f27', '#2d303b', '#414552', '#5a5f6d', '#7a808d', '#a5abb5'],   # a fleece of iron filings
    'azur':     ['#080e26', '#0f1c42', '#183066', '#24488c', '#3c68b0', '#6694d0', '#a4c6ec'],
    'poleN':    ['#8a1010', '#c42020', '#f83c34', '#ff6c58', '#ff9c88', '#ffcfc2', '#fff4f0'],
    'poleS':    ['#0c3aa0', '#1a5ad8', '#3484ff', '#66a8ff', '#9ccaff', '#cde4ff', '#f4faff'],
    'basalt':   ['#0c0b0f', '#19181e', '#2a282f', '#3d3a42', '#545058', '#706b71', '#948d90'],
    'slug':     ['#2a1210', '#4a201a', '#703428', '#985040', '#bb7460', '#d69e88', '#eecab6'],
    'forge':    ['#8a1e04', '#c43c08', '#f46a14', '#ff9634', '#ffc060', '#ffe29c', '#fffbe8'],
    'shellrock':['#1c211c', '#323a30', '#4d5746', '#6c7760', '#8e987c', '#b2b99c', '#d8dcc0'],
    'turtle':   ['#101f1a', '#1c362c', '#2d5342', '#44755a', '#669876', '#92ba96', '#c4dcc0'],
    'sand':     ['#5a4630', '#806644', '#a68a5e', '#c6ab7a', '#dfc898', '#efdfb8', '#fbf4dc'],
    'grass':    ['#16290f', '#264418', '#3a6422', '#54862f', '#74a843', '#9cc864', '#cbe594'],
    'chitin':   ['#2c0d0c', '#521a14', '#80301e', '#ad4c2a', '#d06f3e', '#e89c66', '#f8cda0'],
    'plank':    ['#1a120e', '#2e2019', '#473226', '#634836', '#806149', '#9f7f62', '#c0a284'],
    'sail':     ['#4a4238', '#6e6454', '#938873', '#b6ab93', '#d3c9b0', '#e8e0ca', '#f9f4e4'],
    'lantern':  ['#0e5a48', '#1a8a6a', '#30b88c', '#58e0b0', '#96f4d0', '#ccfce8', '#f6fffb'],
    'wool':     ['#1c100e', '#321e18', '#4c3024', '#6a4632', '#8a6044', '#a9805e', '#c9a582'],
    'ivory':    ['#4c3f34', '#776653', '#a28f74', '#c6b495', '#dfd1b2', '#f0e6cd', '#fcf8ea'],
    'ice':      ['#2a5a80', '#4480a8', '#68a6c8', '#92c8e0', '#bae2f0', '#dcf3fa', '#fafeff'],
    'frost':    ['#5a9cc8', '#80bce0', '#a6d6f0', '#c8e9f9', '#e0f5fd', '#f2fbff', '#ffffff'],
    'eye':   ['#3c1f63', '#57308c', '#7746b5', '#9a66d6', '#bb8cef', '#d9b8ff', '#f3e6ff'],
}
RAMPS = {k: np.array([[int(c[i:i+2], 16) for i in (1, 3, 5)] for c in v], float) for k, v in RAMPS.items()}
EMISSIVE = {'moonlit', 'signal', 'storm', 'blood', 'gill', 'toxic', 'sun', 'poleN', 'poleS', 'forge', 'lantern', 'frost', 'glow', 'eye', 'hot', 'star', 'rose', 'ember', 'soul', 'echo', 'amber'}
SHINE = {'frost': .35, 'moonlit': .7, 'star': .42, 'rose': .8}      # how much of a glowing material's colour the glow layer adds (the rest: all of it)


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
            T = np.eye(4); T[:3, 3] = p.at; T[:3, :3] = rz(r[2]) @ ry(r[1]) @ rx(r[0]) @ np.diag(getattr(p, 'scale', (1, 1, 1))); M = M @ T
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
    elif mat in ('strata', 'cream', 'shellrock', 'basalt'):          # laid down in bands along its length
        b = (y if h >= w else x) if face not in ('front', 'back') else y; g = rng.random(80)
        t = base - .2 + (g[(b // 2) % 80] - .5) * 2.6 + (rng.random((h, w)) - .5) * .9 + (smooth_noise(rng, w, h, 4) - .5) * 1.2
        if min(w, h) >= 4: t[edge == 0] -= .8; t[(edge == 1) & (y <= 1)] += .9
    elif mat in ('quill', 'dustwing', 'chalk', 'straw', 'wool'):       # barbs off a shaft, or combed strands
        a, b = (x, y) if h >= w else (y, x); mid = (w if h >= w else h) // 2
        t = base - .5 + (rng.random(97)[(b + abs(a - mid) + seed) % 97] - .5) * 2.4 + (rng.random((h, w)) - .5) * .7
        if min(w, h) >= 5 and mat != 'wool': t[a == mid] += 1.3
        t += ((b % 9) < 2) * -.8
    elif mat in ('foil', 'hull', 'plating', 'cell', 'ferro', 'azur'):    # panels: bright edges, seams, a few rivets
        t = base + .1 + (smooth_noise(rng, w, h, 3) - .5) * (2.4 if mat == 'foil' else .9)
        if min(w, h) >= 3: t[edge == 0] += 1.1; t[(y == h - 1)] -= 1.6
        if mat == 'cell': t = 2.4 + (rng.random((h, w)) - .5) * .8; t[(x % 4 == 0) | (y % 4 == 0)] = 4.6; t[edge == 0] = 5.6
        elif min(w, h) >= 7: k = rng.integers(3, min(w, h) - 2); t[y == k] -= 1.5; t[(y == min(k + 1, h - 1))] += .8
        if mat == 'plating': t += np.where((x + y * .6) % 11 < 2.2, 1.5, 0)
    elif mat in ('chitin', 'slug', 'slime', 'turtle', 'cap', 'membrane', 'velvet', 'hide'):   # skin: blotches, paler above
        t = base - .2 + (smooth_noise(rng, w, h, 4) - .5) * 2.8 + (rng.random((h, w)) - .5) * .6
        if mat in ('cap', 'slime', 'turtle') and min(w, h) >= 6:
            for _ in range(max(1, w * h // 60)):
                px, py, pr = rng.integers(0, w), rng.integers(0, h), .7 + rng.random() * 1.2; t[np.hypot(x - px, y - py) <= pr] += 2.1 if mat != 'turtle' else -1.4
        if mat == 'membrane': t += ((x if w >= h else y) % 6 == 0) * 1.6
        if mat == 'chitin' and min(w, h) >= 4: t[edge == 0] -= .8; t[(edge == 1) & (y <= 1)] += 1.6
    elif mat in ('ice', 'ivory'):
        t = base + (smooth_noise(rng, w, h, 4) - .5) * 2.0; a = rng.random() * 3
        if mat == 'ice': t += np.where(np.abs(np.sin((x * math.cos(a) + y * math.sin(a)) * .7)) < .16, 1.7, 0)
        if min(w, h) >= 4: t[edge == 0] += .9 if mat == 'ice' else -.7
    elif mat in ('plank', 'sail'):
        t += (((y if w >= h else x) % 4) == 0) * -1.7 + (rng.random((h, w)) - .5) * .7
    elif mat == 'star':                                           # cut crystal: slanting facets, bright edges
        a = rng.random() * 1.2 + .4; band = np.floor((x * math.cos(a) + y * math.sin(a)) / max(2.0, min(w, h) / 2.2)).astype(int)
        t = 2.6 + (rng.random(64)[band % 64] - .5) * 2.6 + (1 - y / max(h - 1, 1)) * 1.1
        if min(w, h) >= 3: t[edge == 0] += 1.5
    elif mat in ('fur', 'pelt', 'filing'):                                          # rough coat: broken strands, darker at the roots
        a = x if h >= w else y; b = y if h >= w else x
        t = base - 1.0 + (rng.random((max(w, h) + 1, 7))[a, (b // 3) % 7] - .5) * 3.0 + (rng.random((h, w)) - .5) * .8 - (b % 3 == 2) * .7
    elif mat in ('cairn', 'obsidian'):                                          # knapped stone: flat scars with a bright lip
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
