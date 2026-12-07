"""Codifica snapshots JavaFX reales M20; no crea cuadros ni recursos productivos."""
from pathlib import Path
from PIL import Image, ImageDraw
import sys,json,hashlib
source,dest=map(Path,sys.argv[1:3]);dest.mkdir(parents=True,exist_ok=True)
entries=[]
for name in ('splash','tema','avisos'):
    paths=sorted((source/name).glob('*.png'))
    times=list(map(int,(source/name/'tiempos-ms.txt').read_text().splitlines()))
    assert len(paths)==len(times)>=2
    frames=[Image.open(p).convert('RGB') for p in paths]
    size=(max(f.width for f in frames),max(f.height for f in frames))
    padded=[]
    for frame in frames:
        canvas=Image.new('RGB',size,'#102420');canvas.paste(frame,(0,0));padded.append(canvas)
    frames=padded  # Sólo margen para diferencias de área cliente al cambiar la escena inicial.
    durations=[max(10,times[i+1]-times[i]) for i in range(len(times)-1)]+[600]
    target=dest/f'M20-{name}.gif'
    frames[0].save(target,save_all=True,append_images=frames[1:],duration=durations,loop=0,optimize=False,disposal=2)
    entries.append({'file':target.name,'source_frames':len(frames),'observed_span_ms':times[-1]-times[0],
                    'last_frame_review_hold_ms':600,'sha256':hashlib.sha256(target.read_bytes()).hexdigest()})
for theme in ('claro','noche'):
    routes=('registro','arreglo','simulacion','turnos','historial','configuracion')
    sizes=(900,1120,1366,1920)
    canvas=Image.new('RGB',(1920,6*350),'#102420' if theme=='noche' else '#f4f4f0');draw=ImageDraw.Draw(canvas)
    for row,route in enumerate(routes):
        for col,size in enumerate(sizes):
            file=source/f'{theme}-{route}-{size}.png';img=Image.open(file).convert('RGB');img.thumbnail((472,315))
            canvas.paste(img,(col*480,row*350+25));draw.text((col*480+4,row*350+5),f'{route} / {size}',fill='white' if theme=='noche' else '#254b43')
    canvas.save(dest/f'M20-contacto-{theme}.jpg',quality=92)
(dest/'grabaciones.json').write_text(json.dumps(entries,ensure_ascii=False,indent=2),'utf-8')
print(entries)
