package cr.ulatina.dockflow.servicio.dto;

/**
 * Error de formulario; no interpreta el contenido funcional del mensaje.
 * @param campo campo no nulo
 * @param mensaje mensaje no nulo ni blank
 */
public record ErrorCampo(CampoVehiculo campo, String mensaje) {
    /** @throws IllegalArgumentException si campo o mensaje son inválidos */
    public ErrorCampo {
        ValidacionDto.exigir(campo != null, "El campo es obligatorio.");
        ValidacionDto.mensaje(mensaje);
    }
}
