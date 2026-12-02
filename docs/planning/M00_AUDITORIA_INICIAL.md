# M00 — Auditoría técnica y académica inicial

| Campo | Valor |
|---|---|
| Proyecto | DockFlow — Proyecto práctico 03: Control de muelles de carga en un centro de distribución |
| Curso | Estructuras de Datos — Universidad Latina de Costa Rica |
| Estructura principal | Cola circular estática implementada manualmente |
| Fecha de auditoría | 2026-12-02 |
| Fases consolidadas | M00-A (auditoría), M00-A §17 (división del trabajo), M00-C (consolidación) |
| Estado | Cerrada; pendiente de aprobación humana de las decisiones abiertas |

> Este documento consolida la auditoría inicial. Los resultados de ejecución citados provienen de un
> **arnés temporal de auditoría ejecutado fuera del repositorio**; no forman parte del proyecto ni constituyen
> evidencia académica. Las pruebas oficiales se construirán dentro del repositorio a partir de M03.

---

## 1. Resumen ejecutivo

- El motor `ColaCircularVehiculos` del código original es **correcto**: arreglo fijo, índices modulares, contador, sin desplazamiento de elementos y con liberación de referencias. Superó CP-01 a CP-04 y 35 000 operaciones aleatorias con verificación de invariantes en cada paso.
- El proyecto **no es entregable** en su estado actual: no existe interfaz gráfica (obligatoria), no hay pruebas automatizadas, faltan el documento técnico y las evidencias, y solo hay 2 de los 12 registros de demostración exigidos.
- **Bloqueante de build:** `pom.xml` declara `maven.compiler.release=25`; el JDK disponible es 21 y el documento exige Java 17+. Maven no está instalado globalmente.
- Estimación técnica conservadora según la rúbrica: **≈ 46/100** (no es una calificación oficial del docente).
- Veredicto M00: **READY WITH CONDITIONS** para iniciar la implementación (ver §12).

## 2. Alcance y limitaciones

- Fuentes auditadas:
  - `03_Cola_Circular_Centro_Distribucion.docx` (fuente de verdad académica). SHA-256 `cb1f659649846094992c68bee760d44c5aee47476856c5814057d67dc0c36967`.
  - `CentroDistribucionColaCircular.zip` (implementación original). SHA-256 `8bfd2a7b5b631109413d176823e5bac08d46ddf50bebf9ddc5ca805c459a7971`, 27 134 bytes, 30 entradas.
- Ambos archivos se extrajeron en un directorio temporal fuera del repositorio. **No se modificaron** el ZIP, el DOCX ni el código original.
- Entorno: Windows 11 Home 10.0.26300; Java/Javac 21.0.12.1 LTS; Maven **no instalado** (`mvn: command not found`); Git con `core.autocrlf=true`.
- El texto del DOCX se extrajo del XML; las tablas perdieron formato, pero el contenido textual está completo.

## 3. Inventario del proyecto original

```
CentroDistribucionColaCircular/
├── pom.xml                                  Maven, sin dependencias, release 25, groupId "alejandro"
├── src/main/java/alejandro/centrodistribucioncolacircular/
│   ├── Vehiculo.java                        modelo inmutable con validación de campos vacíos
│   ├── ColaCircularVehiculos.java           motor: cola circular estática
│   ├── GestorPatioLogistico.java            servicio: rechazo por cola llena/duplicado, historial, reporte, reinicio
│   ├── CentroDistribucionColaCircular.java  main: menú de consola (Scanner)
│   └── PruebaConsola.java                   main secundario: CP-01..04 impresos, sin aserciones
└── target/                                  ARTEFACTOS GENERADOS — NO VERSIONAR
    ├── classes/**/*.class                   bytecode major 69 (Java 25)
    └── maven-status/.../inputFiles.lst      contiene rutas absolutas personales del equipo del autor
```

Huellas SHA-256 de los archivos a importar en M01:

| Archivo (relativo a `CentroDistribucionColaCircular/`) | Bytes | Líneas | SHA-256 |
|---|---|---|---|
| `pom.xml` | 736 | 12 | `16a395f26252288c39c52db5247931d9164652ae6467fd5460ad6ef90f674610` |
| `src/main/java/alejandro/centrodistribucioncolacircular/CentroDistribucionColaCircular.java` | 7485 | 161 | `cf60efccecefff8b233173af070d3fd65548486495a2f32c78bd7ccfd8e83b3d` |
| `src/main/java/alejandro/centrodistribucioncolacircular/ColaCircularVehiculos.java` | 3917 | 150 | `822c3df5c55dcd496cc419322d24e0bcc0f5c26359b1e7873f74dc7814d498e2` |
| `src/main/java/alejandro/centrodistribucioncolacircular/GestorPatioLogistico.java` | 3100 | 87 | `6f2dc2434b8c30396818b99d777044de9f7c9b422662a72af29972e325063e2f` |
| `src/main/java/alejandro/centrodistribucioncolacircular/PruebaConsola.java` | 2696 | 54 | `ee44e8e293052040b37b5bbf164948b22de2084b4e91e75682c54ebb46120e7e` |
| `src/main/java/alejandro/centrodistribucioncolacircular/Vehiculo.java` | 2245 | 71 | `4b7c2d786128771147faaf747108174b94e02a47c7650230d5c3b699f9b75276` |

Observaciones de formato: los archivos usan finales de línea CRLF (con algunas líneas iniciales LF en `CentroDistribucionColaCircular.java`) y no tienen BOM. No contienen rutas personales ni correos. La única fuga de rutas personales está en `target/`, que se excluye.

| Componente | Dictamen |
|---|---|
| `Vehiculo` | Conservar como modelo inmutable. Las validaciones de formato se añadirán en la capa de servicio, no reescribiendo el modelo. |
| `ColaCircularVehiculos` | Conservar. Añadir búsqueda que retorne posición y documentar invariantes. |
| `GestorPatioLogistico` | Conservar como base del servicio, con ajustes: manejo de `null`, códigos de resultado, precedencia de validaciones. |
| `CentroDistribucionColaCircular` | Conservar como demostración de consola del backend. |
| `PruebaConsola` | Conservar como referencia histórica; sustituir funcionalmente por pruebas JUnit 5. |
| `pom.xml` | Importar intacto en M01; corregir release en M03. |
| `target/` | Excluir. |

## 4. Requisitos académicos (resumen; detalle en `MATRIZ_TRAZABILIDAD.md`)

- Tecnología exigida: Java 17+, JavaFX o Swing, implementación manual, **interfaz gráfica obligatoria**.
- RF-01 registrar vehículo (placa ficticia, transportista, mercancía, hora de llegada, muelle solicitado).
- RF-02 encolar en arreglo circular de capacidad N; rechazar cuando esté lleno.
- RF-03 llamar siguiente vehículo y liberar espacio; mantener FIFO.
- RF-04 mostrar visualmente frente, fin, ocupación y posiciones libres.
- RF-05 simular llegadas y salidas para demostrar reutilización circular.
- RF-06 reiniciar con confirmación y generar reporte de atendidos.
- Algoritmo: arreglo fijo de `Vehiculo`, índices `frente` y `fin`, contador `cantidad`; operaciones `encolar`, `desencolar`, `consultarFrente`, `estaLlena`, `estaVacia`; índices modulares; sin desplazamiento. Prohibido usar `Stack`, `Queue`, `PriorityQueue`, `ArrayDeque`, `LinkedList`, `ArrayList`, `TreeMap`, `TreeSet` o equivalentes como motor.
- Interfaz: encabezado, indicadores, formulario validado, tabla, búsqueda, controles, panel de estructura, estados con etiquetas, mensajes claros, confirmación antes de acciones destructivas, actualización inmediata.
- Datos: ≥ 12 registros ficticios, códigos únicos, estados diversos, casos límite, sin datos personales reales. Demostración de 5–8 minutos centrada en la estructura.
- Pruebas: CP-01 a CP-04, estructura vacía, elemento inexistente, claves duplicadas, coherencia de contadores y referencias.
- Entregables: proyecto organizado por modelo/estructura/servicio/interfaz; documento técnico de 3–5 páginas (modelo de nodos, pseudocódigo, invariantes, complejidad, decisiones); capturas, evidencias y matriz esperado/obtenido; video o demostración en vivo con reflexión sobre límites.
- Rúbrica: estructura e invariantes 30, operaciones y casos límite 25, interfaz y UX 15, pruebas y evidencias 15, arquitectura y documentación 10, demostración y complejidad 5.
- Consideración profesional: no afirmar control de equipos físicos, accesos o seguridad real.

## 5. Auditoría algorítmica

### 5.1 Convención del índice `fin`

`fin` es la **siguiente posición de inserción** (`ColaCircularVehiculos.java:63-64`), no el último elemento insertado.

- Cola vacía: `frente == fin`, la posición `fin` está libre.
- Cola llena: `frente == fin`, **y esa posición está ocupada** por el vehículo del frente. La siguiente inserción sería rechazada.
- La ambigüedad `frente == fin` se resuelve exclusivamente con `cantidad`.
- El último vehículo en espera ocupa `(fin − 1 + capacidad) % capacidad` cuando `cantidad > 0`.

### 5.2 Invariantes reales

| ID | Invariante |
|---|---|
| I1 | `0 ≤ cantidad ≤ capacidad` |
| I2 | `0 ≤ frente < capacidad` y `0 ≤ fin < capacidad` |
| I3 | `fin == (frente + cantidad) % capacidad` |
| I4 | `arreglo[(frente + i) % capacidad] != null` para todo `0 ≤ i < cantidad`; todas las demás posiciones son `null` |
| I5 | `arreglo` es `final`, `arreglo.length == capacidad`; nunca se reasigna ni redimensiona |
| I6 | El orden FIFO lógico es `frente, frente+1, …, frente+cantidad−1` (mod `capacidad`) |

### 5.3 Verificación

| Aspecto | Evidencia | Resultado |
|---|---|---|
| Arreglo fijo | `:7`, `:18` | Cumple |
| Capacidad configurable e inválida | `:13-16` lanza `IllegalArgumentException` si `≤ 0` | Cumple |
| Índices modulares | `:64`, `:79` | Cumple |
| Sin desplazamiento | encolar/desencolar sin bucles | Cumple |
| Cola llena | `encolar` retorna `false` (`:60`) | Cumple |
| Cola vacía | `desencolar` y `consultarFrente` retornan `null` | Cumple; decisión a documentar |
| Liberación de referencias | `arreglo[frente] = null` (`:78`) | Cumple |
| Capacidad uno | arnés: 10 ciclos | Cumple |
| Reinicio | `limpiar()` (`:99`); `reiniciarSimulacion` crea una cola nueva | Cumple |
| Búsqueda | solo `contienePlaca` booleano | Brecha: falta retornar vehículo y posición |
| Colecciones prohibidas | sólo se importan `Scanner`, `Objects`, `LocalTime`, `DateTimeFormatter` | Cumple |

### 5.4 Complejidad

| Capa | Operación | Tiempo | Nota |
|---|---|---|---|
| Motor | `encolar`, `desencolar`, `consultarFrente`, `estaLlena`, `estaVacia`, getters | O(1) | núcleo evaluado |
| Motor | `contienePlaca`, `limpiar`, `obtenerSnapshotArreglo`, `obtenerEnOrdenFIFO` | O(n) | n = capacidad o cantidad |
| Servicio | `registrarVehiculo` | O(n) | verificación de duplicados |
| Servicio | `llamarSiguienteVehiculo` | O(1) amortizado | historial con duplicación ocasional O(h) |
| Servicio | `generarReporteAtendidos` | O(h) | h = atendidos |
| Espacio | cola | O(capacidad) | historial O(h) adicional |

### 5.5 Historial de atendidos

`GestorPatioLogistico.atendidos` es un arreglo manual que duplica su tamaño (`:47-56`). No es una colección prohibida, pero el documento indica que los arreglos se permiten "únicamente cuando la estructura solicitada lo requiera". Se mantendrá como **estructura auxiliar independiente de la cola principal**, documentada, y la posible ambigüedad académica queda registrada (`REGISTRO_RIESGOS.md`, R-12).

## 6. Auditoría arquitectónica

Fortalezas: cohesión adecuada; `Vehiculo` inmutable; snapshot defensivo; `ResultadoOperacion` como `record`; motor explicable en defensa.

Debilidades:

- Un solo paquete `alejandro.*`; el documento exige separar modelo, estructura, servicio e interfaz.
- `pom.xml` con release 25.
- Dos métodos `main`.
- `registrarVehiculo(null)` lanza `NullPointerException` (`GestorPatioLogistico.java:23`).
- Tipos de excepción inconsistentes: campo vacío → `IllegalArgumentException`; hora nula → `NullPointerException` (`Vehiculo.java:23`).
- Sin validación de formato de placa ni de muelle.
- Reinicio sin confirmación (`CentroDistribucionColaCircular.java:117`).
- La consola falla con `NoSuchElementException` cuando stdin termina (`:22`).
- Sin documentación de invariantes ni pruebas automatizadas.

Compatibilidad con JavaFX: alta. El servicio no depende de E/S y el motor expone estado de solo lectura.

## 7. Resultados de compilación y pruebas de auditoría

| Comando / caso | Estado | Detalle |
|---|---|---|
| `javac --release 25` | FAIL | `release version 25 not supported` |
| `javac --release 21` / `--release 17` | PASS | sin advertencias con `-Xlint:all` |
| `mvn` | BLOCKED | Maven no instalado |
| `PruebaConsola` | PASS (observación) | salida coherente con CP-01..04 |
| Menú con entrada guionizada | PASS (observación) | todas las ramas respondieron |
| Menú con stdin vacío | FAIL | `NoSuchElementException` |
| CP-01 | PASS | A, B, C entran; D rechazado; frente=0, fin=0 |
| CP-02 | PASS | sale A; D ocupa el índice 0; frente=1, fin=1 |
| CP-03 | PASS | salida B, C, D |
| CP-04 (motor) | PASS | vaciar y rellenar 3/3 sobre el mismo arreglo |
| CP-04 (`PruebaConsola`, opción 6) | STATIC REVIEW: incompleto | solo rellena 2/3, sin aserciones |
| Cola vacía | PASS | retorna `null` |
| Capacidad 1 | PASS | |
| Capacidad 0, −1, `Integer.MIN_VALUE` | PASS | `IllegalArgumentException` |
| `encolar(null)` | PASS | `IllegalArgumentException` |
| `registrarVehiculo(null)` | **FAIL** | `NullPointerException` no controlada |
| Placa duplicada (normalizada) | PASS | rechazada |
| Reingreso de placa ya atendida | INFO | aceptado; política pendiente |
| Placa inexistente / `null` | PASS | |
| Campos vacíos | PASS | 5/5 rechazados; hora nula → NPE |
| Formato inválido | INFO | aceptado; no hay validación de formato |
| Reinicio inválido | PASS | estado preservado |
| Reinicio válido / `limpiar()` | PASS | |
| Múltiples vueltas | PASS | capacidades 1..7, 35 000 operaciones, semilla 42, invariantes y FIFO vs. modelo de referencia |
| Reporte con 21 atendidos | PASS | crecimiento del historial y orden cronológico |
| Encapsulamiento del snapshot | PASS | |
| Interfaz gráfica, búsqueda visual, confirmación | NOT RUN | no existen |

Total del arnés temporal: 19 PASS, 1 FAIL.

## 8. Estimación según rúbrica (no oficial)

| Criterio | Puntos | Justificación |
|---|---|---|
| Estructura e invariantes | 22/30 | motor correcto; invariantes no documentadas ni probadas con JUnit |
| Operaciones y casos límite | 16/25 | NPE en servicio, sin búsqueda real, sin validación de formato, sin confirmación |
| Interfaz y UX | 0/15 | no existe interfaz gráfica |
| Pruebas y evidencias | 3/15 | demostraciones sin aserciones; CP-04 incompleto |
| Arquitectura y documentación | 4/10 | legible; un paquete; sin documento; pom incompatible |
| Demostración y complejidad | 1/5 | comentarios O() en 5 métodos |
| **Total** | **≈ 46/100** | |

## 9. Hallazgos

El registro completo con severidad, dependencias y criterio de resolución está en `REGISTRO_RIESGOS.md`.

## 10. Arquitectura objetivo

Ver `DECISIONES_TECNICAS.md` y `CONTRATO_INTEGRACION_PRELIMINAR.md`.

## 11. Propuesta visual (orientativa para E2)

- Encabezado con aviso de "simulación" (consideración profesional §10 del documento).
- Indicadores: ocupación n/N con barra, espacios libres, atendidos, próximo turno.
- Panel central del arreglo físico: N celdas con índice visible, marcadores diferenciados para FRENTE y FIN (siguiente inserción), celdas libres atenuadas, alternancia entre vista física y orden FIFO lógico.
- Formulario validado con errores por campo; botón Encolar deshabilitado con la cola llena.
- Tabla de espera con turno lógico, posición física y búsqueda que resalte la celda.
- Simulación paso a paso o automática, con bitácora.
- Historial y reporte.
- Reinicio con diálogo de confirmación.
- Estados vacíos y mensajes claros.
- Accesibilidad: contraste AA, texto además de color, navegación por teclado, tamaños legibles para proyectar.

La implementación visual corresponde exclusivamente a E2.

## 12. Veredicto M00

**READY WITH CONDITIONS.** Ver condiciones en `ESTADO_PROYECTO.md` §5.
