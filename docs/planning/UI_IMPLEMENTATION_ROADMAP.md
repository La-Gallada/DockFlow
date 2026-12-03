# DockFlow · Roadmap de continuación gráfica

PREMIUM-00 fue aprobado como preparación, no como milestone oficial adicional.
Base de Val `cb844885df35c2325fc5d39f46677c07a0cf4e3d`; rama autorizada
`ui/astra-finalizacion`. Este roadmap no cambia el estado formal de ROADMAP.md
ni declara cerrados hitos. No avanzar automáticamente entre fases.

| Fase | Trabajo | Salida verificable y condición |
|---|---|---|
| PREMIUM-00 | Estudio Val,46 imágenes,6 mockups, catálogo, arquitectura/paleta | Propuesta aprobada por director; sin código premium |
| M08-UI-HF01 | UI-01/UI-02, ajustes locales, documentación, pipeline externo, evidencia | Regresión gráfica,429 JUnit, AST/Enforcer, javafx:run/cierre, PR/CI; revisión E2/director pendiente |
| M09 | Shell, sidebar único, header por ruta, KPI y Registro premium | Formulario contractual, FIFO, estados reales, navegación funcional, contraste y4 tamaños; integrar sólo assets utilizados |
| M10 | Capacidad configurable y representación circular, consulta/búsqueda | Capacidades1/3/8/20, marcadores coincidentes, posiciones lógicas, CP-01..04 en capacidad3 |
| M11 | Simulación automática, Turnos, Historial/reportes | Un Timeline,1 paso/tick,15 candidatos, pausa/reanudar/velocidad, FIFO y texto contractual/copia |
| M12 | Configuración final, consistencia, accesibilidad/optimización | Reinicios independientes y confirmación obligatoria, teclado,4 tamaños, presupuesto≤8MiB, cierre limpio |
| M13 | Documento técnico/evidencias | Evidencia real trazable por commit; autoría y limitaciones explícitas |
| M14 | Auditoría independiente Claude Opus | Hallazgos revisados; no sustituir auditoría por autoaprobación |
| M15 | Defensa y empaquetado | Distribución reproducible, demostración académica y aprobación final |

## Matriz de requisitos y riesgos

| Requisito | Dependencia | Prueba |
|---|---|---|
| Motor intacto, pareja única, hilo JavaFX | Todas | Diff de core/contrato/dependencias, AST, revisión de eventos |
| Búsqueda vigente y resultado global | HF01 | Mutación/consulta/rechazo/reutilización/reset/cancelación, todas las pestañas |
| Registro y cola FIFO | M09 | Errores múltiples, duplicado, lleno, entrada preservada |
| FRENTE/FIN/ÚLTIMO y lleno/vacío | M10 | Snapshot en capacidad1/3/8/20, frente==fin lleno y vacío |
| CP-01 | M10 | Capacidad3, QA-001/002/003 admitidos; QA-004 rechazado |
| CP-02 | M10 | Atender QA-001; QA-004 reutiliza físico0 sin mover otros |
| CP-03 | M10 | Atención QA-002/003/004 en FIFO |
| CP-04 | M10–M12 | Vaciar/rellenar varias vueltas sin desbordar |
| Simulación reproducible | M11 | Candidato consumido incluso rechazado, agotamiento, pausa y velocidad real |
| Reporte e historial | M11 | DTO registros/textoPlano, índice liberado, copia exacta |
| Reinicios independientes | M12 | Cancelación y semilla/patio/sesión separados |
| Accesibilidad y recursos | Cada fase/M12 | Contraste, foco, etiquetas, alfa sobre3 fondos,4 tamaños |

Riesgos: legibilidad del círculo en20 posiciones; competencia entre decoración
y explicación; transparencias parciales y texto incrustado en assets; DPI/fuentes
distintas entre sistemas; clase gráfica monolítica; capacidades aún fijas durante
HF01; evidencia técnica confundida con aceptación humana. Mitigar con controles
nativos, vista lineal complementaria, imágenes a escala real, extracción gradual
de componentes y registro explícito de pendientes.

No introducir hilos que muten el servicio, validaciones paralelas, datos ficticios
presentados como reales ni nuevas dependencias gráficas innecesarias. No merge,
tags ni publicación de adjuntos privados sin autorización. El PR de HF01 sirve
para revisión e integración futura, no acredita por sí solo cierre M08.

## Autorización paralela M09

El 2026-12-03 el director confirmó explícitamente: «Sí, autorizo M09 en paralelo».
Se autorizó partir de `fc6025201d1719595127fe9ad9c38164a7c86011`, crear una rama
separada y mantener PR #9 limitado a HF01 y M08 abierto. Rama resultante:
`ui/astra-m09-shell-registro`. La revisión técnica de M08 no sustituye aceptación
personal de E2 ni autorización de cierre. No se autoriza M10 por esta decisión.

M09 materializa shell, recursos utilizados, header/KPI, registro, resumen/FIFO
y consulta del frente según el alcance específico aprobado para esta fase.
El PR de continuación apunta a main para ejecutar el workflow existente, que
sólo admite PR hacia main. Durante el trabajo, el PR #9 fue fusionado externamente
a main (ced9bd4,2026-12-03 a09:28 hora de Costa Rica). Astra no ejecutó esa
fusión. El PR #10 de M09 presenta ahora sólo su continuación frente a main.
Esta observación no sustituye aceptación humana ni declara cerrado M08.

## Autorización M10

El 2026-12-03 el director autorizó explícitamente iniciar M10 en paralelo desde
`03c4c74`, en `ui/astra-m10-arreglo-circular`, manteniendo separado el PR #11.
Durante la intervención se observó su fusión externa a main mediante `eb5e6f5`
(10:26:49, Costa Rica). Astra no ejecutó esa fusión ni cambió la base autorizada.
El PR de M10 puede dirigirse a main mostrando únicamente su propia continuación.
La aprobación visual de supervisión de M09 no declara aceptación humana de M08.
No se autoriza M11 por esta decisión.

## Registro M11 — 2026-12-03

El director autorizó iniciar M11 expresamente. PR #12 ya fusionado externamente;
base `fa8d1e9`, rama `ui/astra-m11-operacion-simulacion`. Implementadas Simulación,
Turnos e Historial/reportes. Ver [matriz M11](ACEPTACION_GRAFICA_M11.md).
Pendientes revisión humana y merge autorizado. M12 no iniciado; M08 conserva su
condición de aceptación humana pendiente. Este registro no cierra milestones.

## Registro M12 — 2026-12-03

Autorizado por el director, incluida identidad de icono. PR #13 fusionado externamente;
base 9f42b9c, rama ui/astra-m12-configuracion-aceptacion. Implementadas Configuración,
sincronización, reinicios, seis rutas, accesibilidad localizada e icono oficial.
297 comprobaciones gráficas Windows y 429 JUnit aprobadas localmente.
Ver [aceptación y matriz M12](ACEPTACION_GRAFICA_M12.md) y
[brief de auditoría futura](M14_AUDIT_BRIEF.md). M12 queda sujeto a revisión humana;
M08 no cerrado, R-12/R-13 pendientes, M13–M15 no iniciados. No se hizo merge.
