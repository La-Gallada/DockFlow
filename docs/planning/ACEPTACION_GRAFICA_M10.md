# M10 — Visualización circular interactiva

Fecha: 2026-12-03. Base autorizada: `03c4c74`. Rama:
`ui/astra-m10-arreglo-circular`. Autoría gráfica original de Val preservada;
continuación Premium con Astra bajo dirección del equipo.

## Estado Git y autorización

El director autorizó expresamente M10 en paralelo desde VP01, manteniendo separado
el PR #11. Se creó la rama con árbol limpio. Durante esta intervención se observó
la fusión externa del PR #11 mediante `eb5e6f5` a las10:26:49 de Costa Rica.
No se realizó fusión ni cambio de base de M10. Su PR apunta a main, que ya contiene
la base autorizada, para revisar solamente la continuación y ejecutar CI.

La rama original de Val conserva `cb844885df35c2325fc5d39f46677c07a0cf4e3d`;
la rama M09 conserva `03c4c74169176050acd4ee697ae6e78c0b5d9c5e`.
Etiquetas `contrato-v1.0` y `original-import` intactas. No se declara aceptación
humana de M08, no se crean etiquetas y no se autoriza iniciar M11.

## Implementación

| Componente | Resultado |
| --- | --- |
| VistaArregloCircular | Posiciones nativas desde celdas(); coordenadas por índice/capacidad; sentido horario; ningún desplazamiento de vehículos restantes |
| Recursos circulares | Carretera y almacén decorativos; camión top-down exclusivamente en celdas ocupadas |
| Banderas | FRENTE, FIN y ÚLTIMO independientes; en vacío no existe último; tres banderas visibles en capacidad1 |
| Búsqueda | Servicio real, placa normalizada, índice físico, posición lógica y turno; resaltado invalidado sólo ante mutaciones exitosas o búsqueda ausente |
| Selección | Botones con teclado/foco, tooltip y detalle textual; índice seleccionado es sólo estado de presentación |
| Capacidad | Control reutilizable, rango/recomendación de constantes contractuales; reiniciar(int) tras confirmación; cancelar conserva estado e historial |
| Consulta/atención | consultarFrente/llamarSiguiente reales, respuesta global y consulta visible en Arreglo; sin fase intermedia ficticia |
| Detalle físico | Todas las celdas con placa, posición lógica, turno y banderas; libre explícito |
| FIFO | Reutilización de TablaFifo con identificador independiente y ordenación deshabilitada; mismo snapshot que Registro |

Una sola pareja servicio/simulador por sesión. Operaciones en el hilo JavaFX.
Sin cambios en core, contrato, dependencias ni lógica del motor. La presentación
se reconstruye desde snapshots; no añade otra cola ni historial de negocio.
No se introduce Timeline ni animación que retrase o represente movimientos falsos.

El botón preexistente de Historial se rotula «Reiniciar sesión» para declarar que
restaura también semilla42. El nuevo cambio de capacidad sólo reinicia el patio:
conserva semilla, cursor y secuencia aleatoria. La UI convierte texto a int; el
servicio determina CAPACIDAD_INVALIDA. Texto no interpretable se informa como
error de entrada local, sin inventar un resultado contractual.

## Comparación con V07

Se inspeccionó `02-arreglo-circular.png` y se continuó el estándar M09-VP01:
sidebar, encabezado contextual, KPI compartidos, barra de acciones, tarjetas
blancas, circuito protagonista y leyenda lateral. Se reutilizan los originales
individuales, no una captura del mockup ni logistics-circuit con camiones fijos.

Diferencias justificadas: FIN es siguiente inserción incluso en lleno, no última
posición libre; ÚLTIMO es la última posición lógica ocupada; no se afirma que los
vehículos avancen por la carretera. Se conserva navegación única y sesión local.
Los cuatro KPI mantienen su significado real, sin copiar cifras del mockup.

Hasta ocho posiciones: tarjetas completas. Más de ocho: marcadores compactos con
detalle físico completo y selección/tooltip. Capacidad1 permite tres banderas
simultáneas sin elipsis. Lienzo580 px de alto; leyenda lateral desde1000 px de
contenido y apilada debajo en anchuras menores. Se permite scroll vertical para
preservar legibilidad. No se escala la escena como imagen.

## Recursos y peso

| PNG añadido | Dimensiones | Bytes |
| --- | --- | ---: |
| central-warehouse.png | 477×300 | 187406 |
| circular-road.png | 798×800 | 523251 |
| truck-top-down.png | 73×240 | 22087 |

Incremento PNG:732744 bytes. Total19 PNG:1343290 bytes (16.01% de8 MiB).
PNG+CSS:1356667 bytes. Pipeline reproducible `tools/ui/preparar_circular.py`,
hashes y cajas alfa en asset-manifest.json. Originales intactos; sin ampliación
artificial ni imágenes generadas. ImageView preserva proporción y comparte caché.

## Pruebas académicas: esperado y obtenido

Todas las operaciones siguientes se ejecutaron mediante controles JavaFX reales.

| Caso | Esperado | Obtenido |
| --- | --- | --- |
| CP-01 | Capacidad3; QA-001/002/003 admitidos; QA-004 rechazado sin mutación | PASS: COLA_LLENA, FIFO exacto y snapshot preservado |
| CP-02 | Atender QA-001; QA-004 ocupa0; FRENTE=FIN=1, ÚLTIMO=0 | PASS: físico[D,B,C], FIFO[B,C,D], posición gráfica de B estable |
| CP-03 | Atender QA-002, QA-003 y QA-004; todas libres | PASS: consulta previa confirma cada próximo, contador4 e historial textual capturado |
| CP-04 | Rellenar/vaciar sin reiniciar durante varias vueltas | PASS: cinco vueltas,30 operaciones, FIFO exacto y punteros finales1/1 en cada vuelta |

## Casos complementarios

| Caso | Resultado |
| --- | --- |
| Capacidad1 llena/vacía | Tres banderas simultáneas llena; sólo frente/fin vacía; texto renderizado sin elipsis |
| Capacidad20 llena | Veinte controles y veinte vehículos; marcadores sin solapamiento en las cuatro resoluciones |
| Capacidad0 y21 | CAPACIDAD_INVALIDA real, sin mutar snapshot ni búsqueda |
| Entrada abc | Error de conversión accesible, sin operación destructiva |
| Cancelación | Cola, historial no vacío y búsqueda preservados |
| Reinicio confirmado | Capacidad aplicada, cola/historial vacíos, mismo simulador |
| Independencia de simulador | Cursor continúa DF-002/DF-003; dos pasos aleatorios posteriores coinciden con reproducción de semilla42 sin reinicio intermedio |
| Búsqueda | Existente informa placa/índice/lógica/turno; ausencia limpia ambas representaciones |
| Rechazo y mutación | Duplicado conserva resaltado circular; atención exitosa lo invalida |
| Consulta | Vehículo real visible, sin extracción ni invalidación de búsqueda |
| Selección/foco | Posición seleccionada, frente y búsqueda diferenciados; foco real en botón de celda |
| Estado compartido | Registro, Arreglo y Simulación reflejan misma cantidad, capacidad y FIFO |

## Regresión y ejecución

- Core independiente clean verify:429 pruebas,0 fallos,0 errores,0 omitidas.
- Reactor completo clean verify:429 pruebas,0 fallos,0 errores,0 omitidas.
- Enforcer correcto. AST:25 fuentes según alcance de la herramienta; sin hallazgos.
- Autopruebas AST:6 negativos detectados y2 positivos aceptados.
- Sonda gráfica:120 PASS /0 FAIL; conserva las72 condiciones anteriores y añade48.
- Resoluciones Stage:900×620,1120×720,1366×768,1920×1080; referencia adicional1448×1086.
- Arranque javafx:run, navegación nativa a Arreglo y cierre normal Alt+F4:
  BUILD SUCCESS, salida0. Sin advertencias CSS observadas en registros finales.
- CI Windows/Linux se verifica sobre el HEAD publicado del PR de entrega;
  no se confunde con la sonda gráfica local de Windows.

La adaptación del helper histórico de reinicio cambia sólo el nombre buscado a
«Reiniciar sesión»: mantiene su operación previa y todas las aserciones. No se
retiran condiciones para obtener PASS. La revisión visual detectó y corrigió
sombras que invadían marcadores compactos y elipsis de las tres banderas.

## Evidencias y límites

Capturas reales privadas: vacío; capacidades1/3/8/20; CP-01..04; FIFO tras
reutilización; historial; búsqueda encontrada/ausente; selección/foco; confirmación
y ventanas de referencia. ZIP `DockFlow-M10-capturas.zip`, con manifiesto de fase,
commit, escenario, resolución y SHA-256. La referencia V07 se identifica como
mockup, nunca como resultado ejecutado. No se publica automáticamente el ZIP.

Las capturas de Scene excluyen el marco nativo; sus dimensiones de imagen difieren
de las dimensiones Stage indicadas. En ventanas bajas se necesita desplazamiento
para recorrer todo el círculo y detalle. Los marcadores compactos no imprimen
placas completas: se consultan mediante selección/tooltip y vista física.
No se certifican lector de pantalla, DPI alternativos ni GUI Linux. No se implementa
simulación automática, Historial premium, Turnos completo o Configuración definitiva.

Veredicto de preparación: **M10 CIRCULAR VISUAL READY**.
La revisión visual del director y cualquier fusión son decisiones humanas separadas.
