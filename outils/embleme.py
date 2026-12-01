"""Emblème de Palabre : l'arbre à palabres, dont le feuillage est fait de cases d'awalé."""
import math, sys
from PIL import Image, ImageDraw, ImageFilter

INDIGO = (27, 31, 78); INDIGO2 = (43, 50, 120); NIGHT = (16, 18, 48)
SAFFRON = (255, 176, 46); ORANGE = (240, 106, 37); CREAM = (255, 244, 220); DEEP = (20, 22, 58)

def emblem(size, bg=True, pad=0.0):
    k = 4; n = size * k
    im = Image.new("RGBA", (n, n), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    if bg:
        # fond indigo en dégradé + trame ndop (petits losanges)
        g = Image.new("RGBA", (n, n))
        gd = ImageDraw.Draw(g)
        for y in range(n):
            t = y / n
            gd.line([(0, y), (n, y)], fill=tuple(int(INDIGO2[i] * (1 - t) + NIGHT[i] * t) for i in range(3)) + (255,))
        im = g; d = ImageDraw.Draw(im)
        step = n // 12
        for j in range(13):
            for i in range(13):
                cx = i * step + (step // 2 if j % 2 else 0); cy = j * step
                r = step * 0.11
                d.polygon([(cx, cy - r), (cx + r, cy), (cx, cy + r), (cx - r, cy)], fill=(70, 80, 160, 255) if False else tuple(min(255, c + 16) for c in im.getpixel((min(n - 1, max(0, int(cx))), min(n - 1, max(0, int(cy)))))[:3]) + (255,))
    s = n * (1 - 2 * pad); o = n * pad
    def P(x, y): return (o + x * s, o + y * s)
    def C(x, y, r, fill): d.ellipse([o + (x - r) * s, o + (y - r) * s, o + (x + r) * s, o + (y + r) * s], fill=fill)
    # soleil safran
    C(0.5, 0.52, 0.385, ORANGE + (255,)); C(0.5, 0.52, 0.352, SAFFRON + (255,))
    # tronc (baobab) : large à la base, resserré, puis branches
    trunk = [P(0.375, 0.845), P(0.43, 0.70), P(0.44, 0.58), P(0.345, 0.47), P(0.395, 0.44), P(0.47, 0.52),
             P(0.475, 0.40), P(0.525, 0.40), P(0.53, 0.52), P(0.605, 0.44), P(0.655, 0.47), P(0.56, 0.58), P(0.57, 0.70), P(0.625, 0.845)]
    d.polygon(trunk, fill=DEEP + (255,))
    # feuillage : six cases d'awalé en arc, chacune avec ses graines
    pits = [(0.235, 0.455, 0.09), (0.33, 0.30, 0.096), (0.50, 0.215, 0.102), (0.67, 0.30, 0.096), (0.765, 0.455, 0.09), (0.50, 0.40, 0.084)]
    for (x, y, r) in pits:
        C(x, y, r + 0.016, DEEP + (255,)); C(x, y, r, CREAM + (255,))
    seeds = [3, 4, 5, 4, 3, 2]
    for (x, y, r), c in zip(pits, seeds):
        for q in range(c):
            a = 2 * math.pi * q / c - math.pi / 2
            rr = r * (0.0 if c == 1 else 0.46)
            C(x + rr * math.cos(a), y + rr * math.sin(a), r * 0.2, ORANGE + (255,))
    return im.resize((size, size), Image.LANCZOS)

if __name__ == "__main__":
    out = sys.argv[1]
    emblem(1024).save(out + "/icone-1024.png")
    emblem(1024, bg=False).save(out + "/embleme-1024.png")
