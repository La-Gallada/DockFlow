# Pruebas de DockFlow

## Ejecución desde la raíz

JDK21 y wrapper; no Maven global. Windows:

```powershell
.\mvnw.cmd -B -ntp clean verify
.\mvnw.cmd -B -ntp -pl dockflow-core clean verify
.\mvnw.cmd -B -ntp -pl dockflow-core '-Dtest=SimuladorPatioTest,EscenariosIntegralesTest' test
.\mvnw.cmd -B -ntp -pl dockflow-core '-Dtest=PatioLogisticoServiceTest' test
.\mvnw.cmd -B -ntp -pl dockflow-core dependency:tree
java tools/VerificarFuentes.java --self-test
java tools/VerificarFuentes.java
```

Unix: sustituir `.\mvnw.cmd` por `./mvnw`; resto idéntico. Para el motor usar
`'-Dtest=ColaCircularVehiculosTest,ColaCircularLimitesTest,ColaCircularOraculoTest'`.
Para DTO usar `'-Dtest=EstadoPatioTest,ResultadoTest,TiposContractualesTest,PoliticaUnicodeTest'`.
Una selección parcial no demuestra que pasaron las429 pruebas completas.

`clean verify` compila, ejecuta JUnit y empaqueta. Informes en
`dockflow-core/target/surefire-reports/TEST-*.xml` y `.txt`, ignorados por Git.
Tests run=ejecuciones (incluye parámetros), Failures=aserciones fallidas,
Errors=errores de ejecución, Skipped=omisiones. Estado esperado actual429/0/0/0.
`BUILD SUCCESS` con `No tests to run` en UI vacía no es aceptación gráfica.
No agregar operaciones de un bucle al conteo JUnit.

## Evidencia versionada y externa

| Evidencia versionada | Cantidad y alcance |
|---|---|
| JUnit completo | 429 ejecuciones, pruebas de motor/DTO/servicio/dataset/consolas/simulador |
| Oráculo motor M05 | 18 escenarios ×10000 =180000 operaciones; capacidades1/2/3/8/21/64, semillas0/42/20261202 |
| Referencia simulador M07 | 20 escenarios ×300 =6000 intentos; capacidades1/3/8/20, semillas0/42/-1/MIN/MAX long |
| AUD-07 | Carga8 seguida de8 llegadas duplicadas, candidatos visibles y estado intacto |

El reporte M08-AUD01 suministrado por el director atribuye a Claude17 PASS externos,
60000 entradas Unicode,20000 pasos adicionales y sonda JavaFX temporal. No están
versionados, no son tests JUnit del proyecto y no se incorporan a sus conteos.
La sonda no es UI productiva ni aceptación de E2. El clon auditado reutilizó caché
Maven: no afirmar validación de descarga desde caché vacía.

## Controles y CI

Enforcer corre en verify y rechaza org.openjfx incluso transitivo en core. El árbol
debe mostrar sólo JUnit y sus dependencias test. AST examina las25 fuentes productivas;
autoprueba6 negativos/2 positivos fuera de producción. Detecta imports explícitos,
comodines y usos calificados; ignora comentarios/literales. Es control conservador,
complementado con revisión, no demostración absoluta de ausencia de cualquier motor
alternativo. Tests/herramientas no se confunden con código productivo.

GitHub Actions ejecuta AST/self-test, core y reactor en Windows/Linux para PR a main
y push a main. Verificar conclusión y HEAD, no sólo un badge antiguo. CI no ejecuta
una GUI de producción. No versionar target, logs con rutas personales, capturas
privadas, cachés ni resultados fabricados.

## CP-01..04: checklist manual de E2

Usar solicitudes válidas distintas A/B/C/D (por ejemplo QA-001..004) y capacidad3,
registro manual por el servicio. No usar el simulador para reintentar D automáticamente:
una llegada rechazada consume su candidato.

| Caso | Acción | Esperado visual/backend |
|---|---|---|
| CP-01 | Registrar A,B,C y luego D | COLA_LLENA en D; físico[A,B,C], FIFO[A,B,C], frente=fin=0, último2 |
| CP-02 | Atender A y registrar D | Físico[D,B,C], FIFO[B,C,D], frente=fin=1, último0; D lógico2/turno3 |
| CP-03 | Atender tres veces | B,C,D en ese orden; cantidad0, frente=fin=1, último=-1 |
| CP-04 | Volver a llenar/vaciar varias veces | Índices siempre0..2, referencias libres null, FIFO correcto, sin desplazamientos |

Además E2 debe probar: capacidad1 llena/vacía con etiquetas coincidentes; capacidad20;
consulta vacía; búsqueda ausente; inválido+duplicado+lleno; errores de varios campos;
cancelar reinicio; capacidad inválida; reingreso e historial; carga repetida/AUD-07;
15 llegadas y agotamiento; salidas posteriores; reinicios independientes; teclado,
foco, contraste, mensajes y actualización inmediata. Registrar commit, SO/JDK,
acción, esperado, obtenido, PASS/FAIL y captura pertinente sin datos personales.

## Aceptación y ejecución de consola

```powershell
java '-Dstdout.encoding=UTF-8' -cp dockflow-core/target/classes cr.ulatina.dockflow.consola.ConsolaDemo
```

La consola es finita y acepta stdin cerrado; sus impresiones no sustituyen aserciones.
La prueba mínima M08 requiere que E2 conecte obtenerEstado y registrarVehiculo en
su propia rama y emita confirmación real. Para M12 completar
[UI_REQUIREMENTS](UI_REQUIREMENTS.md). Backend PASS no implica gráfica PASS.

## Candidato gráfico M12

La sonda tools/ui/VerificarInterfaz.java conserva 183 comprobaciones anteriores
(la antigua expectativa de Configuración pendiente pasa a ruta real) y añade 114:
297 PASS, cero FAIL en Windows. Ejecutar el runner PowerShell con EvidenceDirectory
fuera del repositorio y JavaHome de JDK21. No confundir este conteo con 429 JUnit.

Incluye capacidad/semilla/velocidad compartidas, long extremos, cancelaciones,
reinicios independientes, pausa antes de diálogo, navegación repetida sin eventos,
24 combinaciones de vista/resolución, Tab/Shift+Tab con Robot, tablas extensas y
los siete iconos cargados. CP-01..04 se repiten en el mismo candidato.

JavaDoc API pública/protegida de core aprobado con -Xdoclint:all -Werror (M12; no incluía UI); el ensayo adicional
-private produjo 57 advertencias preexistentes. Registrar la visibilidad al repetirlo.
CI Windows/Linux no ejecuta ni certifica la GUI Linux. Detalle, matriz académica,
limitaciones y evidencias privadas en planning/ACEPTACION_GRAFICA_M12.md.

## M14-HF01 — precisión del alcance de verificación

La afirmación histórica de JavaDoc M12 se corrige a **core**: no incluía UI.
M14-AUD01 reprodujo dos avisos públicos de UI y ensayos adicionales -private de
57 avisos core y 100 UI. El alcance exigido es -protected -Xdoclint:all -Werror;
los miembros privados no se corrigen ni se confunden con una regresión funcional.
La corrección documenta constructor y main sin lógica nueva. Las corridas y sus
resultados actuales se registran en [AUDITORIA_FINAL](planning/AUDITORIA_FINAL.md).

La sonda conserva 297 comprobaciones, con preparación acotada y diagnóstico del
foco nativo; véase [guía gráfica](../tools/ui/README.md). Exportación utiliza una
inyección reflectiva de destino: no certifica el FileChooser nativo. Los resultados
históricos no se sustituyen por hashes nuevos ni se suman a JUnit.
