"""Prepara derivados V07 fuera del repositorio. Requiere Pillow sólo en autoría.

Uso: python tools/ui/preparar_recursos.py paquete.zip directorio_externo
No copia recursos a producción ni modifica originales. El manifiesto no incluye
rutas personales. Las láminas de contraste son diagnósticas, no nuevos diseños.
"""
import hashlib
import io
import json
from pathlib import Path
import sys
import zipfile
from PIL import Image, ImageDraw

EXPECTED = "07b8be14c2bb87137ed22ac9f33df84e55e8789ebcb49f1d8c46a996aaa9dcf4"


def selection(name):
    if name.startswith("assets/sidebar/icons/"):
        return (24, 24, "M09", "icons/navigation", "Navegación con texto nativo")
    if name.endswith("sidebar-warehouse-truck.png"):
        return (240, 180, "M09", "illustrations/shared", "Pie lateral decorativo")
    if name.startswith("assets/kpi/") and not name.endswith("yard-occupancy.png"):
        return (64, 64, "M09", "icons/kpi", "Acompañamiento del valor contractual")
    if name.startswith("assets/registration/icons/"):
        return (32, 32, "M09", "icons/fields", "Etiqueta de campo con texto nativo")
    if name.endswith("registration-clipboard.png"):
        return (128, 128, "M09", "illustrations/shared", "Registro o estado vacío")
    if name.endswith("cargo-truck-side.png"):
        return (220, 220, "M09", "illustrations/shared", "Encabezado registro; reutilizable en turnos")
    if name.endswith("circular-road.png"):
        return (460, 460, "M10", "illustrations/circular", "Carretera decorativa; posiciones dinámicas")
    if name.endswith("central-warehouse.png"):
        return (180, 180, "M10", "illustrations/circular", "Almacén central decorativo")
    if name.endswith("truck-top-down.png"):
        return (72, 72, "M10", "illustrations/circular", "Vehículo ocupado; placa e índice nativos")
    if name.endswith(("vehicle-arrival.png", "vehicle-departure.png")):
        return (240, 180, "M11", "illustrations/simulation", "Llegada o salida; resultado real separado")
    if name.startswith("assets/simulation/icons/"):
        size = 48 if name.endswith("simulation-speed.png") else 32
        return (size, size, "M11", "icons/actions", "Control real con texto; velocímetro sólo decorativo")
    return None


def main():
    source, output = Path(sys.argv[1]), Path(sys.argv[2]).resolve()
    repository = Path(__file__).resolve().parents[2]
    if output == repository or repository in output.parents:
        raise ValueError("El staging debe quedar fuera del repositorio")
    archive = source.read_bytes()
    if hashlib.sha256(archive).hexdigest() != EXPECTED:
        raise ValueError("El ZIP no coincide con V07 auditado")
    output.mkdir(parents=True, exist_ok=True)
    inventory, derivatives, previews = [], [], []
    with zipfile.ZipFile(io.BytesIO(archive)) as package:
        if package.testzip() is not None:
            raise ValueError("CRC inválido")
        for name in sorted(package.namelist()):
            if not name.endswith(".png"):
                continue
            raw = package.read(name)
            original = Image.open(io.BytesIO(raw))
            original.load()
            alpha = original.getchannel("A").getextrema() if "A" in original.getbands() else None
            choice = selection(name)
            record = dict(original=name, sha256=hashlib.sha256(raw).hexdigest(),
                          dimensions=list(original.size), bytes=len(raw), mode=original.mode,
                          alpha_range=alpha, selected=choice is not None)
            inventory.append(record)
            if choice is None:
                continue
            width, height, phase, folder, use = choice
            derivative = original.convert("RGBA")
            derivative.thumbnail((width * 2, height * 2), Image.Resampling.LANCZOS)
            relative = folder + "/" + Path(name).name
            destination = output / "staged" / relative
            destination.parent.mkdir(parents=True, exist_ok=True)
            derivative.save(destination, optimize=True, compress_level=9)
            encoded = destination.read_bytes()
            derivatives.append(dict(original=name, original_sha256=record["sha256"],
                original_dimensions=list(original.size), original_bytes=len(raw),
                dimensions=list(derivative.size), bytes=len(encoded),
                sha256=hashlib.sha256(encoded).hexdigest(),
                proposed_destination="dockflow-ui/src/main/resources/" + relative,
                display_box=[width, height], phase=phase, use=use, status="staged-external"))
            previews.append((name, derivative))
    if len(inventory) != 46 or len(derivatives) != 26:
        raise ValueError("Inventario inesperado")
    manifest = dict(package="DockFlow_Premium_Assets_V07.zip", package_sha256=EXPECTED,
                    inventory=inventory, derivatives=derivatives,
                    staged_bytes=sum(d["bytes"] for d in derivatives), production_bytes=0)
    (output / "asset-manifest.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2)+"\n", encoding="utf-8")
    # Comparación visual de todos los derivados sobre blanco, crema y verde.
    for page in range(0, len(previews), 9):
        sheet = Image.new("RGB", (1000, 9 * 160), "white")
        draw = ImageDraw.Draw(sheet)
        for row, (name, derivative) in enumerate(previews[page:page+9]):
            draw.text((8,row*160+8),Path(name).name, fill="black")
            sample = derivative.copy()
            sample.thumbnail((210,120),Image.Resampling.LANCZOS)
            for col, color in enumerate(("#ffffff", "#f4f4f0", "#147c72")):
                tile = Image.new("RGBA",(230,140),color)
                tile.alpha_composite(sample,((230-sample.width)//2,(140-sample.height)//2))
                sheet.paste(tile.convert("RGB"),(300+col*230,row*160+10))
        sheet.save(output / ("alpha-review-"+str(page//9+1)+".png"))
    print(json.dumps(dict(images=len(inventory), selected=len(derivatives),
                         staged_bytes=manifest["staged_bytes"], production_bytes=0)))


if __name__ == "__main__":
    main()
