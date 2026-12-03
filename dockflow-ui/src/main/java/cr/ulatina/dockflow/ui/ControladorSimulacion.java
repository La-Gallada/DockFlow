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
    private final SimuladorPatio simulador;
    private final Consumer<EventoSimulacion> observar;
    private final BooleanProperty activo = new SimpleBooleanProperty(false);
    private final StringProperty estado = new SimpleStringProperty("Detenida · inicio explícito");
    private final LongProperty semilla = new SimpleLongProperty(42);
    private double segundos = 1;

    ControladorSimulacion(SimuladorPatio simulador, Consumer<EventoSimulacion> observar) {
        this.simulador=simulador;
        this.observar=observar;
        reloj.setCycleCount(Timeline.INDEFINITE);
        configurar();
    }
    private void configurar() {
        reloj.getKeyFrames().setAll(new KeyFrame(Duration.seconds(segundos), e -> {
            if (activo.get()) emitir(simulador.pasoAleatorio());
        }));
    }
    void iniciar() {
        if (activo.get()) return;
        activo.set(true); estado.set("Activa · " + segundos + " s por paso");
        reloj.playFromStart();
    }
    void pausar(String motivo) {
        reloj.stop(); activo.set(false); estado.set("Pausada · " + motivo);
    }
    void antesDeManual() { if (activo.get()) pausar("operación manual"); }
    void intervalo(double valor) {
        boolean continuar=activo.get();
        reloj.stop(); segundos=valor; configurar();
        if (continuar) { estado.set("Activa · " + segundos + " s por paso"); reloj.playFromStart(); }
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
    ReadOnlyBooleanProperty activoProperty() { return activo; }
    ReadOnlyStringProperty estadoProperty() { return estado; }
    ReadOnlyLongProperty semillaProperty() { return semilla; }
}
