import math, struct, zlib, os

def sd_round_rect(px, py, cx, cy, hw, hh, r):
    qx = abs(px - cx) - hw + r
    qy = abs(py - cy) - hh + r
    ax, ay = max(qx, 0.0), max(qy, 0.0)
    return math.hypot(ax, ay) + min(max(qx, qy), 0.0) - r

def sd_circle(px, py, cx, cy, r):
    return math.hypot(px - cx, py - cy) - r

def cov(d):
    return min(max(0.5 - d, 0.0), 1.0)

def smooth(t):
    t = min(max(t, 0.0), 1.0)
    return t * t * (3 - 2 * t)

def lerp(a, b, t):
    return (a[0] + (b[0] - a[0]) * t,
            a[1] + (b[1] - a[1]) * t,
            a[2] + (b[2] - a[2]) * t)

def build(size):
    S = float(size)
    k = S / 512.0
    top, bot = (0x93, 0xdd, 0x7c), (0x40, 0x95, 0x45)
    cream, cream2 = (0xfe, 0xf9, 0xea), (0xec, 0xdf, 0xbc)
    trunk = (0xa8, 0x72, 0x3d)
    trunk_d = (0x8d, 0x5c, 0x2e)
    eye = (0x3c, 0x59, 0x38)

    cx, cy = S / 2, S / 2
    hw = S / 2 - 4 * k
    r = 112 * k

    crown = [
        (cx,         cy - 118 * k, 100 * k),
        (cx - 84 * k, cy - 30 * k,  86 * k),
        (cx + 84 * k, cy - 30 * k,  86 * k),
        (cx,         cy - 26 * k,  104 * k),
    ]
    trunk_box = (cx, cy + 104 * k, 26 * k, 66 * k, 13 * k)
    eyes = [(cx - 42 * k, cy - 44 * k, 11 * k), (cx + 42 * k, cy - 44 * k, 11 * k)]

    rows = []
    for y in range(size):
        py = y + 0.5
        row = bytearray()
        row.append(0)
        for x in range(size):
            px = x + 0.5
            a = cov(sd_round_rect(px, py, cx, cy, hw, hw, r))
            if a <= 0:
                row.extend((0, 0, 0, 0))
                continue
            t = min(max((py - (cy - hw)) / (2 * hw), 0.0), 1.0)
            col = lerp(top, bot, t)
            # soft radial light, no hard edge
            d = math.hypot(px - (cx - 70 * k), py - (cy - 90 * k)) / (hw * 1.35)
            col = lerp(col, (255, 255, 255), 0.16 * max(0.0, 1.0 - d) ** 2)

            # trunk first so crown overlaps it
            ct = cov(sd_round_rect(px, py, trunk_box[0], trunk_box[1], trunk_box[2], trunk_box[3], trunk_box[4]))
            if ct > 0:
                shade = smooth((px - (cx - 26 * k)) / (52 * k))
                col = lerp(col, trunk, ct)
                col = lerp(col, trunk_d, ct * shade * 0.55)

            ca = 0.0
            for (ex, ey, er) in crown:
                c = cov(sd_circle(px, py, ex, ey, er))
                if c > ca:
                    ca = c
            if ca > 0:
                col = lerp(col, cream, ca)
                sh = smooth((py - (cy - 34 * k)) / (110 * k))
                col = lerp(col, cream2, ca * sh * 0.62)

            for (ex, ey, er) in eyes:
                c = cov(sd_circle(px, py, ex, ey, er))
                if c > 0:
                    col = lerp(col, eye, c)

            row.extend((int(col[0]), int(col[1]), int(col[2]), int(a * 255)))
        rows.append(bytes(row))
    return b"".join(rows)

def png(path, size, raw):
    def chunk(tag, data):
        c = tag + data
        return struct.pack(">I", len(data)) + c + struct.pack(">I", zlib.crc32(c) & 0xFFFFFFFF)
    ihdr = struct.pack(">IIBBBBB", size, size, 8, 6, 0, 0, 0)
    data = (b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr)
            + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))
    with open(path, "wb") as f:
        f.write(data)

out = os.path.dirname(os.path.abspath(__file__))
for size, name in ((512, "icon-512.png"), (192, "icon-192.png"), (180, "apple-touch-icon.png")):
    png(os.path.join(out, name), size, build(size))
    print("wrote", name, os.path.getsize(os.path.join(out, name)), "bytes")
