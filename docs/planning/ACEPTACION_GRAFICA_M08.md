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
