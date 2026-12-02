# Arquitectura Maven — M03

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
referencias JavaFX en fuentes y colecciones prohibidas en el motor.

| Ubicación | Responsabilidad actual | Responsable |
|---|---|---|
| `core/.../modelo/Vehiculo` | Datos originales del vehículo | E1 |
| `core/.../estructura/ColaCircularVehiculos` | Arreglo fijo, índices modulares, FIFO | E1 |
| `core/.../servicio/GestorPatioLogistico` | Reglas e historial originales | E1 |
| `core/.../consola/` | Menú original y PruebaConsola | E1 |
| `dockflow-core/src/test/` | Seis pruebas de caracterización | E1 |
| `dockflow-ui/pom.xml` y recursos | Infraestructura de dependencia y arranque futuro | E1 (infraestructura), E2 (interfaz futura) |

En la tabla, `core/.../` abrevia `dockflow-core/src/main/java/cr/ulatina/dockflow/`.
El árbol completo y los comandos están en [README](../README.md) y
[BUILD](BUILD.md). UI sólo tiene un marcador de recursos excluido del empaquetado;
no contiene clases, FXML, CSS, controladores ni negocio duplicado.

## Migración y preservación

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
en servicio.dto. GestorPatioLogistico se adaptará en M06; el simulador determinista
se implementará en M07. El contrato especifica construcción, un solo hilo llamador,
snapshots copiados y confirmaciones a cargo de E2. El acceso legado al motor no
forma parte de la API contractual. No hay nuevas capas ni dependencias.

Las ocho operaciones de servicio y cuatro de simulación están declaradas sin
implementaciones. Los doce tipos se materializaron y probaron. Auditoría M04-AUD01
realizada con condiciones resueltas en HF01 y aceptadas conjuntamente por el equipo según el director. M05 autorizado e implementado; M06 permanece pendiente.

Vehiculo es final (único cambio autorizado HF01). ValidacionDto es un helper interno
no público para comprobaciones estructurales; no agrega una capa ni validador de negocio.
DT-40: dataset único/carga en M06; simulador/consola/integrales en M07.

## Consolidación M05

El motor mantiene su arreglo fijo y algoritmos originales. Agrega buscarPorPlaca
(índice físico), obtenerPosicionLogica, getIndiceUltimo y verificador de paquete.
No depende de DTO ni aplica límite20. Servicio heredado y consolas siguen compatibles.
Pruebas: 200 ejecuciones totales; oráculo de arreglo lineal exclusivo de test.
Control AST sobre todas las fuentes productivas en CI. Costos y evidencia:
[M05_EVIDENCIAS](planning/M05_EVIDENCIAS.md). Servicio M06 y JavaFX no implementados.
