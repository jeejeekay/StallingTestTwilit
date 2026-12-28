#!/usr/bin/env python3
"""Makes recorded moves smaller: of each piece only the ticks are kept between which it does not simply go straight on.
pack_moves.py <from folder> <to folder>. Needs numpy."""
import base64, glob, gzip, json, os, sys
import numpy as np

TURN, PLACE = 90, 5                     # how far off a piece may be: 1/45 of its size, 1/50 of a block
GONE = -32768


def keys(v):
    n, out, i = v.shape[1], [0], 0
    slack = np.array([TURN] * 9 + [PLACE] * 3 + [0])[:, None]
    while i < n - 1:
        good, j = i + 1, i + 2
        while j < n and j - i <= 40:
            k = np.arange(i + 1, j)
            line = v[:, i:i + 1] + (v[:, j:j + 1] - v[:, i:i + 1]) * (k - i) / (j - i)
            if (np.abs(line - v[:, i + 1:j]) > slack).any():
                break
            good, j = j, j + 1
        i = good
        out.append(i)
    return out


def main(src, dst):
    os.makedirs(dst, exist_ok=True)
    for f in sorted(glob.glob(os.path.join(src, "*.moves.json.gz"))):
        d = json.loads(gzip.open(f).read())
        d["moves"] = list({m["take"]: m for m in d["moves"]}.values())
        for m in d["moves"]:
            for n in m["nodes"]:
                a = np.frombuffer(base64.b64decode(n[3]), "<i2").reshape(13, n[2])
                v = np.cumsum(a.astype(np.int64), axis=1).astype(np.int16).astype(np.int64)
                k = keys(v)
                w = v[:, k]
                gone = w[0] == GONE
                w[:9] = np.round(w[:9] / 16) * 16
                w[9:12] = np.round(w[9:12] / 4) * 4
                w[:, gone] = GONE
                n[3] = base64.b64encode(np.diff(w, axis=1, prepend=0).astype("<i2").tobytes()).decode()
                n.append(base64.b64encode(np.diff(np.array(k), prepend=0).astype("u1").tobytes()).decode())
        out = gzip.compress(json.dumps(d, separators=(",", ":")).encode(), 9, mtime=0)
        with open(os.path.join(dst, os.path.basename(f)), "wb") as o:
            o.write(out)
        print(os.path.basename(f), os.path.getsize(f), "->", len(out))


main(*sys.argv[1:3])
