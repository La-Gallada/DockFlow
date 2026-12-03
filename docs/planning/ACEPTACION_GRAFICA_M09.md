# DockFlow Premium · Evidencia M09

## Autorización y Git

El 2026-12-03 el director autorizó expresamente M09 en paralelo, manteniendo
M08 abierto y PR #9 limitado a HF01. Estado inicial limpio; HEAD local/remoto
fc6025201d1719595127fe9ad9c38164a7c86011. Rama nueva ui/astra-m09-shell-registro.
Al inicio main estaba en5af26f1 y la rama original de Val en cb844885. Astra no fusiona
ni se crean etiquetas. No se inicia M10. M08 aún requiere aceptación humana.

Código productivo probado: commit2a78fe8; sonda versionada en a945ad9.
El manifiesto adjunto registra SHA-256 de los siete Java productivos y CSS
probados, más39 capturas reales. Los commits posteriores documentales no alteran
ese código. Entorno: Windows, Oracle JDK21.0.12.1, JavaFX21.0.13, Maven3.10.2
mediante Wrapper3.3.4. Dependencias locales reutilizadas de caché.

## Implementación y autoría

La identidad y la interfaz original son contribución de Val. Astra conserva
su historia y sus operaciones y extrae AppShell, PanelIndicadores,
FormularioRegistro, ResumenPatio, TablaFifo y RecursosUI. DockFlowApplication
conserva la coordinación de una única pareja servicio/simulador por sesión.
Todas las llamadas de negocio permanecen en el hilo JavaFX. Sin dependencias
productivas nuevas, segundo motor, validaciones duplicadas ni cambios al core.

Sidebar único con marca geométrica nativa, cuatro rutas funcionales y dos
pendientes deshabilitadas con fase explícita; Información abre diálogo real.
Las vistas se conservan, junto a entradas y errores del formulario. Encabezado
contextual y cuatro KPI del mismo snapshot. Consulta del frente sólo lee: no
atiende ni borra búsqueda. Mutaciones exitosas invalidan resultados anteriores;
rechazos los preservan. FIN se rotula como siguiente inserción; LLENA/VACÍA
provienen del snapshot, incluso cuando frente==fin.

FIFO usa filas de presentación con turno de la posición del arreglo lógico.
No usa indexOf ni permite ordenar/reordenar columnas. Placeholder vacío explícito.
Mensajes globales quedan fuera de scrolls y vistas; formulario mantiene todos
los errores contractuales. El botón terracota tiene hover, pressed, foco y
estilo disabled; los campos conservan labelFor y ayuda accesible de error.

## Recursos y comparación visual

16 PNG productivos,322174 bytes (0.307 MiB),3.84% del presupuesto de8 MiB.
Son derivados V07 ya optimizados: hashes comprobados, alfa y proporción
conservados. RecursosUI comparte Image por ruta; ImageView independientes.
No se incluyen ZIP, mockups, reportes privados ni recursos de fases futuras.
Se inspeccionaron bordes reales sobre blanco, crema y verde; iconos blancos
reservados al sidebar. No se generaron imágenes nuevas.

La comparación con 01-registro-y-espera.png se repitió a ventana1448×1086.
Se mantienen verde/crema/terracota, cards blancas redondeadas, jerarquía, cuatro
KPI, formulario/resumen y FIFO inferior. Desviaciones deliberadas:

- Sidebar reemplaza las pestañas repetidas.
- Marca y decoración de ventana nativas; sin barra de título dibujada.
- Ilustración disponible de almacén más contenida; no se usa fondo oscuro.
- Campos libres en vez de combos; no aparece validación positiva ficticia.
- Contadores/índices reales y consulta reemplazan badges contradictorios.
- Tabla conserva FIFO y ofrece tooltip para contenido extenso.
- En ventanas pequeñas hay2 columnas KPI y tarjetas apiladas; el contenido
  y el lateral pueden desplazarse verticalmente. La decoración se oculta
  antes de disminuir texto. En gran tamaño se limita el ancho a1480 px.

El resultado requiere aceptación visual del director, no equivalencia píxel a
píxel con una imagen que contiene información no contractual.

## Verificación

| Comprobación | Resultado real |
|---|---|
| Sonda gráfica |67 PASS /0 FAIL:35 de HF01 preservadas y32 nuevas M09 |
| Navegación |4 rutas conservan snapshot; entradas y5 errores persisten |
| KPI y resumen |4 valores simultáneos, índices, lleno/vacío y último−1 correctos |
| Frente |OK y COLA_VACIA; consulta conserva patio y búsqueda |
| FIFO |Turnos1/2 y placas DF-001/002 correctos; ordenación/reordenación desactivadas |
| Recursos |Imágenes cargadas sin error, preserveRatio y caché del almacén compartida |
| Dimensiones |900×620,1120×720,1366×768,1920×1080; zona global visible en4 vistas |
| Layout |Sin desbordamiento horizontal del contenido; errores y fases pendientes legibles |
| Tipografía |Segoe UI resuelta en Windows; fuente reportes Consolas |
| Core independiente clean verify |429 pruebas,0 fallos/errores/omitidas; BUILD SUCCESS |
| Reactor clean verify |429 pruebas,0 fallos/errores/omitidas; BUILD SUCCESS |
| Enforcer |PASS |
| AST |25 fuentes productivas sin hallazgos |
| Autopruebas AST |6 negativos detectados y2 positivos aceptados |
| javafx:run y cierre |Ventana real inspeccionada; Alt+F4; Maven salida0 / BUILD SUCCESS |
| Teclado observado |Click Placa y Tab: borde de foco pasa a Transportista |
| Integridad |Diff vacío core/contrato/POM; etiquetas históricas intactas |

La primera iteración detectó9 fallos de geometría del mensaje global. Se
corrigieron límites mínimos y distribución mediante GridPane; no se retiraron
comprobaciones para lograr PASS. La inspección posterior detectó recortes de
rutas pendientes: se corrigieron y se añadieron4 comprobaciones explícitas.
No hay advertencias CSS ni excepciones observadas en la ejecución final.
Los67 casos gráficos no se suman a JUnit. CI no ejecuta una GUI real.

## Capturas privadas

39 PNG de escenas reales, no mockups. El ZIP privado incluye capturas, resultados,
README y manifiesto sin rutas personales. No se publica automáticamente.
Las dimensiones de ventana incluyen bordes del SO: el área PNG es menor.

ZIP privado: DockFlow_M09_Capturas_Privadas.zip,4315186 bytes,42 entradas.
SHA-256: `5bd505d817c0229192482cfb8ca92ac2055dbef5ea4a71628f10168c4efc0f79`.
Recursos runtime totales (PNG y CSS):330918 bytes; imágenes:322174 bytes.

| Evidencia solicitada | Archivo |
|---|---|
| Registro inicial |01-inicio.png |
| Registro con vehículos |m09-02-registro-con-vehiculos.png |
| Errores |m09-03-formulario-errores.png |
| Duplicado |m09-04-placa-duplicada.png |
| Llena |m09-05-cola-llena.png |
| Frente |m09-06-consulta-frente.png |
| Sidebar/navegación |m09-07-sidebar-navegacion.png |
| Mensaje global |m09-08-estado-global.png |
| Mínimo |m09-ventana-900.png |
|1366×768 |m09-ventana-1366.png |
|1920×1080 |m09-registro-1920-con-vehiculos.png |
| Comparación V07 |m09-comparacion-mockup-1448.png |
| Tabla completa al desplazar |m09-tabla-fifo-detalle.png |

Hashes/dimensiones de todas las capturas: [M09_EVIDENCE_MANIFEST.json](M09_EVIDENCE_MANIFEST.json).
Reproducción: tools/ui/verificar_interfaz.ps1, según README de herramientas.

## Publicación, límites y veredicto

PR M09 dirigido a main para activar el workflow Windows/Linux existente.
Durante el trabajo, PR #9 fue fusionado externamente el2026-12-03 a09:28
(America/Costa_Rica), commit ced9bd494565f375bc5d20099ba4ef56f7b02651.
Astra observó el cambio al publicar; no ejecutó la fusión. PR #10 muestra
los cambios propios M09 contra main. La rama HF01 sigue en fc60252.
Comprobar la ejecución de CI asociada al HEAD publicado antes de aceptar;
este documento no anticipa un PASS remoto. No hay merge ni tags nuevos.

Pendientes: aceptación visual del director, aceptación humana de M08, GUI Linux,
DPI alternativos, lector de pantalla y recorrido exhaustivo de teclado. El
inspector accesible reportó foco atrasado aunque el borde cambió correctamente
con Tab; no se certifica compatibilidad con lectores de pantalla.

Capacidad sigue8; sin Timeline, círculo premium, historial definitivo ni
configuración completa. Las funciones existentes de Val siguen accesibles.
Reinicio conserva la semántica HF01 de sesión (patio e historial más semilla42).
CP-01..04 gráficos a capacidad3 permanecen pendientes de M10.

**M09 READY FOR VISUAL ACCEPTANCE**, sujeto a CI del HEAD publicado y revisión
visual del director. Este veredicto no cierra M08 ni autoriza M10.
