package cr.ulatina.dockflow.servicio;

import cr.ulatina.dockflow.demo.DatosDemostracion;
import cr.ulatina.dockflow.servicio.dto.CodigoResultado;
import cr.ulatina.dockflow.servicio.dto.EventoSimulacion;
import cr.ulatina.dockflow.servicio.dto.Resultado;
import cr.ulatina.dockflow.servicio.dto.SolicitudRegistro;
import cr.ulatina.dockflow.servicio.dto.TipoEvento;
import java.util.Random;

/**
 * Simulación secuencial por intentos según contrato v1.0 §7.
 * Conserva servicio y dataset; no ejecuta bucles, hilos ni consulta el reloj.
 * Un rechazo de negocio conserva el patio, pero consume el candidato intentado.
 * Memoria propia O(d); construcción O(d). No expone cursor ni arreglo.
 */
public final class SimuladorPatioDeterminista implements SimuladorPatio {
    private final PatioLogisticoService servicio;
    private final SolicitudRegistro[] datos;
    private int cursor;
    private Random generador;

    /**
     * Crea un simulador con cursor inicial cero y generador sembrado explícitamente.
     * @param servicio instancia compartida de la sesión, no nula
     * @param semilla cualquier long; no depende del reloj
     * @throws IllegalArgumentException si servicio es null
     */
    public SimuladorPatioDeterminista(PatioLogisticoService servicio, long semilla) {
        if (servicio == null) throw new IllegalArgumentException("El servicio es obligatorio.");
        this.servicio = servicio;
        this.datos = DatosDemostracion.crearSolicitudes();
        this.generador = new Random(semilla);
    }

    /** {@inheritDoc} O(c) para el dataset acotado; cursor O(1), sin consumir PRNG. */
    @Override public EventoSimulacion pasoLlegada() {
        if (cursor == datos.length) {
            return new EventoSimulacion(TipoEvento.LLEGADA,
                    Resultado.rechazo(CodigoResultado.NO_ENCONTRADO,
                            "Dataset de simulación agotado.", servicio.obtenerEstado()), null);
        }
        SolicitudRegistro candidato = datos[cursor++];
        return new EventoSimulacion(TipoEvento.LLEGADA, servicio.registrarVehiculo(candidato), candidato);
    }

    /** {@inheritDoc} O(c) amortizado; O(h+c) al expandir historial; no cambia cursor/PRNG. */
    @Override public EventoSimulacion pasoSalida() {
        return new EventoSimulacion(TipoEvento.SALIDA, servicio.llamarSiguiente(), null);
    }

    /** {@inheritDoc} Una decisión O(1), más el costo del intento; nunca reintenta. */
    @Override public EventoSimulacion pasoAleatorio() {
        return generador.nextBoolean() ? pasoLlegada() : pasoSalida();
    }

    /** {@inheritDoc} O(1); no reconstruye dataset ni altera patio/historial. */
    @Override public void reiniciarSemilla(long semilla) {
        generador = new Random(semilla);
        cursor = 0;
    }
}
