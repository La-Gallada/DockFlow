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
