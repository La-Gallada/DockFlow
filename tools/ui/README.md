# Herramientas de autoría y verificación gráfica

Estas herramientas no forman parte del runtime ni de las429 pruebas JUnit.
No sustituyen aceptación humana ni implementan otra interfaz.

## Regresión gráfica HF01 (Windows)

Requiere escritorio disponible, JDK21 y caché/dependencias Maven normales.
Desde la raíz, usando rutas elegidas por el ejecutor:

```powershell
./tools/ui/verificar_interfaz.ps1 -EvidenceDirectory DIRECTORIO_EXTERNO -JavaHome RUTA_JDK21
```

Opcional: `-MavenRepository RUTA_CACHE`. La sonda compila y arranca la aplicación
real; acciona Button.fire(), escribe TextField y selecciona Tab en el hilo FX.
No usa reflexión ni muta el servicio directamente. Cierra la ventana al terminar.
Comprueba35 condiciones: búsqueda y vuelta física, mutaciones/rechazos,
cancelación/confirmación, mensajes globales en4 pestañas×4 tamaños, errores y foco.
Captura24 escenas PNG y escribe resultados y logs externos. Las dimensiones de
ventana incluyen decoraciones del sistema; PNG representa el área de escena.

La sonda automatizada no demuestra navegación manual completa, compatibilidad
gráfica Linux, lector de pantalla ni CP-01..04 a capacidad3. Los35 resultados se
reportan aparte de JUnit. El runner propaga errores, no convierte FAIL en PASS.

## Recursos V07

Python con Pillow como herramienta local de autoría:

```text
python tools/ui/preparar_recursos.py RUTA_ZIP DIRECTORIO_EXTERNO
```

Valida el paquete conocido, crea26 derivados y3 láminas de contraste externas.
No publica imágenes ni añade dependencias a Maven. Consultar
`docs/design/ASSET_CATALOG.md` y `asset-manifest.json` para tamaños, fases y hashes.
Los originales y el informe privado UI-AUD01 nunca se copian al repositorio.
