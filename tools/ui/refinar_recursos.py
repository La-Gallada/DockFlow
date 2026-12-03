"""VP01: derivados desde originales V07, recortando sólo márgenes alfa.
Uso: python tools/ui/refinar_recursos.py paquete.zip
Requiere Pillow de autoría; no agrega dependencias al runtime.
"""
import hashlib
import io
import json
from pathlib import Path
import sys
import zipfile
from PIL import Image

root = Path(__file__).resolve().parents[2]
manifest_path = root / "docs/design/asset-manifest.json"
manifest = json.loads(manifest_path.read_text(encoding="utf-8-sig"))
archive = Path(sys.argv[1]).read_bytes()
assert hashlib.sha256(archive).hexdigest() == manifest["package_sha256"], "ZIP distinto de V07"
with zipfile.ZipFile(io.BytesIO(archive)) as package:
    for item in manifest["derivatives"]:
        if item["status"] != "production-M09":
            continue
        raw = package.read(item["original"])
        assert hashlib.sha256(raw).hexdigest() == item["original_sha256"]
        image = Image.open(io.BytesIO(raw)).convert("RGBA")
        # Ignorar alfa prácticamente invisible al medir, preservar margen alrededor.
        bounds = image.getchannel("A").point(lambda a: 255 if a > 8 else 0).getbbox()
        left, top, right, bottom = bounds
        pad = max(4, round(max(right-left, bottom-top) * .025))
        bounds = (max(0,left-pad), max(0,top-pad), min(image.width,right+pad), min(image.height,bottom+pad))
        image = image.crop(bounds)
        original = item["original"]
        box = (64,64)
        if "/kpi/" in original: box = (192,192)
        elif "sidebar-warehouse" in original: box = (720,480)
        elif "cargo-truck-side" in original: box = (460,180)
        image.thumbnail(box, Image.Resampling.LANCZOS)
        destination = root / item["proposed_destination"]
        image.save(destination, optimize=True, compress_level=9)
        encoded = destination.read_bytes()
        item.update(dimensions=list(image.size), bytes=len(encoded), sha256=hashlib.sha256(encoded).hexdigest(),
                    crop_box=list(bounds), alpha_threshold=8, derivative_revision="M09-VP01",
                    display_box=[box[0]//2,box[1]//2])
manifest["production_bytes"] = sum(i["bytes"] for i in manifest["derivatives"] if i["status"].startswith("production-"))
manifest_path.write_text(json.dumps(manifest,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
print("Producción PNG:",manifest["production_bytes"],"bytes")
