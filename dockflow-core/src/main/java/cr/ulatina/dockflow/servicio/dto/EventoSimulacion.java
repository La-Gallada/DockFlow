package cr.ulatina.dockflow.servicio.dto;

import cr.ulatina.dockflow.modelo.Vehiculo;

/**
 * Intento de simulación; no implementa cursor ni generador.
 * La correspondencia del candidato con el dataset y con un éxito se prueba en M07.
 * @param tipo LLEGADA o SALIDA, no nulo
 * @param resultado resultado no nulo; éxito exige vehículo
 * @param candidato llegada intentada, incluso rechazada; null en salida o agotamiento
 */
public record EventoSimulacion(TipoEvento tipo, Resultado<Vehiculo> resultado, SolicitudRegistro candidato) {
    /** Valida la combinación de tipo, resultado y candidato en O(1).
     * @throws IllegalArgumentException ante combinación de tipo, código o candidato inválida */
    public EventoSimulacion {
        ValidacionDto.exigir(tipo != null && resultado != null, "Tipo y resultado son obligatorios.");
        CodigoResultado codigo = resultado.codigo();
        ValidacionDto.exigir(codigo != CodigoResultado.OK || resultado.valor() != null,
                "Un evento exitoso requiere vehículo.");
        if (tipo == TipoEvento.SALIDA) {
            ValidacionDto.exigir(candidato == null, "SALIDA no admite candidato.");
            ValidacionDto.exigir(codigo == CodigoResultado.OK || codigo == CodigoResultado.COLA_VACIA,
                    "Código no permitido para SALIDA.");
        } else if (candidato == null) {
            ValidacionDto.exigir(codigo == CodigoResultado.NO_ENCONTRADO,
                    "LLEGADA sin candidato sólo representa agotamiento.");
        } else {
            ValidacionDto.exigir(codigo == CodigoResultado.OK || codigo == CodigoResultado.COLA_LLENA
                    || codigo == CodigoResultado.PLACA_DUPLICADA || codigo == CodigoResultado.DATOS_INVALIDOS,
                    "Código no permitido para llegada con candidato.");
        }
    }
}
