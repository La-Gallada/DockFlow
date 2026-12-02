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
| DT-17 | Importación del original en M01 sin normalizar finales de línea (`core.autocrlf=false` sólo para ese `git add`); normalización a LF en un commit separado en M02 | Propuesta (M01/M02) | M00-C |
| DT-18 | Ubicación de la importación: `CentroDistribucionColaCircular/` en la raíz, replicando la estructura del ZIP; reubicación con `git mv` en M03 | Propuesta (M01) | M00-C |
| DT-19 | Precedencia de validación en registro: `DATOS_INVALIDOS` → `PLACA_DUPLICADA` → `COLA_LLENA` (cambia el orden original, que evaluaba primero la cola llena) | Propuesta (M04) | M00-C §3.7 |
| DT-20 | El historial de atendidos es un arreglo manual auxiliar, independiente de la cola principal | Propuesta (M04); ambigüedad académica registrada (R-12) | M00-C §3.9 |
| DT-21 | Las validaciones de formato se implementan en la capa de servicio; `Vehiculo` se conserva inmutable y sin reescritura | Propuesta (M04) | M00-C §3.5 |
| DT-22 | Condiciones de negocio no lanzan excepciones; se informan con `Resultado` y `CodigoResultado` | Propuesta (M04) | M00-A §17.2 |
| DT-23 | DTO tipo `record` con arreglos aplican copias defensivas en constructor y accesor | Propuesta (M04) | M00-C §3.2 |
| DT-24 | La confirmación de reinicio es responsabilidad de JavaFX; el servicio garantiza que un reinicio inválido no altera el estado | Propuesta (M04) | M00-C §3.10 |
| DT-25 | El simulador es determinista y avanza por pasos; el temporizador (`Timeline`) pertenece a la interfaz | Propuesta (M04) | M00-A §17.2 |
| DT-26 | El servicio no es thread-safe; se invoca sólo desde el hilo de aplicación JavaFX | Propuesta (M04) | M00-A §17.2 |
| DT-27 | Convención de commits: `tipo(mXX): descripción` en español | Propuesta (M02) | ESTRATEGIA_GIT |
| DT-28 | Merge del PR de M01 con *merge commit* (nunca squash ni rebase) para preservar `original-import` en `main` | Aprobada | M00-C §6 |
| DT-29 | Capacidad máxima de la cola para efectos de visualización | Pendiente (M04) | M00-C |
| DT-30 | Política de reingreso de placas ya atendidas | Pendiente (M04) | M00-A |
| DT-31 | Interpretación de "modelo de nodos" para una estructura basada en arreglo | Pendiente (consulta docente / M13) | M00-A |
| DT-32 | Estrategia de empaquetado final (jar ejecutable, `jlink` o `jpackage`) | Pendiente (M15) | M00-C |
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
