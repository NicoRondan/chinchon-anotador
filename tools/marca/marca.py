"""Genera los PNG de la marca "el as de oros" (iconos heredados + graficos de tienda) con la misma
geometria que res/drawable/ic_launcher_foreground.xml (viewport 108)."""
import sys
from PIL import Image, ImageDraw, ImageFont

TINTA = (0x14, 0x21, 0x3D, 255)
CARTULINA = (0xFC, 0xFC, 0xFA, 255)
ORO = (0xF2, 0xC2, 0x30, 255)
SS = 4  # supermuestreo


def marca(px):
    """La marca sobre transparente en un lienzo px x px que equivale al viewport 108."""
    n = px * SS
    k = n / 108.0
    im = Image.new("RGBA", (n, n), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)

    def rr(x, y, w, h, r, fill=None, outline=None, width=0.0):
        hw = width / 2.0
        if outline:
            d.rounded_rectangle([(x - hw) * k, (y - hw) * k, (x + w + hw) * k, (y + h + hw) * k], radius=(r + hw) * k, fill=outline)
            inner = fill if fill else None
            if inner:
                d.rounded_rectangle([(x + hw) * k, (y + hw) * k, (x + w - hw) * k, (y + h - hw) * k], radius=max(r - hw, 0) * k, fill=inner)
        elif fill:
            d.rounded_rectangle([x * k, y * k, (x + w) * k, (y + h) * k], radius=r * k, fill=fill)

    def circ(cx, cy, r, fill):
        d.ellipse([(cx - r) * k, (cy - r) * k, (cx + r) * k, (cy + r) * k], fill=fill)

    rr(36, 28, 36, 52, 4.5, fill=CARTULINA, outline=TINTA, width=1.75)
    rr(39.5, 31.5, 29, 45, 2, fill=CARTULINA, outline=TINTA, width=1.0)
    circ(54, 54, 9.5 + 0.75, TINTA)
    circ(54, 54, 9.5 - 0.75, ORO)
    circ(54, 54, 5.5 + 0.5, TINTA)
    circ(54, 54, 5.5 - 0.5, ORO)
    circ(54, 54, 1.8, TINTA)
    im = im.rotate(6, resample=Image.BICUBIC, center=(n / 2, n / 2))
    return im.resize((px, px), Image.LANCZOS)


def icono(size, forma, zoom=108 / 72.0):
    """Icono heredado: fondo tinta de imprenta + el recorte central de la capa adaptable."""
    lienzo = int(round(size * zoom))
    m = marca(lienzo)
    off = (lienzo - size) // 2
    m = m.crop((off, off, off + size, off + size))
    fondo = Image.new("RGBA", (size, size), TINTA)
    fondo.alpha_composite(m)
    if forma == "lleno":
        return fondo
    mask = Image.new("L", (size * SS, size * SS), 0)
    dm = ImageDraw.Draw(mask)
    if forma == "redondo":
        dm.ellipse([0, 0, size * SS - 1, size * SS - 1], fill=255)
    else:  # cuadrado redondeado heredado
        dm.rounded_rectangle([0, 0, size * SS - 1, size * SS - 1], radius=size * SS * 0.18, fill=255)
    mask = mask.resize((size, size), Image.LANCZOS)
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    out.paste(fondo, (0, 0), mask)
    return out


def feature(font_bold, font_regular):
    w, h = 1024, 500
    im = Image.new("RGBA", (w, h), (0x0D, 0x14, 0x22, 255))
    m = marca(760)
    im.alpha_composite(m, (-70, (h - 760) // 2))
    d = ImageDraw.Draw(im)
    f1 = ImageFont.truetype(font_bold, 104)
    f2 = ImageFont.truetype(font_regular, 34)
    x = 470
    d.text((x, 168), "Chinchón", font=f1, fill=(0xEE, 0xF1, 0xF6, 255))
    d.text((x + 4, 300), "Anotá los puntos, ronda por ronda", font=f2, fill=(0xB3, 0xBC, 0xCB, 255))
    return im.convert("RGB")


if __name__ == "__main__":
    root = sys.argv[1]
    res = root + "/app/src/main/res"
    for dens, s in (("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192)):
        icono(s, "cuadrado").save(f"{res}/mipmap-{dens}/ic_launcher.png", optimize=True)
        icono(s, "redondo").save(f"{res}/mipmap-{dens}/ic_launcher_round.png", optimize=True)
    icono(512, "lleno").save(root + "/store/icon-512.png", optimize=True)
    feature(res + "/font/archivo_extrabold.ttf", res + "/font/archivo_regular.ttf").save(root + "/store/feature-graphic-1024x500.png", optimize=True)
