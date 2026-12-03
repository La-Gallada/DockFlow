# DockFlow | Evidencia de aceptación gráfica M08

Prueba técnica ejecutada el 2 de diciembre de 2026 en Windows (10.0.26300.0)
con Microsoft OpenJDK 21.0.13.1, Maven 3.10.2 vía Wrapper 3.3.4 y JavaFX 21.0.13.
Rama E2: `ui/m08-aceptacion-javafx`. El commit que introduce este informe
contiene la vista verificada.

## Referencias verificadas

- `main` local y remoto: `5af26f124de0430c1876bfb019fbd2e570c4e84b`, base
  del backend consumido y merge existente del [PR #8](https://github.com/La-Gallada/DockFlow/pull/8).
- HEAD remoto del PR #8: `e7200ee9a009db5aa519afbbf192cf9c1885133f`.
- Etiqueta anotada `contrato-v1.0`: `878602d21162f0d8c4bb8971b43355d8bbafcec2`.
  `backend-v1.0` ausente en el remoto al verificar.

## Verificación gráfica

La ventana usa una sesión de capacidad 8 y presenta el estado inicial de
`obtenerEstado()`. El botón entrega los cinco textos crudos a
`registrarVehiculo()` y pinta todos los indicadores desde `Resultado.estado()`
en el hilo JavaFX. La prueba automatizada temporal abrió la ventana real,
accionó el botón JavaFX y comprobó el texto de los controles.

| Acción | Esperado | Observado | Estado |
| --- | --- | --- | --- |
| Abrir la vista | Capacidad 8, espera 0, libres 8, atendidos 0, frente 0, fin 0 | Los seis indicadores coincidieron | PASS |
| Registrar con el formulario vacío | `DATOS_INVALIDOS` e indicadores iniciales | Código esperado e indicadores intactos | PASS |
| Registrar ` ui-001 `, Carga Ejemplo, Café, 08:05, `m-01` | `OK`, espera 1, libres 7, fin 1 | `OK · Vehículo registrado.`; capacidad 8, espera 1, libres 7, atendidos 0, frente 0, fin 1; campo placa limpio | PASS |
| Volver a enviar el mismo registro | `PLACA_DUPLICADA`, indicadores y entrada conservados | Código esperado, los seis indicadores intactos y texto crudo de placa conservado | PASS |

Capturas de la escena JavaFX con datos ficticios, generadas en
`dockflow-ui/target/m08-evidencias/` y excluidas del repositorio.

| Captura | SHA-256 |
| --- | --- |
| `01-inicio.png` | `80d188fa730e37777abeb36ded71db7b1e6480cf6a7ea132d0631214fbbf6f52` |
| `02-registro.png` | `9bb7212428b0a396445c45ee404c387896ea1cb79718033c2cb9227a3d941ed4` |
| `03-duplicado.png` | `1d186d8616d57faa83250933e717b213c6cf42bed18cc74431088f49edcc5339` |

## Comandos desde la raíz

| Comando | Resultado local |
| --- | --- |
| `java tools/VerificarFuentes.java --self-test` | PASS, 6 negativos y 2 positivos |
| `java tools/VerificarFuentes.java` | PASS, 25 fuentes core |
| `mvnw.cmd -B -ntp -pl dockflow-core clean verify` | PASS, 429 pruebas; 0 fallos, errores u omisiones; Enforcer PASS |
| `mvnw.cmd -B -ntp clean verify` | PASS, reactor completo; 429 pruebas; 0 fallos, errores u omisiones |
| `mvnw.cmd -B -ntp -pl dockflow-core -am install` | PASS |
| `mvnw.cmd -B -ntp -pl dockflow-ui javafx:run` | PASS, se observó la ventana «DockFlow \| Aceptación M08» y Maven terminó con código 0 al cerrarla |

CP-01 a CP-04 gráficos y la aceptación completa de UI quedaron **NOT RUN**.
La vista de M08 sólo expone lectura de estado y registro con capacidad 8.
Las operaciones de la prueba gráfica se contabilizan aparte de JUnit.
La confirmación personal de E2 y la decisión de cierre del director siguen pendientes.


## Continuación Astra · M08-UI-HF01 · 2026-12-02

### Separación de evidencias y autoría

Las secciones anteriores son la evidencia histórica de la implementación mínima
de Val; sus resultados y limitaciones corresponden a aquel momento. La versión
gráfica posterior de Val agrega cuatro pestañas y operaciones; base preservada
`cb844885df35c2325fc5d39f46677c07a0cf4e3d`. UI-AUD01 de Claude Opus es una
auditoría externa suministrada por el director: no se publica su documento privado
ni se atribuyen sus pruebas a Astra. El director aprobó PREMIUM-00 y autorizó HF01.

Git inicial limpio en `backend/m08-traspaso-backend` (`e7200ee9`). Se verificaron
ramas locales/remotas y se creó `ui/astra-finalizacion` desde la rama de Val;
main remoto confirmado `5af26f124de0430c1876bfb019fbd2e570c4e84b`.
Los cuatro commits gráficos originales permanecen en la historia.

### Código y entorno comprobados

Código productivo HF01: `2176881` (incluye UI-01 en `048ad2f`).
Windows, Oracle Java21.0.12.1+1-LTS-4, Maven3.10.2 mediante Wrapper3.3.4,
JavaFX21.0.13. Dependencias Maven reutilizadas de caché; no se afirma descarga limpia.

| Archivo productivo | SHA-256 probado |
|---|---|
| `dockflow-ui/src/main/java/cr/ulatina/dockflow/ui/DockFlowApplication.java` | `c8eb7f68dd1859bebefcf38841c4cf04a401c19d9dfcaf8abb1d8dc3735e95af` |
| `dockflow-ui/src/main/resources/dockflow.css` | `cec76df0ab9826fce9397168123abebd5f426c580cb8f1e1c729a742b5e86f58` |

### Cambios posteriores de Astra

UI-01: invalidación de resultado y resaltado tras registro, atención, carga,
pasos exitosos y reinicio confirmado. Rechazo o cancelación preservan búsqueda,
incluso si el simulador consumió un candidato. La consulta no vacía el formulario.
UI-02: mensaje global fijo fuera del ScrollPane/TabPane, con contexto, código,
mensaje y éxito/rechazo. Errores de campo permanecen junto al control.
Ajustes locales: texto envolvente, foco explícito, terracota más oscuro para
acción, verde profundo en mensajes, retiro de letter-spacing no soportado,
foco inicial en raíz y apilado del resumen/formulario al reducir el ancho.

### Nuevas pruebas reproducibles

Sonda propia `tools/ui/VerificarInterfaz.java`, ejecutor `verificar_interfaz.ps1`.
Acciona controles JavaFX reales en el hilo FX; no llama al motor directamente.
La misma sonda sobre Val registró9 PASS/26 FAIL: búsqueda obsoleta, estado
no global, desplazamiento inicial y foco. Sobre HF01: **35 PASS/0 FAIL**.
Estos conteos son independientes de JUnit.

| Grupo | Observado |
|---|---|
| Buscar/atender/reutilizar índice0/buscar otra vez | Resaltado desaparece; nueva búsqueda corresponde al ocupante real |
| Registro/carga/llegada/salida exitosos | Resultado previo invalidado |
| Duplicado/lleno/carga rechazada/candidato duplicado | Patio y búsqueda preservados; entrada duplicada preservada |
| Cancelación y confirmación de reinicio | Cancelar conserva; confirmar vacía e invalida |
| Atención vacía desde Arreglo | COLA_VACIA visible en zona global |
| Carga desde Simulación | OK y cantidad real incorporada visibles |
| Ausencia y formulario vacío | NO_ENCONTRADO sin borde; cinco errores locales |
|4 pestañas×4 tamaños | Estado global dentro de la escena y fuera del desplazamiento en16 casos |
| Inicio/foco | Scroll inicial0; foco de botón visible; acceso por Tab observado en ejecución Maven |

| Regresión | Resultado nuevo |
|---|---|
| Core independiente `clean verify` | PASS429/0/0/0; Enforcer PASS |
| Reactor `clean verify` | PASS429/0/0/0; Enforcer PASS |
| Control AST | PASS25 fuentes productivas |
| Autoprueba AST | PASS6 negativos/2 positivos |
| Instalar core y ejecutar `javafx:run` | Ventana real observada; cierre normal Alt+F4; Maven BUILD SUCCESS, salida0 |
| Logs de ejecución JavaFX | Sin advertencias CSS ni errores observados |
| Integridad | Diff vacío de core, contrato y POM respecto a Val; etiquetas originales conservadas |

El código sigue creando una sola pareja servicio/simulador en start y operando
en manejadores del hilo JavaFX. No se alteran dependencias ni pruebas existentes.

### Capturas nuevas

24 PNG de escena generados por la ejecución final, fuera del repositorio.
Las medidas solicitadas son de ventana (decoraciones incluidas), por eso el
PNG puede medir menos. Todas contienen sólo datos ficticios de prueba. No son
mockups. El ejecutor permite regenerarlas; hashes de esta ejecución:

| Captura | Escena px | SHA-256 |
|---|---|---|
| `01-inicio.png` | 1120×720 | `cf2b3ddc1eb7294751b7ab9fc91de9bbcfa152ad8216a8e833cfd08e8d6c7c05` |
| `02-busqueda.png` | 1120×720 | `e013f9e38e97e7dc77482c889843ec541be0e05a70a295f69b84aee0f477f52d` |
| `03-atendido-sin-resaltado.png` | 1120×720 | `31d5fe2c5f4294be1a53fba99571e6afb09016eec68f032294e15c5b3739b092` |
| `04-duplicado-conserva-busqueda.png` | 1120×720 | `9077e9cc1608fbdaade544aa54e2c89a5a976f3f0e89048160ac8cbcbdca7710` |
| `05-carga-global.png` | 1120×720 | `742df5e9f4019cf4e345f321e66fb1688f4f3a308088656fe5901594b7cb11bf` |
| `06-cola-vacia-global.png` | 1120×720 | `1dac91e0ec1f6a6ef92707ddeec3a1016e9eda44f4e53bdbfcb19f0a6dd7af71` |
| `07-validacion.png` | 1120×720 | `48bcbf0c4803e4fcea506cc7bb35863707a348143e09ae5efee511c860175651` |
| `08-foco.png` | 1904×1041 | `fea501e1fdede87f0831d925f58d9e54a42d8396c0a1a5bcd0ef0ab8412ec102` |
| `size-1120-tab-0.png` | 1104×681 | `10ebc1d912a804cdf58caa670b350335cebee3997ca34074b5945e8a1202b9af` |
| `size-1120-tab-1.png` | 1104×681 | `1992a99f68928ed7dae7e359588766fc5ff5e65376fe43de7bd2ed9516658e46` |
| `size-1120-tab-2.png` | 1104×681 | `1528474d60176a7e2d4b6cdac18cea4766d8467e029344dddb2743507b69b730` |
| `size-1120-tab-3.png` | 1104×681 | `6a375dedfcc557bc6ade6fca55e9088770aeb842d7bd02002ca77dfa8cb5e938` |
| `size-1366-tab-0.png` | 1350×729 | `c8f1dc190f5a6cba004b2d8d3e51431770247e2ff835f087866a8da37d46dab2` |
| `size-1366-tab-1.png` | 1350×729 | `91f44286027698b3416f76bfd5d9316a68afa6b95f673c27f2a6428d7255773b` |
| `size-1366-tab-2.png` | 1350×729 | `77c8d59698ffacac9e8f5ae3897f190f0042c19a59ffec667db1cb5d9b6f60a8` |
| `size-1366-tab-3.png` | 1350×729 | `da793318c548924a1ab7c56da59a872ac2c15614fd5a44fddcbd7f95137716e3` |
| `size-1920-tab-0.png` | 1904×1041 | `190cfa6bce7b7d1e255737c27ff8fef32a60b6010abb610aa20b12f03ea1dd3a` |
| `size-1920-tab-1.png` | 1904×1041 | `93558ec47859ab867afb08f8f1eaa2ad81d3a02f9a43cc46f759e11aa4750b34` |
| `size-1920-tab-2.png` | 1904×1041 | `25fdc5bf2bb1853d4a6b4b380d5de27e7d53c3a2618b3c88f03bd32218f237f1` |
| `size-1920-tab-3.png` | 1904×1041 | `8704c40299b2aea5b69d4111f9838f60855b3bf02d3c265692ffa7fd0581da01` |
| `size-900-tab-0.png` | 884×581 | `26751345b3247861999bd1448d8a834884b703f85927ff5d5b5aa224599a2f89` |
| `size-900-tab-1.png` | 884×581 | `b191dd6ad855ebf4ce0d3e55a6faf5f654418b3ac1a1785beb145b24fe9a963c` |
| `size-900-tab-2.png` | 884×581 | `2e2a502de6f188b7566d80e134eb527cce72f5090bcc04db7ef24ef760be54d4` |
| `size-900-tab-3.png` | 884×581 | `5b798686170656548a61eb98531631513324cd158fe12b8f29fb35e441928f63` |

### UI-03, integración y pendientes

La evidencia técnica se actualiza aquí; la rama se publica para PR hacia main y
CI Windows/Linux. La conclusión de CI debe comprobarse en el PR para su HEAD
final: este documento no anticipa PASS remoto ni autorización de merge.

**Aceptación personal de E2: pendiente. Aceptación/cierre M08 del director:
pendiente.** La asunción del desarrollo por el director no sustituye E2.
CP-01..04 gráficos en capacidad3: NOT RUN, pues capacidad configurable está
fuera de HF01. Tampoco se implementan círculo premium, Timeline, reinicios
independientes, historial estructurado ni nuevas pantallas. Contraste global,
lector de pantalla, pruebas completas de teclado, DPI y GUI Linux pendientes.
UI-04 y la revisión completa UI-05/UI-06 continúan según roadmap. El reinicio
actual conserva la semántica original de sesión: patio más semilla42.

Los grandes espacios y tablas de Val permanecen hasta sus fases premium.
Las capturas acreditan correcciones localizadas, no fidelidad final a los mockups.
No se fusiona, no se crean tags, no se inicia M09. Veredicto técnico HF01:
**READY WITH CONDITIONS**, sujeto a CI del HEAD publicado y revisión humana.
