package cr.ulatina.dockflow.servicio;

import cr.ulatina.dockflow.servicio.dto.EventoSimulacion;

/**
 * Contrato v1.0 de simulación por pasos, sin bucles, hilos ni reloj.
 * Implementado por SimuladorPatioDeterminista; esta interfaz define las operaciones.
 */
public interface SimuladorPatio {
    /** Intenta la siguiente llegada del dataset, sin bucles automáticos.
     * @return intento de llegada; consume candidato incluso si es rechazado */
    EventoSimulacion pasoLlegada();
    /** Intenta atender el frente mediante el servicio asociado.
     * @return intento de atención, incluso si la cola está vacía */
    EventoSimulacion pasoSalida();
    /** Elige llegada o salida usando el generador de la sesión.
     * @return un intento elegido por un único nextBoolean: true llegada, false salida */
    EventoSimulacion pasoAleatorio();
    /**
     * Reinicia generador y cursor, sin cambiar patio ni historial.
     * @param semilla cualquier long
     */
    void reiniciarSemilla(long semilla);
}
