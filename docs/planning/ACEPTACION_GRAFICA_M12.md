# M12 — Configuración y aceptación visual integral

Fecha: 2026-12-03. Rama: `ui/astra-m12-configuracion-aceptacion`.
Veredicto técnico: **M12 READY WITH CONDITIONS**. Implementación y pruebas locales
completadas; pendiente aceptación visual humana, riesgos docentes y auditoría independiente.
Este documento no cierra M08 ni inicia M13–M15. La identidad e implementación
original de Val se preservan; continuación Premium con Astra bajo dirección del equipo.

## Autorización, base y alcance

El director autorizó M12 y añadió expresamente el icono oficial. PR #13 ya estaba
fusionado externamente; la rama se creó limpia desde `9f42b9c1354ffaa2a8258af653fd6a160630e86b`,
que contiene M11 `e34cad2291ce3d8c6ffa01e860dda1a4049c4ae9`. No se hizo merge.
La rama original de Val conserva `cb844885df35c2325fc5d39f46677c07a0cf4e3d`.
No se modifican core, contrato, dependencias ni etiquetas históricas.

Se consultaron los seis mockups V07, el documento académico original, UI-AUD01,
contrato v1.0, requisitos, guía de integración, diseño, catálogo/manifiesto,
roadmap, testing y aceptaciones M09-VP01/M10/M11. Los adjuntos privados y los
mockups no se incorporan al repositorio. El contrato prevalece sobre las cifras
ilustrativas y controles ficticios de las referencias.

## Implementación e integración

Las seis rutas están habilitadas. Configuración reutiliza AppShell, encabezado,
KPI, tarjetas y estado global; no crea motores. Persiste una sola pareja
PatioLogisticoService/SimuladorPatio y un Timeline, todos operados en JavaFX.

| Componente | Cambio M12 |
|---|---|
| VistaConfiguracion | Capacidad, semilla, ritmo, sesión, reinicios y Acerca de; dos columnas desde 1000 px disponibles, apilado debajo |
| ControlCapacidad | Mismo componente en Arreglo y Configuración; borrador compartido y capacidad aplicada observable |
| ControlSemilla | Conversión long común, borrador compartido, etiqueta de semilla aplicada y errores locales diferenciados |
| ControlVelocidad | Cinco intervalos compartidos bidireccionalmente con el controlador |
| ControladorSimulacion | Propiedad observable de intervalo; igualdad evita reconfiguraciones recursivas o ticks adicionales |
| DialogosUI | Confirmación explícita, Cancelar predeterminado, texto de pérdidas/conservación y CSS común |
| ComponentesOperacion | Detalle textual de fila seleccionada; accesible con flechas y sin reconstruir datos de negocio |
| AppShell | Configuración real y Acerca de verificable, sin referencias a disponibilidad futura |
| DockFlowApplication | Coordinación existente, snapshots compartidos e iconos classpath |

Capacidad actual y borrador son conceptos separados: escribir no altera el patio.
La capacidad efectiva cambia sólo después de `reiniciar(int)` exitoso. Los errores
de rango proceden del servicio; sólo la conversión textual se resuelve localmente.
Los cinco intervalos son 0,25 / 0,5 / 1 / 2 / 5 segundos. Cambiarlos no genera
eventos ni crea otro reloj. Navegar conserva formularios, selección de intervalo,
semilla y bitácora. Los listeners se crean una vez con las vistas persistentes.

## Reinicios y confirmaciones

| Acción | Operación y efecto | Conserva |
|---|---|---|
| Aplicar capacidad / reiniciar patio | Confirmación, `reiniciar(capacidad)`; vacía cola e historial | Semilla, cursor, generador, intervalo y bitácora |
| Reiniciar semilla | `reiniciarSemilla(long)`; restablece cursor y generador | Cola, historial, capacidad, intervalo y bitácora |
| Reiniciar sesión completa | Confirmación, primero `reiniciar(8)`; sólo si OK, semilla 42 y limpieza de bitácora | Intervalo seleccionado; permanece pausada |
| Cancelar | No invoca las operaciones destructivas | Patio, historial, búsqueda, cursor y semilla; no reanuda automático |

El automático se pausa antes de abrir confirmaciones. No existe opción para
desactivarlas. La bitácora conserva la política M11: últimos 200 eventos observados;
sólo el reinicio completo la vacía. Los errores de conversión long no inventan
códigos contractuales. Se verificaron ambos extremos de long y valores negativos.

## Consistencia visual y comparación V07

| Referencia | Resultado y diferencia deliberada |
|---|---|
| 01 Registro | Conserva acabado M09-VP01, formulario libre y FIFO contractual; no métricas inventadas |
| 02 Arreglo | Conserva M10, índices estables, punteros simultáneos y representación adaptable 1/3/8/20; sin animar desplazamientos físicos |
| 03 Simulación | Conserva tarjetas y acciones M11; controles de semilla/ritmo compartidos, 15 candidatos reales y eventos observados |
| 04 Historial | Tabla contractual, texto exacto y detalle de fila; no gráficos estadísticos ni fechas inexistentes |
| 05 Turnos | Frente, FIFO y atenciones completadas; no estado ficticio de servicio en progreso |
| 06 Configuración | Tarjetas claras y acciones reales; rango 1–20 en lugar de cifras ilustrativas, sin tema decorativo ni interruptor para omitir confirmaciones |

Se mantiene Segoe UI, crema, verde azulado, terracota, superficies blancas y sombras
discretas. Configuración reutiliza las ilustraciones del shell y KPI sin añadir
decoración saturada. No se realizó un rediseño general de pantallas aprobadas.

## Accesibilidad y tamaños

Se ejecutaron las 24 combinaciones de seis vistas y ventanas 900×620, 1120×720,
1366×768 y 1920×1080, con capturas superiores e inferiores. El área de escena
capturada es menor que la ventana por sus decoraciones; el manifiesto registra
dimensiones de imagen reales. No se escala la escena como imagen.

Se verificaron Tab/Shift+Tab mediante Robot JavaFX con la ventana enfocada,
asociación labelFor, foco visible, mensajes globales fuera del ScrollPane,
pausa global, ausencia de desbordamiento horizontal global y carga proporcional
de recursos. Se añadieron bordes de foco a selectores, reporte y acciones destructivas.
Los estados incluyen texto además de color. Los diálogos dan foco a Cancelar.

La paleta de texto conserva los contrastes documentados en DESIGN_SYSTEM:
botón primario blanco mínimo 4,89:1 normal; 4,53:1 disabled. El foco utiliza
#254b43; errores locales #a54f3c. No se certifica conformidad WCAG completa,
contraste de todos los píxeles ni compatibilidad con lectores de pantalla.

En 900 px algunas cabeceras/celdas de tablas se abrevian. El detalle inferior
de la fila seleccionada expone todos los títulos y valores sin truncamiento;
puede requerir scroll vertical. Se verificaron campos de 40 caracteres, 45
atenciones con reingresos, 201 intentos observados con límite visible 200 y
capacidad 20 llena. La aceptación humana debe valorar esta densidad durante la defensa.

## Icono oficial y recursos

El isotipo geométrico del sidebar se rasteriza sin IA ni texto, con fondo
#147c72, emblema #f4f4f0 y detalle #b86a4c; esquinas redondeadas con alfa.
`tools/ui/preparar_icono.py` produce un maestro 512 y derivados 256/128/64/48/32/16
desde ese maestro, más ICO 16/32/48/64/128/256 para el futuro ejecutable Windows.
Pillow es herramienta de autoría, no dependencia productiva. Los originales V07
y los 24 PNG existentes permanecen intactos.

Stage.getIcons carga siete PNG desde `branding/`, sin rutas absolutas. El JAR
contiene los ocho archivos. La sonda comprueba tamaños/carga y la ejecución real
mediante javafx:run mostró el isotipo en título, barra de tareas y Alt+Tab.
En este equipo no persistió el icono genérico de Java. Esto no garantiza identidad
de proceso en todos los Windows: M15 deberá utilizar el ICO con jpackage y verificar
el ejecutable nativo. M12 no implementa empaquetado nativo.

| Medición local | Bytes |
|---|---:|
| 32 PNG (24 previos + 7 iconos + textura) | 3 047 425 |
| CSS | 16 145 |
| PNG + CSS | 3 063 570 |
| ICO adicional | 15 568 |
| Total gráfico incluido ICO | 3 079 138 |
| Incremento de PNG por iconos | 27 424 |

Muy por debajo de 8 MiB. El manifiesto registra dimensiones, bytes y SHA-256;
el tamaño de CSS puede variar por normalización LF/CRLF del checkout. Ningún PNG
de botón sustituye controles ni se incluye un mockup como recurso de ejecución.

## Verificación local

| Comprobación | Resultado observado |
|---|---|
| Core independiente clean verify | 429 JUnit, cero fallos/errores/omitidas |
| Reactor completo clean verify | 429 JUnit, cero fallos/errores/omitidas; Enforcer aprobado |
| AST y autopruebas | Control aprobado; seis negativos detectados y dos positivos aceptados |
| JavaDoc API pública/protegida de core (no UI) | `-Xdoclint:all -Werror`, aprobado sin advertencias |
| ConsolaDemo | Salida normal; demostración y reporte de 15 candidatos |
| Sonda gráfica Windows | **297 PASS / 0 FAIL**: conserva 183 anteriores y añade 114 |
| CP-01 a CP-04 | Repetidos por controles JavaFX, aprobados |
| javafx:run y cierre normal | Arranque real, icono nativo; cierre Alt+F4, Maven BUILD SUCCESS |

Un ensayo adicional de JavaDoc de core con `-private` produjo 57 advertencias de miembros
privados y falló por Werror. Esa visibilidad adicional no es el alcance de la
verificación API anterior. No se alteró el core para ocultarlas; revisar separadamente
si se exige documentar miembros privados.

Las primeras iteraciones de la sonda detectaron errores corregidos: selector de
errores confundía mensajes locales de semilla con errores contractuales; faltaba
traer la ventana al frente para Robot; un detalle no gestionado seguía visible y
desbordaba; un dato de prueba excedía 40 caracteres. Se corrigieron sin retirar
comprobaciones semánticas. El resultado final corresponde al candidato corregido.

CI Windows/Linux se verifica separadamente sobre el HEAD publicado y se enlaza
en el PR. CI no certifica GUI Linux; las capturas y 297 comprobaciones son Windows.

## Matriz académica de interfaz

Resultado «aprobado local» significa evidencia de ejecución, no aprobación docente.
Los nombres de captura son relativos al ZIP privado del candidato M12.

| Requisito | Implementación / pantalla | Operación contractual | Prueba y evidencia | Resultado / límite |
|---|---|---|---|---|
| RF-01 registro completo | Cinco campos en Registro; conserva rechazo | registrarVehiculo | Validación, duplicado, campos largos; m09-03-formulario-errores.png | Aprobado local |
| RF-02 encolar | Registro y representación física/FIFO | registrarVehiculo, EstadoPatio | CP-01, lleno/duplicado; m10-cp01-llena.png | Aprobado local |
| RF-03 atender FIFO | Turnos, Registro y Arreglo | consultarFrente, llamarSiguiente | Consulta sin mutación, liberación, CP-03; m11-09-turnos-frente.png | Aprobado local |
| RF-04 índices/estado | Arreglo, KPI, resúmenes | EstadoPatio.celdas/ordenFifo | Capacidades 1/3/8/20, coincidencia; m10-capacidad1-coincidencia.png | Aprobado local |
| RF-05 circularidad/simulación | Arreglo y Simulación | pasoLlegada/Salida/Aleatorio, cargarDatosDemostracion | CP-02/04, agotamiento, tick único; m11-06-dataset-agotado.png | Aprobado local |
| RF-06 historial/reporte/reinicio | Historial y Configuración | generarReporte, reiniciar | Copia/exportación UTF-8 exactas, reingreso y reinicios; m12-10-historial-extenso-900.png | Aprobado local; interpretación docente R-12 pendiente |
| Requisitos gráficos | Seis vistas, búsqueda, formularios, mensajes | buscarPorPlaca y snapshots | 24 combinaciones, m12-size-*-*.png | Aprobado automatizado; revisión humana pendiente |
| Casos límite | Todas las vistas | Códigos y validación del servicio | Vacía/llena, duplicados, agotamiento, long extremos y cancelación | Aprobado local |
| Restricciones algorítmicas | Core sin cambios; UI presenta snapshots | Contrato v1.0 | 429 JUnit + AST/autopruebas | Aprobado técnico; R-12/R-13 no cerrados |
| CP-01 | Arreglo capacidad 3; A/B/C aceptados, D rechazado | reiniciar(3), registrarVehiculo | m10-cp01-llena.png | Aprobado local; placas válidas ficticias |
| CP-02 | Retirar A, insertar D en índice cero | llamarSiguiente, registrarVehiculo | m10-cp02-reutilizacion.png y m10-cp02-fifo.png | Aprobado local |
| CP-03 | Atender B/C/D en orden | llamarSiguiente, generarReporte | m10-cp03-historial.png y m10-cp03-vacia.png | Aprobado local |
| CP-04 | Vaciar/rellenar repetidamente sin desborde | registrarVehiculo, llamarSiguiente | m10-cp04-cinco-vueltas.png | Aprobado local |

## Evidencias, entrega y límites

El paquete privado contiene capturas reales del código candidato, resultados de
sonda, manifiesto con escenario/resolución/commit/SHA-256 y selección recomendada
para el futuro documento. Los prefijos M09/M10/M11 identifican escenarios de
regresión ejecutados de nuevo en M12, no imágenes recicladas de commits anteriores.
Las capturas de ventana/escena no son mockups. La captura nativa de barra de tareas
incluye el escritorio de dos monitores y debe permanecer privada. No usarla como
material público académico sin revisar privacidad.

Pendientes: aceptación visual humana M11/M12, aceptación humana de M08,
confirmación de créditos nominales adicionales y riesgos docentes R-12/R-13.
No se estima calificación oficial. El brief M14 prepara una auditoría futura,
no declara su aprobación. M13–M15 y el merge requieren las autorizaciones posteriores.

## Refinamientos adicionales autorizados durante M12

### Ilustraciones y navegación

El director solicitó eliminar recortes de las ilustraciones compartidas. AppShell
retira clip y viewport: el encabezado ajusta el asset completo a caja 220×90 hasta
1500 px de ancho y 220×140 por encima; permanece oculto cuando el shell no supera
1200 px. El sidebar centra el asset completo con márgenes laterales de 12 px,
altura adaptable 76–142 y ocultación por debajo del umbral de altura 740.

El foco de navegación ahora es un contorno crema punteado interior, distinto del
fondo verde, borde y negrita de la ruta activa. Hover usa #1b7167 (blanco 5,83:1).
La primera prueba con header alto fijo ocultó la fila FIFO a 1366; se corrigió con
altura compacta, conservando esa aserción. Las pruebas nativas de teclado ahora
activan físicamente el campo con Robot y esperan el evento de foco, en vez de
suponer que una captura retrasada implica que Windows entregó la tecla.

### Familia visual de tablas

EncabezadoTabla centraliza iconos de 18 px, separación 5 px y títulos completos.
Reutiliza los cinco PNG del formulario; lista numerada, evento, código, resultado,
mensaje e índice usan formas nativas. Se aplica a FIFO de Registro/Arreglo/Turnos,
atendidos y eventos. No se añaden imágenes a las celdas ni se altera ordenación,
anchos, datos o lógica. En columnas estrechas se oculta el icono antes de comprimir
el título; se mantiene la altura existente y el detalle completo de fila.

### Textura permanente

El adjunto dark_teal_topographic_waves.png se incorpora como branding/sidebar-texture.png.
Resolución 971×1619 RGB; recompresión PNG sin pérdida de 2 083 712 a 1 520 918 bytes.
Comparación de píxeles RGB exacta. Fondo del ScrollPane: color #0b514d, imagen cover
centrada sin repetición. El contenido lateral aplica rgba(5,47,44,0.28), por encima
de la textura y debajo de marca, navegación, almacén, aviso y Acerca de. La imagen
no se fusiona con el almacén y permanece aunque éste se oculte.

El contraste mínimo sin overlay era 3,57:1 para blanco; con overlay, el texto
crema #eef5ed alcanza 4,63:1 sobre todos los píxeles calculados. Los botones activos,
hover y foco mantienen sus fondos/contrastes propios. Color base disponible si el
recurso no carga; carga efectiva y cover/no-repeat se verifican en la sonda.

El paquete privado conserva capturas anteriores y posteriores en las cuatro
resoluciones. Ningún original V07 ni píxel del adjunto fue modificado.
