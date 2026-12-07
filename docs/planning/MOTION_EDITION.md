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
