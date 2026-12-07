package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.servicio.SimuladorPatio;
import cr.ulatina.dockflow.servicio.dto.*;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.animation.*;
import javafx.beans.property.*;
import javafx.util.Duration;

/** Un único reloj de presentación; todas las llamadas se realizan en el hilo FX. */
final class ControladorSimulacion {
    private final Timeline reloj = new Timeline();
    private final ReadOnlyDoubleWrapper progreso = new ReadOnlyDoubleWrapper();
    private final SimuladorPatio simulador;
    private final Consumer<EventoSimulacion> observar;
    private final BooleanProperty activo = new SimpleBooleanProperty(false);
    private final StringProperty estado = new SimpleStringProperty("Detenida · inicio explícito");
    private final LongProperty semilla = new SimpleLongProperty(42);
    private final ObjectProperty<Double> segundos = new SimpleObjectProperty<>(1.0);
    private final StringProperty entradaSemilla = new SimpleStringProperty("42");

    ControladorSimulacion(SimuladorPatio simulador, Consumer<EventoSimulacion> observar) {
        this.simulador=simulador;
        this.observar=observar;
        reloj.setCycleCount(Timeline.INDEFINITE);
        configurar();
        progreso.bind(javafx.beans.binding.Bindings.createDoubleBinding(
                () -> activo.get() ? Math.max(0,Math.min(1,reloj.getCurrentTime().toMillis()/(segundos.get()*1000))) : 0,
                activo, segundos, reloj.currentTimeProperty()));
    }
    private void configurar() {
        reloj.getKeyFrames().setAll(new KeyFrame(Duration.seconds(segundos.get()), e -> {
            if (activo.get()) emitir(simulador.pasoAleatorio());
        }));
    }
    void iniciar() {
        if (activo.get()) return;
        activo.set(true); estado.set("Activa · " + segundos.get() + " s por paso");
        reloj.playFromStart();
    }
    void pausar(String motivo) {
        reloj.stop(); activo.set(false); estado.set("Pausada · " + motivo);
    }
    void antesDeManual() { if (activo.get()) pausar("operación manual"); }
    void intervalo(double valor) {
        if (Double.compare(segundos.get(),valor)==0) return;
        boolean continuar=activo.get();
        reloj.stop(); segundos.set(valor); configurar();
        if (continuar) { estado.set("Activa · " + segundos.get() + " s por paso"); reloj.playFromStart(); }
    }
    void manual(Supplier<EventoSimulacion> operacion) { antesDeManual(); emitir(operacion.get()); }
    private void emitir(EventoSimulacion evento) {
        observar.accept(evento);
        CodigoResultado codigo=evento.resultado().codigo();
        if (codigo==CodigoResultado.COLA_LLENA || codigo==CodigoResultado.COLA_VACIA
                || (evento.tipo()==TipoEvento.LLEGADA && codigo==CodigoResultado.NO_ENCONTRADO && evento.candidato()==null))
            pausar(codigo==CodigoResultado.NO_ENCONTRADO ? "dataset agotado" : codigo.toString());
    }
    void reiniciarSemilla(long valor) { antesDeManual(); simulador.reiniciarSemilla(valor); semilla.set(valor); }
    void cerrar() { pausar("aplicación cerrada"); }
    ReadOnlyDoubleProperty progresoProperty() { return progreso.getReadOnlyProperty(); }
    ReadOnlyObjectProperty<Double> intervaloProperty() { return segundos; }
    StringProperty entradaSemillaProperty() { return entradaSemilla; }
    ReadOnlyBooleanProperty activoProperty() { return activo; }
    ReadOnlyStringProperty estadoProperty() { return estado; }
    ReadOnlyLongProperty semillaProperty() { return semilla; }
}
