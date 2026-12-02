# M05 — Consolidación algorítmica y evidencia reproducible

Fecha: 2026-12-02. Alcance: motor manual, consultas, pruebas y control AUD-12.
M06 no iniciado. No se implementan servicio contractual, dataset, historial definitivo,
simulador ni interfaz. El contrato etiquetado no se modifica.

## Cierre de M04 y estado inicial

Aprobación conjunta confirmada por el director para HEAD
`60a31a44142f6fe3ce573ce737b0fde6d473adb3`; registro en M04_APROBACION.md.
No hay revisiones individuales inventadas. ESTRATEGIA_GIT no exige que la aprobación
se materialice como dos eventos GitHub. DT-33 sigue pendiente.
Commit documental `a481f0d734accb894cd0fcfa657a0cd761213115`, sin cambios semánticos.
CI [46963675113](https://github.com/La-Gallada/DockFlow/actions/runs/46963675113),
intento 2: PASS Windows/Linux. Intento 1 Linux falló descargando Maven antes de
compilar; Windows pasó. Reintento del job fallido sin modificar código: PASS.
Core y reactor locales: 160 pruebas base, 0 fallos/errores/omitidas.
PR #4 MERGED mediante merge commit `14b199097336bf0708d95f79d8485b7d1e61c562`.
main local/origin/main coincidentes antes de crear backend/m05-consolidacion-algoritmica.

Etiqueta anotada contrato-v1.0: objeto `878602d21162f0d8c4bb8971b43355d8bbafcec2`,
destino merge `14b199097336bf0708d95f79d8485b7d1e61c562`; publicada y verificada.
original-import: objeto `785c6f46b2bd1ddbb80c594a01852176dbb21391`, destino
`5e16c0a41a6338c36adf69f81f44aecc4e9ac2c4`; intacta y alcanzable desde main.
M04 cerrado. Aceptación docente del historial y créditos nominales todavía pendientes.

## Consultas y preservación

- buscarPorPlaca(String): placa exacta ya normalizada, primer resultado FIFO, índice
  físico o -1; null/vacía no encuentran. No valida formato ni normaliza.
- getIndiceUltimo(): -1 vacía, índice anterior a fin en otro caso.
- obtenerPosicionLogica(int): posición FIFO base cero, -1 libre/fuera de rango.
- invariantesValidas(): visibilidad de paquete, sin mutación, verificación diagnóstica.

Los cuerpos de todas las operaciones originales se conservan. Sólo se añaden estas
cuatro consultas y JavaDoc. contienePlaca mantiene su comportamiento legado hasta M06.
No cambia Vehiculo, Gestor, consolas, DTO, POM, wrapper ni contrato congelado.

## Invariantes y complejidad

Capacidad fija positiva; 0<=n<=c; índices en rango; fin=(frente+n)%c; ocupación sólo
sobre las n posiciones desde frente; libres null; FIFO coherente con arreglo físico;
extracción libera una referencia sin desplazar las restantes. Último -1 si vacío.
Verificador O(c), espacio adicional O(1), nunca invocado dentro de encolar/desencolar.
I7–I11 de DTO no se confunden con banderas o validaciones del motor.

| Operación | Tiempo | Espacio adicional |
|---|---|---|
| encolar/desencolar/consultarFrente/llena/vacía | O(1) | O(1) |
| último/posición lógica | O(1) | O(1) |
| buscarPorPlaca | O(n) comparaciones; O(n·L) si longitud L no acotada | O(1) |
| snapshot físico | O(c) | O(c) |
| snapshot FIFO | O(n) | O(n) |
| limpiar | O(c), recorre todas las celdas incluso vacía | O(1) |
| almacenamiento del motor | — | O(c) total |

Los costos del futuro servicio no son los del motor. El motor no impone máximo20.

## Pruebas versionadas

| Suite | Ejecuciones JUnit | Fallos | Errores | Omitidas |
|---|---:|---:|---:|---:|
| Cinco suites existentes M03/M04 | 160 | 0 | 0 | 0 |
| ColaCircularLimitesTest | 22 | 0 | 0 | 0 |
| ColaCircularOraculoTest | 18 | 0 | 0 | 0 |
| Total por ejecución de Maven | 200 | 0 | 0 | 0 |

Las seis pruebas originales CP-01..04 siguen intactas. Casos nuevos: capacidades
0/-1/MIN_VALUE rechazadas; 1/3/21/64 con cinco vueltas completas; null en llena y
parcial; rechazos/consulta sin mutación; liberación y ausencia de desplazamientos;
búsqueda existente/ausente/exacta/primera FIFO con duplicados tras wrap; índices
inválidos; snapshots defensivos; limpiar repetido y reuso. Nueve corrupciones por
reflexión exclusivamente en test comprueban rechazos del verificador.

Oráculo manual exclusivo de src/test: arreglo lineal con desplazamientos al extraer,
sin colecciones como estructura de referencia. Es deliberadamente diferente del
motor circular. Contadores long de entradas/salidas desde limpiar predicen índices.
Después de cada paso contrasta identidad de vehículos inmutables (no equals por
placa), FIFO, celdas libres/ocupadas, capacidad, contadores, índices y consultas.

- Capacidades: 1, 2, 3, 8, 21, 64.
- Semillas java.util.Random: 0, 42, 20261202.
- 18 escenarios × 10000 pasos = **180000 operaciones por ejecución de la suite**.
- Cada paso elige encolar, desencolar, consultar, buscar, rechazar null o limpiar.
- Comprobaciones adicionales posteriores no inflan el contador de operaciones.
- 180000 operaciones no son 180000 pruebas JUnit; los escenarios son 18 pruebas.
- No es el arnés temporal externo de Claude; este oráculo está versionado.

## AUD-12

`tools/VerificarFuentes.java` usa el parser AST del JDK21, no regex sobre comentarios.
Analiza las 20 fuentes Java de src/main de core; excluye tests y herramientas.
Identifica nombres de colecciones, imports explícitos, comodines java.util y usos
calificados (incluido concurrent), además de referencias JavaFX. Los comodines se
rechazan conservadoramente para exigir imports explícitos revisables.
Comentarios, JavaDoc y literales no se tratan como referencias de tipos.
La autoprueba genera fuentes temporales fuera de producción y las elimina:
6 negativos (explícito, comodín, calificado, concurrent, JavaFX, escape Unicode)
y 2 positivos (comentarios/literales, Random permitido). PASS local.

Límites: es un control sintáctico conservador, no resolución semántica de tipos ni
prueba absoluta. Un tipo propio con nombre restringido exige revisión; reflexión,
estructuras equivalentes nuevas o librerías no catalogadas requieren revisión manual.
Se complementa con inspección real de las 20 fuentes y dependency:tree. Las colecciones
usadas por el parser/herramienta no pertenecen al motor ni se empaquetan con core.
CI ejecuta autoprueba y control sobre Windows y Linux, seguido de core y reactor.

## Comandos y resultados locales

```powershell
.\mvnw.cmd -B -ntp -pl dockflow-core clean verify
.\mvnw.cmd -B -ntp clean verify
.\mvnw.cmd -B -ntp -pl dockflow-core dependency:tree
java tools/VerificarFuentes.java --self-test
java tools/VerificarFuentes.java
```

PASS core independiente y reactor, 200/0/0/0. PASS Enforcer: sin JavaFX transitivo.
Árbol de dependencias: sólo JUnit5.13.4 y sus dependencias de test; producción sin
librerías externas. Java/Javac local21.0.12.1; Maven Wrapper3.10.2 conservado.
PASS JavaDoc con JDK21 y doclint all,-missing. javadoc se invocó por el ejecutable
del JDK existente porque el alias PATH no lo incluye; sin cambiar PATH/JAVA_HOME.

Clon independiente del commit a28973e2d36f897dd89dbf96afabcf924027f7e1: PASS reactor 200/0/0/0, control AST y autoprueba. Clon con --no-local, sin artefactos previos; reutiliza caché Maven del entorno (no prueba de caché vacía). CI M05 pendiente al redactar esta sección; resultado en actualización siguiente. Privacidad: no copiar logs
con rutas locales al repositorio. Publicación limitada a rama M05; PR no se fusiona.

## Historial de implementación

17af9941859fb1d4e625ee65f7e99822b21a2bfa — JavaDoc de invariantes separado.
cb6acee88509b96ad1a05698e3116917b7369aa5 — consultas y verificador.
e8938a448e889b503afb7da603d99002f084a101 — casos límite y negativos.
3d0127242c870faa1dbb42f6b6145c8135c17893 — oráculo determinista.
0edfd4f5621761e9fc58b2bee4566bf08cfa1b61 — control AST y workflow.
Documentación de cierre/evidencias en commits posteriores, identificables con git log.
Se separó primero JavaDoc conforme al brief; el ajuste de sintaxis de JavaDoc se
incluye con documentación final. No se mezcla lógica original con cambios documentales.

## Publicación

PR #5: https://github.com/La-Gallada/DockFlow/pull/5, rama exclusiva backend/m05-consolidacion-algoritmica hacia main. No se fusiona.
Verificación automática de preservación: constructor y 14 métodos originales iguales
ignorando sólo espacios; comparación del resto de producción y contrato sin diferencias.
Privacidad revisada en todos los archivos del delta; ningún target, bytecode, caché o respaldo versionado.

## Resultado de publicación

PASS CI [46965558368](https://github.com/La-Gallada/DockFlow/actions/runs/46965558368)
sobre a28973e2d36f897dd89dbf96afabcf924027f7e1: Linux34s y Windows54s.
Ambos ejecutan control AST/autoprueba, núcleo y reactor. El commit documental final
registra evidencia sin cambiar fuentes ni tests; su HEAD y CI se verifican y enlazan
en el PR/reporte final. READY FOR REVIEW; no implica integración de M05.

| Criterio M05 | Resultado |
|---|---|
| M04 cerrado, aprobación conjunta, merge y etiqueta | PASS |
| CP-01..04 y 160 pruebas previas preservadas | PASS |
| Capacidad1, inválidas, mayor20, vacío/lleno/null | PASS |
| Rechazos y consultas sin mutación; snapshots defensivos | PASS |
| Búsqueda FIFO, índices físicos/lógicos y reutilización | PASS |
| Invariantes, múltiples vueltas y referencias liberadas | PASS |
| Oráculo independiente reproducible | PASS, 180000 operaciones/suite |
| AUD-12 y prueba negativa controlada | PASS, AST más revisión real |
| Complejidad y JavaDoc | PASS |
| Core/reactor/Enforcer/dependencias | PASS |
| Clon independiente | PASS, caché Maven compartida |
| Privacidad, artefactos excluidos, etiquetas intactas | PASS |
| CI Windows/Linux | PASS; HEAD documental final se confirma en PR |
| Servicio M06 y GUI | NOT RUN: fuera del alcance, no implementados |

Limitaciones: no demostración exhaustiva para todas las secuencias/capacidades,
no prueba formal de complejidad; análisis por inspección y pruebas deterministas.
Dependencia de red para descargas iniciales. Aceptación docente R-12, créditos R-05
y administración DT-33 pendientes. No se cambian etiquetas ni contrato congelado.
