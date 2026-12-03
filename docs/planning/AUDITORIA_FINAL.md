# Auditoría final y correcciones M14-HF01

Fecha: 2026-12-03. Veredicto de esta intervención: **READY FOR M15 WITH CONDITIONS**.
No inicia M15, no certifica la entrega académica ni cierra M08. Las condiciones
académicas y humanas descritas abajo permanecen abiertas.

## Base y alcance

Árbol inicial limpio en docs/m13-entrega-academica, HEAD
530ac9b12feccf065ab8ee1a9ad139c3cc3a1c99; origin coincidía tras fetch. Main:
46fd63064e2fd6a9267f5d227778b7778d11d57b. PR #15 abierto al iniciar.
La rama fix/m14-auditoria-final parte del HEAD documental auditado, sin merges.

Candidato de código y sonda verificado localmente:
**5219923e265e9cdc42b4d146771b8add86911b46**. Los commits documentales posteriores
no cambian ese código. La CI del HEAD publicado se registra en el PR de corrección.
PR #15 conserva su alcance y HEAD; el PR de corrección debe tratarse como dependiente
mientras M13 siga abierto. El workflow existente sólo ejecuta PR hacia main.

Fuentes: informe completo M14-AUD01 suministrado por el director, sus registros
privados, enunciado académico DOCX, brief M14, documento/matriz M13, evidencia M12,
TESTING, riesgos, guía y sonda JavaFX. No se incorpora el informe privado ni sus
rutas locales. Se preservan los hashes históricos de las evidencias M12.

## Resultado independiente anterior, atribuido a Claude Opus

**FINAL AUDIT APPROVED WITH CONDITIONS**, sobre 530ac9b y main 46fd630.

| Categoría | Resultado reportado y contraste de registros |
|---|---|
| JUnit | 429/0/0/0 |
| Sonda versionada | Primera 294/297; segunda 297/297; registros originales consultados |
| Arnés independiente | 18/18 final reportado; archivo inicial conserva 17 PASS / 1 FAIL y la repetición N registra PASS por separado |
| Oráculo gráfico | 1 800 operaciones, cero discrepancias reportadas |
| Historial con reingresos | 1 510 atenciones reportadas |
| Severidades | Cero P0, cero P1 funcionales; un P1 documental |
| Estimación de rúbrica | 86/100 conservador, histórico, no calificación oficial; no se recalcula |

Claude declaró NOT VERIFIED el DOCX del profesor, DOCX/PDF académico, ZIP M12/M13
y mockups V07, que no estaban disponibles en su contexto. La verificación local
posterior de documentos no se atribuye a Claude. Los conteos no se suman como
pruebas únicas equivalentes.

## Resolución individual de hallazgos

| ID | Resolución M14-HF01 | Estado |
|---|---|---|
| M14-01, P1 documental | Tres integrantes confirmados, ordenados por apellido; publicación expresamente autorizada en CREDITOS y Acerca. DOCX/PDF nominales privados regenerados, cinco páginas reales. Docente, grupo, periodo y atribución nominal detallada pendientes | Parcialmente abierto |
| M14-02, P2 | Reproducidos los dos avisos UI: constructor implícito y main. Constructor público explícito vacío y ambos comentarios JavaDoc. Core/UI pasan -protected -Xdoclint:all -Werror | Corregido |
| M14-03, P2 | Ventana activada, campo disponible, dos pulsos y evento real de foco tras clic Robot. Dos preparaciones máximo, diagnóstico; Tab/Shift+Tab una sola vez sin requestFocus del destino | Corregido localmente: tres corridas 297/297 |
| M14-04, P3 | Padding vertical del estado focused de 12 a 8 px, compensando border-insets de 4 px. Foco punteado, selección, textura, iconos y navegación conservados | Corregido; cuatro tamaños inspeccionados |
| M14-05, P3 | Dígitos Unicode aceptados conforme al comportamiento vigente; no se cambian conversiones ni validaciones | Observación aceptada |
| M14-06, P3 | Guía actualizada: 297 comprobaciones, cobertura real, Robot, preparación de entorno y reflexión para destino de exportación | Corregido |
| M14-07, P3 | Capacidad >8 mantiene círculo compacto; vista física, tooltip y selección muestran banderas completas. Explicarlo durante la defensa | Observación aceptada |
| M14-08, P3 | contienePlaca heredado usa locale del sistema y no participa del flujo contractual; sin cambios en el motor | Observación aceptada |

### Equivalencia y JavaDoc

JDK 21.0.12.1. Antes: JavaDoc UI salida 1, dos avisos. Después: core y UI salida 0,
cero avisos con -protected -Xdoclint:all -Werror. DockFlowApplication anterior y
corregida, compiladas con -g:none, producen la misma clase SHA-256:
`b52adc06cc6515282d044c51fa6d1309ca4b896b11071c618ef03790576a7c8e`.
El constructor no añade lógica ni altera inicializadores, API o ciclo de vida.

Se corrigen las afirmaciones históricas: el PASS de M12 era sólo de core. Los
ensayos adicionales -private (57 avisos core; 100 UI reportados por Claude) no se
presentan como API pública/protegida ni se corrigen fuera del alcance autorizado.

### Foco y recorte: evidencia concreta

Antes, a 900×620, el botón enfocado medía 48 px y sus insets verticales 17+17 px:
JavaFX aplicaba al texto de 18 px un clip de 14 px, cortando los descendentes.
Después los insets son 13+13 px y el texto no tiene clip. El arnés privado de
inspección confirmó clip=null en 900×620, 1120×720, 1366×768 y 1920×1080; las
cuatro parejas de capturas antes/después se conservaron fuera de Git.

La preparación nativa conserva las tres aserciones originales. Registra intento,
ventana activa, disponibilidad del campo y propietario de foco. No repite la
navegación con Tab/Shift+Tab, no elimina condiciones y no considera una demora
de captura como prueba de entrega del foco. No garantiza estabilidad en cualquier
escritorio bloqueado, DPI o entorno remoto.

## Resultados locales de M14-HF01

| Verificación | Resultado |
|---|---|
| Corrida previa sin cambios | 297 PASS / 0 FAIL; no sustituye los fallos históricos de Claude |
| Core independiente clean verify | 429 pruebas, cero fallos, errores y omitidas; BUILD SUCCESS |
| Reactor clean verify | Las mismas 429, cero fallos, errores y omitidas; BUILD SUCCESS |
| Verify adicional tras créditos finales | 429/0/0/0, BUILD SUCCESS |
| Enforcer | Aprobado en core y reactor |
| AST | 25 fuentes productivas, cero hallazgos |
| Autopruebas AST | Seis negativos detectados y dos positivos aceptados |
| JavaDoc core / UI | Ambas aprobadas, visibilidad pública/protegida |
| ConsolaDemo | Salida 0, sin excepciones |
| Corrida gráfica 1 | 297 PASS / 0 FAIL; foco recibido en intento 1 |
| Corrida gráfica 2 | 297 PASS / 0 FAIL; foco recibido en intento 1 |
| Corrida gráfica 3 | 297 PASS / 0 FAIL; foco recibido en intento 1 |
| CP-01 a CP-04 | Aprobados dentro de cada corrida; incluida reutilización física y cinco vueltas |
| Seis pantallas × cuatro tamaños | 24 combinaciones aprobadas en cada corrida, con capturas reales |
| Cierre del Timeline | Comprobación de cierre activo conservada y aprobada en las tres corridas |
| javafx:run | Arranque real observado; créditos nominales inspeccionados en diálogo nativo |

No se añadieron aserciones al conteo: se amplió la condición existente de Acerca
para comprobar los tres nombres ordenados. Las tres salidas resultados.txt tienen
el mismo SHA-256, porque sus condiciones y diagnóstico coinciden:
`9dbbf2f7e11a1fe6b42e8065fe4bbdf07af926b42a843aaf1164a5c1023621ef`.
Cada directorio conserva build.log, run.log y capturas propias independientes.
La igualdad del resultado textual no significa que se reutilizaran ejecuciones.

## Documentación y privacidad

El documento técnico nominal privado abre en Word y exporta a PDF de **cinco
páginas**, verificadas con Word, pypdf y render Poppler de todas las páginas.
La primera revisión produjo seis páginas; se compactó el párrafo de resultados,
sin reducir la letra, y se volvió a exportar y revisar. Tablas completas,
diagramas proporcionados y fórmulas/pseudocódigo preservados. El Markdown privado
sólo difiere del público en la identificación nominal de los estudiantes.

Los campos [completar] de docente, grupo y periodo permanecen visibles porque no
hay datos confirmados: M14-01 no satisface todavía el criterio de documento sin
marcadores. No se rellena con nombres o periodos inferidos. Nombres públicos
limitados al alcance autorizado; documento nominal y paquete de capturas privados.
Se preserva la autoría gráfica original de Val sin atribuirle la continuación E1.
Las referencias históricas E1/E2 y la cita «ambos estudiantes» de M04 no se reescriben
como si el equipo actual tuviera dos personas; CREDITOS explica la diferencia.

## Integridad, evidencias y límites

Diff vacío desde M08 5af26f1 para core, contrato, POM padre/UI, wrapper, CI y control
AST. Rama original Val cb844885 intacta; etiquetas original-import y contrato-v1.0
sin cambios. No se crean backend-v1.0 ni v1.0. Ningún recurso gráfico fue generado
o modificado; el único cambio visual productivo es el padding del foco.

El paquete privado M14-HF01 contiene corridas, ocho capturas del sidebar, créditos
nativos, documentos finales y manifiesto SHA-256. Se conserva la evidencia M12
sin sustituir sus hashes. Las hojas de contacto sirven para revisión, no reemplazan
los PNG originales de cada escenario. No se publica el ZIP ni el informe de Claude.

La sonda prepara la exportación mediante reflexión sobre seleccionarArchivo;
prueba la acción y bytes UTF-8, cancelación, error y confirmación de reemplazo.
No demuestra selección nativa de FileChooser. Esta intervención no certifica
FileChooser nativo, WCAG completo, lectores de pantalla, DPI alternativos ni GUI
Linux. CI Windows/Linux se informa separadamente del escritorio Windows local.

## Intervención humana pendiente y preparación para M15

- Estudiantes: docente, grupo, periodo y distribución real de contribuciones.
- Val y dirección: aceptación personal, cierre formal M08 y revisión visual pendiente.
- Docente: R-12 (historial auxiliar), R-13 (modelo de celdas) y admisión de complementos.
- Dirección: DT-33 y consentimientos de datos/atribuciones adicionales al permiso nominal recibido.

El producto tiene las correcciones técnicas de alcance implementadas y verificadas.
La preparación sigue condicionada por esos asuntos; no se simulan aprobaciones.
M15 requiere autorización posterior. No hay empaquetado, defensa, release ni merge
realizados por esta intervención.


## Actualización académica confirmada durante M15-A

El director suministró universidad, carrera, curso, profesor, periodo y nombre del
proyecto. Se incorporan al documento técnico, créditos, Acerca y entrega privada.
M14-01: datos académicos completados; el grupo se omite al no ser requisito explícito
del enunciado. Se eliminan los marcadores correspondientes del documento vigente.
La atribución individual detallada y las aceptaciones humanas/docentes siguen
pendientes: esta actualización no confirma responsabilidades ni aprobaciones.
Los resultados de paginación nuevos se registran en la evidencia M15-A; el texto
anterior conserva el estado histórico de M14-HF01.
