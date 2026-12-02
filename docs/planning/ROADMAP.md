# Roadmap maestro v2.0

| Fase | Milestones | Líder |
|---|---|---|
| I — Fundamentos | M00, M01, M02, M03 | E1 |
| II — Backend | M04, M05, M06, M07, M08 | E1 (E2 aprueba M04 y firma M08) |
| III — Interfaz gráfica | M09, M10, M11, M12 | E2 (E1 da soporte) |
| IV — Entrega académica | M13, M14, M15 | Ambos |

Reglas generales:

- **M08 es el punto oficial de traspaso BACKEND READY.**
- No existen numeraciones alternativas. El prototipado visual opcional de E2 puede ocurrir en paralelo durante la Fase II, en una rama `ui/…` sin integrar, sin consumir número de milestone.
- Las pruebas se desarrollan progresivamente desde M01.
- Cada milestone se ejecuta en su propia rama corta y se integra por PR (excepción de arranque en M01, ver `ESTRATEGIA_GIT.md`).
- Ningún milestone comienza sin autorización explícita del director.
- Los comandos Maven indicados se verificarán en el milestone que los introduce; hasta entonces son objetivos, no resultados.

```
M00 → M01 → M02 → M03 → M04 → M05 → M06 → M07 → M08 ══ BACKEND READY ══> M09 → M10 → M11 → M12 → M13 → M14 → M15
                              └─ (opcional) prototipado visual E2 sin integrar ─┘
```

---

## FASE I — FUNDAMENTOS

### M00 — Auditoría y planificación
- **Objetivo:** auditar el estado inicial y consolidar la planificación.
- **Responsable:** E1 (con agente de IA); aprueba el director.
- **Dependencias:** ninguna.
- **Alcance:** auditoría técnica y académica; decisiones; contrato preliminar; roadmap; estrategia Git; brief de M01.
- **Exclusiones:** código, importación, módulos Maven, commits, pushes.
- **Criterios de aceptación:** los diez documentos de `docs/planning/` existen y son consistentes entre sí; decisiones abiertas listadas.
- **Pruebas:** arnés temporal fuera del repositorio (no evidencia académica).
- **Entregables:** `docs/planning/*.md`.
- **Commit sugerido (se ejecuta en M01, paso de arranque):** `docs(m00): consolida auditoría inicial y planificación del proyecto`

### M01 — Preservación del código original
- **Objetivo:** importar fielmente el código original, excluir artefactos generados y etiquetar la importación.
- **Responsable:** E1.
- **Dependencias:** M00 aprobado.
- **Alcance:** commit de la planificación M00; `.gitignore`; importación de `pom.xml` y `src/**` originales en `CentroDistribucionColaCircular/`; verificación de huellas SHA-256; etiqueta `original-import`; `CREDITOS.md` con créditos pendientes.
- **Exclusiones:** compilar dentro del repositorio; modificar el código o el pom original; renombrar paquetes; Maven Wrapper; `.gitattributes`; licencia; `--author`; CODEOWNERS; cambios remotos.
- **Criterios de aceptación:** ver `M01_IMPLEMENTATION_BRIEF.md` §7.
- **Pruebas:** comparación SHA-256 de archivos en disco y de blobs en la etiqueta frente a las huellas de M00; ausencia de `target/`, `*.class` y `*.lst` en el índice.
- **Entregables:** 4 commits locales, etiqueta `original-import`, `CREDITOS.md`.
- **Commits sugeridos:** `docs(m00): …` · `chore(m01): agrega .gitignore para artefactos de build e IDE` · `chore(m01): importa implementación original sin modificaciones` · `docs(m01): registra créditos del aporte original pendientes de confirmación`

### M02 — Repositorio y Maven Wrapper
- **Objetivo:** dejar el repositorio listo para trabajo colaborativo con build reproducible sin instalación global.
- **Responsable:** E1.
- **Dependencias:** M01 integrado en `main`.
- **Alcance:** `.gitattributes` (`* text=auto eol=lf`, `*.cmd eol=crlf`, `*.bat eol=crlf`) y commit separado de renormalización; Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`) con versión de Maven fijada; `README.md` (propósito, requisitos, comandos, créditos, aviso de simulación); plantilla de PR (`.github/pull_request_template.md`).
- **Exclusiones:** cambios al código original; módulos; CI (pasa a M03 cuando exista algo que compilar); licencia.
- **Criterios de aceptación:** `./mvnw -v` (y `mvnw.cmd -v`) reporta la versión fijada y Java 21 desde un clon limpio; el commit de renormalización contiene sólo cambios de finales de línea (`git diff --ignore-all-space --ignore-cr-at-eol` vacío); la etiqueta `original-import` sigue intacta.
- **Pruebas:** ejecución de `mvnw -v` en Windows; verificación de `git ls-files --eol`.
- **Entregables:** wrapper, `.gitattributes`, README, plantilla de PR.
- **Commits sugeridos:** `chore(m02): normaliza finales de línea con .gitattributes` · `build(m02): agrega Maven Wrapper` · `docs(m02): agrega README y plantilla de pull request`

### M03 — Arquitectura multimódulo
- **Objetivo:** convertir el proyecto en padre + `dockflow-core` + `dockflow-ui`, reubicar el original y establecer CI y pruebas de caracterización.
- **Responsable:** E1.
- **Dependencias:** M02.
- **Alcance:**
  1. `git mv` de los archivos originales a `dockflow-core/src/main/java/cr/ulatina/dockflow/...` (commit sólo de movimientos).
  2. Ajuste de declaraciones `package`/`import` y del pom (commit separado), con `@author` original preservado.
  3. pom padre (Java 21, JUnit 5, gestión de versiones), pom de `dockflow-core` sin JavaFX, pom de `dockflow-ui` con JavaFX 21 y `javafx-maven-plugin` (sólo infraestructura, sin clases de producción).
  4. Pruebas JUnit de **caracterización** del comportamiento original (CP-01..04 sobre el motor).
  5. Workflow de GitHub Actions: `./mvnw -B verify` en JDK 21.
- **Exclusiones:** cambios funcionales al motor o al servicio; vistas, FXML, CSS o controladores.
- **Criterios de aceptación:** `./mvnw -B verify` en verde desde clon limpio; `dockflow-core` no declara ni importa JavaFX; `git log --follow` sobre los archivos movidos alcanza `original-import`; secuencia verificada de comandos para la UI (`./mvnw -pl dockflow-core -am install` seguida de `./mvnw -pl dockflow-ui javafx:run` o la alternativa que se documente) registrada en el README.
- **Pruebas:** caracterización CP-01..04; verificación automática de ausencia de `javafx` en `dockflow-core`.
- **Entregables:** estructura multimódulo, CI, pruebas de caracterización.
- **Commits sugeridos:** `refactor(m03): reubica código original en dockflow-core (sólo movimientos)` · `refactor(m03): adapta paquetes a cr.ulatina.dockflow` · `build(m03): configura proyecto multimódulo y módulo dockflow-ui` · `test(m03): agrega pruebas de caracterización CP-01 a CP-04` · `ci(m03): agrega workflow de verificación Maven`

---

## FASE II — BACKEND

### M04 — Contrato de integración v1
- **Objetivo:** convertir el contrato preliminar en contrato v1 aprobado por ambos estudiantes y expresarlo en código compilable.
- **Responsable:** E1 redacta; **E2 aprueba**.
- **Dependencias:** M03.
- **Alcance:** resolución de DT-19, DT-20, DT-21, DT-29, DT-30; interfaces `PatioLogisticoService` y `SimuladorPatio`, DTO, `CodigoResultado`, `CampoVehiculo`, con JavaDoc; sin implementaciones ni stubs; `docs/CONTRATO_INTEGRACION.md` candidato v1.
- **Exclusiones:** lógica de servicio; UI.
- **Criterios de aceptación:** compila; pruebas de los DTO (copias defensivas, validación de constructores) en verde; aprobación escrita de E1 y E2 sobre HEAD final, integración y etiqueta `contrato-v1.0` autorizadas.
- **Pruebas:** inmutabilidad defensiva de DTO; constructores de DTO rechazan estados imposibles.
- **Entregables:** paquete `servicio` (interfaces) y `servicio.dto`; contrato v1.
- **Commits sugeridos:** `feat(m04): define interfaces y DTO del contrato de integración` · `test(m04): verifica inmutabilidad de DTO` · `docs(m04): publica contrato de integración v1`

### M05 — Consolidación algorítmica
- **Objetivo:** dejar el motor formalmente documentado, completo y probado.
- **Responsable:** E1.
- **Dependencias:** M04.
- **Alcance:** JavaDoc de invariantes I1–I6 y de la convención de `fin`; `buscarPorPlaca` O(n) que retorne índice físico; cálculo de `indiceUltimo` y `posicionLogica`; verificador de invariantes de visibilidad de paquete para pruebas; documentación de la decisión `null` en cola vacía.
- **Exclusiones:** servicio, DTO de estado, UI.
- **Criterios de aceptación:** pruebas del motor en verde: CP-01..04, vacía, capacidad 1, capacidades inválidas, nulo, múltiples vueltas con semilla fija y comprobación de invariantes tras cada operación, liberación de referencias, búsqueda existente/inexistente; ninguna colección prohibida en `estructura`.
- **Pruebas:** `ColaCircularVehiculosTest` y pruebas parametrizadas de múltiples vueltas.
- **Entregables:** motor consolidado.
- **Commits sugeridos:** `docs(m05): documenta invariantes del motor` · `feat(m05): agrega búsqueda por placa con posición` · `test(m05): cubre casos límite e invariantes del motor`

### M06 — Servicios y validaciones
- **Objetivo:** implementar `PatioLogisticoService` según el contrato v1.
- **Responsable:** E1.
- **Dependencias:** M05.
- **Alcance:** validador por campo con precedencia aprobada; registro, llamado, consulta, búsqueda, reinicio atómico, construcción de `EstadoPatio`; historial auxiliar documentado; reporte; todos los `CodigoResultado`; cargarDatosDemostracion y dataset fijo de15 filas en DatosDemostracion con DatosDemostracionTest (DT-40 resuelta en M04-HF01).
- **Exclusiones:** simulador, UI.
- **Criterios de aceptación:** cada operación y cada código cubiertos por pruebas; `registrarVehiculo(null)` → `DATOS_INVALIDOS`; reinicio inválido no altera el estado (verificado por comparación de snapshots); el estado retornado coincide con `obtenerEstado()`.
- **Pruebas:** `PatioLogisticoServiceTest`, `ValidadorVehiculoTest`, `HistorialAtencionesTest`, `DatosDemostracionTest`.
- **Entregables:** servicio completo.
- **Commits sugeridos:** `feat(m06): implementa validación de solicitudes` · `feat(m06): implementa servicio del patio logístico` · `test(m06): cubre códigos de resultado y precedencia`

### M07 — Simulación, consola y pruebas integrales
- **Objetivo:** completar el backend con simulación determinista y demostración de consola, consumiendo el dataset único de M06.
- **Responsable:** E1.
- **Dependencias:** M06.
- **Alcance:** `SimuladorPatio` con semilla; consumo de DatosDemostracion de M06 sin duplicarlo; `ConsolaDemo` (consola original adaptada, sin fallo por EOF); pruebas integrales de escenarios.
- **Exclusiones:** UI.
- **Criterios de aceptación:** simulación reproducible con la misma semilla; dataset validado por el propio validador; escenario de demostración completo ejecutable por consola; pruebas integrales en verde.
- **Pruebas:** `SimuladorPatioTest`, `EscenariosIntegralesTest` (incluye carga previa seguida de llegadas duplicadas).
- **Entregables:** backend funcionalmente completo.
- **Commits sugeridos:** `feat(m07): agrega simulador determinista` · `test(m07): agrega pruebas integrales de escenarios`

### M08 — Auditoría y traspaso del backend (BACKEND READY)
- **Objetivo:** auditar el backend y entregarlo formalmente a E2.
- **Responsable:** E1 entrega; **E2 acepta**; director aprueba.
- **Dependencias:** M07.
- **Alcance:** auditoría contra el contrato; notas de versión; limitaciones conocidas; verificación del arranque de `dockflow-ui` con la secuencia documentada.
- **Exclusiones:** UI de producción.
- **Criterios de aceptación (todos obligatorios):**
  1. `./mvnw -B verify` en verde desde clon limpio con JDK 21.
  2. Cero referencias a `javafx` en `dockflow-core` (verificado en CI).
  3. Todas las operaciones del contrato implementadas, con pruebas de cada `CodigoResultado`.
  4. CP-01..04 y casos límite del documento en verde, con invariantes verificadas tras cada operación.
  5. `ConsolaDemo` ejecuta la demostración completa sin interfaz.
  6. ≥ 12 registros de demostración válidos.
  7. JavaDoc completo de la API pública; contrato v1 coincide con el código.
  8. Ninguna colección prohibida como motor.
  9. Notas de versión con limitaciones conocidas.
  10. E2 conecta una vista mínima a `obtenerEstado()` y `registrarVehiculo()` en su rama y aprueba el PR de traspaso.
- **Pruebas:** ejecución completa de la suite; revisión de E2.
- **Entregables:** etiqueta `backend-v1.0`; `docs/planning/TRASPASO_BACKEND.md`.
- **Commit sugerido:** `docs(m08): registra auditoría y traspaso del backend`

---

## FASE III — INTERFAZ GRÁFICA (E2)

### M09 — Dashboard y formulario
- **Objetivo:** ventana principal con encabezado, indicadores, formulario validado y tabla de espera.
- **Responsable:** E2.
- **Dependencias:** M08.
- **Alcance:** aplicación JavaFX, encabezado con aviso de simulación, indicadores de ocupación, formulario con errores por campo, tabla en orden FIFO, botones Encolar / Llamar siguiente / Consultar frente.
- **Exclusiones:** cambios a `dockflow-core` (se solicitan por *issue*).
- **Criterios de aceptación:** RF-01, RF-02 y RF-03 operables desde la UI; cada operación refresca la vista con `Resultado.estado()`.
- **Pruebas:** checklist manual; pruebas de controladores opcionales.
- **Entregables:** shell de UI.
- **Commit sugerido:** `feat(m09): implementa dashboard y formulario de registro`

### M10 — Visualización de la cola circular
- **Objetivo:** panel del arreglo físico que haga visible la estructura.
- **Responsable:** E2.
- **Dependencias:** M09.
- **Alcance:** celdas con índice, FRENTE, FIN (siguiente inserción), último en espera, celdas libres, vista física/FIFO, búsqueda que resalta la celda.
- **Exclusiones:** cambios al motor.
- **Criterios de aceptación:** RF-04 cumplido; estado lleno (FRENTE = FIN sobre celda ocupada) representado sin ambigüedad.
- **Pruebas:** checklist manual con capacidades 1, 3 y máxima.
- **Entregables:** panel de estructura.
- **Commit sugerido:** `feat(m10): implementa visualización del arreglo circular`

### M11 — Simulación, historial y reporte
- **Objetivo:** demostrar la reutilización circular y cerrar RF-05 y RF-06.
- **Responsable:** E2.
- **Dependencias:** M10.
- **Alcance:** controles de simulación con `Timeline`; bitácora; historial; reporte; reinicio con confirmación; carga de datos de demostración.
- **Exclusiones:** lógica de simulación (pertenece al backend).
- **Criterios de aceptación:** RF-05 y RF-06 cumplidos; acciones destructivas confirmadas.
- **Pruebas:** checklist manual.
- **Entregables:** módulo de simulación y reporte.
- **Commit sugerido:** `feat(m11): implementa simulación, historial y reporte`

### M12 — Integración y aceptación visual
- **Objetivo:** validar la aplicación completa contra RF y §5 del documento.
- **Responsable:** E2 lidera; E1 corrige defectos del backend.
- **Dependencias:** M11.
- **Alcance:** checklist de aceptación; accesibilidad (contraste, teclado, texto además de color); estados vacíos y errores; correcciones.
- **Exclusiones:** nuevas funcionalidades.
- **Criterios de aceptación:** todos los RF y requisitos de interfaz en estado CUMPLE en `MATRIZ_TRAZABILIDAD.md`.
- **Pruebas:** validación manual registrada; suite automatizada en verde.
- **Entregables:** bitácora de aceptación.
- **Commit sugerido:** `test(m12): registra aceptación visual e integración`

---

## FASE IV — ENTREGA ACADÉMICA

### M13 — Documento técnico y evidencias
- **Objetivo:** producir los entregables documentales.
- **Responsable:** E1 (estructura, pseudocódigo, invariantes, complejidad, decisiones) y E2 (diseño de interfaz, capturas).
- **Dependencias:** M12.
- **Alcance:** documento de 3–5 páginas; matriz esperado/obtenido con resultados reales; capturas; reflexión sobre límites.
- **Exclusiones:** cambios funcionales.
- **Criterios de aceptación:** extensión 3–5 páginas; cada CP con resultado obtenido real; resolución documentada de "modelo de nodos" (DT-31).
- **Pruebas:** los resultados citados provienen de ejecuciones reales registradas.
- **Entregables:** `docs/tecnico/`, `docs/evidencias/`.
- **Commit sugerido:** `docs(m13): agrega documento técnico y evidencias`

### M14 — Auditoría final y optimización
- **Objetivo:** auditoría de cierre contra el documento oficial y la rúbrica.
- **Responsable:** E1 con revisión de E2.
- **Dependencias:** M13.
- **Alcance:** matriz de cumplimiento final; limpieza de código; corrección de hallazgos sin cambios de alcance.
- **Exclusiones:** funcionalidades nuevas.
- **Criterios de aceptación:** ningún hallazgo P0/P1 abierto; suite en verde.
- **Pruebas:** suite completa; revisión manual.
- **Entregables:** `docs/planning/AUDITORIA_FINAL.md`.
- **Commit sugerido:** `docs(m14): registra auditoría final`

### M15 — Defensa y empaquetado
- **Objetivo:** preparar la demostración y el ejecutable final.
- **Responsable:** ambos.
- **Dependencias:** M14.
- **Alcance:** guion de 5–8 minutos centrado en la estructura; empaquetado según DT-32; video o ensayo de demostración en vivo; etiqueta `v1.0`.
- **Exclusiones:** cambios funcionales.
- **Criterios de aceptación:** el ejecutable arranca en una máquina limpia con las instrucciones del README; guion ensayado dentro del tiempo.
- **Pruebas:** arranque en máquina limpia.
- **Entregables:** release `v1.0`, guion de defensa.
- **Commit sugerido:** `chore(m15): prepara empaquetado y release v1.0`

