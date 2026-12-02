# M07 — Simulación y pruebas integrales: evidencias

Fecha: 2026-12-02. Contrato v1.0 intacto; M08 no iniciado.

## Cierre M06

PR #6 verificado abierto/fusionable, HEAD5215bc57491533717ea057f7e84eb318218b75c0,
baseb912194051ebb002a77ea6c47594625ea0b830ae, CI46970980701 PASS Windows/Linux,
árbol limpio y ambas etiquetas intactas. Merge autorizado:
`1f5fba085374755ece069510a31e4df0b2ff3346`. PR confirmado MERGED, main local y
origin/main sincronizados. M06 cerrado. M07 parte de ese merge en
`backend/m07-simulacion-pruebas-integrales`.

## Implementación y aceptación

| Criterio | Resultado y evidencia |
|---|---|
| SimuladorPatioDeterminista implementa interfaz | PASS, constructor servicio/long, null→IllegalArgumentException |
| Dataset único M06 | PASS, crearSolicitudes sin copias productivas alternativas |
| Llegada con candidato disponible | PASS, incrementa cursor una vez y delega registro |
| Rechazo lleno/duplicado | PASS, conserva candidato y consume intento; patio/historial sin cambios |
| Agotamiento | PASS, LLEGADA/NO_ENCONTRADO, candidato/valor null, errores vacíos, mensaje exacto |
| Salida | PASS, delega atención; candidato null, vacío preservado; no mueve cursor/PRNG |
| Paso aleatorio | PASS, un nextBoolean, true llegada, false salida, sin reintento |
| Reinicio semilla | PASS, nuevo Random y cursor0, conserva patio/historial/dataset |
| Reinicio patio válido/inválido | PASS, no cambia cursor/PRNG del simulador |
| AUD-07 | PASS, carga8 seguida de8 duplicados con candidato visible; novena llegada tras salida usa DF-009 |
| Carga intercalada | PASS, sin cursor persistente en servicio ni exclusión por historial |
| ConsolaDemo | PASS, secuencia finita sin entrada, circularidad, rechazo, AUD-07, semilla42, agotamiento y reporte15 |
| Preservación | PASS, 401 pruebas anteriores intactas, motor/modelo/servicio/dataset/DTO/contrato sin cambios |

Servicio compartido por interfaz; no se expone cursor ni se accede al motor. No hay
singleton, reloj, hilos ni bucles automáticos dentro del simulador. Los bucles de
la consola son escenarios finitos del llamador. Agotamiento no impide salidas.
La consola muestra DF-004 rechazado y luego DF-005: consumo deliberado del candidato,
no reintento implícito. Los menús M06 se conservan; ConsolaDemo no requiere stdin y
termina también con EOF. No se declara implementada la GUI académica obligatoria.

## Pruebas y reproducibilidad

| Suite | Ejecuciones | Fallos | Errores | Omitidas |
|---|---:|---:|---:|---:|
| Suites M03–M06 preservadas | 401 | 0 | 0 | 0 |
| SimuladorPatioTest | 24 | 0 | 0 | 0 |
| EscenariosIntegralesTest | 4 | 0 | 0 | 0 |
| Total por ejecución Maven | 429 | 0 | 0 | 0 |

Veinte escenarios de elección: capacidades1/3/8/20 × semillas0/42/-1/MIN_VALUE/
MAX_VALUE,300 intentos cada uno =6000 intentos contrastados. Oráculo de elección:
Random separado más servicio accionado manualmente; no usa otro simulador como
referencia. Intercala llamadas explícitas, carga, reset válido/inválido y semilla.
Compara tipo, candidato, resultado, mensaje, cinco campos del vehículo, estado
físico/FIFO completo y reporte/historial. Todo rechazo compara antes/después.
Prueba adicional repite80 pasos después de reinicios coordinados y compara por
contenido, nunca equals de arrays ni igualdad de Vehiculo sólo por placa.

Oráculo M05 intacto:180000 operaciones,18 escenarios, capacidades1/2/3/8/21/64,
semillas0/42/20261202. Los6000 intentos y180000 operaciones no son conteos JUnit.
La suite existente valida las quince filas con el validador real M06. No se duplica
el dataset en producción. Semillas deterministas no constituyen prueba exhaustiva.

## Costos

c capacidad, h historial, d dataset. Construcción O(d), memoria propia O(d).
Cursor y decisión O(1); llegada O(c) con datos válidos acotados, agotamiento O(c)
por snapshot; salida/aleatorio O(c) amortizado, O(h+c) al expandir historial.
Reiniciar semilla O(1), sin reconstruir datos/patio. No cambia el costo del motor.
Atomicidad de negocio del patio no implica rollback de cursor/PRNG ni recuperación
ante errores JVM o implementaciones inválidas externas de la interfaz.

## Comandos y validaciones

```powershell
.\mvnw.cmd -B -ntp -pl dockflow-core clean verify
.\mvnw.cmd -B -ntp clean verify
.\mvnw.cmd -B -ntp -pl dockflow-core dependency:tree
java tools/VerificarFuentes.java --self-test
java tools/VerificarFuentes.java
java -Dstdout.encoding=UTF-8 -cp dockflow-core/target/classes cr.ulatina.dockflow.consola.ConsolaDemo
```

PASS core/reactor429/0/0/0, Enforcer, árbol de dependencias sólo JUnit test.
AST PASS25 fuentes productivas,6 negativos y2 positivos; control intacto y revisión
real complementaria, no garantía absoluta. JavaDoc JDK21 -Xdoclint:all, UTF-8, sobre
las dos clases nuevas, salida temporal. Se corrigió aviso de descripción del
constructor; sin cambio funcional. Versiones y POM/wrapper M06 conservados.
Clon independiente y CI se registran tras verificarlos.

## Commits

- c5762b6421f76df5e8613f85fcd273be78647baa: simulador y cierre documental M06.
- a0cd3e3d7f321923315a9c3de3492aecf4f47039: consola demostrativa.
- 8dd8f361725e1532a3c1e65aa415a9010241a076: pruebas unitarias e integrales.
- Commits documentales posteriores identificados mediante git log/PR; sin autorreferencias.

## Integridad y límites

original-import objeto785c6f46b2bd1ddbb80c594a01852176dbb21391,
destino5e16c0a41a6338c36adf69f81f44aecc4e9ac2c4.
contrato-v1.0 objeto878602d21162f0d8c4bb8971b43355d8bbafcec2,
destino14b199097336bf0708d95f79d8485b7d1e61c562.
Ambas intactas; no backend-v1.0. No cambios a contrato, motor, servicio, DTO ni
pruebas anteriores. No se publican rutas locales, respaldos o artefactos.
R-12 aceptación docente del historial, R-13, créditos y DT-33 siguen pendientes.
M08 requiere autorización y aceptación real E2; este milestone no declara BACKEND READY.

## Publicación y evidencia verificada

PR [#7](https://github.com/La-Gallada/DockFlow/pull/7) abierto/fusionable hacia main,
base1f5fba085374755ece069510a31e4df0b2ff3346. Se publicó exclusivamente la rama M07.
Clon independiente `4fb08554ea6cab6c264eb5f3289bcd977822ce88` mediante
--no-local --single-branch --no-tags: PASS reactor429/0/0/0 y AST/autoprueba; árbol
limpio. Sin compartir objetos ni artefactos; caché Maven reutilizada (no caché vacía).
CI [46974668132](https://github.com/La-Gallada/DockFlow/actions/runs/46974668132)
sobre ese commit: PASS Windows43s y Linux42s. Logs verifican429/0/0/0 tanto en core
como reactor de cada SO, AST25 y autoprueba6 negativos/2 positivos.

Privacidad y exclusión de artefactos PASS; fuentes nuevas LF. Etiquetas históricas
local/remoto idénticas a las referencias autorizadas, contrato congelado idéntico.
Este commit sólo registra evidencia ya observada. Su CI final se verifica antes de
entregar y queda enlazada en PR/reporte, sin hash autorreferencial en el documento.
READY FOR REVIEW técnico del commit validado; confirmar CI del último commit
documental. No fusionar M07 ni iniciar M08; no backend-v1.0.
