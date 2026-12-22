"""Exports the web images of the game from the print files.

Run only when the cards change:
    pip install pymupdf pillow
    python export_images.py CARDS_IT.pdf CARDS_EN.pdf CARDS_PT.pdf ../src/main/resources/static/img
"""
import os
import sys

import pymupdf
from PIL import Image

IT, EN, PT, OUT = sys.argv[1:5]
BOARD_WIDTH = 240    # cards on the board: sharp up to 120 CSS pixels on a retina display
READ_WIDTH = 360     # special cards have text to read
QUALITY = 80

COLORS = ["orange", "green", "yellow", "purple"]
CARGO = ["food", "flour", "textiles", "timber", "minerals"]
SPECIAL = ["horse", "mule", "wheel", "map", "cart", "signpost", "inn", "caravan", "decrees"]
TERRAIN = {
    "cross": 70, "junction-nes": 72, "junction-esw": 76, "bend-sw": 80, "bend-es": 88, "straight-ns": 96,
    "straight-ew": 104, "paved-esw": 112, "paved-nes": 114, "ford": 116, "narrow-ew": 120, "narrow-ns": 122,
    "narrow-es": 124, "narrow-sw": 126, "landslide": 128, "merchant-right": 132, "merchant-left": 134,
    "customs-esw-w": 136, "customs-esw-e": 138, "customs-nes-n": 140, "customs-nsw-n": 142,
}


def export(doc, page, name, width=BOARD_WIDTH):
    """Renders a card without its bleed."""
    box = doc[page].trimbox
    zoom = 2 * width / box.width
    pix = doc[page].get_pixmap(matrix=pymupdf.Matrix(zoom, zoom), clip=box)
    image = Image.frombytes("RGB", (pix.width, pix.height), pix.samples)
    image = image.resize((width, round(width * box.height / box.width)), Image.LANCZOS)
    path = os.path.join(OUT, name + ".webp")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    image.save(path, quality=QUALITY, method=6)


cards = pymupdf.open(IT)
for i, color in enumerate(COLORS):
    export(cards, 2 * i, f"character/{color}-male")
    export(cards, 2 * i + 1, f"character/{color}-female")
    for j, cargo in enumerate(CARGO):
        export(cards, 30 + 8 * j + 2 * i, f"cargo/{color}-{cargo}")
export(cards, 8, "city/primiero")
export(cards, 10, "city/feltre")
export(cards, 71, "back/terrain")
export(cards, 13, "back/special")
for design, page in TERRAIN.items():
    export(cards, page, "terrain/" + design)
for language, source in (("it", IT), ("en", EN), ("pt", PT)):
    document = pymupdf.open(source)
    for i, card in enumerate(SPECIAL):
        export(document, 12 + 2 * i, f"special/{language}/{card}", READ_WIDTH)
