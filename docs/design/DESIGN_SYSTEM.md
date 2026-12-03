# DockFlow · Sistema visual

## Autoría, autoridad y estado

La interfaz original y su identidad fueron desarrolladas por **Val**. Base visual:
`ui/m08-aceptacion-javafx`, commit `cb844885df35c2325fc5d39f46677c07a0cf4e3d`.
Astra continúa esa contribución en `ui/astra-finalizacion`; no la sustituye ni se
atribuye su autoría. PREMIUM-00 fue aprobado por el director. Este documento
formaliza la dirección aprobada; **no afirma que M09–M12 estén implementados**.

El contrato v1.0 gobierna comportamiento; el documento académico del profesor,
requisitos; los seis mockups V07, dirección artística. Los mockups no son capturas
del programa. Los adjuntos privados permanecen fuera del repositorio.

## Paleta y semántica

| Uso | Color | Aplicación |
|---|---|---|
| Marca | `#147c72` | Sidebar, selección, acentos |
| Verde profundo | `#0f6a62` | Selección lateral, texto positivo accesible |
| Terracota original | `#b86a4c` | Acento, búsqueda y decoración |
| Acción terracota accesible | `#a95c40` | Botón principal con texto blanco (HF01) |
| Acción hover / pressed | `#944f36` / `#82442f` | Estados del botón principal (HF01) |
| Fondo | `#f4f4f0` | Escena y desplazamiento |
| Superficie | `#ffffff` | Tarjetas, tabla |
| Superficie campo/reporte | `#fbfbf8` | Controles de entrada |
| Verde suave | `#e0f0e4` | Celda ocupada, selección de fila |
| Texto principal | `#254b43` | Títulos, números, foco |
| Título de página | `#173b39` | Encabezado original |
| Texto secundario recomendado | `#587568` | Ayuda, resultados locales |
| Etiquetas | `#4e6a5f` | Campos y encabezados de tabla |
| Texto sobre verde | `#eef5ed` | Preferido para texto pequeño |
| Borde campo/reporte | `#d8ded6` | Controles |
| Bordes tabla / fila | `#e0e6df` / `#eef1ed` | Separación discreta |
| Éxito | `#0f6a62` sobre `#e4f2e7` | Código y texto de operación |
| Rechazo/error | `#a54f3c` sobre `#faebe4` | Mensajes globales y acciones destructivas |
| Botón secundario | `#0f6a62` sobre `#e5f0e7` | Hover `#d4e8d9`, pressed `#c4ddca` |
| Celda libre | `#f5f5f1`, borde `#d0d8cf` | Texto explícito LIBRE |
| Celda ocupada | `#e0f0e4`, borde `#79b393` | Placa y banderas nativas |
| Resaltado | borde `#b86a4c`, 3 px | Una búsqueda vigente |
| Acentos KPI | `#4ea36d`, `#79b393`, `#b86a4c` | Identidad original |
| Sombra | `#5c6b5c18` | Suave, sin resplandores intensos |

Colores heredados que requieren revisión gradual: `#6b867c` (eyebrow),
`#70847c` (descripción), `#71877b` (etiquetas KPI, pestañas, índices),
`#9aa79e` (detalle KPI), `#879990` (ayuda), `#b8d8c5` (sidebar),
`#d4e7dc`, `#e2f0df`, `#cce3d7` (texto claro), `#f2dfc9` (índices),
`#f3f3ed` (marca), `#dcefe3` (conexión), `#eaf2ea` (tabla).
No existe una semántica de advertencia independiente en Val: usar texto explícito
y terracota accesible si se necesita; no introducir otra familia cromática.

Contrastes calculados mediante luminancia relativa sRGB: blanco/`#a95c40` ≈4.89:1;
`#0f6a62`/`#e4f2e7` ≈5.57:1; `#0f6a62`/`#e5f0e7` ≈5.51:1;
`#587568`/blanco ≈5.05:1 y sobre crema ≈4.58:1.
Estos pares no equivalen a certificar toda la aplicación. Objetivo texto normal
≥4.5:1, foco visible y estado comunicado por texto además de color.

## Tipografía

Segoe UI con alternativa de sistema sans-serif; ninguna fuente externa.
Original: marca 22, símbolo 27, título página 30, KPI 28, título tarjeta17,
valor celda16, ubicación15, cuerpo12–13, secundarios10–12, índices/banderas9 px.
Reporte Consolas/monospace12. Los índices9 y ayudas10 necesitan aumentar en M10/M12.

Dirección aprobada: título28–30, sección18–20, cuerpo14, ayuda12–13,
banderas12–14 y reporte13; títulos600–700 y texto400. HF01 sólo eleva mensajes
globales a13 y errores de campo a12; no declara migrada toda la tipografía.

## Geometría y adaptación

Original: escena1120×720, mínimo900×620; sidebar240, padding30/22/24/22;
contenido34/42/38/42; separaciones26,18,14; tarjetas padding24 y radio16;
KPI padding18/20, radio14, borde izquierdo4; campos padding10/12, radio8;
botón principal padding12/20, radio9; celdas mínimo130×88, padding12, radio10.
Sombras gaussianas: tarjetas18/desplazamiento5, KPI14/desplazamiento4.
Grid del formulario dos columnas50%, hgap18/vgap14. Tabla altura preferida235.
FlowPane de celdas gap10, mantiene posiciones físicas.

HF01 conserva estas formas. Las tarjetas formulario/resumen se apilan cuando
el ancho útil es menor a760 px. Los mensajes globales quedan fuera del ScrollPane
y TabPane, con padding12/24, altura mínima42 y texto envolvente. Los errores
locales conservan altura preferida. El contenido puede desplazarse verticalmente.

Dirección futura: ritmo8/12/16/24/32, tarjetas20–24 de padding, controles40–44 de
alto y radios8–10. Adaptar las seis vistas a900×620,1120×720,1366×768,1920×1080;
no reducir letras para hacer caber todo ni exigir desplazamiento horizontal del
contenedor principal. Tablas extensas podrán tener desplazamiento propio.

## Interacción y accesibilidad

Botones reales con texto y estados hover/pressed/focused/disabled. No usar PNG
de botón como control. Labels asociados mediante labelFor; orden de Tab coherente;
errores junto a cada campo y resultado global persistente. HF01 reserva borde2
y muestra foco oscuro externo. No mover foco al mensaje después de cada operación.
Al arrancar se enfoca la raíz para impedir desplazamiento accidental.

No duplicar validaciones del servicio. Los rechazos conservan la entrada y el
patio. La búsqueda muestra índice físico y posición lógica; una mutación exitosa
invalida el resultado y el borde, pero conserva el texto introducido para repetir
la consulta. Un rechazo de simulación no invalida por consumir un candidato.

Mantener tarjetas blancas, verde lateral, crema, terracota y sombras discretas.
No introducir modo oscuro, glassmorphism, neones, tipografía externa ni decoración
que sustituya datos o dificulte la explicación de la cola circular.

## Aplicación en M09

Sidebar248 px en todos los tamaños, con desplazamiento propio sólo cuando la
altura lo exige. Header contextual y contenido con ancho máximo1480; padding18
en ventana estrecha y28 en amplia. KPI en4 columnas desde900 px de contenido,
en2 por debajo; formulario/resumen en57%/43% desde840 px, apilados por debajo.
La ilustración superior se oculta hasta superar1200 px de ventana; la inferior
requiere más de800 px de altura. Mensaje global independiente de ambos scrolls.

Segoe UI declarada como familia única compatible con CSS JavaFX; si no existe,
JavaFX resolverá su fuente de sistema. La sonda Windows verifica Segoe UI real.
Títulos30/20, KPI32, cuerpo/campos14, ayuda13, etiquetas13. Mensajes y errores13/12.
Sidebar usa verde profundo y selección verde principal, forma geométrica nativa
blanca/terracota, iconos blancos y textos. Se preserva el fondo crema y el botón
terracota accesible; foco explícito en navegación, campos, tabla y acciones.

Los estilos input-frame/input-focused/invalid visualizan foco o errores emitidos
por el servicio. No se muestra un éxito de validación antes de registrar. La
revisión de contraste usa pares de texto definidos; no acredita lector de pantalla
ni todos los entornos gráficos. No se han generado imágenes nuevas.

## Refinamiento M09-VP01

Esta revisión sustituye las medidas de M09 indicadas arriba: padding central
14/18 px, separación principal10 px, títulos28/19 px y cifras KPI34 px. Tarjetas
con padding16 px; campos con altura mínima36 px y texto14 px. Los KPI conservan
sus cuatro valores reales e ilustraciones de76×76 px como caja máxima.

Sidebar: transición #147c72 → #0b514d; selección #217e72 → #0f6a62,
borde #79b393 y sombra discreta. La ilustración inferior usa un encuadre de
248×170 px sin invadir navegación; se omite cuando la altura de la escena no
supera740 px. El encabezado integra una ilustración de300 px de ancho dentro
de un encuadre de90 px de alto. Su superficie crema/verde suave y el texto
secundario #4e6a5f conservan legibilidad. No se escala la escena completa.

Botón principal: degradado #a95c40 → #8f4933, hover #9e5238 → #7f3f2b,
pressed #783c2a y disabled #8d7064. Blanco sobre todos estos colores:
contraste mínimo4.53:1 (disabled), mínimo4.89:1 en normal. En gradientes,
los canales son monótonos y el extremo más claro determina el mínimo.
La selección lateral tiene mínimo4.89:1. El foco usa borde #254b43 exterior;
los campos mantienen borde verde de2 px y los errores contractuales, terracota.

El botón ocupa la sexta celda del formulario si la tarjeta mide menos de620 px;
por encima conserva el ancho completo. No cambia la solicitud ni su validación.
El resumen comunica Patio vacío/operativo/lleno desde el snapshot, muestra
ocupación cantidad/capacidad y conserva FRENTE/FIN/ÚLTIMO. La primera fila FIFO
usa fondo verde suave, borde izquierdo y negrita; la selección del usuario usa
fondo #d6e9eb y contorno. El texto de ayuda identifica el significado del frente.

## Consolidación M12

Configuración completa las seis rutas. Reutiliza tarjetas, títulos, ayudas,
secondary-button y danger-button; el foco de interval-selector, field y report-area
usa #254b43 de 2 px. Errores de conversión usan local-input-error (#a54f3c, 13 px),
separados de los errores contractuales del registro. premium-dialog usa Segoe UI
14 px, crema, encabezado verde suave y Cancelar predeterminado.

El isotipo oficial de aplicación reproduce el emblema geométrico del sidebar:
verde #147c72, crema #f4f4f0, terracota #b86a4c, sin texto, esquinas redondeadas.
Maestro 512 y derivados 256/128/64/48/32/16; ICO reservado para M15.
No hay nuevos recursos generados mediante IA ni cambios de identidad.
Ver [aceptación M12](../planning/ACEPTACION_GRAFICA_M12.md) para contrastes,
pruebas, limitaciones de tablas pequeñas y revisión humana pendiente.

### Corrección compartida solicitada por el director en M12

Esta revisión sustituye los encuadres recortados de VP01 descritos arriba.
El encabezado muestra el asset completo, sin viewport ni clip: caja máxima
220×140, altura 90 hasta 1500 px de ancho y 140 por encima. Se mantiene oculto
por debajo del umbral de 1200 px del shell para priorizar la lectura. preserveRatio
ajusta la imagen dentro de la caja, sin deformación ni aumento de los PNG.

El paisaje del sidebar usa ancho máximo 224 y altura adaptable 76–142, centrado
con márgenes laterales de 12 px; se oculta si la altura del shell no supera 740.
No hay clip ni viewport. Aviso académico y Acerca de permanecen después del paisaje.

Navegación: normal transparente; hover #1b7167; activa con degradado verde, borde
#79b393, sombra y negrita; foco con línea crema punteada interior de 1 px e inset
4 px. El foco puede estar en otra ruta sin representar selección. Contraste blanco
sobre hover: 5,83:1; foco #eef5ed sobre #147c72: 4,55:1. No se retira foco accesible.

Los encabezados de tablas comparten iconos de 18 px y separación de 5 px; texto
Segoe UI 12 px seminegrita/negrita y fondo verde suave existente. En columnas
estrechas se prioriza el título completo, ocultando la decoración antes de reducir
texto o espacio de datos. Los títulos pueden ocupar dos líneas dentro de la altura
existente. La selección y el resaltado del frente conservan sus semánticas distintas.

La textura autorizada del sidebar usa cover centrado sin repetición en el fondo
del ScrollPane. Su color base es #0b514d; el VBox de contenido aporta overlay
rgba(5,47,44,0.28). Marca, navegación, almacén y avisos permanecen delante. El
contraste mínimo analítico de #eef5ed sobre todos los píxeles compuestos es 4,63:1.
La textura continúa visible cuando la decoración inferior se oculta. No sustituye
los estados de selección, hover, pressed o foco.
