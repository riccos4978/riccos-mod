"""Tronchi dell'olivo secondo la guida: corteccia a placche attorcigliate, scortecciato con venatura a fiamma, cime con anelli storti."""
import math, random, colorsys
from PIL import Image
O = '/tmp/olivo/out/'


def hsv(c):
    return colorsys.rgb_to_hsv(*[v / 255 for v in c])


def rgb(h, s, v):
    return tuple(int(round(max(0, min(1, x)) * 255)) for x in colorsys.hsv_to_rgb(h % 1, max(0, min(1, s)), max(0, min(1, v))))


def rampa(base, caldo=0.015):
    h, s, v = hsv(base)
    return {'L': rgb(h + caldo, s * 0.55, v * 1.30), 'l': rgb(h + caldo * .5, s * 0.75, v * 1.14), 'b': rgb(h, s, v),
            'm': rgb(h - caldo * .5, s * 1.15, v * 0.84), 'd': rgb(h - caldo, s * 1.3, v * 0.66), 'O': rgb(h - caldo * 1.5, s * 1.5, v * 0.46)}


CORT = rampa((140, 136, 118), 0.03)   # più chiara e argentata del salice
LEGNO = {'O': (94, 64, 40), 'd': (138, 102, 68), 'm': (171, 135, 95), 'b': (195, 162, 122), 'l': (213, 185, 146), 'L': (230, 210, 176)}


def corteccia(seed=7):
    r = random.Random(seed); im = Image.new('RGBA', (16, 16)); p = im.load()
    crepe = [0, 5, 10]
    for y in range(16):
        ond = [c + round(1.3 * math.sin((y / 16) * 2 * math.pi + k * 1.7)) for k, c in enumerate(crepe)]
        for x in range(16):
            dist = min(min((x - c) % 16, (c - x) % 16) for c in ond)
            sx = min(((x - c) % 16) for c in ond)
            if dist == 0: c = 'O' if r.random() < .75 else 'd'
            elif sx == 1: c = 'l' if r.random() < .7 else 'L'
            elif dist == 1: c = 'd'
            else:
                k = r.random(); c = 'b' if k < .5 else 'm' if k < .8 else 'l'
            p[x, y] = CORT[c] + (255,)
        for (yy, x0) in ((3, 1), (7, 12), (10, 6), (14, 9)):
            if y == yy:
                for i in range(4): p[(x0 + i) % 16, y] = CORT['O' if i in (1, 2) else 'd'] + (255,)
            if y == (yy + 1) % 16:
                for i in range(4): p[(x0 + i) % 16, y] = CORT['l'] + (255,)
    nx, ny = 11, 6
    for (dx, dy), c in {(0, -1): 'd', (-1, 0): 'd', (1, 0): 'm', (0, 1): 'm', (0, 0): 'O', (-1, -1): 'l', (1, -1): 'd', (-1, 1): 'd', (1, 1): 'd'}.items():
        p[(nx + dx) % 16, ny + dy] = CORT[c] + (255,)
    return im


def scortecciato(seed=8):
    r = random.Random(seed); im = Image.new('RGBA', (16, 16)); p = im.load()
    for y in range(16):
        for x in range(16):
            t = y / 16 * 2 * math.pi
            u = x + 1.6 * math.sin(t + x * 0.35) + 0.9 * math.sin(2 * t + 1.2)
            ex, ey = 10.5, 9.0; d = math.hypot((x - ex) * 1.3, (y - ey) * 0.8)
            if d < 3.2: u += 2.2 * (3.2 - d) / 3.2 * math.copysign(1, x - ex)
            c = ['d', 'b', 'l', 'b'][int(u * 0.9) % 4]
            if c == 'l' and r.random() < .25: c = 'L'
            if c == 'b' and r.random() < .15: c = 'm'
            p[x, y] = LEGNO[c] + (255,)
    p[10, 9] = LEGNO['O'] + (255,); p[11, 9] = LEGNO['d'] + (255,)
    return im


def tondo(seed, conCorteccia):
    r = random.Random(seed); im = Image.new('RGBA', (16, 16)); p = im.load()
    cx, cy = 7.3, 8.4; ang = r.random() * 6.28
    for y in range(16):
        for x in range(16):
            bordo = min(x, y, 15 - x, 15 - y)
            if conCorteccia and bordo == 0:
                p[x, y] = CORT['l' if y == 0 else 'O' if y == 15 else 'd' if x == 15 else r.choice('bm')] + (255,); continue
            if conCorteccia and bordo == 1 and r.random() < .35:
                p[x, y] = CORT[r.choice('dm')] + (255,); continue
            if not conCorteccia and bordo == 0:
                p[x, y] = LEGNO['l' if y == 0 else 'O' if y == 15 else 'd' if x == 15 else 'm'] + (255,); continue
            dx, dy = (x - cx) / 1.08, (y - cy) / 0.94
            a = math.atan2(dy, dx); d = math.hypot(dx, dy) + 0.35 * math.sin(3 * a + ang) + 0.2 * math.sin(5 * a + 1.3) + 0.25 * r.random()
            k = int(d / 1.05); c = 'd' if k % 3 == 2 else 'l' if k % 3 == 0 else 'b'
            if k == 0: c = 'm'
            p[x, y] = LEGNO[c] + (255,)
    a = ang + 1.0
    for k in range(2, 7):
        x = int(round(cx + math.cos(a) * k)); y = int(round(cy + math.sin(a) * k))
        if 1 <= x <= 14 and 1 <= y <= 14: p[x, y] = LEGNO['O'] + (255,)
    return im


corteccia().save(O + 'olive_log.png'); scortecciato().save(O + 'stripped_olive_log.png')
tondo(5, True).save(O + 'olive_log_top.png'); tondo(5, False).save(O + 'stripped_olive_log_top.png')
