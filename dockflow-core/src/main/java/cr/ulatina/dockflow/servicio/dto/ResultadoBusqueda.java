package cr.ulatina.dockflow.servicio.dto;

import cr.ulatina.dockflow.modelo.Vehiculo;

/**
 * Coincidencia en espera. El servicio verifica su relación con el snapshot.
 * @param vehiculo vehículo no nulo
 * @param indiceFisico índice físico base cero
 * @param posicionLogica lugar FIFO base cero, sin -1 para ausencia
 */
public record ResultadoBusqueda(Vehiculo vehiculo, int indiceFisico, int posicionLogica) {
    /** Valida vehículo e índices de la coincidencia en O(1).
     * @throws IllegalArgumentException ante null o índices fuera de rango contractual */
    public ResultadoBusqueda {
        ValidacionDto.exigir(vehiculo != null, "El vehículo es obligatorio.");
        ValidacionDto.indice(indiceFisico);
        ValidacionDto.indice(posicionLogica);
    }
}
