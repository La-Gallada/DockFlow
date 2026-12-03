# Arquitectura Maven y servicio — estado M07

## Actualización documental M13

La arquitectura ejecutada incluye core y UI Premium con seis vistas persistentes,
una pareja servicio/simulador y un Timeline. Véanse el
[documento técnico](tecnico/DOCUMENTO_TECNICO.md) y la
[aceptación M12](planning/ACEPTACION_GRAFICA_M12.md). Las descripciones de UI futura
en los apartados M03–M07 siguientes son históricas. M13 no modifica la arquitectura.

El POM raíz `cr.ulatina.dockflow:dockflow-parent:1.0-SNAPSHOT` agrega dos módulos,
centraliza Java 21, UTF-8, versiones de plugins y `outputTimestamp`. La gestión
de dependencias no introduce dependencias efectivas en todos los módulos.

```mermaid
flowchart TD
    P[Padre Maven: packaging pom] -. agrega y configura .-> C[dockflow-core]
    P -. agrega y configura .-> U[dockflow-ui]
    U --> C
    U --> J[JavaFX 21.0.13]
    C -. sólo pruebas .-> T[JUnit Jupiter 5.13.4]
```

No hay dependencia core → UI ni ciclos. Core no tiene dependencias de producción
externas. Maven Enforcer rechaza `org.openjfx:*` incluso transitivamente; CI revisa
referencias JavaFX en fuentes y colecciones prohibidas en todas las fuentes productivas de core.

| Ubicación | Responsabilidad actual | Responsable |
|---|---|---|
| `core/.../modelo/Vehiculo` | Datos originales del vehículo | E1 |
| `core/.../estructura/ColaCircularVehiculos` | Arreglo fijo, índices modulares, FIFO | E1 |
| `core/.../servicio/GestorPatioLogistico` | Ocho operaciones del contrato v1.0; historial interno manual | E1 |
| `core/.../consola/` | Menú original y PruebaConsola | E1 |
| `dockflow-core/src/test/` | 429 ejecuciones: caracterización, invariantes, DTO y servicio | E1 |
| `dockflow-ui/pom.xml` y recursos | Infraestructura de dependencia y arranque futuro | E1 (infraestructura), E2 (interfaz futura) |

En la tabla, `core/.../` abrevia `dockflow-core/src/main/java/cr/ulatina/dockflow/`.
El árbol completo y los comandos están en [README](../README.md) y
[BUILD](BUILD.md). UI sólo tiene un marcador de recursos excluido del empaquetado;
no contiene clases, FXML, CSS, controladores ni negocio duplicado.

## Migración y preservación (evidencia histórica M03)

Seis archivos se movieron con `git mv`: las cinco clases y el POM anterior. Un
commit puro de movimientos conserva el 100% del contenido y puede no compilar
aisladamente. Otro modifica únicamente package/imports; un tercero configura los
tres POM. Las pruebas, CI y documentación tienen commits separados.

La comparación con main de M02, eliminando exclusivamente declaraciones package
y nuevos imports propios, da igualdad exacta en las cinco fuentes. Los comentarios
y atribuciones se conservan. `git log --follow` llega a la importación original.
No queda ninguna segunda copia versionada bajo el directorio anterior.

No cambian encolar/desencolar, índices, contador, FIFO, duplicados ni historial.
Las seis aserciones de caracterización pasan antes y después de migrar; ambos
programas de consola producen la misma salida para los escenarios ejecutados.
Esto no demuestra corrección de los casos todavía fuera de cobertura.

## Límites y evolución autorizada

El [contrato v1.0](CONTRATO_INTEGRACION.md) está aprobado mediante confirmación conjunta del director y etiquetado tras integrar M04.
M04-HF01 materializa dos interfaces, tres enums y nueve records con pruebas.
No implementa validaciones del servicio ni algoritmos destinados a M05/M06. E2 es
responsable de la UI en sus milestones. El arranque `javafx:run` queda NOT RUN
hasta contar con una clase ejecutable: compilar un módulo vacío no equivale a
ejecutar JavaFX. Tampoco se ha definido modularidad JPMS (`module-info.java`);
la separación actual es mediante módulos Maven.

## Frontera contractual aprobada en M04

UI consumirá PatioLogisticoService y SimuladorPatio del paquete servicio, con DTO
en servicio.dto. GestorPatioLogistico implementa el servicio desde M06; el simulador determinista
se implementó en M07. El contrato especifica construcción, un solo hilo llamador,
snapshots copiados y confirmaciones a cargo de E2. El acceso legado al motor no
forma parte de la API contractual. No hay nuevas capas ni dependencias.

Las ocho operaciones de servicio están implementadas; las cuatro de simulación están implementadas desde M07. Los doce tipos se materializaron y probaron. Auditoría M04-AUD01
realizada con condiciones resueltas en HF01 y aceptadas conjuntamente por el equipo según el director. M05/M06 cerrados; M07 cerrado; M08-B prepara el traspaso, pendiente de aceptación de E2.

Vehiculo es final (único cambio autorizado HF01). ValidacionDto es un helper interno
no público para comprobaciones estructurales; no agrega una capa ni validador de negocio.
DT-40: dataset único/carga en M06; simulador/consola/integrales en M07.

## Consolidación M05

El motor mantiene su arreglo fijo y algoritmos originales. Agrega buscarPorPlaca
(índice físico), obtenerPosicionLogica, getIndiceUltimo y verificador de paquete.
No depende de DTO ni aplica límite20. M06 retira la API heredada y adapta ambas consolas al contrato.
Pruebas: 200 ejecuciones totales; oráculo de arreglo lineal exclusivo de test.
Control AST sobre todas las fuentes productivas en CI. Costos y evidencia:
[M05_EVIDENCIAS](planning/M05_EVIDENCIAS.md). Servicio M06 implementado; JavaFX no implementado.

## Servicio M06

```mermaid
flowchart LR
  UI[JavaFX futuro E2] --> API[PatioLogisticoService]
  Console[Consolas adaptadas] --> API
  Gestor[GestorPatioLogistico] -. implementa .-> API
  Gestor --> Cola[ColaCircularVehiculos intacta]
  Gestor --> Validador[ValidadorVehiculo interno]
  Gestor --> Historial[HistorialAtenciones interno]
  Gestor --> Datos[DatosDemostracion único]
  Gestor --> DTO[Snapshots y resultados inmutables]
```

No hay dependencia del núcleo hacia la UI. Los auxiliares tienen visibilidad de
paquete y no amplían la API pública. Sólo ocho métodos propios públicos, verificados
por reflexión. La instancia es secuencial, no singleton. E2 construirá
`new GestorPatioLogistico(PatioLogisticoService.CAPACIDAD_RECOMENDADA)` y consumirá
DTO, sin acceso al motor. SimuladorPatioDeterminista implementado en M07.

Registro valida datos crudos antes de normalizar; consulta/búsqueda delegan al motor.
Snapshot O(c) incluye físico y FIFO, nunca historial completo. Historial auxiliar
RegistroAtencion[] inicia16 y duplica al crecer; mantiene todas las atenciones,
incluso reingresos. Reporte determinista y dataset fijo de quince registros sin reloj.
Carga selecciona contra ocupación inicial antes de insertar. Confirmación destructiva
pertenece a E2. Costos, atomicidad, pruebas y R-12 pendiente en
[M06_EVIDENCIAS](planning/M06_EVIDENCIAS.md).

## Simulación M07

SimuladorPatioDeterminista depende de PatioLogisticoService y del dataset único M06;
no depende del motor ni duplica negocio. Mantiene referencia de servicio, arreglo
privado de solicitudes, cursor y Random explícitamente sembrado. No hay reloj,
hilos ni bucles automáticos. ConsolaDemo es el llamador de una secuencia finita.
Rechazos consumen candidato; agotamiento conserva cursor y permite seguir atendiendo.
Reset del patio no cambia PRNG/cursor, reset de semilla no cambia patio/historial.
Los dos componentes deben usarse desde un solo hilo. E2 decidirá cuándo invocar o
pausar pasos desde su futura UI. M08-B prepara el traspaso autorizado; su cierre requiere aceptación real de E2.
