# Evidencias académicas seleccionadas

Selección M13 de **15 capturas reales**, copiadas sin recortar, reescalar ni editar
desde `despues/` del paquete privado de M12. Los nombres M09/M10/M11 del origen
describen escenarios de regresión ejecutados nuevamente sobre el candidato M12;
no son mockups ni capturas de versiones anteriores.

Se inspeccionaron las 212 imágenes del paquete en nueve hojas de contacto privadas;
las 15 elegidas se revisaron además individualmente a resolución original. Se
excluyeron las 48 capturas `antes/` y las dos de `windows-privado/`, incluida la
imagen de barra de tareas con escritorio personal. El original académico, ZIP
completo, hojas de contacto y datos nominales no se publican.

[manifiesto.json](manifiesto.json) registra escenario, nombre original, commit,
resolución PNG real, fecha de captura, bytes y SHA-256. La resolución de escena
puede ser menor que el tamaño exterior de ventana por sus decoraciones. El hash
del ZIP privado permite al director identificarlo sin revelar su ubicación.

| Captura | Uso académico y alcance visible |
|---|---|
| [01 Registro](capturas/01-registro.png) | Cinco campos, indicadores y tres vehículos FIFO. |
| [02 Arreglo](capturas/02-arreglo.png) | Ocho posiciones ocupadas y vista física; algunos paneles continúan bajo scroll. |
| [03 CP-01](capturas/03-cp01-llena.png) | Capacidad tres, A/B/C y rechazo COLA_LLENA. |
| [04 CP-02](capturas/04-cp02-reutilizacion.png) | D en índice cero; FRENTE/FIN en 1, ÚLTIMO en 0. Incluida en el documento técnico. |
| [05 CP-02 FIFO](capturas/05-cp02-fifo.png) | Mismo estado, desplazado para mostrar B/C/D en la tabla. |
| [06 CP-03 e historial](capturas/06-cp03-historial.png) | Atenciones QA-001/002/003/004, índices liberados 0/1/2/0 y reporte. |
| [07 CP-04](capturas/07-cp04-vueltas.png) | Estado final vacío; las cinco vueltas se prueban en las aserciones, no en una imagen aislada. Capacidad aplicada 3; entrada 8 es un borrador sin aplicar. |
| [08 Simulación](capturas/08-simulacion.png) | Controles, semilla aplicada, intervalo, llegada observada y bitácora. |
| [09 Turnos](capturas/09-turnos.png) | Próximo vehículo, datos y consulta sin mutación; tabla continúa bajo scroll. |
| [10 Configuración](capturas/10-configuracion.png) | Capacidad, semilla, velocidad y administración de reinicios. |
| [11 Capacidad uno](capturas/11-capacidad-uno.png) | FRENTE, FIN y ÚLTIMO coinciden; patio lleno. |
| [12 Capacidad veinte](capturas/12-capacidad-veinte.png) | Veinte posiciones compactas; detalle lineal inferior con scroll. |
| [13 Validación](capturas/13-validacion.png) | Cinco errores del servicio, con patio lleno: prevalece DATOS_INVALIDOS. |
| [14 Agotamiento](capturas/14-agotamiento.png) | Quince candidatos consumidos, NO_ENCONTRADO y pausa; error local de semilla previo permanece visible, semilla aplicada 42. |
| [15 Confirmación](capturas/15-confirmacion.png) | Diálogo real de reinicio completo; la cancelación se verifica en la sonda. |

Las figuras conceptuales propias se encuentran en
[diagramas](../tecnico/diagramas/); están rotuladas como diagramas, no evidencia
de ejecución. Las capturas 04/05/06 son la selección principal para explicar
estructura y FIFO; 01/08/10 documentan la interfaz complementaria.

## Resultados y reproducción

Consultar [MATRIZ_PRUEBAS](../tecnico/MATRIZ_PRUEBAS.md) para precondiciones,
operaciones, esperado, obtenido y límites. El archivo
[RESULTADOS_SELECCIONADOS.txt](RESULTADOS_SELECCIONADOS.txt) conserva líneas
literales de la sonda privada, seleccionadas para los escenarios de la matriz.
No constituye una ejecución nueva ni reemplaza el registro íntegro del director.

Para repetir la GUI, utilizar `tools/ui/verificar_interfaz.ps1` siguiendo
[TESTING](../TESTING.md), con un directorio de evidencia privado. Para comprobar
los PNG públicos: calcular SHA-256 de cada `archivo` de `manifiesto.json` y
compararlo con `sha256`; todos corresponden al candidato
`d9f4c79b85beed0761495eb25a9f5f4d483d750b`.

Las capturas y su selección no certifican aprobación visual humana, GUI Linux ni
una auditoría independiente. Los documentos universitarios editables y PDF de
revisión se entregan privadamente; antes de completarlos con nombres, confirmar
créditos y consentimiento. El director conserva el paquete completo sin publicarlo.
