# Integración de DockFlow con JavaFX — guía para E2

Backend candidato al traspaso, contrato v1.0. M08 sigue abierto: E2 debe probar una
vista mínima y aceptar explícitamente el traspaso. Esta guía no autoriza iniciar
M09 ni implementa interfaz. Comenzar aquí, después leer [requisitos](UI_REQUIREMENTS.md)
y [pruebas](TESTING.md). Referencia normativa: [contrato](CONTRATO_INTEGRACION.md).
Sus menciones históricas a implementaciones futuras no cambian las firmas vigentes:
servicio, simulador y dataset ya existen desde M06/M07.

## Entorno y arranque

Clonar en una ubicación propia, sin copiar rutas personales a Git:

```sh
git clone https://github.com/La-Gallada/DockFlow.git
cd DockFlow
```

JDK21: comprobar `java -version` y `javac -version`. Maven3.10.2 se descarga mediante
Wrapper3.3.4; no instalar Maven global ni alterar PATH/JAVA_HOME globales. Primera
resolución requiere red. Padre Maven configura Java21/UTF-8; core no depende de UI;
UI depende de core y JavaFX21.0.13. Son módulos Maven, no módulos JPMS.

Windows, desde la raíz:

```powershell
.\mvnw.cmd -B -ntp clean verify
.\mvnw.cmd -B -ntp -pl dockflow-core clean verify
.\mvnw.cmd -B -ntp -pl dockflow-core -am install
.\mvnw.cmd -pl dockflow-ui javafx:run
```

Unix:

```sh
./mvnw -B -ntp clean verify
./mvnw -B -ntp -pl dockflow-core clean verify
./mvnw -B -ntp -pl dockflow-core -am install
./mvnw -pl dockflow-ui javafx:run
```

`install` instala padre y core en la caché Maven local; repetirlo después de cambiar
el commit de core para evitar un SNAPSHOT viejo. `javafx:run` requiere que E2 haya
creado `cr.ulatina.dockflow.ui.DockFlowApplication` (o acordado/configurado otra
`javafx.mainClass`). Actualmente esa clase NO está versionada. No usar `-am` en
javafx:run: intentaría arrancar otros módulos. Compilar UI vacía no prueba GUI.
Claude reportó una sonda temporal exitosa; no es la aplicación ni aceptación E2.

Mantener classpath: core no tiene Automatic-Module-Name. No agregar module-info.java
ni cambiar POM/manifiestos sin revisión previa con E1. Para FXML, si E2 lo elige,
coordinar la dependencia javafx-fxml en su milestone; M08 no modifica dependencias.

## Sesión y API: ejemplo Java completo

Una pareja servicio/simulador por sesión, misma referencia de servicio. La capacidad
recomendada es8; constructor acepta1..20 y lanza IllegalArgumentException fuera del
rango (error de configuración). Entradas normales inválidas producen Resultado.

El siguiente archivo `EjemploIntegracion.java` es consumo de API, no controlador ni
vista. Se puede compilar fuera del repositorio contra target/classes. Muestra las
12 operaciones con sus tipos reales; la UI reemplaza la salida textual por controles.

```java
import cr.ulatina.dockflow.modelo.Vehiculo;
import cr.ulatina.dockflow.servicio.*;
import cr.ulatina.dockflow.servicio.dto.*;

public final class EjemploIntegracion {
    public static void main(String[] args) {
        PatioLogisticoService patio = new GestorPatioLogistico(
                PatioLogisticoService.CAPACIDAD_RECOMENDADA);
        SimuladorPatio simulador = new SimuladorPatioDeterminista(patio, 42L);
        pintar(patio.obtenerEstado());
        Resultado<Vehiculo> alta = patio.registrarVehiculo(
                new SolicitudRegistro(" ui-001 ", "Carga Ejemplo", "Café", "08:05", "m-01"));
        resultado(alta);
        resultado(patio.consultarFrente());
        Resultado<ResultadoBusqueda> busqueda = patio.buscarPorPlaca("ui-001");
        resultado(busqueda);
        if (busqueda.exito()) {
            ResultadoBusqueda b = busqueda.valor();
            System.out.println("Resaltar índice " + b.indiceFisico()
                    + ", turno " + (b.posicionLogica() + 1));
        }
        resultado(patio.llamarSiguiente());
        ReporteAtendidos reporte = patio.generarReporte();
        RegistroAtencion[] registros = reporte.registros();
        for (RegistroAtencion r : registros) {
            System.out.println(r.orden() + ": " + r.vehiculo().getPlaca());
        }
        System.out.print(reporte.textoPlano());
        resultado(patio.cargarDatosDemostracion());
        evento(simulador.pasoLlegada());
        evento(simulador.pasoSalida());
        evento(simulador.pasoAleatorio());
        // Demostración no gráfica; una UI debe obtener una confirmación real antes.
        reiniciarSesion(patio, simulador, true, 8, 42L);
    }

    static void reiniciarSesion(PatioLogisticoService patio, SimuladorPatio simulador,
                                boolean confirmada, int capacidad, long semilla) {
        if (!confirmada) return; // Cancelar nunca llama al backend.
        Resultado<Void> reinicio = patio.reiniciar(capacidad);
        resultado(reinicio); // OK contiene valor null: no usar valor para determinar éxito.
        if (reinicio.codigo() == CodigoResultado.OK) simulador.reiniciarSemilla(semilla);
    }

    static void resultado(Resultado<?> r) {
        pintar(r.estado()); // Único snapshot para todos los paneles de esta operación.
        System.out.println(r.codigo() + ": " + r.mensaje());
        ErrorCampo[] errores = r.errores();
        for (ErrorCampo error : errores) {
            System.out.println(error.campo() + ": " + error.mensaje());
        }
    }

    static void evento(EventoSimulacion e) {
        resultado(e.resultado());
        if (e.candidato() != null) System.out.println("Intentado: " + e.candidato().placa());
        // SALIDA no tiene candidato; LLEGADA/NO_ENCONTRADO tampoco: dataset agotado.
    }

    static void pintar(EstadoPatio e) {
        System.out.println("Capacidad=" + e.capacidad() + " espera=" + e.cantidad()
                + " libres=" + e.libres() + " atendidos=" + e.totalAtendidos());
        System.out.println("Llena=" + e.llena() + " vacía=" + e.vacia());
        CeldaArreglo[] celdas = e.celdas();
        for (CeldaArreglo c : celdas) {
            String etiquetas = (c.esFrente() ? " FRENTE" : "")
                    + (c.esFin() ? " FIN" : "") + (c.esUltimo() ? " ÚLTIMO" : "");
            System.out.println(c.indice() + etiquetas + ": "
                    + (c.ocupada() ? c.vehiculo().getPlaca() : "libre"));
        }
        Vehiculo[] fifo = e.ordenFifo();
        for (int i = 0; i < fifo.length; i++) System.out.println("Turno " + (i + 1) + ": " + fifo[i].getPlaca());
    }
}
```

En cada handler, enviar texto crudo del formulario como SolicitudRegistro. No
reimplementar regex, normalización ni reglas de duplicados en UI. Mapear CampoVehiculo
a su control; mostrar todos los ErrorCampo juntos, conservando los datos al fallar.
No analizar mensaje para detectar negocio: usar CodigoResultado/exito. DATOS_INVALIDOS
con solicitud null puede tener errores vacíos: mostrar también el mensaje general.

| Código | Reacción de presentación |
|---|---|
| OK | Refrescar desde estado; usar valor según operación |
| DATOS_INVALIDOS | Mostrar mensaje general y errores por campo |
| PLACA_DUPLICADA | Avisar que la placa está en espera; en simulación mostrar candidato |
| COLA_LLENA / COLA_VACIA | Avisar sin inventar inserción/extracción; pausar automático recomendado |
| NO_ENCONTRADO | Búsqueda: ausencia; llegada sin candidato: agotamiento |
| CAPACIDAD_INVALIDA | Conservar patio/historial; no reiniciar semilla |

Después de atención o reinicio, refrescar historial usando generarReporte; EstadoPatio
sólo incluye totalAtendidos. El reporte vacío es válido. Mostrar textoPlano sin
reconstruirlo con Vehiculo.toString ni parsearlo para reconstruir registros.

## Físico, FIFO y copias

`celdas()` está ordenado por índice físico0..c-1; `ordenFifo()` por próxima atención.
ResultadoBusqueda identifica índice físico y posición lógica base0; turno=posición+1.
Celda libre: vehiculo null, posicionLogica=-1. Último global=-1 si vacío.
FIN siempre significa siguiente inserción, incluso llena. FRENTE apunta a próxima
atención; vacío apunta a celda libre. No deducir llena/vacía sólo de frente==fin.
Con c=1 llena coinciden FRENTE/FIN/ÚLTIMO; vacía coinciden FRENTE/FIN, sin ÚLTIMO.
Usar tres condiciones independientes, nunca else-if para las etiquetas.

Cada acceso copia arrays: errores O(e), celdas O(c), FIFO O(n), registros O(h).
Obtener una sola copia antes de iterar, como el ejemplo. ObservableList puede usarse
sólo para presentación; no reemplaza el motor. No mutar la cola ni usar casts a su
implementación. Los records con arrays no tienen igualdad profunda automática;
Vehiculo.equals compara placa, no todos sus campos.

## Hilo y política del Timeline (M08-03)

Servicio y simulador son secuenciales, NO thread-safe. E2 los invoca exclusivamente
desde el hilo de aplicación JavaFX; los handlers de Timeline usan ese hilo. No usar
Task ni hilos secundarios para modificar el mismo patio. No crear más de un Timeline
activo por sesión. Detenerlo al cerrar la ventana; backend no requiere close().

La UI futura ofrece iniciar/pausar, velocidad, llegada/salida manual, paso aleatorio,
candidato intentado y resultado visible. Un tick realiza un único paso, sin reintento
oculto. Pausar ante COLA_LLENA, COLA_VACIA o LLEGADA/NO_ENCONTRADO es la política
recomendada; reanudar siempre es decisión explícita, no una mutación del backend.

Hay15 candidatos por ciclo de cursor. La semilla cambia decisiones aleatorias, no
el orden fijo del dataset. Rechazo lleno/duplicado consume candidato; agotamiento
no consume otro. Carga previa8 genera ocho duplicados al empezar (AUD-07), comportamiento
correcto que debe explicarse. Se puede atender después de agotar las llegadas.
Reiniciar semilla reinicia cursor/PRNG sin vaciar; reiniciar patio vacía cola/historial
sin tocar cursor/PRNG. Para repetir sesión: pausar, pedir confirmación, reiniciar patio,
y sólo con OK reiniciar semilla. Cancelar no llama a ninguno; capacidad inválida
no reinicia semilla. No sustituir esto por recreación silenciosa del servicio.

## Responsabilidades y límites

E1 mantiene core, contrato, wrapper y CI. E2 implementa `dockflow-ui/src/**`; desde
M09 puede ajustar su POM con revisión de E1. README/contrato son compartidos. Reportar
defectos de core como issue/PR coordinado, nunca editarlo unilateralmente.

M08-04: U+2028/U+2029 junto con texto visible son aceptados y pueden producir saltos
visuales en reporte; la cadena compuesta sólo de blancos se rechaza. No sanitizar
silenciosamente ni alterar el validador: cualquier cambio de reglas requiere revisión
del contrato. Historial manual y modelo de celdas pendientes de aceptación docente.
Ver [notas](planning/BACKEND_RELEASE_NOTES.md) y [aceptación](planning/TRASPASO_BACKEND.md).
