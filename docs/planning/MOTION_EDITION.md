# DockFlow Premium 1.1 — Motion Edition

## Baseline y protección

M16 parte de main `0f5451768a76e729b9576251746023e958e08dc0`, confirmado con origin el 7 de diciembre de 2026. Árbol inicial limpio. Rama de referencia local `release/stable-1.0`; integración `ui/motion-edition`. No se modifica main ni las etiquetas `original-import` / `contrato-v1.0`. No existe etiqueta `v1.0`.

ZIP académico 1.0 conservado y copiado independientemente fuera del repositorio. SHA-256 de ambas copias: `2d12487cae90bdfaa814e318f1e1556fbd8dbac54012112f12d754dbb675abc5` (48 778 332 bytes). La entrega anterior sigue siendo la contingencia estable.

Baseline: Java 21, JavaFX 21.0.13, Maven Wrapper, 429 JUnit y 297 comprobaciones gráficas históricas. Recursos runtime: 35 archivos, 3 078 995 bytes; ningún recurso añadido o modificado en M16. POM, dependencias, core y contrato sin cambios. Las 297 aserciones originales se conservan. No hay nueva sesión ni Timeline de negocio.

## Secuencia autorizada

| Etapa | Alcance | Puerta de revisión |
|---|---|---|
| M16 | Foundation: tokens, cancelación, navegación, preferencias de movimiento | Primer ejecutable y revisión del director |
| M17 | Inserciones/extracciones y punteros sobre snapshots reales | CP-01–04, posiciones físicas estables |
| M18 | KPI y simulación visual, progreso del controlador existente | Cadencias y ausencia de ticks duplicados |
| M19 | Panel didáctico y comprobaciones derivadas de snapshots | Explicaciones contrastadas con CP |
| M20 | Splash, notificaciones, tema nocturno y audio opcional | Ambos temas y tres niveles de movimiento |
| M21 | Regresión, estrés, 48 combinaciones, brief focalizado y paquete | Evidencias y revisión independiente |

Sólo M16 se implementa en esta intervención. M17–M21 requieren la aprobación progresiva indicada por el director. No se genera todavía la entrega académica 1.1 definitiva.

## M16 implementado

- `MotionSettings`: nivel completo/reducido/desactivado, local a la sesión. Configuración expone un selector real con etiqueta asociada. No persiste datos ni preferencias entre ejecuciones.
- `MotionTokens`: 110/170/210 ms. Interpolación EASE_OUT.
- `MotionManager`: un efecto por nodo; reemplaza y restaura antes de iniciar otro. Cambiar preferencia cancela todos los efectos. Cierre elimina los filtros y listener de foco. Sin callbacks de negocio.
- Navegación autoritativa inmediata entre las seis vistas persistentes. Completo añade 4 px de desplazamiento y énfasis de opacidad; reducido sólo énfasis de 110 ms; desactivado no crea animaciones. El icono de la ruta activa recibe énfasis breve; selección y foco conservan su CSS independiente.
- Microinteracciones de entrada, pulsación y foco en botones, campos y selectores mediante filtros únicos en Scene. Sin escala, cambios de tamaño ni recortes de controles vecinos. Las tarjetas estáticas no se presentan como interactivas.
- El cierre de Stage detiene movimiento y el controlador existente. Preferencias independientes de patio, semilla, historial y bitácora.
- Empaquetador existente admite `-AppVersion`, conservando 1.0.0 por defecto; candidato de revisión 1.1.0, no release ni etiqueta.

## Verificación y reproducción

Regresión original: `tools/ui/verificar_interfaz.ps1` sin retirar ni modificar aserciones. Se añade preparación de foco nativo al comienzo y antes de las dos aserciones afectadas por redimensionamiento (ventana activa, espera de la propiedad real y diagnóstico), reutilizando el mecanismo M14. No cambia el foco de la aplicación productiva ni sustituye Tab/Shift+Tab. Sonda adicional: `tools/ui/verificar_motion.ps1 -EvidenceDirectory <directorio-externo> -JavaHome <JDK21>`; ejecutarlas por separado para evitar interferencias de foco nativo.

La sonda Motion comprueba 14 condiciones: efecto único, 500 sustituciones sin acumulación, cancelación/restauración, desactivado, reducido sin desplazamiento, cierre, 200 navegaciones sobre vistas persistentes, conservación del formulario, selector real y navegación inmediata en los tres niveles. Captura real `m16-configuracion.png` fuera del repositorio.

Primer intento de sonda original: 295/297; dos fallos de foco (borde de Registrar y foco en Placa tras registrar). Hubo otra ventana de prueba durante parte de la ejecución: no se atribuye automáticamente a la aplicación ni se oculta el intento. Segundo intento exclusivo: 295/297, los mismos dos fallos. Se identificó que las primeras comprobaciones no preparaban el foco nativo de Stage, a diferencia de las de M12. Tercer intento: 296/297; foco correcto, inicio desplazado. Se evita animar el montaje previo a Scene. Cuarto intento: 295/297, inicio correcto, foco nativo nuevamente ausente después de redimensionar. La preparación se extiende a los dos puntos de foco afectados; no reintenta ni elimina aserciones.

## Límites

M16 no anima todavía celdas, KPI ni eventos operativos. No implementa modo didáctico, sonido, notificaciones, tema nocturno ni splash. Los efectos son sutiles para conservar legibilidad y estabilidad. Las capturas estáticas documentan composición, no prueban temporalidad; la sonda adicional verifica cancelación y exclusión de movimiento.

No se declara aceptación visual humana, cierre de riesgos docentes, auditoría de Claude ni aprobación académica. No se publica el ZIP privado ni se fusionan ramas.

## Resultado del candidato M16

- Regresión final con preparación nativa: **297/297**, incluidas CP-01–04 y seis pantallas en las cuatro resoluciones originales. Se conservan los cuatro intentos previos y sus diagnósticos fuera del repositorio. No se certifica determinismo universal del foco de Windows.
- Sonda específica Motion: **14/14** (no sumadas a JUnit).
- Core independiente y reactor: **429 JUnit, cero fallos/errores/omitidas**; Enforcer aprobado.
- AST: 25 fuentes, seis negativos y dos positivos de autoprueba aprobados.
- JavaDoc pública/protegida de ambos módulos: doclint y Werror, salida 0. ConsolaDemo: salida 0 (primer comando con paquete equivocado corregido antes del ensayo).
- Sin diferencias en core, contrato, dependencias ni recursos frente a stable-1.0.
- Veredicto: **M16 READY FOR DIRECTOR REVIEW**. Requiere revisión visual humana; no autoriza M17. La prueba nativa depende de foco real y debe ejecutarse sin interacción concurrente.

### Portable privado de revisión

jpackage 1.1.0 generado desde `5854229`, árbol limpio. Incluye runtime y los mismos recursos; el empaquetador volvió a ejecutar clean verify con éxito. **Arranque nativo NO VERIFICADO**: tanto el controlador gráfico como Start-Process fueron rechazados por Windows: `An Application Control policy has blocked this file`. No se modificó ni eludió la política. El candidato sólo puede validarse nativamente en un entorno donde su ejecución esté autorizada; no es un release certificado.

Veredicto condicionado final: **M16 READY WITH CONDITIONS**. Foundation y regresión JavaFX verificadas; faltan arranque/cierre del portable bajo la política de Windows y revisión visual humana. La aprobación del director es necesaria antes de M17.

## M17 — Living Circular Queue (7 de diciembre de 2026)

Implementado sobre `10d069c`, conservando la base CircularChange que estaba sin versionar. No se inicia M18.

### Implementación

- `CircularChange`: diferencia inmutable entre el snapshot mostrado previamente y el nuevo resultado exitoso. El arreglo de celdas se obtiene una vez por renderizado y se conserva sólo hasta el siguiente; no se replica el motor.
- `VistaArregloCircular`: actualiza primero todas las celdas, placas y banderas. Superpone un Pane decorativo no administrado, sin foco ni eventos del ratón, recortado a los límites del gráfico. Aparición del camión de llegada, contorno de la celda afectada, énfasis de marcadores y búsqueda, pulso del almacén y camión de salida etiquetado «Fuera de la cola». Los vehículos restantes conservan las coordenadas calculadas por índice.
- Memoria exclusivamente visual de posiciones liberadas: un boolean por índice. Se borra al reiniciar o reemplazar el arreglo. Retorno de FIN/FRENTE a cero y reutilización efectiva tienen mensajes diferentes, incluidos los casos de capacidad uno.
- `MotionManager.playVisual`: registra el grupo visual en el administrador M16. Cancelar, navegar, cambiar nivel o cerrar elimina nodos y restaura opacidad. Otro snapshot y un redimensionamiento limpian los efectos anteriores. No hay colas pendientes ni callbacks de negocio.
- Completo: 210 ms, camión decorativo con desplazamiento corto; reducido: 110 ms sin desplazamiento ni camión de salida; desactivado: sólo estado y mensajes. Búsqueda conserva su resaltado funcional cuando termina/cancela el pulso.
- El estado anterior es el último snapshot autoritativo mostrado: todas las mutaciones existentes refrescan de forma síncrona en el hilo FX. Rechazos no generan llegadas/salidas exitosas. Reinicios no se interpretan como extracciones.
- La navegación descarta efectos: una llegada registrada en otra vista no se reproduce como si acabara de ocurrir al abrir Arreglo. Para observar llegadas en uso normal, se puede mantener la simulación automática activa y navegar a Arreglo. Las operaciones manuales conservan sus rutas actuales.

### Verificación real

| Comprobación | Resultado |
|---|---|
| Core independiente clean verify | 429 JUnit, 0 fallos/errores/omitidas |
| Reactor clean verify y Enforcer | PASS; mismas 429 JUnit |
| Sonda original | 297/297, sin retirar aserciones |
| Sonda Motion M16 | 14/14, sin retirar aserciones |
| Sonda circular M17 | 181/181 |
| CP-01–04 | PASS por controles JavaFX; cinco vueltas en CP-04 |
| Capacidad/resolución | 1, 3, 8, 20 × 900×620, 1120×720, 1366×768, 1920×1080 |
| Simulación 250 ms | Ocho eventos reales; inicio repetido no duplica; pausa sin ticks; efectos terminan |
| Cierre con automático y efecto | Controlador detenido y decoraciones eliminadas |
| AST y autopruebas | 25 fuentes; 6 negativos y 2 positivos aprobados |
| JavaDoc core y UI | -protected -Xdoclint:all -Werror, salida 0 |
| ConsolaDemo | Salida 0 |
| javafx:run | Arranque, navegación nativa y cierre por Alt+F4; Maven BUILD SUCCESS, salida 0 |

Las 181 comprobaciones incluyen 128 verificaciones de límites de celdas por capacidad/resolución; no representan 181 escenarios únicos ni se suman a JUnit. La primera sonda encontró un pulso de marcadores tras reiniciar (23 PASS antes del fallo): corregido excluyendo efectos al reemplazar el arreglo. Posteriores corridas: 164/164, 176/176 y 181/181 al ampliar cobertura. Los registros se conservan fuera del repo.

### Evidencias y reproducción

`VerificarCircularMotion` acciona controles reales mediante fire/selección programática, incluidas confirmaciones. Para registrar la transición mientras Arreglo sigue visible, la sonda acciona el botón existente de registro sin cambiar de ruta; no llama al servicio ni añade controles productivos ocultos. También prueba el Timeline real de la aplicación a 250 ms. No se presenta la sonda como una sesión manual.

Capturas: cola llena N=3, reutilización/FIFO B-C-D, capacidad 1 y 20. Grabaciones FULL/REDUCED/OFF: snapshots reales del panel circular, con tiempos observados. El codificador GIF fusiona cuadros idénticos y retiene el último 250 ms; no genera maquetas ni ralentiza transiciones. Archivos privados `M17-FULL.gif`, `M17-REDUCED.gif`, `M17-OFF.gif`, resultados y manifiesto SHA-256. Ningún GIF se incorpora al runtime.

Desde la raíz del repositorio, con JAVA_HOME apuntando al JDK 21:

```powershell
.\mvnw.cmd -B -ntp -pl dockflow-core -am install -DskipTests
.\mvnw.cmd -B -ntp -pl dockflow-ui javafx:run
```

Sondas (secuenciales, directorios externos): `verificar_interfaz.ps1`, `verificar_motion.ps1` y `verificar_circular_motion.ps1`, en tools/ui, con `-EvidenceDirectory` y `-JavaHome`. El script `crear_gif_motion.py` toma directorio de sonda y salida; requiere Pillow sólo para preparar evidencia.

### Condiciones y veredicto

**M17 READY WITH CONDITIONS**: implementación y verificación JavaFX completas; revisión visual humana pendiente. El bloqueo nativo de Application Control de M16 sigue abierto y no se reintentó el portable ni se cambiaron protecciones. Sin certificación GUI Linux ni empaquetado nuevo; M21 conserva esa responsabilidad. Backend, contrato, POM, recursos gráficos y entrega estable 1.0 intactos (SHA-256 estable sin cambios). Sin nuevas dependencias productivas ni assets.

## M18 — Live Dashboard & Simulation (2026-12-07)

Base: `ddeaba9c3698ca19decbfb9de0a686dd6d4ee1f0`, rama `ui/motion-edition`.
No se inicia M19. Se preservan main, entrega 1.0, motor, contrato y dependencias.

### Implementación

- `PanelIndicadores` conserva las cuatro tarjetas. Cambia el número autoritativo antes del efecto; sólo anima valores modificados. Muestra fugazmente «antes N», sin contar valores intermedios ficticios. Acento verde al aumentar y terracota al disminuir; el significado sigue en los textos.
- `MotionOccupancySkin` interpola únicamente el ancho del relleno. `ProgressBar.progress` y los textos mantienen inmediatamente cantidad/capacidad reales. Se aplica al resumen existente y a Simulación; lleno/vacío/operativo también se expresan mediante texto.
- `LivingYardView` combina almacén y camión existentes con carretera vectorial. A lo sumo un vehículo decorativo y un borde temporal, fuera del modelo del patio, transparentes al ratón y sin foco. Un rechazo sólo genera borde/mensaje; nunca una llegada o salida exitosa. El almacén tiene actividad ambiental discreta derivada del mismo reloj, únicamente en Completo y con Simulación visible/activa.
- `SimulationProgressIndicator` observa `currentTime` del Timeline existente. No programa operaciones ni crea un segundo reloj de negocio. Pausa, cambios de intervalo y cierre se reflejan directamente. El indicador temporal funcional permanece disponible en Desactivado; no es una animación ambiental ni una estimación logística.
- `VistaSimulacion` actualiza snapshot/KPI antes de observar el evento para animarlo. Tabla persistente, iconos ligeros de llegada/salida/rechazo y énfasis breve de nuevas filas visibles. Sin scroll automático, sin reconstruir la lista, máximo 200 filas y contador real de intentos. La selección de un registro que permanece en la ventana de 200 se conserva.
- Todos los efectos usan `MotionManager`: 210 ms Completo, 110 ms Reducido; Desactivado aplica estado final. Cambio de snapshot, navegación, preferencias, reinicio y cierre cancelan efectos. Los callbacks sólo limpian presentación. El pulso ambiental es una propiedad enlazada al progreso del reloj y no acumula animaciones.

No hay assets nuevos ni dependencias adicionales. PNG + CSS: **3 064 573 bytes**; los originales y el manifiesto gráfico siguen intactos. Las imágenes se reutilizan desde classpath. Las preferencias siguen independientes del negocio.

### Evidencia y límites de interpretación

Sonda M18: **80/80**. Primera iteración: 75/75; se amplió a 80 con ocupación de Simulación, estabilización de nodos y navegación/cambio de velocidad activos. No se retiraron comprobaciones para obtener PASS.

Estrés real: 35 segundos a 250 ms, **139 eventos**, cuatro pausas por dataset agotado y reanudaciones explícitas. Máximo dos nodos decorativos; árbol observado **1863 → 1867**, máximo 1879, con navegación repetida. Se comprueban los cinco intervalos y un evento por tick; estas mediciones no certifican tiempo real ni ausencia de todas las fugas posibles.

Capturas de Simulación en 900×620, 1120×720, 1366×768 y 1920×1080. En ventanas pequeñas se apilan controles y se usa scroll vertical; la decoración no desplaza los controles fuera del ancho. Grabaciones FULL/REDUCED/OFF: llegada, salida, demostración, automático 0,5 s, cambio a 0,25 s y pausa. Capturas reales de la escena JavaFX por sonda, no sesión humana ni video generado. Los tiempos de los cuadros se conservan; el último se retiene 250 ms en el GIF.

Evidencias privadas fuera del repositorio, con manifiesto SHA-256. La escena demuestra eventos observados, no ocupación real de muelles ni movimiento físico de elementos del arreglo.

### Regresión final y revisión ejecutable

| Comprobación | Resultado M18 |
|---|---|
| Core independiente clean verify | 429 JUnit; 0 fallos, errores y omitidas |
| Reactor clean verify / Enforcer | PASS; mismas 429 JUnit |
| AST / autopruebas | 25 fuentes; 6 negativos y 2 positivos PASS |
| JavaDoc core y UI | -protected -Xdoclint:all -Werror; ambos salida 0 |
| ConsolaDemo | Salida 0 |
| Sonda original final | 297/297 |
| Motion M16 | 14/14 |
| Circular M17 | 181/181, incluidos CP-01–04 |
| Live M18 | 80/80 |
| javafx:run | Arranque, navegación nativa a Simulación y cierre Alt+F4; Maven salida 0 |

Los conteos se mantienen separados: incluyen comprobaciones repetidas por resolución, no representan escenarios únicos equivalentes a JUnit. Las pruebas GUI corresponden al equipo Windows actual; no certifican GUI Linux ni otros DPI. El cierre con simulación activa también se verifica en las sondas.

Reproducción desde la raíz con JAVA_HOME del JDK 21:

```powershell
.\mvnw.cmd -B -ntp -pl dockflow-core -am install -DskipTests
.\mvnw.cmd -B -ntp -pl dockflow-ui javafx:run
```

La entrega estable conserva SHA-256 `2d12487cae90bdfaa814e318f1e1556fbd8dbac54012112f12d754dbb675abc5`.

**M18 READY WITH CONDITIONS**: implementación y pruebas JavaFX completas. Quedan revisión visual humana y bloqueo nativo de Application Control heredado de M16; no se cambiaron protecciones ni se reconstruyó/certificó el portable. No se inició M19, no se fusionó main y no se publicaron binarios ni evidencias privadas.

## M19 — Educational Mode (2026-12-07)

Base `34448e9fae225514bcf5013b4e10e521de3f10df`, integración `ui/motion-edition`.

### Laboratorio integrado

Configuración permite activar **Laboratorio algorítmico**; permanece desactivado por defecto y es una preferencia de la sesión. Arreglo circular conserva sus controles y representación física, con un panel plegable adicional. No hay séptima ruta, otro servicio ni otro motor.

`EducationalAnalyzer` conserva el último snapshot observado y una memoria booleana exclusivamente visual de celdas liberadas. Obtiene celdas/FIFO una vez por snapshot, reutiliza `CircularChange` de M17 y produce `EducationalEvent` inmutable. `DockFlowApplication` comunica el tipo explícito de operación junto a su resultado: inserción, extracción, consulta, búsqueda, reinicio o carga. Los eventos del simulador usan su tipo contractual real. Las explicaciones no ejecutan operaciones.

`EducationalPanel` presenta operación numerada, código/mensaje reales, estados antes/después, fórmula, índice afectado y comparación física. La tabla conserva todos los índices, con desplazamiento interno para capacidades grandes; no oculta N. Resalta cambios de contenido **o banderas**, sin mover vehículos. Datos extensos se consultan en los tooltips; el bloque adicional despliega FIFO, invariantes y complejidad.

- Inserción/extracción: sustituciones numéricas del índice real y N real, exclusivamente tras éxito y diferencia correspondiente.
- Rechazos: código contractual, ausencia de mutación comprobada mediante snapshots y sin fórmula de éxito.
- Retorno a cero y reutilización tras una liberación observada tienen explicaciones distintas. Reiniciar borra esa memoria visual.
- Consulta/búsqueda: índice físico/lógico observado, sin extracción ni traza inventada de búsqueda.
- Reinicio: reemplazo del arreglo e historial, nunca extracción sucesiva. El panel explica la operación de patio; la semilla conserva sus controles y mensajes existentes.
- Demostración: lote de múltiples inserciones, con diferencias finales, sin una fórmula individual que pretenda explicar todo el lote.

El laboratorio sigue **la última operación observada**, incluso oculto; al activarlo no reproduce eventos atrasados. No hay congelación histórica ni cola de explicaciones. Cambiar semilla o velocidad no muta el patio ni inventa una operación de cola. La información es idéntica en Completo, Reducido y Desactivado; sólo el énfasis de la fórmula varía (210/110/0 ms). Navegar, plegar, desactivar o cerrar cancela efectos mediante MotionManager.

### Exactitud académica

Ocho comprobaciones se calculan desde los datos: N positivo, rango de cantidad, rango de punteros, ecuación modular, ocupadas/cantidad, correspondencia física/FIFO por contenido completo, coherencia de ÚLTIMO/banderas y ausencia de ÚLTIMO en vacío. Son comprobaciones de presentación, no sustituyen al verificador del motor. Las pruebas incluyen copias inconsistentes y vehículos con igual placa pero contenido distinto para descartar indicadores constantes.

Complejidades coherentes con DOCUMENTO_TECNICO: motor encolar/desencolar/frente O(1), buscar O(n), espacio O(N). Servicio registrar/buscar O(L+n+N), atender O(N) amortizado y O(N+h) en expansión, consultar O(N), reporte O(h+T). Se explican N/n/h/L/T y el costo adicional del refresco gráfico; no se confunde duración visual con costo algorítmico.

### Refinamiento de Living Yard

Se amplía moderadamente el almacén existente, con pavimento conectado a la carretera, arbustos vectoriales laterales y sombras suaves. No se cambian controles ni semántica, ni se inventan muelles ocupados o descargas. No hay assets ni dependencias nuevos. PNG + CSS: **3 065 756 bytes**.

### Evidencias y reproducción

Sonda `verificar_educational.ps1 -EvidenceDirectory <externo> -JavaHome <JDK21>`: **154/154**, tanto en la primera integración como tras el ajuste de legibilidad/pavimento. Incluye CP-01–04 (cinco vueltas), capacidades 1/20, los tres niveles, activación/desactivación, fórmulas, búsquedas, consultas, rechazo/validación, reinicios, lote, 12 eventos reales a 250 ms y cuatro resoluciones. Parte del conteo repite invariantes por operación: no son 154 escenarios únicos ni pruebas JUnit adicionales.

Capturas privadas: inserción, extracción, reutilización, lleno/vacío, N=1/N=20, comparador completo, modo oculto, cuatro resoluciones y Living Yard. GIF: snapshots reales del panel JavaFX mientras la sonda acciona controles de registro/atención; no es interacción humana ni video generado. Secuencia N=3, A/B/C, rechazo D, salida A, D en cero, FIFO B/C/D, vaciado y nuevo llenado sin reinicio. El script `crear_gif_educational.py` conserva los tiempos observados y añade margen blanco al lienzo para alturas variables, sin escalar ni recortar el contenido; retiene el último cuadro 850 ms. Pillow sólo se utiliza para evidencias, no es dependencia productiva.

### Regresión y condiciones de cierre

| Verificación | Resultado M19 |
|---|---|
| Core independiente / reactor clean verify | PASS; 429 JUnit, 0 fallos/errores/omitidas |
| Enforcer / AST / autopruebas AST | PASS; 25 fuentes, 6 negativos y 2 positivos |
| JavaDoc pública/protegida core y UI | -Xdoclint:all -Werror, ambos salida 0 |
| ConsolaDemo | Salida 0 |
| Original / M16 / M17 / M18 | 297/297 · 14/14 · 181/181 · 80/80, sin retirar aserciones |
| M19 | 154/154, dos corridas completas |
| CP-01–04 | PASS con controles reales y explicaciones verificadas; cinco vueltas CP-04 |
| Regresión de estrés M18 | 35 s a 250 ms: 139 eventos, 4 pausas por dataset agotado, nodos 1951→1955 (máximo 1967) |
| javafx:run | Arranque, activación nativa en Configuración, navegación/plegado del laboratorio y cierre Alt+F4; salida 0 |

Las pruebas GUI corresponden al equipo Windows actual. Las pruebas de teclado originales se conservan; no se declara certificación WCAG completa, lector de pantalla, GUI Linux ni otros DPI. En tamaños pequeños se utiliza desplazamiento vertical; el panel puede plegarse para recuperar espacio para el círculo. No hay opción de congelación histórica: siempre se sigue la última operación.

**M19 READY WITH CONDITIONS**: implementación, evidencias y pruebas completas; revisión visual humana pendiente. El bloqueo nativo de Application Control de M16 permanece abierto, sin modificar protecciones ni reconstruir el portable. Backend, contrato y dependencias intactos. ZIP estable conserva SHA-256 `2d12487cae90bdfaa814e318f1e1556fbd8dbac54012112f12d754dbb675abc5`. No se inició M20 ni se fusionó main.


## M20 — Motion Identity

Candidato de implementación: `818c46a1809730a720384db8b6fca6b9a940ac6c`, sobre M19 `51c901e`. Continúa la identidad original de Val y la presentación Premium; no modifica core, contrato, dependencias ni main.

### Implementación

- `ThemeManager` aplica la hoja de tokens nocturnos a la ventana y sus ventanas propietarias, incluidos diálogos, selectores y tooltips. Mantiene las seis vistas y sus controles. Los colores vectoriales del patio, resaltados y encabezados reciben clases semánticas; las imágenes no se invierten ni modifican. El cambio cancela efectos obsoletos y enfatiza brevemente el título, sin reiniciar el Timeline ni ejecutar negocio.
- `SplashView` presenta isotipo, textura, Motion Edition y candidato 1.1.0 en la misma ventana. Cuatro grupos de preparación real se ejecutan en pulsos JavaFX para permitir renderizado entre grupos. No hay espera mínima ni porcentajes ficticios. Un guard evita reentradas durante layout/captura; el reloj de preparación se detiene antes de presentar la escena principal. El cierre y los errores cancelan la inicialización.
- `NotificationManager` conserva como máximo tres avisos y tres temporizadores de vencimiento, sin cola pendiente. Aparición/cierre usan MotionManager; el cierre manual y los cambios de nivel son cancelables. El contenedor no intercepta el espacio exterior ni solicita foco. Se mantienen el estado global y los errores del formulario. Los éxitos automáticos no generan avisos ni sonidos; se notifican las pausas contractuales relevantes y se limitan duplicados inmediatos.
- `AudioManager` usa Java Sound en un trabajador daemon único, separado de JavaFX y sin acceso al servicio. Descarta solicitudes mientras prepara un sonido y reemplaza la reproducción previa. Volumen cero y desactivación cancelan mediante generación de solicitudes; la liberación del dispositivo no bloquea FX. Los errores del dispositivo se informan en Configuración sin afectar operaciones. No se certifica escucha humana ni hardware universal.
- `PresentationSettings` conserva únicamente preferencias de esta ejecución: claro, movimiento completo, didáctico desactivado (M19), avisos activados, audio desactivado y volumen 25%. Restablecerlas no modifica patio, historial, bitácora, semilla, capacidad, velocidad ni borradores. No se introduce persistencia.

### Recursos y límites

Sin nuevas imágenes ni dependencias. PNG + CSS: 3 076 484 bytes. Cinco WAV originales: 42 110 bytes; procedencia, formato y hashes en el manifiesto. `java.desktop` ya está incluido en el script de empaquetado; no se reconstruye el portable. Application Control continúa abierto, sin cambios de seguridad.

### Incidencias resueltas durante la verificación

La primera adaptación de la sonda original no compiló porque la señal de arranque era de paquete: se expuso una copia documentada del futuro y se mantuvieron todas las aserciones. La grabación por pulsos detectó una reentrada al preparar la escena principal; se añadió exclusión durante la preparación y se detuvo el reloj antes del cambio de escena. Los intentos fallidos permanecen en los registros privados; no se contabilizan como PASS. El codificador inicial de GIF rechazó áreas cliente de distinto tamaño; ahora conserva los cuadros sin escalarlos, añadiendo únicamente margen al lienzo.

La primera regresión original terminó en 296/297 por restauración del foco de una vista oculta, que desplazaba Historial a 1366 px. Se corrigió enfocando explícitamente la ruta pulsada (`111cd8b`); la repetición íntegra pasó 297/297. La nueva prueba nocturna de teclado requirió preparar el foco nativo con un máximo de dos clics y sincronización de pulsos antes de ejecutar una sola secuencia Tab/Shift+Tab. No se reintentan ni retiran las aserciones de navegación.

### Resultados finales y evidencias M20

Código productivo verificado: `111cd8bda5781ebeedae0b00dfbbbbf087240512` (incluye `818c46a`). Los cambios posteriores son sondas, manifiesto y documentación.

| Verificación | Resultado |
|---|---|
| Core independiente / reactor clean verify | PASS, 429 JUnit; cero fallos, errores u omitidas |
| Enforcer / AST / autopruebas | PASS; 25 fuentes, 6 negativos y 2 positivos |
| JavaDoc pública/protegida core y UI | PASS con -Xdoclint:all -Werror |
| ConsolaDemo | Salida 0 |
| Sonda original / M16 / M17 / M18 / M19 | 297/297 · 14/14 · 181/181 · 80/80 · 154/154 |
| Sonda M20 | 166/166, incluidas 48 combinaciones de seis vistas, dos temas y cuatro resoluciones |
| CP-01–04 | PASS en regresiones gráficas; se conservan todas las aserciones |
| Estrés M18 | 35 s a 250 ms: 139 eventos, 4 pausas contractuales; nodos 2066→2054, máximo 2083 |
| Estrés M20 | 20 s a 250 ms: 79 eventos, cambios de tema y movimiento sin ticks adicionales |
| javafx:run | Arranque real y cierre nativo Alt+F4; Maven BUILD SUCCESS y salida 0 |

Las categorías anteriores no se suman como pruebas únicas equivalentes. Las 48 combinaciones forman parte de las 166 comprobaciones. Se revisaron capturas de ventana y contenido completo para alcanzar también las secciones bajo desplazamiento. Ocho pares principales de contraste superan 4,5:1; no equivale a certificación WCAG, lector de pantalla, otros DPI ni GUI Linux.

Paquete privado: 61 PNG (48 combinaciones, 12 contenidos completos y personalización), tres GIF reales de splash, tema y avisos, hojas de contacto, resultados y manifiesto SHA-256. Los GIF provienen de snapshots JavaFX accionados por la sonda, no de interacción humana. Conservan tiempos observados y añaden 600 ms de retención final para revisión; el tiempo del splash incluye el coste de capturar cuadros y no es un benchmark de inicio. No se versionan evidencias privadas.

**M20 READY WITH CONDITIONS**. Implementación y regresión completas; pendiente revisión visual/sonora humana. Se verifica la tolerancia a dispositivo de audio ausente, pero no se certifica percepción sonora ni compatibilidad universal de hardware. Preferencias sólo de sesión. Application Control continúa abierto; no se reconstruyó ni certificó el portable. Core, contrato, dependencias, main y entrega estable 1.0 preservados. No se inicia M21.

## M21 — cierre de Motion Edition

M21-A auditó ecfab689 de forma independiente: 429 JUnit, 297 originales y 595 Motion. Veredicto MOTION EDITION APPROVED WITH CONDITIONS; cero P0/P1/P2 atribuibles a Motion y cero ticks duplicados. El primer intento identity falló en Tab nativo; el segundo pasó 166/166. Se conserva esa incidencia, las aserciones y la distinción entre automatización Robot y revisión humana. No se atribuyen las correcciones posteriores a Claude.

Correcciones: identificación visible DockFlow Premium 1.1.0 / Motion Edition; splash sin Candidato; avisos en zona reservada de 112 px, desplazable y oculta sin mensajes, nunca sobre KPI/controles; texto secundario de celdas ocupadas #4e6a5f sobre #e0f0e4. Sin cambios de negocio, core, contrato ni dependencias.

### Respaldos distintos de 1.0

- ZIP académico: DockFlow_1.0_academico.zip, 48 778 332 bytes, SHA-256 `2d12487cae90bdfaa814e318f1e1556fbd8dbac54012112f12d754dbb675abc5`. Procede de la entrega académica final 1.0 y su copia estable.
- ZIP portable: DockFlow-1.0.0-windows-x64.zip, 37 040 533 bytes, SHA-256 `ef22f6771d699cceb11869700a642fe7da1b03dff3c2565009b5586466a3d138`. Procede del candidato-final de M15-A conservado anteriormente en temporales.

Ambos copiados a la carpeta privada permanente DockFlow_Respaldo_1.0 en Descargas; hashes de origen y destino iguales. No se sobrescribieron originales. La cifra M20 PNG+CSS de 3 076 484 tenía una diferencia documental de tres bytes frente al checkout auditado (3 076 481). La medición M21 del manifiesto incorpora además la corrección CSS autorizada; no incluye ICO ni WAV.

Smart App Control activo y lanzador sin firma: condición de distribución abierta, no defecto Motion. No se alteran políticas ni se elude el bloqueo. La distribución final se identifica como pendiente de validación nativa en equipo autorizado. La revisión visual/sonora humana y riesgos docentes siguen abiertos.

Medición final M21: **3 076 612 bytes PNG + CSS**, 32 PNG y dos CSS; audio separado **42 110 bytes**, cinco WAV. SHA-256 y formato de audio preservados. La corrección de contraste usa #4e6a5f; su valor aplicado se comprueba en una celda ocupada real, no sólo en una constante del test.

Regresión final M21 sobre las correcciones: 429 JUnit; 297 GUI originales; M16 14/14, M17 181/181, M18 80/80, M19 154/154, M20 166/166; sin retirar aserciones. Sonda adicional de cierre: 14/14, incluida altura efectiva (no cero) de avisos, no superposición en ambos temas a 900 y 1366, color aplicado y contraste 4,99994:1. AST/autopruebas, Enforcer, ConsolaDemo y JavaDoc estricta de ambos módulos aprobados. CP-01–04 conservados en las sondas.

Comprobación directa adicional mediante entrada nativa, fuera de Robot: Tab avanza de Transportista a Mercancía; Shift+Tab regresa, con foco visible observado. La primera lectura AX fue anterior al procesamiento del teclado; se verificó el destino en capturas posteriores. Esto no es aceptación humana. Arranque javafx:run y cierre Alt+F4 con salida 0.

Documento académico exportado mediante Word y renderizado página por página: exactamente cinco páginas, datos académicos confirmados, sin recortes. Se conservan las evidencias históricas con su procedencia; el paquete añade capturas actuales de laboratorio y tema nocturno. PR #18 abierto en borrador, sin merge. Las evidencias, PDF/DOCX y paquetes permanecen privados.
