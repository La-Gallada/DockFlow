package cr.ulatina.dockflow.servicio;

import cr.ulatina.dockflow.modelo.Vehiculo;
import cr.ulatina.dockflow.servicio.dto.*;

/**
 * Contrato v1.0 de patio, independiente de la interfaz y de un solo hilo.
 * Implementado por GestorPatioLogistico. Todo rechazo preserva patio e historial;
 * cada Resultado contiene el estado posterior. Las confirmaciones pertenecen al llamador.
 */
public interface PatioLogisticoService {
    /** Capacidad mínima del servicio; el motor mantiene su propia regla positiva. */
    int CAPACIDAD_MINIMA = 1;
    /** Límite de servicio/presentación, no del motor circular. */
    int CAPACIDAD_MAXIMA = 20;
    /** Valor inicial recomendado para la interfaz. */
    int CAPACIDAD_RECOMENDADA = 8;

    /**
     * Valida todos los campos antes de comprobar duplicado en espera y lleno.
     * @param solicitud texto crudo, admite null para informar DATOS_INVALIDOS
     * @return vehículo registrado o rechazo, con estado no nulo
     */
    Resultado<Vehiculo> registrarVehiculo(SolicitudRegistro solicitud);
    /** Atiende el frente y agrega su registro al historial; incluye el snapshot posterior.
     * @return vehículo retirado y estado posterior, o COLA_VACIA sin cambios */
    Resultado<Vehiculo> llamarSiguiente();
    /** Consulta el próximo vehículo sin alterar cola ni historial.
     * @return frente sin mutación, o COLA_VACIA */
    Resultado<Vehiculo> consultarFrente();
    /**
     * Busca sólo en espera; formato inválido precede a NO_ENCONTRADO.
     * @param placa texto crudo, admite null
     * @return vehículo y posiciones física/lógica, sin mutar
     */
    Resultado<ResultadoBusqueda> buscarPorPlaca(String placa);
    /**
     * Vacía cola e historial si la capacidad es válida; no toca el simulador.
     * @param nuevaCapacidad entre los límites públicos
     * @return OK con valor null, o CAPACIDAD_INVALIDA sin cambios
     */
    Resultado<Void> reiniciar(int nuevaCapacidad);
    /**
     * Recorre el dataset desde cero, omite duplicados y llena espacios disponibles.
     * @return OK con cantidad positiva, COLA_LLENA inicial o PLACA_DUPLICADA si no incorpora
     */
    Resultado<Integer> cargarDatosDemostracion();
    /** Construye un snapshot consistente de la vista física y FIFO.
     * @return snapshot no nulo, sin mutación; construcción O(c) con textos acotados */
    EstadoPatio obtenerEstado();
    /** Construye el reporte determinista y una copia cronológica del historial.
     * @return copia cronológica no nula del historial; O(h) con textos acotados */
    ReporteAtendidos generarReporte();
}
