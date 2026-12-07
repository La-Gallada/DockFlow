"""Codifica capturas reales de la sonda M18 respetando sus tiempos observados.
Uso: python tools/ui/crear_gif_motion.py DIRECTORIO_SONDA DIRECTORIO_SALIDA
Requiere Pillow sólo en la máquina de evidencias; no es dependencia productiva.
"""
from pathlib import Path
from PIL import Image
import sys, json, hashlib
source, dest = map(Path, sys.argv[1:3])
dest.mkdir(parents=True, exist_ok=True)
manifest=[]
for level in ('FULL','REDUCED','OFF'):
    paths=sorted((source/level).glob('*.png'))
    times=list(map(int,(source/level/'tiempos-ms.txt').read_text().splitlines()))
    assert len(paths)==len(times)>10
    frames=[Image.open(p).convert('RGB') for p in paths]
    palette=frames[len(frames)//2].quantize(colors=256)
    frames=[f.quantize(palette=palette) for f in frames]
    durations=[max(10, times[i+1]-times[i]) for i in range(len(times)-1)]+[250]
    target=dest/('M18-'+level+'.gif')
    frames[0].save(target,save_all=True,append_images=frames[1:],duration=durations,loop=0,optimize=False,disposal=2)
    with Image.open(target) as check:
        assert check.n_frames>=3  # Pillow fusiona cuadros idénticos conservando la duración.
        manifest.append(dict(archivo=target.name,sha256=hashlib.sha256(target.read_bytes()).hexdigest(),
            bytes=target.stat().st_size,cuadros=check.n_frames,resolucion=check.size,
            escenario='Llegada, salida, demostración, automático 0.5 s, cambio a 0.25 s y pausa. Controles JavaFX accionados por sonda.',
            origen='Snapshots reales de la pantalla Simulación; sin maquetas. Tiempo observado, último cuadro retenido 250 ms.'))
(dest/'manifiesto-gif.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2),encoding='utf-8')
print(json.dumps(manifest,ensure_ascii=False,indent=2))

