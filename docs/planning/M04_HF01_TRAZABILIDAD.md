# M04-HF01 — Correcciones y materialización contractual

Fecha: 2026-12-02. Candidato v1.0 pendiente de aprobación final E1/E2; M04 abierto.
Fuente: reporte original DockFlow_M04-AUD01.txt, leído íntegramente y verificado
con sus21 secciones consecutivas. SHA-256 del adjunto:
`33d9972abec09da3f4dd66dfb4b3bd49cbcf90a2aa492e21315cecb56d575e0f`.
No se copia al repositorio porque contiene una ruta personal. Sus instrucciones
se contrastaron con la orden autorizada; no amplían el alcance ni permiten fusionar.

## Estado inicial

Rama backend/m04-contrato-integracion limpia; HEAD local/remoto
`5eee1c6511bfed7c44dfe6526b4c4950b66df993`, base/main
`d5c1217dee58279f1a46196ecf36cbd2c3f416f2`. PR #4 abierto hacia main.
Objeto/destino original-import verificados antes de modificar.

## Trazabilidad individual AUD-01–AUD-18

PASS documental no significa implementación funcional de M06/M07/M10.

| ID | Corrección realizada en M04-HF01 | Evidencia actual | Trabajo posterior |
|---|---|---|---|
| AUD-01 P1 | Precedencia por campo: null, inspección cruda ISO/FORMAT/sustitutos, obligatoriedad Unicode, trim, longitud y formato; cinco campos y mensajes | PASS contrato §4.1; PoliticaUnicodeTest verifica premisas Java | M06 implementa validador y casos combinados de aceptación |
| AUD-02 P1 | isBlank compatible con modelo; política adicional isWhitespace/isSpaceChar para NBSP/U+2007/U+202F; no se afirma cobertura visual universal | PASS documentación y9 casos parametrizados de espacios | M06 devuelve errores de campo sin excepciones del modelo |
| AUD-03 P1 | Resultado sólo valida invariantes genéricas; ok/okSinValor/rechazo/datosInvalidos, errores copiados/ordenados | PASS ResultadoTest:25 ejecuciones | M06 valida relación valor/estado por operación |
| AUD-04 P1 | Vehiculo final, único cambio de palabra en commit aislado; sin getClass redundante | PASS diff exacto, seis originales y reflexión | Sin cambio funcional adicional |
| AUD-05 P1 | EventoSimulacion incluye candidato; tabla cerrada de combinaciones y validación | PASS matriz exhaustiva28 combinaciones y nulos/OK sin valor | M07 prueba cursor, PRNG y correspondencia del candidato |
| AUD-06 P1 | DT-40 resuelta por director: dataset/carga/tests en M06, simulador/consola/integrales en M07 | PASS roadmap, contrato, brief, decisiones, matriz, riesgos y estado reconciliados | Implementar en esos milestones, sin dataset actual |
| AUD-07 P2 | Carga8 seguida de8 intentos duplicados documentada; candidato visible y rechazo consume fila | PASS escenario contractual y requisito de prueba M07 | M07 prueba integral; E2 advierte en presentación |
| AUD-08 P2 | JavaDoc de cada accesor copiador y ejemplo de copia única antes del bucle | PASS doclint y revisión de contrato | M09 revisa consumo UI, evitando O(c²)/O(h²) |
| AUD-09 P2 | Constantes públicas1/20/8; DTO usan constantes, motor no recibe límite20 | PASS firmas/valores por reflexión | UI y servicio consumen constantes |
| AUD-10 P1 | I1–I11 enumeradas, contexto separado entre celda/estado/servicio; comparación de5 campos | PASS EstadoPatioTest/Celda en TiposContractualesTest; negativos por invariante | M05 motor; M06 unicidad y negocio |
| AUD-11 P2 | Brief retira/restringe toda API heredada, adapta ambas consolas; historial RegistroAtencion[] | PASS requisito y futura prueba de reflexión definidos | M06 migración, no realizada ahora |
| AUD-12 P2 | Brief M05 amplía inspección a fuentes productivas, imports explícitos/comodín/usos calificados y pruebas negativas | PASS requisito; inspección actual manual/estática sin coincidencias | M05 control CI; regex no constituye prueba absoluta |
| AUD-13 P2 | Arreglo auxiliar manual conservado como propuesta justificada por RF-06, sin aceptación docente simulada | PASS riesgo R-12 explícito | Consulta docente y justificación M06/M13 |
| AUD-14 P3 | n₀,d,ℓ,k definidos; selección previa y fórmula O(d·ℓ+d·n₀+d+k+c); alternativa intercalada diferenciada | PASS revisión contractual y brief | M06 respeta algoritmo o documenta cambio aprobado |
| AUD-15 P3 | Leyenda FRENTE libre en vacío incorporada al checklist de visualización | PASS contrato y matriz | M10 UI, no creada |
| AUD-16 P3 | Consola futura por SolicitudRegistro y Locale.ROOT, sin tocar constructor original | PASS brief y premisa Java probada en locale turco | M06 prueba integrada de consola/servicio |
| AUD-17 P3 | Rechazo de Character.FORMAT adoptado, incluida U+202E; prioridad idéntica en cinco campos | PASS contrato y premisas Character probadas | M06 implementación de validación |
| AUD-18 P3 | DT-17/18/27 actualizadas; decisiones vencidas retiradas de sección actual de estado; historia retenida como historia | PASS revisión documental | Mantener fechas/estados actuales |

Los siete P1 tienen corrección correspondiente a M04 realizada. Las tareas
funcionales asignadas a otros milestones no se declaran implementadas. La revisión
independiente final puede solicitar ajustes; no equivale a aprobación de E1/E2.

## Código y límites

Dos interfaces: PatioLogisticoService (8 operaciones/3 constantes) y SimuladorPatio
(4 operaciones). Tres enums: CampoVehiculo, CodigoResultado, TipoEvento. Nueve
records: SolicitudRegistro, ErrorCampo, Resultado, EstadoPatio, CeldaArreglo,
ResultadoBusqueda, RegistroAtencion, ReporteAtendidos y EventoSimulacion.
Todos en su archivo; un helper package-private ValidacionDto evita duplicar
comprobaciones estructurales, sin crear capa ni validador de negocio.

SolicitudRegistro conserva datos inválidos crudos. EstadoPatio valida I1–I11
aplicables al snapshot; unicidad/formatos pertenecen a M06. ReporteAtendidos valida
estructura/orden, no genera ni compara texto de servicio. Resultado no infiere T
ni origen; constructor OK/null legal, fábrica ok lo rechaza. Evento exige Vehiculo
en OK y conserva candidato de llegadas rechazadas; no ejecuta simulación.

## Pruebas y evidencia

| Suite versionada | Ejecuciones | Fallos | Errores | Omitidas |
|---|---:|---:|---:|---:|
| ColaCircularVehiculosTest (original) | 6 | 0 | 0 | 0 |
| EstadoPatioTest | 50 | 0 | 0 | 0 |
| ResultadoTest | 25 | 0 | 0 | 0 |
| TiposContractualesTest | 62 | 0 | 0 | 0 |
| PoliticaUnicodeTest | 17 | 0 | 0 | 0 |
| **Total** | **160** | **0** | **0** | **0** |

Las pruebas parametrizadas generan ejecuciones por caso. No se fijó una cantidad
objetivo. EstadosDePrueba es un fixture de snapshots, no implementación de servicio.
PoliticaUnicodeTest comprueba propiedades Java usadas por la política documentada;
no acredita un validador M06 inexistente. Los100000 pasos del arnés externo de
Claude son evidencia reportada por esa auditoría, no pruebas versionadas ni
reejecutadas en este hotfix. No se incorporó el arnés al proyecto.

| Verificación | Resultado |
|---|---|
| Core independiente clean verify | PASS,160/0/0/0 |
| Reactor clean verify | PASS,160/0/0/0; UI sin fuentes/tests |
| Maven Enforcer | PASS, org.openjfx prohibido transitivamente en core |
| dependency:tree core | PASS, sólo JUnit y dependencias test; cero JavaFX |
| Inspección de fuentes productivas | PASS, sin referencias JavaFX/colecciones prohibidas detectadas; revisión complementaria al control actual limitado |
| JavaDoc contractual | PASS, JDK21 doclint all,-missing; salida temporal; sin cambios a PATH |
| Copias de cuatro arreglos | PASS, entrada y salida probadas, sin usar equals de arrays como oráculo |
| I1–I11 | PASS, casos positivos y negativos; cinco variantes de I11 separan campos que equals por placa ignora |
| Preservación | PASS: motor, Gestor, consolas, seis tests originales, POM, wrapper y CI idénticos al HEAD inicial |
| Vehiculo | PASS: sólo final; git log --follow alcanza importación |
| original-import | PASS: objeto/destino y seis blobs/SHA-256 contrastados |
| Servicio/simulador/dataset productivo | NOT RUN: no implementados ni iniciados |
| Clon limpio nuevo | NOT RUN: validación local y CI sobre checkout GitHub |
| CI | PASS run46961766144, HEAD551686a; Linux28s/Windows39s y160/0/0/0. La CI del último commit documental se informa en PR/reporte final |

Comandos desde raíz:

```powershell
.\mvnw.cmd -B -ntp -pl dockflow-core -Dtest=ColaCircularVehiculosTest test
.\mvnw.cmd -B -ntp -pl dockflow-core clean verify
.\mvnw.cmd -B -ntp clean verify
.\mvnw.cmd -B -ntp -pl dockflow-core dependency:tree
```

Además se ejecutó javadoc del JDK instalado con `-Xdoclint:all,-missing` sobre los
archivos contractuales y classpath de core. El alias javadoc no estaba en PATH;
se resolvió usando el ejecutable del JDK existente, sin instalar ni modificar entorno.

## Historial y aprobación

| Commit | Responsabilidad |
|---|---|
| `82ca108803bb67118705f4de15b59d874c8f743c` | Corrección documental de auditoría/DT-40 |
| `429e87f5c9ccb4d0864cb758515330eb60ec86ad` | Sólo final de Vehiculo, seis pruebas aprobadas |
| `16cc20a7ff53e157dc0c4f5d529214501feeee5c` | Interfaces/enums/records y helper interno |
| `298c389ff1fee36c3b03206753fe108cd48c3feb` | Invariantes/copias/fábricas/eventos/firmas |
| `fbb7d1bd90ecbd8c048a4953b8bc75e31a660efd` | Premisas Unicode adicionales |

Desviación justificada: un commit de pruebas adicional separa la comprobación de
premisas Unicode detectada en la revisión final de las pruebas de DTO; no añade
validador productivo. El siguiente commit registra resultados y corrige estados
documentales; se identifica por git log, evitando hash autorreferencial.

Pendientes humanos: aprobación escrita E1/E2 sobre HEAD final, revisión final,
autorización de integración/etiqueta; docente para historial/modelo de nodos,
créditos nominales y configuración de protección. No se fusiona PR #4 ni se crea
contrato-v1.0. No se inició M05/M06/M07 ni se desarrolló UI.

Publicación verificada en PR #4; commit de resultados551686a908dee41f12cbc5bafa503b464b7dfecc.
Veredicto: READY FOR FINAL CONTRACT REVIEW. M04 no cerrado; no hay contrato-v1.0.
