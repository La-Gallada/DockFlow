"""Tonos originales DockFlow. Sólo construcción: biblioteca estándar, PCM mono 22050 Hz."""
from pathlib import Path
import math, struct, wave, hashlib, json
root=Path(__file__).resolve().parents[2]
target=root/'dockflow-ui/src/main/resources/audio'
target.mkdir(parents=True,exist_ok=True)
tones={'register':[(660,.09),(880,.11)],'attend':[(784,.10),(659,.13)],
       'warning':[(330,.16)],'notice':[(740,.12)],'startup':[(523,.07),(659,.07),(784,.10)]}
entries=[]
for name,notes in tones.items():
    data=bytearray()
    for frequency,duration in notes:
        count=int(22050*duration)
        for i in range(count):
            envelope=math.sin(math.pi*i/(count-1))**2
            data+=struct.pack('<h',int(32767*.22*envelope*math.sin(2*math.pi*frequency*i/22050)))
    path=target/(name+'.wav')
    with wave.open(str(path),'wb') as w:
        w.setnchannels(1);w.setsampwidth(2);w.setframerate(22050);w.writeframes(data)
    entries.append({'path':path.relative_to(root).as_posix(),'bytes':path.stat().st_size,
        'sha256':hashlib.sha256(path.read_bytes()).hexdigest(),'sample_rate':22050,'channels':1,
        'bits':16,'seconds':len(data)/44100,'origin':'Síntesis sinusoidal original; tools/ui/generar_audio.py'})
manifest=root/'docs/design/asset-manifest.json'
value=json.loads(manifest.read_text('utf-8'));value['motion_audio']=entries
manifest.write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n','utf-8')
print('WAV bytes:',sum(e['bytes'] for e in entries))
