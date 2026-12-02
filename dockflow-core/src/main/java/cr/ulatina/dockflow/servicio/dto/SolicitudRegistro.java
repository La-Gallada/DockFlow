package cr.ulatina.dockflow.servicio.dto;

/**
 * Texto crudo sin validación ni normalización; todos los componentes admiten null.
 * La validación funcional conjunta corresponde al servicio en M06.
 * @param placa placa cruda
 * @param transportista nombre ficticio crudo
 * @param mercancia mercancía cruda
 * @param horaLlegada texto de hora crudo
 * @param muelle muelle crudo
 */
public record SolicitudRegistro(String placa, String transportista, String mercancia,
                                String horaLlegada, String muelle) { }
