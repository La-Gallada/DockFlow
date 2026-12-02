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
| 7 | JavaDoc y contrato | PARCIAL: texto M08-01 corregido y contrato intacto; doclint completo genera 52 advertencias preexistentes |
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

## Verificaciones propias M08-B (2026-12-02)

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
