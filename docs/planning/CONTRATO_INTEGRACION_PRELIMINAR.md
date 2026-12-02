# Contrato de integración — PRELIMINAR

> Antecedente histórico de M00. Para la revisión actual usar
> [candidato M04](../CONTRATO_INTEGRACION.md), aún sin aprobación ni etiqueta.
> Sus precisiones de complejidad (c, n, h, d, L), carga, cursor, inmutabilidad y
> ciclo de vida sustituyen estas propuestas para auditoría; no son implementación.

> **Estado: PRELIMINAR.** Este contrato no es vinculante hasta que E1 y E2 lo aprueben explícitamente en el PR de **M04**,
> momento en que se publicará como `CONTRATO_INTEGRACION.md` v1 con la etiqueta `contrato-v1.0`.
> Las firmas son una propuesta de diseño; **no existe implementación** todavía.

## 1. Alcance y principios

1. **Separación de módulos.** El contrato vive en `dockflow-core`, paquete `cr.ulatina.dockflow.servicio` y `cr.ulatina.dockflow.servicio.dto`. `dockflow-core` no depende de JavaFX. `dockflow-ui` consume el contrato y no accede a `estructura` directamente.
2. **Estado de sólo lectura.** La interfaz nunca recibe referencias al arreglo interno; recibe snapshots inmutables.
3. **Condiciones de negocio sin excepciones.** Cola llena, cola vacía, duplicado, datos inválidos, no encontrado y capacidad inválida se informan con `Resultado` y `CodigoResultado`. Las excepciones se reservan para errores de programación (por ejemplo, construir un DTO con datos imposibles).
4. **Cada operación retorna el estado posterior** (`Resultado.estado()`), de modo que la interfaz puede repintar de inmediato.
5. **Atomicidad.** Toda operación que no retorna `OK` deja el estado exactamente igual que antes de invocarse.
6. **Sin colecciones prohibidas en el backend.** Los DTO exponen arreglos copiados. La interfaz puede convertirlos a `ObservableList` porque su uso es exclusivamente de presentación.
7. **Hilos.** El servicio no es thread-safe. Se invoca únicamente desde el hilo de aplicación JavaFX. El temporizador de simulación pertenece a la interfaz.
8. **Confirmaciones.** Las confirmaciones de acciones destructivas (reinicio) son responsabilidad de JavaFX. El servicio ejecuta lo solicitado y garantiza la atomicidad.
9. **Idioma.** Los mensajes (`Resultado.mensaje`, `ErrorCampo.mensaje`) están en español y listos para mostrarse. La interfaz puede sustituirlos a partir del código.

## 2. Semántica de índices y posiciones (normativa)

Sea `cap` la capacidad, `n` la cantidad en espera.

| Término | Definición | Rango | Observaciones |
|---|---|---|---|
| `frente` | Índice físico del próximo vehículo a atender | `0..cap−1` | Siempre válido como puntero. Si `n == 0`, apunta a una celda libre. |
| `fin` | Índice físico de la **siguiente posición de inserción** | `0..cap−1` | `fin == (frente + n) % cap`. **Cuando la cola está llena, `fin == frente` y esa celda está ocupada** por el vehículo del frente; no es posible insertar. Cuando la cola está vacía, `fin == frente` y la celda está libre. |
| `indiceUltimo` | Índice físico del **último vehículo en espera** (el más reciente que sigue en cola) | `−1` o `0..cap−1` | `n == 0 → −1`; en otro caso `(fin − 1 + cap) % cap`. Con la cola llena, `indiceUltimo == (frente − 1 + cap) % cap`. Con `cap == 1` y cola llena: `frente == fin == indiceUltimo == 0`. |
| `posicionLogica` | Lugar en el orden FIFO de un vehículo en espera, **base 0** | `−1` o `0..n−1` | Para una celda ocupada en índice `i`: `(i − frente + cap) % cap`. `0` es el próximo a atender. Celdas libres: `−1`. La interfaz muestra "Turno n.º" como `posicionLogica + 1`. |
| `ordenFifo[k]` | Vehículo con `posicionLogica == k` | `k ∈ 0..n−1` | Longitud `n`. |
| Celda ocupada | `i` tal que `(i − frente + cap) % cap < n` | | Todas las demás posiciones son `null` en el motor. |

Disambiguación del caso `frente == fin`: se resuelve **únicamente** con `cantidad` (`vacia` si `n == 0`, `llena` si `n == cap`).

## 3. Interfaces públicas propuestas

```java
package cr.ulatina.dockflow.servicio;

public interface PatioLogisticoService {
    Resultado<Vehiculo>          registrarVehiculo(SolicitudRegistro solicitud); // RF-01, RF-02
    Resultado<Vehiculo>          llamarSiguiente();                              // RF-03
    Resultado<Vehiculo>          consultarFrente();
    Resultado<ResultadoBusqueda> buscarPorPlaca(String placa);
    Resultado<Void>              reiniciar(int nuevaCapacidad);                  // RF-06
    Resultado<Integer>           cargarDatosDemostracion();                      // detalle a cerrar en M04
    EstadoPatio                  obtenerEstado();                                // RF-04
    ReporteAtendidos             generarReporte();                               // RF-06
}

public interface SimuladorPatio {                                                // RF-05
    EventoSimulacion pasoLlegada();
    EventoSimulacion pasoSalida();
    EventoSimulacion pasoAleatorio();
    void reiniciarSemilla(long semilla);
}
```

## 4. Modelos y DTO

`Vehiculo` es el modelo original, inmutable, **conservado sin reescritura** (sólo cambia de paquete en M03).

| Tipo | Componentes | Notas |
|---|---|---|
| `SolicitudRegistro` | `String placa, transportista, mercancia, horaLlegada ("HH:mm"), muelle` | Texto crudo del formulario; el backend valida. |
| `CampoVehiculo` (enum) | `PLACA, TRANSPORTISTA, MERCANCIA, HORA_LLEGADA, MUELLE` | Orden fijo de reporte de errores. |
| `ErrorCampo` | `CampoVehiculo campo, String mensaje` | |
| `CodigoResultado` (enum) | `OK, COLA_LLENA, COLA_VACIA, PLACA_DUPLICADA, DATOS_INVALIDOS, NO_ENCONTRADO, CAPACIDAD_INVALIDA` | Lista cerrada para v1. |
| `Resultado<T>` | `boolean exito, CodigoResultado codigo, String mensaje, T valor, ErrorCampo[] errores, EstadoPatio estado` | `exito == (codigo == OK)`; `estado` nunca es `null`; `valor` es `null` si no es `OK`; `errores` nunca es `null` (vacío si no aplica). |
| `EstadoPatio` | `int capacidad, cantidad, libres, frente, fin, indiceUltimo; boolean llena, vacia; CeldaArreglo[] celdas; Vehiculo[] ordenFifo; int totalAtendidos` | `celdas.length == capacidad`; `ordenFifo.length == cantidad`; `libres == capacidad − cantidad`. |
| `CeldaArreglo` | `int indice; Vehiculo vehiculo; boolean ocupada, esFrente, esFin, esUltimo; int posicionLogica` | `esFrente ⇔ indice == frente`; `esFin ⇔ indice == fin`; `esUltimo ⇔ indice == indiceUltimo`; son punteros físicos, independientes de la ocupación. |
| `ResultadoBusqueda` | `Vehiculo vehiculo, int indiceFisico, int posicionLogica` | |
| `RegistroAtencion` | `int orden, Vehiculo vehiculo, int indiceFisicoLiberado` | `orden` base 1 en orden cronológico. |
| `ReporteAtendidos` | `int total, RegistroAtencion[] registros, String textoPlano` | |
| `EventoSimulacion` | `TipoEvento tipo (LLEGADA, SALIDA), Resultado<Vehiculo> resultado` | |

### 4.1 Copias defensivas (obligatorio)

Un `record` con componentes arreglo **no es profundamente inmutable**: el constructor guarda la referencia recibida y el accesor la devuelve. Todo DTO con arreglos debe copiar en el constructor compacto y en el accesor:

```java
public record EstadoPatio(/* … */ CeldaArreglo[] celdas, Vehiculo[] ordenFifo /* … */) {
    public EstadoPatio {
        celdas = celdas.clone();          // copia de entrada
        ordenFifo = ordenFifo.clone();
        // validaciones de coherencia: longitudes, rangos de índices
    }
    @Override public CeldaArreglo[] celdas()   { return celdas.clone(); }   // copia de salida
    @Override public Vehiculo[]     ordenFifo() { return ordenFifo.clone(); }
}
```

La copia superficial es suficiente porque `Vehiculo`, `CeldaArreglo` y `RegistroAtencion` son inmutables. `equals`/`hashCode` de records con arreglos comparan referencias; si se requiere igualdad por contenido en pruebas, se usará `Arrays.equals` explícitamente.

## 5. Operaciones: semántica, códigos y precedencia

### 5.1 `registrarVehiculo(SolicitudRegistro)`

Precedencia (se retorna la **primera** condición que se cumpla; propuesta DT-19, aprobación en M04):

1. `solicitud == null` → `DATOS_INVALIDOS` (`errores` vacío).
2. Validación de **todos** los campos; si hay al menos un error → `DATOS_INVALIDOS` con **todos** los `ErrorCampo` en el orden de `CampoVehiculo`.
3. Placa normalizada ya presente entre los vehículos en espera → `PLACA_DUPLICADA`. (Política para placas ya atendidas: DT-30, pendiente.)
4. Cola llena → `COLA_LLENA`.
5. En otro caso → `OK`, `valor` = vehículo creado.

Justificación: primero lo que el usuario puede corregir en el formulario, luego conflictos de identidad y finalmente la condición de capacidad. Difiere del original, que evaluaba primero la cola llena y lanzaba NPE ante `null`.

Reglas de validación propuestas (aprobación en M04):

| Campo | Normalización | Regla propuesta |
|---|---|---|
| Placa | `trim`, mayúsculas | `^[A-Z0-9]{1,4}-[A-Z0-9]{1,6}$` (acepta `CR-101`, `A-01`, `PLT-001`) |
| Transportista | `trim` | 2–40 caracteres |
| Mercancía | `trim` | 2–40 caracteres |
| Hora de llegada | `trim` | `HH:mm`, 00:00–23:59, estricta |
| Muelle | `trim`, mayúsculas | `^M-\d{2}$` |

### 5.2 Demás operaciones

| Operación | Condición → código | Efecto |
|---|---|---|
| `llamarSiguiente()` | vacía → `COLA_VACIA`; otro → `OK` | Desencola, libera la referencia, agrega al historial. |
| `consultarFrente()` | vacía → `COLA_VACIA`; otro → `OK` | Sin efectos. |
| `buscarPorPlaca(p)` | `p` nula, vacía o con formato inválido → `DATOS_INVALIDOS` (error en `PLACA`); no está en espera (incluida cola vacía) → `NO_ENCONTRADO`; otro → `OK` | Sin efectos. Busca **sólo vehículos en espera**, recorriendo desde `frente` en orden FIFO; la placa se normaliza igual que en el registro. |
| `reiniciar(c)` | `c < 1` o `c > CAPACIDAD_MAXIMA` (DT-29) → `CAPACIDAD_INVALIDA`; otro → `OK` | Si es inválido, **el estado no cambia** (verificable comparando snapshots). Si es válido, cola nueva vacía con capacidad `c` e historial vaciado (comportamiento original). |
| `cargarDatosDemostracion()` | cola llena → `COLA_LLENA`; otro → `OK` con la cantidad encolada | Encola en orden registros válidos del dataset hasta llenar; omite duplicados. Detalle final en M04. |
| `obtenerEstado()` | — | Snapshot actual. |
| `generarReporte()` | — | Copia del historial en orden cronológico. |
| `SimuladorPatio.pasoLlegada()` | delega en `registrarVehiculo` con el siguiente registro del dataset | Sin registros pendientes → `NO_ENCONTRADO`. |
| `SimuladorPatio.pasoSalida()` | delega en `llamarSiguiente` | |
| `SimuladorPatio.pasoAleatorio()` | elige llegada o salida con generador de semilla fija | Reproducible con la misma semilla. |

## 6. Complejidad: motor frente a servicio

| Operación | Motor (`ColaCircularVehiculos`) | Servicio completo | Origen del costo en el servicio |
|---|---|---|---|
| Registrar | `encolar` **O(1)** | **O(n)** | verificación de duplicados O(n) + snapshot `EstadoPatio` O(cap) |
| Llamar siguiente | `desencolar` **O(1)** | **O(n)** | historial O(1) amortizado (O(h) al crecer) + snapshot O(cap) |
| Consultar frente | `consultarFrente` **O(1)** | **O(n)** | snapshot O(cap) |
| `estaLlena` / `estaVacia` | **O(1)** | — | |
| Buscar por placa | recorrido **O(n)** | **O(n)** | |
| Reiniciar | — | **O(c)** | asignación del nuevo arreglo |
| Obtener estado | — | **O(cap)** | construcción de celdas y orden FIFO |
| Reporte | — | **O(h)** | copia del historial |
| Validación de campos | — | O(1) | longitudes acotadas |

Para la defensa: las operaciones de la **estructura** son O(1); el O(n) aparece por responsabilidades **del servicio** (regla de duplicados y snapshot para la interfaz), no por el algoritmo de la cola.

## 7. Historial de atendidos

- Es una **estructura auxiliar** (arreglo manual que duplica su capacidad), independiente de la cola circular principal, usada sólo para el reporte de RF-06.
- No participa en el orden FIFO ni en las invariantes de la cola.
- Ambigüedad académica registrada (R-12): el documento permite arreglos "únicamente cuando la estructura solicitada lo requiera". Se documentará la justificación en el documento técnico; alternativa si el docente objeta: historial de tamaño fijo con política explícita.

## 8. Errores de programación

| Situación | Comportamiento |
|---|---|
| Construir un DTO con datos incoherentes (longitudes, rangos) | `IllegalArgumentException` |
| `ColaCircularVehiculos.encolar(null)` | `IllegalArgumentException` (original) |
| Capacidad inválida al construir el motor directamente | `IllegalArgumentException` (original) |

La interfaz no debería observar ninguna de estas excepciones al usar sólo el contrato.

## 9. Comandos Maven objetivo (a verificar en M02/M03)

| Propósito | Comando (Windows: `mvnw.cmd` en lugar de `./mvnw`) | Verificación |
|---|---|---|
| Build y pruebas completas desde clon limpio | `./mvnw -B verify` | M03 |
| Sólo backend | `./mvnw -B -pl dockflow-core verify` | M03 |
| Instalar el core en el repositorio local de Maven | `./mvnw -B -pl dockflow-core -am install` | M03 |
| Ejecutar la interfaz | `./mvnw -pl dockflow-ui javafx:run` (requiere el core instalado; ver R-09) | M03 y M08 |
| Demostración de consola del backend | se definirá en M07 | M07 |

Hasta su verificación, estos comandos son objetivos, no resultados.

## 10. Versionado

- Este documento es preliminar. En M04 se publica v1 (`contrato-v1.0`) con aprobación de **ambos** estudiantes.
- Tras M08 sólo se admiten cambios **aditivos** (nuevas operaciones o campos opcionales).
- Un cambio incompatible exige PR aprobado por ambos y versión mayor (`v2.0`).

## 11. Decisiones abiertas del contrato

| ID | Tema | Decide |
|---|---|---|
| DT-19 | Precedencia de validaciones | E1 + E2 en M04 |
| DT-21 | Reglas de formato de placa y muelle | E1 + E2 en M04 |
| DT-29 | `CAPACIDAD_MAXIMA` (propuesta: 20, por legibilidad visual) | E1 + E2 en M04 |
| DT-30 | Reingreso de placas ya atendidas | Director en M04 |
| — | Semántica final de `cargarDatosDemostracion` y agotamiento del dataset en el simulador | E1 + E2 en M04 |
