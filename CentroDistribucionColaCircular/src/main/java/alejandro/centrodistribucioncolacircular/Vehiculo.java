
package alejandro.centrodistribucioncolacircular;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class Vehiculo {

    private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final String placa;
    private final String transportista;
    private final String mercancia;
    private final LocalTime horaLlegada;
    private final String muelleSolicitado;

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

    public String getPlaca() {
        return placa;
    }

    public String getTransportista() {
        return transportista;
    }

    public String getMercancia() {
        return mercancia;
    }

    public LocalTime getHoraLlegada() {
        return horaLlegada;
    }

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
