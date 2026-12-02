# Notas del candidato backend-v1.0

**Candidato documental, no release publicada ni etiqueta creada. M08 abierto.**
Base auditada: `927b5477e07f92ccb9fb863041d8d5ca627f8ef3` (merge M07).
M08-B sólo actualiza comentarios y documentación; revisión/aceptación E2 pendiente.

## Funcionalidades y arquitectura

Cola circular estática manual, FIFO, índices modulares, búsquedas física/lógica,
liberación de referencias; servicio completo con validaciones, normalización,
precedencia de resultados, snapshots defensivos, historial manual y reporte.
Dataset único de15 solicitudes ficticias; carga determinista y simulador por pasos
con cursor/semilla independientes del patio. Consolas con EOF controlado.

Padre Maven + core sin dependencias productivas externas + UI dependiente de core.
API de servicio: registrarVehiculo, llamarSiguiente, consultarFrente, buscarPorPlaca,
reiniciar, cargarDatosDemostracion, obtenerEstado, generarReporte.
API simulador: pasoLlegada, pasoSalida, pasoAleatorio, reiniciarSemilla.
DTO de salida validados y arrays copiados; Vehiculo final. No hay acceso público
al motor desde el servicio ni API heredada paralela. [Guía de consumo](../UI_INTEGRATION_GUIDE.md).

| Componente | Versión |
|---|---|
| Java | 21; local21.0.12.1, CI Temurin21 |
| Maven / Wrapper | 3.10.2 / 3.3.4 only-script |
| JUnit Jupiter | 5.13.4 |
| JavaFX / plugin | 21.0.13 / 0.0.8 (infraestructura UI) |

## Pruebas y auditoría

429 ejecuciones JUnit versionadas; motor180000 operaciones y simulación6000 intentos
son bucles dentro de suites, no tests adicionales. CI del backend auditado:
[46976108160](https://github.com/La-Gallada/DockFlow/actions/runs/46976108160),
Windows/Linux PASS, HEAD927b547. Resultados M08-B y CI del candidato en
[TRASPASO_BACKEND](TRASPASO_BACKEND.md) y PR correspondiente.

Claude M08-AUD01 reportó429/0/0/0 en workspace/clon,17 PASS externos,60000 solicitudes
Unicode,20000 pasos y sonda JavaFX externa exitosa;0 P0/P1. Evidencia externa declarada,
no versionada ni repetida aquí como si fuera JUnit. La sonda usó clase temporal,
install de core y javafx:run sin -am; instaló SNAPSHOT del mismo commit en caché local.
No equivale a GUI de producción, portabilidad gráfica completa o aceptación E2.
No se publica el reporte original con rutas personales. Su estimación de rúbrica
no es una nota oficial ni aprobación docente.

## Hallazgos M08-AUD01

| ID | Tratamiento M08-B |
|---|---|
| M08-01 P2 | JavaDoc actual en interfaces, dataset y Resultado; sólo comentarios |
| M08-02 P2 | Paquete de seis documentos creado; revisión del director/E2 pendiente |
| M08-03 P2 | Política de simulación/pausa/reinicio y candidato visible documentada |
| M08-04 P3 | U+2028/U+2029 aceptados junto con texto, posibles saltos visuales; validador intacto |
| M08-05 P3 | Sin Automatic-Module-Name; recomendar classpath y revisar antes de JPMS |
| M08-06 P3 | Confirmación propia de E2 PENDIENTE; no sustituida por aprobación conjunta M04 |

## Limitaciones y responsabilidades pendientes

- Servicio/simulador de un hilo, no thread-safe. UI los llama desde hilo JavaFX;
  no Task ni hilos secundarios que muten la misma instancia.
- Quince candidatos por ciclo de cursor, no flujo infinito; semilla no cambia orden.
  Rechazo consume candidato. Carga previa produce duplicados. UI debe explicarlo y
  puede pausar; salidas permitidas tras agotamiento. Reinicios son independientes.
- Texto visible con U+2028/U+2029 permitido por contrato; puede partir líneas al
  mostrar reporte. No cambiar validación ni contenido contractual silenciosamente.
- Sin Automatic-Module-Name ni module-info.java; integración validada en classpath.
- R-12 aceptación docente del historial auxiliar y R-13 modelo de nodos/celdas pendientes.
- Nombre del autor original y consentimiento de atribución pendientes; DT-33
  CODEOWNERS/protección pendiente. No inferir aprobación académica.
- No GUI de producción: obligatoria, E2 M09–M12. Capturas, documento técnico3–5 páginas,
  defensa5–8 minutos y empaquetado corresponden a M13–M15.
- Acceso a red inicial Maven; clon de auditoría con caché compartida. Pruebas
  deterministas no son prueba formal de todas las secuencias ni recuperación JVM.

No se fusiona este candidato ni se crea backend-v1.0 sin aceptación real E2 y
posterior autorización expresa del director. Etiquetas históricas inmutables.

JavaDoc M08-HF01: las 52 advertencias iniciales se eliminaron. Generación completa
con -Xdoclint:all -Werror PASS, cero advertencias; criterio 7 PASS. Se documentaron
16 fuentes. Excepción aprobada: dos constructores públicos vacíos equivalentes
en consolas; 26 clases idénticas al compilar con -g:none. Detalle en TRASPASO_BACKEND.
