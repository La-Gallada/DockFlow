"""Codifica la secuencia académica real de M19. Pillow sólo para evidencias privadas."""
from pathlib import Path
from PIL import Image
import sys,json,hashlib
source,dest=map(Path,sys.argv[1:3]);dest.mkdir(parents=True,exist_ok=True)
paths=sorted((source/'CP').glob('*.png'))
times=list(map(int,(source/'CP'/'tiempos-ms.txt').read_text().splitlines()))
assert len(paths)==len(times)>50
frames=[Image.open(p).convert('RGB') for p in paths]
canvas_size=(max(f.width for f in frames),max(f.height for f in frames))
padded=[]
for frame in frames:
    canvas=Image.new('RGB',canvas_size,'white');canvas.paste(frame,(0,0));padded.append(canvas)
frames=padded
palette=frames[len(frames)//2].quantize(colors=256)
frames=[f.quantize(palette=palette) for f in frames]
durations=[max(10,times[i+1]-times[i]) for i in range(len(times)-1)]+[850]
target=dest/'M19-CP01-CP04.gif'
frames[0].save(target,save_all=True,append_images=frames[1:],duration=durations,loop=0,optimize=False,disposal=2)
with Image.open(target) as image:
    assert image.n_frames>15
    result=dict(archivo=target.name,bytes=target.stat().st_size,sha256=hashlib.sha256(target.read_bytes()).hexdigest(),cuadros=image.n_frames,resolucion=image.size,
        origen='Snapshots reales del panel didáctico JavaFX; controles accionados por sonda. No mockup ni grabación manual. Lienzo blanco uniforme para alturas variables, sin escalar ni recortar los cuadros.',
        escenario='N=3: A,B,C; rechazar D; atender A; insertar D en cero; atender B,C,D; llenar A,B,C y vaciar; insertar D de nuevo sin reinicio.',
        tiempo='500 ms iniciales; una acción cada 850 ms según pulsos reales; último cuadro retenido 850 ms.')
(dest/'manifiesto-gif.json').write_text(json.dumps(result,ensure_ascii=False,indent=2),encoding='utf-8');print(json.dumps(result,ensure_ascii=False,indent=2))

