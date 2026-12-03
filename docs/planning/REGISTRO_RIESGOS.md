# Registro de riesgos y hallazgos

Severidades: **P0** bloqueante · **P1** crítico para el cumplimiento académico · **P2** mejora importante · **P3** mejora opcional.
Estados: Abierto · En curso · Resuelto · Aceptado.

## 1. Hallazgos técnicos (auditoría M00)

| ID | Sev. | Descripción | Evidencia | Impacto | Acción | Dependencias | Milestone | Criterio de resolución | Estado |
|---|---|---|---|---|---|---|---|---|---|
| H-01 | P0 | No existe interfaz gráfica (obligatoria) | ZIP sin código de UI | Pierde 15 pts y la evidencia de RF-04/RF-05 | Implementar JavaFX (E2) | M08 | M09–M12 | Panel funcional que cumple RF-04, RF-05, RF-06 y §5 | Abierto |
| H-02 | P0 | `pom.xml:10` release 25 incompatible con JDK 21; Maven ausente | `javac --release 25` falla | No compila con Maven en el entorno | Release 21 + Maven Wrapper | M01 | M02–M03 | `mvnw verify` en verde desde clon limpio | Resuelto |
| H-03 | P1 | Un único paquete; el documento exige capas | árbol del ZIP | Entregable 1 incumplido | Multimódulo y subpaquetes | M02 | M03 | Paquetes `modelo`, `estructura`, `servicio`, `ui` | En curso |
| H-04 | P1 | Sin pruebas automatizadas | ZIP sin `src/test` | 15 pts de pruebas en riesgo | JUnit 5 progresivo | M03 | M03–M07 | CP-01..04 y casos límite en verde | En curso |
| H-05 | P1 | 2 de 12 registros de demostración | `CentroDistribucionColaCircular.java:60-61` | Requisito §6 incumplido | Dataset ficticio | M06 | M07 | ≥ 12 registros válidos, únicos y ficticios | Abierto |
| H-06 | P1 | Reinicio sin confirmación | `CentroDistribucionColaCircular.java:117` | RF-06 parcial | Diálogo en JavaFX; garantía de estado en servicio | M08 | M06, M11 | Confirmación obligatoria; reinicio inválido sin efectos | Abierto |
| H-07 | P1 | Sin búsqueda que retorne vehículo y posición | sólo `contienePlaca` | §5 búsqueda incompleta | `buscarPorPlaca` | M04 | M05–M06 | Prueba y uso en la interfaz | Abierto |
| H-08 | P1 | Sin documento técnico ni evidencias | — | Entregables 2 y 3 incumplidos | Redacción y matriz | M12 | M13 | 3–5 páginas, matriz y capturas | Abierto |
| H-09 | P2 | `registrarVehiculo(null)` lanza NPE | `GestorPatioLogistico.java:23`; arnés FAIL | Fallo no controlado | `DATOS_INVALIDOS` | M04 | M06 | Prueba en verde | Abierto |
| H-10 | P2 | Excepciones inconsistentes; sin validación de formato | `Vehiculo.java:23`; arnés INFO | Errores de UI imprecisos | Validador en servicio | M04 | M06 | Pruebas de validación por campo | Abierto |
| H-11 | P2 | `target/` incluido en el ZIP, con rutas personales | `inputFiles.lst` | Fuga de datos personales | `.gitignore`; importación selectiva | — | M01 | Ningún archivo de `target/` en Git | Resuelto |
| H-12 | P2 | Historial con arreglo dinámico (zona gris académica) | `GestorPatioLogistico.java:47-56` | Posible objeción docente | Documentar como estructura auxiliar | M04 | M06, M13 | Decisión documentada | Abierto |
| H-13 | P3 | Consola falla con EOF; dos `main` | `CentroDistribucionColaCircular.java:22` | Menor | Manejar EOF; un solo demo de consola | M03 | M07 | Consola termina limpiamente | Abierto |
| H-14 | P3 | `[FIN]` sobre celda libre puede confundir | `CentroDistribucionColaCircular.java:111` | Defensa menos clara | Rotular "FIN (siguiente inserción)" | M08 | M10 | Etiqueta explícita en UI | Abierto |

## 2. Riesgos de proyecto

| ID | Sev. | Riesgo | Impacto | Mitigación | Responsable | Estado |
|---|---|---|---|---|---|---|
| R-01 | P1 | E2 bloqueado esperando el backend | Retraso de la interfaz | Contrato aprobado en M04; prototipado visual opcional en paralelo sin integrar | E1 | Abierto |
| R-02 | P1 | Deriva entre contrato y código | Integración rota | Criterio de traspaso M08; cambios de contrato sólo por PR aprobado por ambos | E1/E2 | Abierto |
| R-03 | P1 | Retraso del backend comprime el tiempo de la UI | 15 pts + RF-04/05 | Milestones pequeños; M08 con fecha límite acordada | E1 | Abierto |
| R-04 | P1 | Repositorio público durante el curso | Copia por terceros; posible cuestionamiento de originalidad | No se modifica visibilidad (decisión del director); no publicar datos personales; evaluar visibilidad privada con el docente | Director | Aceptado |
| R-05 | P1 | Autoría del original no confirmada | Atribución incompleta | Créditos marcados como pendientes; sin `--author` sin consentimiento | Director | Abierto |
| R-06 | P2 | Remoto vacío: no existe `main` remota | El primer PR no tiene base | Excepción de arranque documentada en `ESTRATEGIA_GIT.md` | E1 | Resuelto |
| R-07 | P2 | Finales de línea mixtos (CRLF/LF) y `core.autocrlf=true` | Importación no byte-idéntica o diffs ruidosos | DT-17: importar sin normalizar; normalizar en commit separado de M02 | E1 | Resuelto |
| R-08 | P2 | Generar Maven Wrapper sin Maven instalado | M02 bloqueado | Usar una distribución de Maven temporal local, no global, o los scripts oficiales del wrapper; requiere red | E1 | Resuelto |
| R-09 | P2 | `javafx:run` con `-am` intenta ejecutar el plugin en `dockflow-core` | Comando de arranque falla | Instalar core localmente (`mvnw -pl dockflow-core -am install`) antes de `mvnw -pl dockflow-ui javafx:run`; verificar en M03 | E1 | En curso |
| R-10 | P2 | Dependencias JavaFX específicas por sistema operativo | UI no arranca en otro SO | Resolver clasificador por plataforma mediante el plugin/perfiles; probar en el SO de E2 | E1 (infra) / E2 | En curso |
| R-11 | P2 | Agentes de IA exceden su alcance (p. ej. backend implementa UI) | Conflictos y pérdida de autoría de E2 | `DIVISION_RESPONSABILIDADES.md`; briefs por milestone con exclusiones | Director | Abierto |
| R-12 | P2 | Ambigüedad académica del historial con arreglo manual | Posible descuento | Documentar como estructura auxiliar; consultar al docente si es posible | E1 | Abierto |
| R-13 | P2 | "Modelo de nodos" exigido para una estructura basada en arreglo | Documento técnico incompleto | Interpretar como modelo de celdas/posiciones; consultar al docente | E1 | Abierto |
| R-14 | P3 | CODEOWNERS y protección de rama sin configurar | Cambios fuera de área | Revisión manual hasta configurar | Director | Abierto |
| R-15 | P3 | Evidencias de auditoría M00 obtenidas fuera del repositorio | No reproducibles | Reconstruir como pruebas JUnit en M03–M07 | E1 | En curso |

## 3. Actualización M03 — 2026-12-02

- H-02: resuelto en M02 y revalidado en M03 con clon limpio, Java 21 y Wrapper.
- H-11 / R-06: resueltos en M01; importación selectiva, publicación sanitizada y main existente.
- R-07 / R-08: resueltos en M02; política de finales de línea y wrapper se mantienen intactos.
- H-03: modelo, estructura, servicio y consola separados; módulo UI preparado, su código corresponde a E2. No se declara resuelta la entrega gráfica.
- H-04 / R-15: seis pruebas reales de caracterización, CP-01..04; faltan casos límite e invariantes M05 y servicio M06.
- R-09: install de core seguido de compile de UI PASS; javafx:run NOT RUN por ausencia deliberada de aplicación. Comando futuro documentado en README; evitar -am al arrancar.
- R-10: dependencia JavaFX 21.0.13 resuelta en Windows; ejecución gráfica multiplataforma todavía pendiente. CI verificó infraestructura en Windows/Linux (PASS), no GUI.
- R-05: identidad nominal y consentimiento del autor original continúan pendientes. Se conservan las atribuciones; no se inventan identidades.
- H-09/H-10/H-12/H-13: no se corrigen defectos funcionales en esta migración.
- No se aprobó el contrato de M04 ni se configuraron CODEOWNERS/protección de rama.

## 4. Revisión contractual M04 — 2026-12-02

| ID | Riesgo | Estado y tratamiento |
|---|---|---|
| R-16 | Interpretar candidato como contrato aprobado o API disponible | Abierto: cabecera explícita; auditoría M04-AUD01 realizada; revisión final y aprobaciones E1/E2 pendientes; sin etiqueta |
| R-17 | Confundir igualdad por placa con atomicidad completa | Mitigado en diseño: comparar todos los campos, estado físico/lógico e historial; falta implementación/pruebas M06 |
| R-18 | Snapshot mutable mediante arrays o subclase de Vehiculo | Corrección HF01: copias constructor/accesor y Vehiculo final; ver pruebas contractuales |
| R-19 | Incoherencia carga M06/dataset M07 | Resuelto técnicamente M04-HF01 por director: dataset/carga en M06, simulación en M07 |
| R-20 | Atribuir costo O(1)/O(n) al servicio ignorando snapshot | Mitigado en diseño: O(c), O(L), historial amortizado y fórmula de carga explícitos; verificar implementación futura |

R-01/R-02 permanecen abiertos hasta contrato aprobado y backend integrado. R-12
(historial auxiliar) no se considera aprobado por el docente al redactarlo aquí.
R-05/R-13 continúan pendientes. No se resuelven H-09/H-10 ni otros defectos por
el solo hecho de proponer códigos. Interfaces, DTO/JavaDoc y tests de constructores se materializaron en HF01;
revisión final y aprobaciones E1/E2 siguen pendientes antes del cierre.

## 5. Actualización M05 — 2026-12-02 (prevalece sobre estados históricos)

- R-16: contrato aprobado por confirmación conjunta del director y etiquetado; no se fabrican revisiones individuales. Servicio aún no implementado.
- H-04/R-15: motor con pruebas versionadas, 180000 operaciones deterministas; faltan servicio e integración M06/M07.
- H-07: búsqueda/posición del motor resueltas y probadas; servicio e interfaz pendientes.
- AUD-12: control AST de todas las fuentes productivas, fixtures temporales negativos/positivos; complementado con revisión de código y dependencias. No es garantía absoluta.
- R-01/R-02: contrato disponible reduce bloqueo/deriva; backend completo y traspaso siguen pendientes.
- R-12/R-13, R-05, DT-33: aceptación académica, interpretación de nodos, créditos y configuración administrativa pendientes.
- Incidente CI cierre M04: Linux falló descargando Maven; reintento sin cambios pasó. Requiere conectividad a Maven Central.
- No se cierran defectos del servicio legado H-09/H-10 ni requisitos gráficos.

## 6. Actualización M06 — prevalece sobre estados históricos

- H-09/H-10: validación y duplicados resueltos conforme al contrato; rechazo sólo
  en espera, reingreso legítimo, errores conjuntos y precedencia probados.
- H-13: EOF de ambas consolas manejado; consola integral/simulador siguen en M07.
- R-17: mitigado mediante comparaciones profundas de estado e historial; ninguna
  prueba de atomicidad depende sólo de equals por placa o de records con arrays.
- R-20: costos comprobados por inspección del código, incluyendo L, c, expansión
  histórica y selección de carga contra n0. No se afirma O(1) para todo el servicio.
- R-19/DT-40: dataset productivo único15 y carga implementados/probados en M06;
  simulador futuro reutilizará la misma fuente, sin duplicarla.
- R-01/R-02: API real disponible para revisión; traspaso E2 sólo en M08. Contrato
  congelado intacto; pruebas reales de ocho operaciones y todos los códigos.
- R-12/H-12: historial RegistroAtencion[] manual implementado, aceptación docente
  sigue pendiente. No se considera aprobada por el resultado de las pruebas.
- R-05/R-13/DT-33: créditos nominales, modelo de celdas y administración pendientes.
- No GUI ni simulador. El servicio es secuencial; atomicidad de negocio no garantiza
  recuperación ante errores de JVM. Red requerida en primera resolución Maven.

## 7. Revisión M07

AUD-07 resuelto con prueba integral real. Cursor/PRNG avanzan incluso ante rechazos
según contrato; los candidatos permanecen visibles, sin rollback implícito. Reinicios
independientes probados. El simulador es secuencial y no tiene parada automática;
futura UI controla los pasos. Pruebas deterministas no prueban todas las secuencias.
R-12/R-13, créditos y DT-33 siguen pendientes. R-01/R-02: traspaso formal sólo M08,
con aceptación E2 real; no se declara BACKEND READY por aprobar pruebas M07.

## 8. M08-AUD01 y M08-B — estado vigente

M08-01: comentarios de API actualizados; sin cambios funcionales. M08-02: paquete
documental preparado para revisión director/E2. M08-03: política recomendada de
pausa, candidatos consumidos y reinicios independientes en UI_INTEGRATION_GUIDE.
M08-04: U+2028/U+2029 permitidos junto con texto visible pueden partir visualmente
reportes; limitación documentada, validador intacto. M08-05: sin Automatic-Module-Name;
classpath recomendado, revisar antes de JPMS. M08-06: aceptación propia E2 abierta.

H-13 EOF resuelto por M06/M07 y confirmado externamente por Claude. H-04/H-05
resueltos en backend con429 pruebas y15 registros; H-01/06/07 mantienen componentes
gráficos pendientes. R-09 sonda externa PASS reportada no cierra aceptación real UI.
R-12/R-13 siguen pendientes del docente; créditos nominales/consentimiento y DT-33
siguen abiertos. También GUI, evidencias gráficas, documento técnico, defensa y
empaquetado. No se convierte una estimación de rúbrica en aprobación académica.

Verificación propia M08-B: doclint sobre todo core produce 52 advertencias de
documentación incompleta (generación exitosa; -Werror FAIL). Criterio 7 parcial;
requiere revisión posterior. No atribuir cero advertencias a esta ejecución.

M08-HF01 resuelve el pendiente de 52 advertencias: JavaDoc completo con -Werror
PASS, cero advertencias. Criterio 7 PASS; dos constructores equivalentes autorizados
expresamente, sin cambios de comportamiento (26 clases idénticas con -g:none).
Los riesgos docentes, administrativos y la aceptación propia de E2 siguen abiertos.
## 9. Revisión documental M13

La implementación gráfica M12 está integrada y documentada; los hallazgos que
afirmaban ausencia de UI describen antecedentes, no el producto actual. Véanse
ACEPTACION_GRAFICA_M12 y [matriz M13](../tecnico/MATRIZ_PRUEBAS.md). H-08 dispone
de documento, matriz y selección de evidencias para revisión; no implica aceptación
académica. R-12/R-13 permanecen abiertos. R-05 conserva créditos nominales y
consentimiento pendientes; se mantiene la contribución gráfica original de Val.
El documento completo ocupa cinco páginas; confirmar admisión de complementos
y volver a paginar después de completar los datos nominales. M14/M15 no iniciados.

## M14-HF01 — equipo y riesgos vigentes

El equipo consta de tres integrantes confirmados; el director autorizó los nombres
públicos en CREDITOS.md y Acerca de DockFlow. Esto no confirma la distribución
nominal de todas las contribuciones ni equivale a aceptación personal de Val.
Los roles históricos E1/E2 no limitan el tamaño del equipo a dos personas.

M14-01 permanece parcialmente abierto: docente, grupo y periodo no suministrados,
atribución detallada y aceptaciones pendientes. M14-02/03/04/06 y los resultados
reproducidos se registran en AUDITORIA_FINAL.md. M14-05/07/08 se aceptan explícitamente
sin cambios de comportamiento. Siguen abiertos R-12, R-13, cierre formal M08,
aceptación personal de Val, DT-33, admisión docente de complementos y aceptación
visual humana. La autorización nominal recibida no es un consentimiento general
para publicar otros datos personales ni los informes privados.


## Actualización académica confirmada durante M15-A

El director suministró universidad, carrera, curso, profesor, periodo y nombre del
proyecto. Se incorporan al documento técnico, créditos, Acerca y entrega privada.
M14-01: datos académicos completados; el grupo se omite al no ser requisito explícito
del enunciado. Se eliminan los marcadores correspondientes del documento vigente.
La atribución individual detallada y las aceptaciones humanas/docentes siguen
pendientes: esta actualización no confirma responsabilidades ni aprobaciones.
Los resultados de paginación nuevos se registran en la evidencia M15-A; el texto
anterior conserva el estado histórico de M14-HF01.
