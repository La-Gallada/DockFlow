package cr.ulatina.dockflow.servicio.dto;

import cr.ulatina.dockflow.modelo.Vehiculo;

/**
 * Celda física: valida I10 y rangos locales; el contexto I7-I9 lo valida EstadoPatio.
 * FRENTE y FIN pueden coincidir incluso en una celda libre.
 * @param indice índice físico base cero
 * @param vehiculo null exclusivamente cuando libre
 * @param ocupada equivale a vehiculo != null
 * @param esFrente bandera del puntero frente
 * @param esFin bandera de siguiente inserción
 * @param esUltimo sólo posible si ocupada
 * @param posicionLogica base cero si ocupada, -1 si libre
 */
public record CeldaArreglo(int indice, Vehiculo vehiculo, boolean ocupada, boolean esFrente,
                           boolean esFin, boolean esUltimo, int posicionLogica) {
    /** Valida la ocupación y los índices locales de la celda en O(1).
     * @throws IllegalArgumentException ante incoherencia local */
    public CeldaArreglo {
        ValidacionDto.indice(indice);
        ValidacionDto.exigir(ocupada == (vehiculo != null), "I10: ocupación y vehículo incoherentes.");
        if (ocupada) {
            ValidacionDto.indice(posicionLogica);
        } else {
            ValidacionDto.exigir(posicionLogica == -1 && !esUltimo,
                    "Celda libre con posición o último inválidos.");
        }
    }
}
