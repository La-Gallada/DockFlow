"""Identidad de ventana M12: geometría del isotipo nativo del sidebar, sin IA.

Pillow es una herramienta de autoría; no es dependencia de ejecución de DockFlow.
El maestro se rasteriza desde geometría a 512 px; todos los inferiores derivan de él.
"""
from pathlib import Path
import hashlib
import json
from PIL import Image, ImageDraw

root = Path(__file__).resolve().parents[2]
destination = root / 'dockflow-ui/src/main/resources/branding'
destination.mkdir(parents=True, exist_ok=True)
scale = 4
canvas = Image.new('RGBA', (512*scale, 512*scale))
draw = ImageDraw.Draw(canvas)
draw.rounded_rectangle((0, 0, 512*scale-1, 512*scale-1), radius=96*scale, fill='#147c72')
def diamond(cx, cy, radius, color):
    draw.polygon([(cx*scale, (cy-radius)*scale), ((cx+radius)*scale, cy*scale),
                  (cx*scale, (cy+radius)*scale), ((cx-radius)*scale, cy*scale)], fill=color)
# Misma relación 2:1 y desplazamiento del emblema de AppShell.
diamond(236, 236, 150, '#f4f4f0')
diamond(315.5, 315.5, 75, '#b86a4c')
master = canvas.resize((512, 512), Image.Resampling.LANCZOS)
records = []
for size in (512, 256, 128, 64, 48, 32, 16):
    image = master if size == 512 else master.resize((size, size), Image.Resampling.LANCZOS)
    file = destination / f'dockflow-icon-{size}.png'
    image.save(file, optimize=True)
    records.append({'path': file.relative_to(root).as_posix(), 'size': [size, size],
                    'bytes': file.stat().st_size, 'sha256': hashlib.sha256(file.read_bytes()).hexdigest(),
                    'usage': 'Stage.getIcons desde classpath'})
ico = destination / 'dockflow.ico'
master.save(ico, format='ICO', sizes=[(s, s) for s in (16, 32, 48, 64, 128, 256)])
records.append({'path': ico.relative_to(root).as_posix(), 'sizes': [16, 32, 48, 64, 128, 256],
                'bytes': ico.stat().st_size, 'sha256': hashlib.sha256(ico.read_bytes()).hexdigest(),
                'usage': 'Reservado para jpackage M15; no implica empaquetado nativo realizado'})
manifest_path = root / 'docs/design/asset-manifest.json'
manifest = json.loads(manifest_path.read_text(encoding='utf-8-sig'))
manifest['application_identity'] = {'source': 'Geometría nativa de AppShell, identidad original de Val',
    'authorization': 'Ampliación explícita de M12: icono oficial',
    'palette': ['#147c72', '#f4f4f0', '#b86a4c'], 'files': records}
manifest_path.write_text(json.dumps(manifest, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
print(sum(r['bytes'] for r in records))
