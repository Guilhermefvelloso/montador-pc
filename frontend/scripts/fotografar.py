"""Gera a imagem de cada peça a partir do modelo 3D dela.

Uso, com o projeto ligado pelo desenvolver.bat:
    pip install playwright pillow && playwright install chromium
    python scripts/fotografar.py
"""
import io
import json
import os
import urllib.request
from pathlib import Path

from PIL import Image
from playwright.sync_api import sync_playwright

SITE = "http://localhost:5173"
DESTINO = Path(__file__).parent.parent / "public" / "pecas"

with urllib.request.urlopen(f"{SITE}/api/pecas") as resposta:
    codigos = [p["codigo"] for p in json.load(resposta)]

with sync_playwright() as p:
    navegador = p.chromium.launch(
        executable_path=os.environ.get("CHROME"),
        args=["--no-sandbox", "--ignore-gpu-blocklist", "--enable-unsafe-swiftshader"],
    )
    pagina = navegador.new_page(viewport={"width": 1280, "height": 1024})
    for codigo in codigos:
        pagina.goto(f"{SITE}/estudio.html?peca={codigo}")
        pagina.wait_for_selector("canvas")
        pagina.wait_for_timeout(1800)
        foto = Image.open(io.BytesIO(pagina.screenshot(omit_background=True)))
        foto = foto.crop(foto.getbbox())
        foto.thumbnail((900, 640))
        foto.save(DESTINO / f"{codigo}.webp", quality=86)
        print(codigo)
    navegador.close()
