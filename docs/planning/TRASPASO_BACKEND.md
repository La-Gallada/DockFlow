# Traspaso del backend — candidato M08-B

**READY FOR E2 ACCEPTANCE ; M08 NO cerrado.**
La confirmación humana y evidencia mínima de E2 siguen PENDIENTES. No BACKEND READY,
no backend-v1.0 ni release. Documentación dirigida a E2:
[guía](../UI_INTEGRATION_GUIDE.md), [requisitos](../UI_REQUIREMENTS.md),
[pruebas](../TESTING.md), [notas del candidato](BACKEND_RELEASE_NOTES.md).

## Referencia y estado inicial

Backend auditado: `927b5477e07f92ccb9fb863041d8d5ca627f8ef3`, merge de PR #7.
Main local/origin/main coincidentes, árbol limpio, PR #7 MERGED y
CI46976108160 PASS Windows/Linux verificados al iniciar M08-B.
Rama autorizada `backend/m08-traspaso-backend`, desde ese main. Sin cambios inesperados.

original-import objeto785c6f46b2bd1ddbb80c594a01852176dbb21391,
destino5e16c0a41a6338c36adf69f81f44aecc4e9ac2c4.
contrato-v1.0 objeto878602d21162f0d8c4bb8971b43355d8bbafcec2,
destino14b199097336bf0708d95f79d8485b7d1e61c562.
Comentarios actualizados no alteran firmas ni semántica congelada; el documento
CONTRATO_INTEGRACION.md y ambas etiquetas permanecen intactos.

## Auditoría independiente recibida

Fuente: reporte completo M08-AUD01 de Claude suministrado por el director.
Conclusión técnica: backend entregable con condiciones;0 P0/P1,3 P2/3 P3.
Reportó429 JUnit PASS en repo/clon, oráculo180000, simulación6000 versionados.
Arnés externo:17 PASS/0 FAIL,60000 entradas Unicode sin excepciones/rupturas de
atomicidad y20000 pasos adicionales. Sonda JavaFX temporal con install core y
javafx:run PASS; no versionada. No se atribuye a E2 ni cuenta como su aceptación.
No se copian rutas privadas, archivos del arnés ni la sonda a producción.

## Resolución de hallazgos

| Hallazgo | Resultado del paquete | Pendiente |
|---|---|---|
| M08-01 | Comentarios JavaDoc corregidos sin tocar lógica | Corregido; CI del candidato se registra en el PR |
| M08-02 | Seis documentos de integración, requisitos, pruebas y traspaso | Revisión director/E2 |
| M08-03 | Dataset finito, rechazo, carga previa, pausa y reinicios explicados | Implementación UI en M11 |
| M08-04 | Separadores Unicode documentados como limitación | Cualquier cambio requeriría autorización contractual |
| M08-05 | Classpath recomendado; sin modificar manifiesto/POM | Revisar antes de introducir JPMS |
| M08-06 | Plantilla de aceptación real preparada | E2 debe probar y confirmar |

## Diez criterios M08

Esta tabla distingue evidencia técnica de aceptación humana. Los resultados de
M08-B se consolidan al pie después de ejecutar verificaciones.

| # | Criterio | Estado y fundamento |
|---|---|---|
| 1 | verify desde clon limpio JDK21 | PASS reportado por Claude; clon nuevo, caché Maven reutilizada |
| 2 | Cero JavaFX en core | PASS baseline; Enforcer, AST y revisión |
| 3 | Operaciones/códigos | PASS baseline, suites reales del servicio/simulador |
| 4 | CP-01..04 e invariantes | PASS baseline; oráculo180000 versionado |
| 5 | ConsolaDemo completa | PASS baseline; entrada cerrada, reporte completo |
| 6 | ≥12 datos válidos | PASS, quince filas con pruebas del validador real |
| 7 | JavaDoc y contrato | PASS: M08-HF01, doclint completo con -Werror, cero advertencias; API y contrato preservados |
| 8 | Sin colecciones prohibidas como motor | PASS baseline; AST más revisión, no garantía absoluta |
| 9 | Notas de versión y limitaciones | Documento creado; revisión director/E2 PENDIENTE |
| 10 | Vista mínima y aprobación E2 | PENDIENTE, bloquea cierre formal |

## Instrucciones y responsabilidades

E2 lee primero guía/requisitos/pruebas, prepara su rama de prueba gráfica, instala
core del commit acordado y conecta obtenerEstado/registrarVehiculo en hilo JavaFX.
No editar core, duplicar validaciones ni usar arreglos internos. E1 mantiene backend,
wrapper y CI, atiende defectos mediante PR coordinado; ambos revisan cambios de
contrato. El director autoriza cierres. M09 no se ejecuta con este documento.

## Registro de aceptación real (no completar sin evidencia)

| Evidencia | Valor |
|---|---|
| Rama de prueba gráfica E2 | PENDIENTE |
| Commit exacto de la vista mínima | PENDIENTE |
| Commit del backend consumido | PENDIENTE de confirmación por E2 |
| SO/JDK y comando de arranque | PENDIENTE |
| Evidencia de arranque/captura | PENDIENTE |
| Resultado observado de obtenerEstado | PENDIENTE |
| Resultado observado de registrarVehiculo | PENDIENTE |
| Confirmación explícita propia de E2 | PENDIENTE |
| URL revisión GitHub o confirmación textual atribuible | PENDIENTE |
| Revisión de notas/limitaciones por director y E2 | PENDIENTE |
| Autorización posterior de cierre del director | PENDIENTE |
| Merge y etiqueta backend-v1.0 autorizados | PENDIENTE |

La aprobación conjunta M04 no sustituye la prueba ni confirmación de E2 en M08.
La aprobación técnica del director/Claude tampoco las sustituye. Conservar
pendientes R-12/R-13, créditos/consentimiento, DT-33, GUI/evidencias, documento
técnico, defensa y empaquetado; detalle en notas del candidato.

## Verificaciones propias M08-B (2026-12-02, registro histórico anterior a HF01)

- PASS: core independiente y reactor con `clean verify`; 429 ejecuciones JUnit,
  0 fallos, 0 errores, 0 omisiones. Incluyen oráculo de 180 000 operaciones y
  6 000 intentos de simulación; no son ejecuciones JUnit adicionales.
- PASS: AST sobre 25 fuentes; autoprueba con 6 negativos y 2 positivos; Enforcer
  y dependency:tree sin JavaFX ni dependencias productivas externas en core.
- PASS: ejemplo completo de UI_INTEGRATION_GUIDE extraído a archivo temporal,
  compilado con `javac --release 21 -encoding UTF-8` contra target/classes y ejecutado.
  Es consumo de API sin GUI. ConsolaDemo terminó con código 0 y reporte de 15 atendidos.
- PASS: diff manual de los cuatro Java y comparación sin comentarios contra main
  auditado; ninguna modificación de firmas o lógica. Contrato documental sin cambios.
- JavaDoc: `javadoc -Xdoclint:all -encoding UTF-8 -sourcepath
  dockflow-core/src/main/java -subpackages cr.ulatina.dockflow` genera documentación
  (salida 0) con **52 advertencias** de documentación incompleta en todo core.
  La comprobación adicional con `-Werror` da FAIL por esas advertencias. No se
  reproduce la afirmación externa de cero advertencias; el alcance completo incluye
  modelo, motor y consolas heredadas además de API/DTO. No se amplía la corrección
  autorizada de comentarios obsoletos. El criterio 7 queda PARCIAL, pendiente de revisión.
- PASS: diff --check, privacidad de archivos nuevos/modificados y etiquetas históricas.

Publicación y CI del HEAD final: consultar el PR de esta rama; sus evidencias se
actualizan después de la ejecución, sin introducir un hash autorreferencial en este archivo.
La generación documental exitosa no equivale a doclint sin advertencias ni aceptación E2.
La base auditada 927b5477 también genera exactamente 52 advertencias con el mismo
JDK/comando en una extracción temporal; no fueron introducidas por M08-B.

## M08-HF01 — consolidación JavaDoc (2026-12-02)

Precondiciones PASS: rama backend/m08-traspaso-backend limpia sobre
8190212d069b23cc918e6530c87b278f8adaf0d2, PR #8 abierto hacia main
927b5477e07f92ccb9fb863041d8d5ca627f8ef3, etiquetas históricas intactas.

Se reprodujeron las 52 advertencias con JDK 21.0.12.1 y el mismo alcance completo.
Origen: 23 descripciones principales ausentes, 19 comentarios ausentes, ocho
etiquetas de parámetros/retornos ausentes y dos constructores implícitos sin comentario.

| Fuente bajo core/src/main/java/cr/ulatina/dockflow | Advertencias iniciales |
|---|---:|
| consola/CentroDistribucionColaCircular.java | 3 |
| consola/PruebaConsola.java | 3 |
| estructura/ColaCircularVehiculos.java | 17 |
| modelo/Vehiculo.java | 7 |
| demo/DatosDemostracion.java | 1 |
| servicio/GestorPatioLogistico.java | 1 |
| servicio/PatioLogisticoService.java | 4 |
| servicio/SimuladorPatio.java | 3 |
| servicio/dto/CeldaArreglo.java | 1 |
| servicio/dto/ErrorCampo.java | 1 |
| servicio/dto/EstadoPatio.java | 3 |
| servicio/dto/EventoSimulacion.java | 1 |
| servicio/dto/RegistroAtencion.java | 1 |
| servicio/dto/ReporteAtendidos.java | 1 |
| servicio/dto/Resultado.java | 4 |
| servicio/dto/ResultadoBusqueda.java | 1 |

Se completaron descripciones, parámetros, retornos, excepciones y costos reales.
Los comentarios anteriores y atribuciones se conservaron. No se desactivó doclint,
no se añadieron supresiones ni se ocultaron clases para eliminar advertencias.

**Excepción explícitamente autorizada por el director en esta conversación:**
hacer explícitos los constructores públicos sin argumentos, de cuerpo vacío, de
CentroDistribucionColaCircular y PruebaConsola. Documentar únicamente las clases
dejaba dos advertencias del constructor generado. El director respondió
«Autorizar los dos constructores equivalentes». No se presenta esto como una
edición exclusivamente de comentarios: son las únicas declaraciones añadidas.
Se mantiene la misma superficie pública y comportamiento de construcción.

### Comandos y resultados

Desde la raíz, con las herramientas del JDK 21 y salida temporal fuera de Git:

~~~text
javadoc -quiet -Xdoclint:all -Werror -encoding UTF-8 -d <DIRECTORIO_TEMPORAL>/api -sourcepath dockflow-core/src/main/java -subpackages cr.ulatina.dockflow
mvnw.cmd -B -ntp -pl dockflow-core clean verify
mvnw.cmd -B -ntp clean verify
java tools/VerificarFuentes.java --self-test
java tools/VerificarFuentes.java
~~~

- JavaDoc: **PASS, salida 0, cero advertencias y cero errores**, sin exclusiones.
- Core y reactor: **PASS, 429 pruebas, 0 fallos, 0 errores, 0 omisiones**.
  Oráculo de 180 000 operaciones y 6 000 intentos del simulador preservados.
- Enforcer: PASS. AST: PASS sobre 25 fuentes; autoprueba: 6 negativos/2 positivos.
- Preservación: comparación léxica contra 8190212, conservando literales y
  excluyendo comentarios/espacios; iguales en las 16 fuentes salvo los dos
  constructores expresamente autorizados.
- Verificación independiente del resultado compilado: extraer las fuentes de
  8190212 con git archive y compilar esas fuentes y las actuales en directorios
  temporales separados mediante javac --release 21 -g:none -encoding UTF-8.
  Comparar inventario y SHA-256 de todos los .class: **26 clases idénticas byte
  a byte**, incluidos ambos constructores. -g:none excluye sólo metadatos de
  depuración de esta comparación temporal; no cambia el build Maven del proyecto.
- Contrato documental, pruebas, POM, módulo UI y etiquetas históricas sin cambios.
- Privacidad y git diff --check: PASS. No se versiona la documentación generada.

Criterio 7: **PASS**. Criterios 1–8 técnicamente satisfechos; 9 preparado pendiente
de revisión de notas por director/E2; 10 PENDIENTE de la vista mínima y confirmación
propia de E2. El PR #8 registra CI Windows/Linux sobre el HEAD final tras publicarlo,
sin hashes autorreferenciales ni afirmaciones anticipadas de éxito.

Estado: READY FOR E2 ACCEPTANCE sujeto a CI final. M08 permanece abierto.
No merge, backend-v1.0, GUI ni M09; se conservan todos los pendientes humanos.