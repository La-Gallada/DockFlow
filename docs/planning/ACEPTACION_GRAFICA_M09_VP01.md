# M09-VP01 — Refinamiento visual de Registro y espera

Fecha: 2026-12-03. Autoría visual original: Val. Continuación: Astra bajo
autorización del director. Alcance: acabado visual de M09; sin iniciar M10–M12.

## Resultado y alcance

Registro y espera conserva AppShell, navegación única, una pareja de servicios
por sesión y los handlers contractuales existentes. Se mejoran composición,
profundidad, presencia de ilustraciones, estados de controles y legibilidad FIFO.
Core, contrato y dependencias no tienen cambios. Esta intervención no declara
aceptación humana de M08 ni autoriza fusionar ramas.

## Referencias y Git

Partida: árbol limpio, rama `ui/astra-m09-shell-registro`, HEAD
`6d1bc6109d60bb170d863d91ec78a4d8f2ddb382` coincidente con remoto. PR #10 ya
estaba fusionado externamente al iniciar la intervención, mediante
`c5dcb0b651c95a15a068edcfe42b4c607d305d54`. Se conserva la rama solicitada y
se publica un PR de continuación, porque un PR fusionado no incorpora nuevos
commits. No se realiza ninguna fusión ni force-push durante VP01.

La rama de Val conserva `cb844885df35c2325fc5d39f46677c07a0cf4e3d`.
Se preservan las etiquetas históricas `contrato-v1.0` y `original-import`.
Se comparó la aplicación real con `mockups/01-registro-y-espera.png` de V07,
la evidencia de M09 y los cuatro documentos de diseño. Los originales y las
capturas permanecen fuera del repositorio.

## Mejoras por componente

| Componente | Refinamiento | Comportamiento preservado |
| --- | --- | --- |
| Sidebar | Verde con profundidad, activo con degradado/borde/sombra, iconos con margen alfa reducido, almacén a sangre en encuadre248×170 | Navegación única; rutas futuras explícitamente deshabilitadas; aviso académico y crédito a Val |
| Encabezado | Estado de sesión junto al contexto, ilustración de300 px integrada en superficie clara, altura90 px | Título contextual y sesión local veraz |
| KPI | Imágenes76×76 efectivas, cifras34 px, tarjetas96 px y sombras discretas | Cuatro valores procedentes del mismo snapshot |
| Formulario | Etiquetas con obligatoriedad, iconos legibles, campos36 px, espacios compactos, hover/foco y errores | Cinco campos libres, entrada conservada en rechazo, validación exclusiva del servicio |
| Botón | Control real con camión blanco, flecha, degradado terracota, sombra y estados diferenciados | Misma acción; limpieza y foco a placa sólo tras éxito |
| Resumen | Patio vacío/operativo/lleno, barra cantidad/capacidad, tres índices con significado | FIN es siguiente inserción; consulta real; no inferir vacío por igualdad de índices |
| FIFO | Cabeceras suaves, primera fila verde con borde y negrita; selección con contorno distinto | Orden lógico, sin ordenación/reordenación; turnos originales |

La ilustración del resumen es decorativa. El vehículo real del frente se muestra
exclusivamente en el resultado textual de la consulta. No se inventan métricas.

## Comparación expresa con V07

Se aproxima la jerarquía del mockup mediante imágenes de mayor presencia,
tarjetas blancas con profundidad, acentos verdes/terracota y un formulario más
compacto. El encabezado reutiliza el almacén suministrado mediante encuadre nativo;
no se usa una captura del mockup como fondo. El almacén inferior ocupa todo el
ancho lateral disponible y deja de ser una miniatura flotante.

Diferencias justificadas: navegación única en lugar de duplicación con pestañas;
indicador de sesión local en lugar de conectividad ficticia; sin marcas de
validación anticipada, listas restrictivas o badges contradictorios de llena/vacía.
El botón comparte la sexta celda cuando la tarjeta mide menos de620 px y conserva
ancho completo en tarjetas grandes. Esto permite ver una primera fila FIFO útil
en1366×768, sin reducir el texto del formulario.

No se pretende una réplica píxel por píxel: los recursos individuales tienen
composiciones diferentes del mockup y la decoración de ventana es nativa.

## Recursos y presupuesto

Se reconstruyen los mismos16 PNG desde originales V07, con SHA-256 verificado,
recorte de margen alfa, reducción proporcional y compresión. Sin imágenes nuevas,
ampliaciones artificiales ni nuevos recursos de ejecución. Manifiesto actualizado
con recorte, resolución, peso y hash. Pipeline: `tools/ui/refinar_recursos.py`.

PNG anteriores:322174 bytes. PNG finales:610546 bytes. Incremento:288372 bytes.
Ocupación del presupuesto aprobado de8 MiB:7.28%. El ZIP V07 y sus seis mockups
no se versionan. Se preserva la caché compartida y preserveRatio.

## Verificación real

| Verificación | Resultado local |
| --- | --- |
| Core independiente clean verify | 429 pruebas, cero fallos/errores/omitidas |
| Reactor completo clean verify | 429 pruebas, cero fallos/errores/omitidas |
| Maven Enforcer | Correcto en ambas compilaciones |
| Control AST | 25 fuentes productivas, sin hallazgos |
| Autopruebas AST | 6 negativos detectados y2 positivos aceptados |
| Sonda gráfica Windows | 72 PASS, cero FAIL |
| javafx:run | Arranque real y cierre normal con Alt+F4; salida0 / BUILD SUCCESS |
| Advertencias CSS | Ninguna observada en registros finales de sonda/arranque |
| Integridad | Sin cambios en core, contrato ni POM |

Se mantienen las67 condiciones anteriores. Sólo se actualizan las dos expectativas
literales de estado para Patio vacío/lleno, conservando las condiciones semánticas
del snapshot. Cinco comprobaciones adicionales: ocupación3/8, primera fila visible
sin desplazar en1366×768, frente distinto de selección, barra vacía y barra llena.

La sonda ejercita900×620,1120×720,1366×768 y1920×1080; conserva comprobaciones de
mensajes globales, imágenes, errores, foco y navegación. Las capturas de Scene
excluyen el marco nativo, por lo que sus píxeles son menores que la ventana Stage.
Los datos QA/DF son exclusivamente demostrativos, suministrados a controles reales.
La CI Windows/Linux del HEAD publicado se verifica en el PR de continuación;
la sonda gráfica Windows se reporta separadamente de JUnit y de CI.

## Contraste y accesibilidad

Texto blanco en el botón: mínimo4.89:1 en normal,5.65:1 en hover,8.47:1 pressed y
4.53:1 disabled. Selección lateral: mínimo4.89:1. Se evalúan ambos extremos de
gradientes con canales monótonos; no existe un punto interior más claro. El texto
secundario del encabezado se oscurece a #4e6a5f para la superficie verde suave.
Los campos conservan labelFor, errores textuales y foco explícito. El estado del
patio y el frente no se comunican únicamente mediante color.

## Evidencias y límites

ZIP privado `DockFlow-M09-VP01-capturas.zip`: capturas reales antes/después,
resultados de ambas sondas, referencia V07 para comparación privada y manifiesto
de evidencias. Incluye registro vacío/con vehículos, rechazo por duplicado, cola
llena, cinco errores, consulta, navegación, estado global, foco, frente/selección
y las cuatro resoluciones. No se adjunta automáticamente al PR.

En ventanas pequeñas se requiere desplazamiento vertical y se omiten ilustraciones
antes que texto. Consulta detallada y errores pueden empujar la tabla hacia abajo;
no se ocultan para optimizar una captura. El ancho máximo central1480 px se conserva
para no extender excesivamente formularios y tabla en pantallas grandes.
No se acredita auditoría con lector de pantalla, distintos DPI ni ejecución gráfica
Linux: CI verifica compilación/pruebas, no apariencia en otro escritorio.

Veredicto de preparación técnica y visual: **M09 PREMIUM VISUAL READY**.
La aceptación visual del director y cualquier fusión siguen siendo decisiones
humanas separadas. No se inicia M10.
