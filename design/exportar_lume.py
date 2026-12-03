"""Exporta as camadas do SVG do Lume para o Compose e os ícones de instalação.
Executar com Python 3 e Pillow após editar design/Lume.svg.
"""
from pathlib import Path
from xml.etree import ElementTree as ET
import json
import re
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
SVG = ET.parse(ROOT / "design/Lume.svg").getroot()
NS = "{http://www.w3.org/2000/svg}"
LAYERS = {g.attrib["id"]: [p.attrib["d"] for p in g.findall(NS + "path")]
          for g in SVG.findall(NS + "g")}
EYES = [name for name in LAYERS if name.startswith("olhos_")]
KOTLIN = ROOT / "shared/src/commonMain/kotlin/org/example/condominio/presentation/components"
WEB = ROOT / "webApp/src/webMain/resources"
ANDROID = ROOT / "androidApp/src/main/res"
DESKTOP = ROOT / "desktopApp/icons"
DESKTOP.mkdir(exist_ok=True)
BODY = "#E25D44"
FACE = "#FDF6E4"

def save(path, content):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(content + "\n", encoding="utf-8")

def quoted(value):
    return json.dumps(value, ensure_ascii=False)

layers = "\n".join("    " + quoted(k) + " to listOf(\n" +
                   ",\n".join("        " + quoted(path) for path in paths) + "\n    ),"
                   for k, paths in LAYERS.items())
save(KOTLIN / "TracosLume.kt", """package org.example.condominio.presentation.components

// Gerado a partir de design/Lume.svg por design/exportar_lume.py.
internal val tracosLume = mapOf(
""" + layers + "\n)")

def silhouette(data):
    # Todos os contornos originais do protótipo usam Béziers cúbicas absolutas.
    tokens = iter(re.findall(r"[a-zA-Z]|-?\d+(?:\.\d+)?", data))
    points = []
    for t in tokens:
        if t == "M":
            points.append(complex(float(next(tokens)), float(next(tokens))))
        elif t == "C":
            start = points[-1]
            c1, c2, end = [complex(float(next(tokens)), float(next(tokens))) for _ in range(3)]
            for step in range(1, 17):
                u = step / 16
                points.append((1-u)**3*start + 3*(1-u)**2*u*c1 + 3*(1-u)*u*u*c2 + u**3*end)
        elif t != "Z":
            raise ValueError("Comando de traçado incompatível: " + t)
    return points

# A cabeça com os dois olhos continua legível no favicon de 16 px.
shapes = [(p, color) for key, color in [("cabeca", BODY), ("olhos_normal", FACE)] for p in LAYERS[key]]
polygons = [(silhouette(p), col) for p, col in shapes]
head = polygons[0][0]
left, right = min(z.real for z in head), max(z.real for z in head)
top, bottom = min(z.imag for z in head), max(z.imag for z in head)
center = complex((left+right)/2, (top+bottom)/2)
span = max(right-left, bottom-top) / .82
origin = center - complex(span/2, span/2)

paths = "".join('<path fill="' + color + '" d="' + data + '"/>' for data, color in shapes)
save(WEB / "lume.svg", f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{origin.real:g} {origin.imag:g} {span:g} {span:g}"><title>Lume</title>{paths}</svg>')

canvas = Image.new("RGBA", (1024,1024))
draw = ImageDraw.Draw(canvas)
for pts, color in polygons:
    draw.polygon([((z.real-origin.real)*1024/span,(z.imag-origin.imag)*1024/span) for z in pts],fill=color)
canvas.save(DESKTOP / "lume.png")
canvas.save(DESKTOP / "lume.ico", sizes=[(n,n) for n in [16,24,32,48,64,128,256]])
canvas.save(DESKTOP / "lume.icns")
canvas.resize((180,180),Image.Resampling.LANCZOS).save(WEB / "lume-touch.png")

def android_vector(view, content_scale, background=False):
    scale = content_scale/span
    dx, dy = view/2-center.real*scale, view/2-center.imag*scale
    base = f'<path android:fillColor="#FFF6E4" android:pathData="M0,0 H{view} V{view} H0 Z"/>' if background else ""
    elements = "\n".join(f'<path android:fillColor="{c}" android:pathData="{p}"/>' for p,c in shapes)
    return f'<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="{view}dp" android:height="{view}dp" android:viewportWidth="{view}" android:viewportHeight="{view}">{base}<group android:translateX="{dx:.5f}" android:translateY="{dy:.5f}" android:scaleX="{scale:.6f}" android:scaleY="{scale:.6f}">{elements}</group></vector>'

save(ANDROID / "drawable-v24/ic_launcher_foreground.xml", android_vector(108,72))
for filename in ["ic_launcher","ic_launcher_round"]:
    save(ANDROID / "mipmap-anydpi" / (filename+".xml"), android_vector(48,47))
    for density,n in [("mdpi",48),("hdpi",72),("xhdpi",96),("xxhdpi",144),("xxxhdpi",192)]:
        canvas.resize((n,n),Image.Resampling.LANCZOS).save(ANDROID / ("mipmap-"+density) / (filename+".png"))
