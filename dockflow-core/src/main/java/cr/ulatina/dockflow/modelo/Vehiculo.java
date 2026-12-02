
package cr.ulatina.dockflow.modelo;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Modelo inmutable original; igualdad y hash se basan en placa.
 * La validación completa de negocio corresponde al servicio.
 * Conserva la normalización original con la región predeterminada.
 */
public final class Vehiculo {

    private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final String placa;
    private final String transportista;
    private final String mercancia;
    private final LocalTime horaLlegada;
    private final String muelleSolicitado;

    /**
     * Construye el modelo validando obligatoriedad y recortando los textos.
     * Tiempo y espacio proporcionales a la longitud de los textos procesados.
     * @param placa placa no nula ni en blanco; se convierte a mayúsculas
     * @param transportista transportista no nulo ni en blanco
     * @param mercancia mercancía no nula ni en blanco
     * @param horaLlegada hora no nula
     * @param muelleSolicitado muelle no nulo ni en blanco; se convierte a mayúsculas
     * @throws IllegalArgumentException si algún texto es nulo o está en blanco
     * @throws NullPointerException si horaLlegada es nula
     */
    public Vehiculo(String placa, String transportista, String mercancia,
                    LocalTime horaLlegada, String muelleSolicitado) {
        this.placa = validarNoVacio(placa, "placa").trim().toUpperCase();
        this.transportista = validarNoVacio(transportista, "transportista").trim();
        this.mercancia = validarNoVacio(mercancia, "mercancia").trim();
        this.horaLlegada = Objects.requireNonNull(horaLlegada, "La hora de llegada es obligatoria");
        this.muelleSolicitado = validarNoVacio(muelleSolicitado, "muelleSolicitado").trim().toUpperCase();
    }

    private String validarNoVacio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El campo '" + campo + "' no puede estar vacío.");
        }
        return valor;
    }

    /** Consulta la placa en O(1).
     * @return placa almacenada, no nula
     */
    public String getPlaca() {
        return placa;
    }

    /** Consulta el transportista en O(1).
     * @return transportista almacenado, no nulo
     */
    public String getTransportista() {
        return transportista;
    }

    /** Consulta la mercancía en O(1).
     * @return mercancía almacenada, no nula
     */
    public String getMercancia() {
        return mercancia;
    }

    /** Consulta la hora inmutable en O(1).
     * @return hora de llegada, no nula
     */
    public LocalTime getHoraLlegada() {
        return horaLlegada;
    }

    /** Consulta el muelle en O(1).
     * @return muelle almacenado, no nulo
     */
    public String getMuelleSolicitado() {
        return muelleSolicitado;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehiculo otro)) return false;
        return placa.equals(otro.placa);
    }

    @Override
    public int hashCode() {
        return Objects.hash(placa);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Mercancía: %s | Llegada: %s | Muelle: %s",
                placa, transportista, mercancia, horaLlegada.format(HORA_FMT), muelleSolicitado);
    }
}
