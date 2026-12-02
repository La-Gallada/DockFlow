package cr.ulatina.dockflow.servicio.dto;

import cr.ulatina.dockflow.modelo.Vehiculo;
import cr.ulatina.dockflow.servicio.PatioLogisticoService;

/** Comprobaciones estructurales internas; no valida solicitudes ni reglas de negocio. */
final class ValidacionDto {
    private ValidacionDto() { }

    static void exigir(boolean condicion, String mensaje) {
        if (!condicion) throw new IllegalArgumentException(mensaje);
    }

    static void mensaje(String texto) {
        exigir(texto != null && !texto.isBlank(), "El mensaje es obligatorio.");
    }

    static void indice(int indice) {
        exigir(indice >= 0 && indice < PatioLogisticoService.CAPACIDAD_MAXIMA,
                "Índice fuera del rango contractual.");
    }

    static boolean mismoVehiculo(Vehiculo a, Vehiculo b) {
        return a != null && b != null
                && a.getPlaca().equals(b.getPlaca())
                && a.getTransportista().equals(b.getTransportista())
                && a.getMercancia().equals(b.getMercancia())
                && a.getHoraLlegada().equals(b.getHoraLlegada())
                && a.getMuelleSolicitado().equals(b.getMuelleSolicitado());
    }
}
