package cr.ulatina.dockflow.servicio;

import cr.ulatina.dockflow.demo.DatosDemostracion;
import cr.ulatina.dockflow.modelo.Vehiculo;
import cr.ulatina.dockflow.estructura.ColaCircularVehiculos;
import cr.ulatina.dockflow.servicio.dto.*;

/**
 * Adaptación del gestor original al contrato v1.0, secuencial y sin dependencia gráfica.
 * Conserva el motor manual y delega historial auxiliar, sin exponer sus referencias.
 * Atomicidad ante rechazos de negocio; no promete recuperación ante errores de JVM.
 */
public class GestorPatioLogistico implements PatioLogisticoService {
    private ColaCircularVehiculos colaEspera;
    private HistorialAtenciones historial;

    /**
     * Construye un patio vacío y su historial auxiliar; tiempo y espacio O(c).
     * @param capacidadPatio capacidad contractual entre 1 y 20
     * @throws IllegalArgumentException si la configuración no pertenece al rango
     */
    public GestorPatioLogistico(int capacidadPatio) {
        if (!capacidadValida(capacidadPatio)) throw new IllegalArgumentException("La capacidad debe estar entre 1 y 20.");
        this.colaEspera = new ColaCircularVehiculos(capacidadPatio);
        this.historial = new HistorialAtenciones();
    }

    /** {@inheritDoc} Costo O(L+n+c), espacio adicional O(L+c). */
    @Override public Resultado<Vehiculo> registrarVehiculo(SolicitudRegistro solicitud) {
        if (solicitud == null) return Resultado.datosInvalidos(new ErrorCampo[0], "La solicitud es obligatoria.", obtenerEstado());
        ErrorCampo[] errores = ValidadorVehiculo.validar(solicitud);
        if (errores.length > 0) return Resultado.datosInvalidos(errores, "Revise los campos indicados.", obtenerEstado());
        Vehiculo vehiculo = ValidadorVehiculo.construir(solicitud);
        if (colaEspera.buscarPorPlaca(vehiculo.getPlaca()) >= 0) {
            return rechazo(CodigoResultado.PLACA_DUPLICADA, "La placa ya está en espera.");
        }
        if (colaEspera.estaLlena()) return rechazo(CodigoResultado.COLA_LLENA, "La cola está llena.");
        colaEspera.encolar(vehiculo);
        return Resultado.ok(vehiculo, "Vehículo registrado.", obtenerEstado());
    }

    /** {@inheritDoc} O(c) amortizado; O(h+c) al expandir el historial. */
    @Override public Resultado<Vehiculo> llamarSiguiente() {
        if (colaEspera.estaVacia()) return rechazo(CodigoResultado.COLA_VACIA, "La cola está vacía.");
        int indiceLiberado = colaEspera.getFrenteIndice();
        Vehiculo siguiente = colaEspera.desencolar();
        historial.registrarAtendido(siguiente, indiceLiberado);
        return Resultado.ok(siguiente, "Vehículo atendido.", obtenerEstado());
    }

    /** {@inheritDoc} O(c), por el estado incluido. */
    @Override public Resultado<Vehiculo> consultarFrente() {
        Vehiculo frente = colaEspera.consultarFrente();
        return frente == null ? rechazo(CodigoResultado.COLA_VACIA, "La cola está vacía.")
                : Resultado.ok(frente, "Vehículo del frente consultado.", obtenerEstado());
    }

    /** {@inheritDoc} O(L+n+c), delega el recorrido FIFO al motor. */
    @Override public Resultado<ResultadoBusqueda> buscarPorPlaca(String placa) {
        String error = ValidadorVehiculo.validarCampo(CampoVehiculo.PLACA, placa);
        if (error != null) return Resultado.datosInvalidos(new ErrorCampo[]{new ErrorCampo(CampoVehiculo.PLACA, error)},
                "Revise los campos indicados.", obtenerEstado());
        int indice = colaEspera.buscarPorPlaca(ValidadorVehiculo.normalizarClave(placa));
        if (indice < 0) return rechazo(CodigoResultado.NO_ENCONTRADO, "La placa no está en espera.");
        EstadoPatio estado = obtenerEstado();
        Vehiculo encontrado = estado.celdas()[indice].vehiculo();
        return Resultado.ok(new ResultadoBusqueda(encontrado, indice, colaEspera.obtenerPosicionLogica(indice)),
                "Vehículo encontrado.", estado);
    }

    /** {@inheritDoc} O(c nueva); prepara ambas estructuras antes de sustituirlas. */
    @Override public Resultado<Void> reiniciar(int nuevaCapacidad) {
        if (!capacidadValida(nuevaCapacidad)) return rechazo(CodigoResultado.CAPACIDAD_INVALIDA,
                "La capacidad debe estar entre 1 y 20.");
        ColaCircularVehiculos nuevaCola = new ColaCircularVehiculos(nuevaCapacidad);
        HistorialAtenciones nuevoHistorial = new HistorialAtenciones();
        colaEspera = nuevaCola;
        historial = nuevoHistorial;
        return Resultado.okSinValor("Patio reiniciado.", obtenerEstado());
    }

    /**
     * {@inheritDoc} Selecciona contra la ocupación inicial, sin snapshots por fila.
     * Tiempo O(d*ell+d*n0+d+k+c), memoria O(d+c), con textos válidos acotados.
     */
    @Override public Resultado<Integer> cargarDatosDemostracion() {
        if (colaEspera.estaLlena()) return rechazo(CodigoResultado.COLA_LLENA, "La cola está llena.");
        SolicitudRegistro[] datos = DatosDemostracion.crearSolicitudes();
        Vehiculo[] seleccionados = new Vehiculo[datos.length];
        int libres = colaEspera.getPosicionesLibres();
        int cantidad = 0;
        for (SolicitudRegistro solicitud : datos) {
            if (cantidad == libres) break;
            if (ValidadorVehiculo.validar(solicitud).length != 0) {
                // Defecto del dataset productivo, no condición normal de negocio; aún no hay mutaciones.
                throw new IllegalStateException("Dataset contractual inválido.");
            }
            Vehiculo vehiculo = ValidadorVehiculo.construir(solicitud);
            if (colaEspera.buscarPorPlaca(vehiculo.getPlaca()) < 0) seleccionados[cantidad++] = vehiculo;
        }
        if (cantidad == 0) return rechazo(CodigoResultado.PLACA_DUPLICADA,
                "Todos los vehículos de demostración están en espera.");
        for (int i = 0; i < cantidad; i++) colaEspera.encolar(seleccionados[i]);
        return Resultado.ok(cantidad, "Se incorporaron " + cantidad + " vehículos de demostración.", obtenerEstado());
    }

    /** {@inheritDoc} Tiempo y espacio O(c); obtiene cada copia sólo una vez. */
    @Override public EstadoPatio obtenerEstado() {
        Vehiculo[] fisico = colaEspera.obtenerSnapshotArreglo();
        Vehiculo[] fifo = colaEspera.obtenerEnOrdenFIFO();
        int frente = colaEspera.getFrenteIndice(), fin = colaEspera.getFinIndice();
        int ultimo = colaEspera.getIndiceUltimo();
        CeldaArreglo[] celdas = new CeldaArreglo[fisico.length];
        for (int i = 0; i < fisico.length; i++) {
            celdas[i] = new CeldaArreglo(i, fisico[i], fisico[i] != null, i == frente, i == fin,
                    i == ultimo, colaEspera.obtenerPosicionLogica(i));
        }
        return new EstadoPatio(colaEspera.getCapacidad(), colaEspera.getCantidad(), colaEspera.getPosicionesLibres(),
                frente, fin, ultimo, colaEspera.estaLlena(), colaEspera.estaVacia(), celdas, fifo, historial.total());
    }

    /** {@inheritDoc} O(h) tiempo y memoria con campos acotados. */
    @Override public ReporteAtendidos generarReporte() { return historial.generarReporte(); }

    private static boolean capacidadValida(int c) { return c >= CAPACIDAD_MINIMA && c <= CAPACIDAD_MAXIMA; }

    private <T> Resultado<T> rechazo(CodigoResultado codigo, String mensaje) {
        return Resultado.rechazo(codigo, mensaje, obtenerEstado());
    }
}
