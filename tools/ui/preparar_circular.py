"""Derivados M10 desde V07; Pillow sólo como herramienta de autoría."""
import hashlib, io, json, sys, zipfile
from pathlib import Path
from PIL import Image

root = Path(__file__).resolve().parents[2]
target = root / 'docs/design/asset-manifest.json'
manifest = json.loads(target.read_text(encoding='utf-8-sig'))
raw = Path(sys.argv[1]).read_bytes()
assert hashlib.sha256(raw).hexdigest() == manifest['package_sha256']
boxes = {'circular-road.png': (1100, 800), 'central-warehouse.png': (480, 300), 'truck-top-down.png': (96, 240)}
with zipfile.ZipFile(io.BytesIO(raw)) as package:
    for item in manifest['derivatives']:
        name = Path(item['original']).name
        if name not in boxes: continue
        original = package.read(item['original'])
        assert hashlib.sha256(original).hexdigest() == item['original_sha256']
        image = Image.open(io.BytesIO(original)).convert('RGBA')
        bounds = image.getchannel('A').point(lambda a: 255 if a > 8 else 0).getbbox()
        l,t,r,b = bounds
        pad = max(4, round(max(r-l,b-t)*.025))
        bounds = (max(0,l-pad),max(0,t-pad),min(image.width,r+pad),min(image.height,b+pad))
        image = image.crop(bounds)
        image.thumbnail(boxes[name], Image.Resampling.LANCZOS)
        destination = root / item['proposed_destination']
        destination.parent.mkdir(parents=True, exist_ok=True)
        image.save(destination, optimize=True, compress_level=9)
        data = destination.read_bytes()
        item.update(status='production-M10',dimensions=list(image.size),bytes=len(data),sha256=hashlib.sha256(data).hexdigest(),crop_box=list(bounds),alpha_threshold=8,display_box=[v//2 for v in boxes[name]])
manifest['production_bytes'] = sum(i['bytes'] for i in manifest['derivatives'] if i['status'].startswith('production-'))
target.write_text(json.dumps(manifest,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
print(manifest['production_bytes'])
