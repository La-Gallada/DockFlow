# Estado del proyecto

**Última actualización:** 2026-12-02 — cierre de M00 (M00-A, M00-A §17, M00-C).

## 1. Milestone actual

| Milestone | Estado |
|---|---|
| M00 — Auditoría y planificación | **Completado**, pendiente de aprobación del director |
| M01 — Preservación del código original | Preparado (`M01_IMPLEMENTATION_BRIEF.md`); **no iniciado** |
| M02–M15 | No iniciados |

## 2. Estado real del repositorio local

- Ruta: `<RAIZ_REPOSITORIO>`.
- Rama `main` **sin commits**.
- Remoto `origin` = `https://github.com/La-Gallada/DockFlow.git`, **vacío** (sin referencias) al 2026-12-02.
- Contenido no versionado: `docs/planning/` con los 10 documentos de planificación.
- No se ha importado código, no existen módulos Maven, no hay commits, pushes ni cambios remotos.

## 3. Estado del código original

- Conservado fuera del repositorio: `<ZIP_ORIGINAL>` (SHA-256 `8bfd2a7b…a7971`), sin modificaciones.
- Motor de cola circular correcto según auditoría; proyecto no entregable (ver `M00_AUDITORIA_INICIAL.md`).
- Estimación técnica no oficial: ≈ 46/100.

## 4. Arquitectura aprobada

- Java 21 LTS, Maven Wrapper, JavaFX 21, JUnit 5.
- Proyecto multimódulo: padre + `dockflow-core` (sin JavaFX) + `dockflow-ui` (depende de `dockflow-core`).
- Paquete raíz `cr.ulatina.dockflow`; subpaquetes `modelo`, `estructura`, `servicio`, `servicio.dto`, `demo`, `consola` (core) y `ui` (interfaz).
- Integración mediante interfaces públicas, DTO inmutables con copias defensivas y códigos de resultado (contrato **preliminar** hasta M04).
- Ramas cortas por milestone; `main` estable; sin `develop`; CI con GitHub Actions desde M03.

## 5. Condiciones para iniciar M01

1. Aprobación del director de los documentos M00.
2. Orden explícita de ejecución de M01, indicando si se autoriza push y PR (paso 9 del brief).
3. Confirmar que el remoto sigue vacío al momento de ejecutar (lo verifica el paso 0).

## 6. Decisiones que requieren confirmación humana

| ID | Decisión | Quién | Antes de |
|---|---|---|---|
| DT-34 / R-05 | Identidad y consentimiento del autor original para créditos formales | Director + autor original | M01 (se registra como pendiente si no hay respuesta) |
| — | Nombres de E1 y E2 para créditos | Director | M02 (README) |
| DT-33 | Usuarios de GitHub de E1 y E2, y quién administra el repositorio (CODEOWNERS, protección de `main`) | Director | M02 |
| — | Autorización de push y PR de M01 | Director | M01 |
| R-08 | Método para generar el Maven Wrapper sin Maven global (descarga temporal local) | Director | M02 |
| DT-19, DT-21 | Precedencia de validaciones y formatos de placa/muelle | E1 + E2 | M04 |
| DT-29 | Capacidad máxima | E1 + E2 | M04 |
| DT-30 | Reingreso de placas ya atendidas | Director | M04 |
| DT-31 | Interpretación de "modelo de nodos" | Director / docente | M13 |
| DT-32 | Estrategia de empaquetado | Director | M15 |
| R-04 | Visibilidad pública del repositorio durante el curso | Director (riesgo aceptado; no se modifica) | — |

## 7. Riesgos principales abiertos

R-01 bloqueo de E2 · R-03 retraso del backend · R-04 repositorio público · R-05 autoría sin confirmar · R-06 remoto vacío · R-07 finales de línea · R-08 wrapper sin Maven · R-09 arranque de JavaFX en multimódulo · R-12 historial auxiliar. Detalle en `REGISTRO_RIESGOS.md`.

## 8. Veredicto M00

**READY WITH CONDITIONS** — ver §5.
