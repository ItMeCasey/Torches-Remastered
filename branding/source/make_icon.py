"""Draws the Torches Remastered icon as 32x32 pixel art
(four colorized utility torches in the ItMeCasey #181626 stepped-rounded frame).

Run from the repository root: python branding/source/make_icon.py
Writes branding/icon/icon_<size>.png and branding/icon/icon.svg.
"""
import math
from pathlib import Path
from PIL import Image

N = 32
OUT = Path(__file__).resolve().parent.parent / "icon"

BG = (24, 22, 38)
BG_EDGE = (46, 42, 70)
BG_TOP = (58, 54, 88)

px = [[None] * N for _ in range(N)]


def put(x, y, c):
    if 0 <= x < N and 0 <= y < N:
        px[y][x] = c


# Background tile with stepped rounded corners
R = 4
for y in range(N):
    for x in range(N):
        cx = min(max(x, R - 0.5), N - R - 0.5)
        cy = min(max(y, R - 0.5), N - R - 0.5)
        if math.hypot(x - cx, y - cy) <= R:
            px[y][x] = BG
for y in range(N):
    for x in range(N):
        if px[y][x] is None:
            continue
        edge = any(
            not (0 <= x + dx < N and 0 <= y + dy < N) or px[y + dy][x + dx] is None
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))
        )
        if edge:
            px[y][x] = BG_TOP if y < N // 2 else BG_EDGE


def draw_torch(x, y_top, rim, mid, core):
    # 2px wide flame + 2px wide wooden shaft
    put(x, y_top, mid); put(x + 1, y_top, core)
    put(x, y_top + 1, core); put(x + 1, y_top + 1, mid)
    put(x, y_top + 2, mid); put(x + 1, y_top + 2, rim)
    put(x, y_top + 3, rim); put(x + 1, y_top + 3, rim)
    # Glow aura pixels
    for gy in range(y_top - 1, y_top + 3):
        if px[gy][x - 1] == BG:
            put(x - 1, gy, (rim[0] // 2 + 12, rim[1] // 2 + 11, rim[2] // 2 + 19))
        if px[gy][x + 2] == BG:
            put(x + 2, gy, (rim[0] // 2 + 12, rim[1] // 2 + 11, rim[2] // 2 + 19))
    # Wooden shaft
    for dy in range(4, 14):
        put(x, y_top + dy, (134, 98, 60) if dy % 2 == 0 else (107, 77, 46))
        put(x + 1, y_top + dy, (74, 52, 32) if dy % 3 == 0 else (107, 77, 46))


# 4 staggered utility torches: Mob (Red), Creature (Green), Sanctuary (Gold), Chrono (Cyan)
draw_torch(5, 11, (139, 26, 26), (224, 62, 62), (255, 160, 140))
draw_torch(11, 8, (22, 122, 64), (46, 204, 113), (170, 255, 200))
draw_torch(19, 8, (154, 116, 6), (241, 196, 15), (255, 245, 175))
draw_torch(25, 11, (27, 127, 149), (46, 196, 214), (180, 246, 255))

# Corner highlight ticks
for (x, y) in [(3, 3), (4, 3), (3, 4), (28, 3), (27, 3), (28, 4), (3, 28), (4, 28), (3, 27)]:
    put(x, y, (180, 246, 255))

OUT.mkdir(parents=True, exist_ok=True)
base = Image.new("RGBA", (N, N), (0, 0, 0, 0))
for y in range(N):
    for x in range(N):
        if px[y][x] is not None:
            base.putpixel((x, y), (*px[y][x], 255))

for size in (32, 128, 256, 512, 1024):
    resized = base.resize((size, size), Image.NEAREST)
    resized.save(OUT / f"icon_{size}.png")

rects = []
for y in range(N):
    for x in range(N):
        c = px[y][x]
        if c is not None:
            rects.append(f'<rect x="{x}" y="{y}" width="1" height="1" fill="rgb({c[0]},{c[1]},{c[2]})"/>')
svg = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {N} {N}" shape-rendering="crispEdges">\n' + "\n".join(rects) + "\n</svg>\n"
(OUT / "icon.svg").write_text(svg, encoding="utf-8")
print("wrote pixel-art icons to", OUT)
