# Decisiones técnicas

Estados: **Aprobada** (por el director en M00-C), **Propuesta** (requiere aprobación en el milestone indicado), **Pendiente** (requiere información o confirmación humana).

| ID | Decisión | Estado | Origen |
|---|---|---|---|
| DT-01 | Java 21 LTS (cumple "Java 17+" del documento oficial) | Aprobada | M00-C §2 |
| DT-02 | Maven Wrapper; no instalar Maven globalmente | Aprobada | M00-C §2 |
| DT-03 | JavaFX 21 para la interfaz | Aprobada | M00-C §2 |
| DT-04 | JUnit 5 | Aprobada | M00-C §2 |
| DT-05 | Proyecto Maven multimódulo: padre + `dockflow-core` + `dockflow-ui` | Aprobada | M00-C §2 |
| DT-06 | Paquete raíz `cr.ulatina.dockflow` | Aprobada | M00-C §2 |
| DT-07 | `dockflow-core` sin dependencias de JavaFX; `dockflow-ui` depende de `dockflow-core` | Aprobada | M00-C §2 |
| DT-08 | Integración mediante interfaces públicas, DTO y códigos de resultado | Aprobada (contrato preliminar hasta M04) | M00-C §2–3 |
| DT-09 | Ramas cortas por milestone; `main` estable; sin rama `develop` | Aprobada | M00-C §6 |
| DT-10 | GitHub Actions como CI, configurado en su milestone (M02/M03) | Aprobada | M00-C §2 |
| DT-11 | Sin bases de datos, servidores, frameworks empresariales ni servicios externos | Aprobada | M00-A §12 |
| DT-12 | Agentes de IA del backend no implementan vistas, FXML, CSS ni controladores de producción | Aprobada | M00-C §2 |
| DT-13 | Importación fiel del código original con etiqueta `original-import`; sin `--author` sin consentimiento | Aprobada | M00-C §5 |
| DT-14 | El ZIP original se conserva fuera del repositorio, sin modificaciones | Aprobada | M00-C §5 |
| DT-15 | Sin licencia hasta autorización explícita | Aprobada | M00-C §5 |
| DT-16 | Visibilidad del repositorio (público) no se modifica; riesgo registrado | Aprobada | M00-C §5 |
| DT-17 | Importación del original en M01 sin normalizar finales de línea (`core.autocrlf=false` sólo para ese `git add`); normalización a LF en un commit separado en M02 | Ejecutada y verificada M01/M02 | M00-C |
| DT-18 | Ubicación de la importación: `CentroDistribucionColaCircular/` en la raíz, replicando la estructura del ZIP; reubicación con `git mv` en M03 | Ejecutada y verificada M01/M03 | M00-C |
| DT-19 | Precedencia de validación en registro: `DATOS_INVALIDOS` → `PLACA_DUPLICADA` → `COLA_LLENA` (cambia el orden original, que evaluaba primero la cola llena) | Aprobada por confirmación conjunta del director (M04) | M00-C §3.7 |
| DT-20 | El historial de atendidos es un arreglo manual auxiliar, independiente de la cola principal | Aprobada por confirmación conjunta del director (M04); ambigüedad académica registrada (R-12) | M00-C §3.9 |
| DT-21 | Las validaciones de formato se implementan en la capa de servicio; `Vehiculo` se conserva inmutable y sin reescritura | Aprobada por confirmación conjunta del director (M04) | M00-C §3.5 |
| DT-22 | Condiciones de negocio no lanzan excepciones; se informan con `Resultado` y `CodigoResultado` | Aprobada por confirmación conjunta del director (M04) | M00-A §17.2 |
| DT-23 | DTO tipo `record` con arreglos aplican copias defensivas en constructor y accesor | Aprobada por confirmación conjunta del director (M04) | M00-C §3.2 |
| DT-24 | La confirmación de reinicio es responsabilidad de JavaFX; el servicio garantiza que un reinicio inválido no altera el estado | Aprobada por confirmación conjunta del director (M04) | M00-C §3.10 |
| DT-25 | El simulador es determinista y avanza por pasos; el temporizador (`Timeline`) pertenece a la interfaz | Aprobada por confirmación conjunta del director (M04) | M00-A §17.2 |
| DT-26 | El servicio no es thread-safe; un solo hilo llamador, el de aplicación cuando se usa JavaFX | Aprobada por confirmación conjunta del director (M04) | M00-A §17.2 |
| DT-27 | Convención de commits: `tipo(mXX): descripción` en español | Aplicada en M02 y posteriores | ESTRATEGIA_GIT |
| DT-28 | Merge del PR de M01 con *merge commit* (nunca squash ni rebase) para preservar `original-import` en `main` | Aprobada | M00-C §6 |
| DT-29 | Capacidad de servicio 1..20; inicial recomendada 8 | Aprobada por confirmación conjunta del director (M04) | M00-C |
| DT-30 | Reingreso permitido tras atención; duplicados sólo en espera | Aprobada por confirmación conjunta del director (M04) | M00-A |
| DT-31 | Interpretación de "modelo de nodos" para una estructura basada en arreglo | Pendiente (consulta docente / M13) | M00-A |
| DT-32 | Distribución Windows x64 mediante `jpackage --type app-image`, runtime JDK 21 reducido con `jlink` y módulos oficiales JavaFX Windows; proyecto Maven no modular preservado | Implementada en M15-A; aceptación de distribución separada | [Proceso reproducible](../../tools/package/README.md) |
| DT-33 | `CODEOWNERS` y protección de `main` | Pendiente (usuarios de GitHub y permisos) | M00-C §6 |
| DT-34 | Atribución formal del autor original (nombre/correo para trailers o créditos) | Pendiente (consentimiento) | M00-C §5 |

## Justificación de cambios respecto al original

| Cambio | Motivo |
|---|---|
| Release de compilación 25 → 21 | El documento exige Java 17+; el entorno del equipo usa JDK 21; release 25 no compila. |
| Paquete `alejandro.centrodistribucioncolacircular` → subpaquetes de `cr.ulatina.dockflow` | Entregable 1 exige organización por modelo, estructura, servicio e interfaz. La autoría se preserva con `@author`, la etiqueta `original-import` y `git mv`. |
| Dos módulos Maven | Garantiza en compilación que el motor no depende de JavaFX y permite probar el backend sin interfaz. |
| Códigos de resultado en lugar de mensajes libres | La interfaz necesita reaccionar de forma determinista (marcar campos, deshabilitar botones). |
| Copias defensivas en DTO | Un `record` con arreglos no es profundamente inmutable; la interfaz no debe poder alterar el estado del backend. |

## Candidato M04 — propuestas, no aprobaciones (2026-12-02)

Fuente vigente para revisión: [docs/CONTRATO_INTEGRACION.md](../CONTRATO_INTEGRACION.md).
El preliminar se conserva como antecedente. Ninguna propuesta cambia automáticamente
su estado a Aprobada por aparecer aquí. Auditoría M04-AUD01 realizada: APPROVED WITH CONDITIONS; E1/E2 y revisión final pendientes.
DT-19..26, DT-29 y DT-30 quedan concretadas como propuestas en ese candidato.

| ID | Propuesta | Estado |
|---|---|---|
| DT-35 | Dataset15 fijo válido; carga desde0, omite duplicados actuales, llena al inicio→COLA_LLENA, cero por duplicados→PLACA_DUPLICADA, k>0→OK/k | Aprobada por confirmación conjunta del director |
| DT-36 | Cursor consume todo candidato intentado; semilla reinicia PRNG/cursor; reset patio no toca simulador; nextBoolean true=llegada | Aprobada por confirmación conjunta del director |
| DT-37 | DTO con copias entrada/salida; Vehiculo final autorizado en HF01; igualdad por todos los campos; unicidad garantizada por servicio | Aprobada por confirmación conjunta del director |
| DT-38 | Formatos ASCII placa/muelle, Locale.ROOT; HH:mm estricto; límites texto2..40 UTF-16 y rechazo de controles/sustitutos aislados | Aprobada por confirmación conjunta del director |
| DT-39 | Adaptar Gestor existente a interfaz sin fábricas; retirar getter público de motor y sobrecarga legada de registro en M06 | Aprobada por confirmación conjunta del director |
| DT-40 | Dataset y carga completos en M06; simulador/consola/integrales en M07 | Resuelta y autorizada técnicamente por director en M04-HF01; aprobación integral confirmada por el director |
| DT-41 | Entrega M04-HF01: materialización y pruebas contractuales autorizadas; sin servicio, simulador ni etiqueta | Alcance de esta entrega; no cierre de milestone |

Los requisitos docentes no fijan capacidad20, formatos, semilla ni15 datos exactos:
son decisiones propuestas sobre el mínimo académico12. Los mensajes son españoles;
confirmación UI, snapshots no null, contrato sin JavaFX. Complejidad del servicio
incluye O(c) por estado y O(L) por entrada cruda, corrigiendo el preliminar.

HF01: final de Vehiculo autorizado en commit aislado; constructor genérico de
Resultado sólo valida invariantes genéricas y fábricas tipadas guían su uso.
EventoSimulacion incluye candidato. Se adopta rechazo crudo de controles ISO,
FORMAT y sustitutos aislados antes de blank/trim; blancos Unicode según contrato.
Estas correcciones técnicas no simulan firmas de aprobación de E1/E2 ni del docente.

## Ratificación M04 y ejecución M05 — 2026-12-02

La confirmación conjunta del director sobre HEAD60a31a4 aprueba el contrato completo,
DT-19..26, DT-29/30 y DT-35..40. Los párrafos de propuesta anteriores son históricos.
No implica aprobación docente del historial ni confirma créditos nominales.
M04_APROBACION.md registra la fuente; contrato-v1.0 apunta al merge14b1990.
M05 agrega consultas y verificador de paquete sin cambiar algoritmos originales.
AUD-12 usa parser AST del JDK21, sin dependencias nuevas; control conservador más revisión.

## Ejecución M06 — 2026-12-02

DT-35/37/38/39/40 implementadas conforme al contrato congelado, sin redefinirlo:
servicio real, validación cruda, snapshots, API única y dataset/carga de quince filas.
Historial original adaptado a RegistroAtencion[] en auxiliar interno de paquete;
capacidad16 y crecimiento por duplicación preservan su naturaleza manual. No cambia
el motor, Vehiculo ni DTO. Reporte explícito con escapes y LF; sin reloj.
Consolas migradas junto al servicio para evitar un commit con llamadores rotos.
DT-36 simulación sigue pendiente M07. R-12 no obtiene aprobación académica por esta
implementación. E1 implementa backend; E2 conserva responsabilidad de interfaz.

## Ejecución M07

DT-36 implementada sin alterar contrato: Random.nextBoolean único por paso aleatorio,
cursor consumido ante rechazo, reset de semilla independiente del patio. DT-40:
simulador consume exclusivamente DatosDemostracion de M06. No nuevas capas ni
configuración de dependencias. Auditoría/aceptación E2 corresponde a M08.
