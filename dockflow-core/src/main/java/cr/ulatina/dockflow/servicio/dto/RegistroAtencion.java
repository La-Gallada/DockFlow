package cr.ulatina.dockflow.servicio.dto;

import cr.ulatina.dockflow.modelo.Vehiculo;

/**
 * Atención histórica inmutable. El servicio garantiza índice menor que capacidad histórica.
 * @param orden orden cronológico base uno
 * @param vehiculo vehículo no nulo; reingresos pueden repetir placa
 * @param indiceFisicoLiberado índice del arreglo al atender
 */
public record RegistroAtencion(int orden, Vehiculo vehiculo, int indiceFisicoLiberado) {
    /** @throws IllegalArgumentException ante orden, índice o vehículo inválidos */
    public RegistroAtencion {
        ValidacionDto.exigir(orden >= 1, "El orden comienza en uno.");
        ValidacionDto.exigir(vehiculo != null, "El vehículo es obligatorio.");
        ValidacionDto.indice(indiceFisicoLiberado);
    }
}
