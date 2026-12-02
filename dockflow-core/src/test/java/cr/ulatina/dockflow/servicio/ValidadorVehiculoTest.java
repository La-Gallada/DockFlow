package cr.ulatina.dockflow.servicio;

import cr.ulatina.dockflow.servicio.dto.*;
import java.util.Locale;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import static cr.ulatina.dockflow.servicio.EvidenciaServicio.*;

class ValidadorVehiculoTest {
    static Stream<Arguments> entradasCrudas() {
        String[] blancos = {null, "", "  ", "\u2003\u2003", "\u3000", "\u2028", "\u1680", "\u00a0\u00a0", "\u2007", "\u202f"};
        String[] controles = {"\t", "  \n", "\u0007Carga", "Carga\t", "\u007f", "\u0085", "\u202e", "\u200b",
                "\ud800", "\udc00", "X".repeat(41) + "\r", " \u0000 ", "\ud800X", "X\udc00"};
        return Stream.of(CampoVehiculo.values()).flatMap(c -> Stream.concat(
            Stream.of(blancos).map(s -> Arguments.of(c, s, obligatorio(c))),
            Stream.of(controles).map(s -> Arguments.of(c, s, sujeto(c) + " contiene caracteres inválidos."))));
    }
    private static String sujeto(CampoVehiculo c) {
        return switch(c) {
            case PLACA -> "La placa"; case TRANSPORTISTA -> "El transportista"; case MERCANCIA -> "La mercancía";
            case HORA_LLEGADA -> "La hora de llegada"; case MUELLE -> "El muelle";
        };
    }
    private static String obligatorio(CampoVehiculo c) {
        return sujeto(c) + ((c == CampoVehiculo.TRANSPORTISTA || c == CampoVehiculo.MUELLE) ? " es obligatorio." : " es obligatoria.");
    }
    static SolicitudRegistro cambiar(CampoVehiculo campo, String valor) {
        String[] campos = {"A-01", "Transportista", "Mercancía", "08:05", "M-01"};
        campos[campo.ordinal()] = valor;
        return new SolicitudRegistro(campos[0], campos[1], campos[2], campos[3], campos[4]);
    }
    @ParameterizedTest @MethodSource("entradasCrudas")
    void inspeccionCrudaPrecedeDuplicadoYLleno(CampoVehiculo campo, String valor, String mensaje) {
        var g = new GestorPatioLogistico(1);
        g.registrarVehiculo(solicitud("H-00")); g.llamarSiguiente(); g.registrarVehiculo(solicitud("A-01"));
        var antes = g.obtenerEstado(); var historial = g.generarReporte();
        var r = g.registrarVehiculo(cambiar(campo, valor));
        assertEquals(CodigoResultado.DATOS_INVALIDOS, r.codigo()); assertFalse(r.exito()); assertNull(r.valor());
        assertEquals("Revise los campos indicados.", r.mensaje()); assertEquals(1, r.errores().length);
        assertEquals(campo, r.errores()[0].campo()); assertEquals(mensaje, r.errores()[0].mensaje());
        sinCambio(g, antes, historial, r);
    }
    static Stream<Arguments> formatos() {
        return Stream.of(
            Arguments.of(CampoVehiculo.PLACA, "A-", "La placa debe tener entre 3 y 11 caracteres."),
            Arguments.of(CampoVehiculo.PLACA, "X".repeat(12), "La placa debe tener entre 3 y 11 caracteres."),
            Arguments.of(CampoVehiculo.PLACA, "ABCDE-1", "Formato de placa inválido."),
            Arguments.of(CampoVehiculo.PLACA, "A-1234567", "Formato de placa inválido."),
            Arguments.of(CampoVehiculo.PLACA, "ß-1", "Formato de placa inválido."),
            Arguments.of(CampoVehiculo.PLACA, "İ-1", "Formato de placa inválido."),
            Arguments.of(CampoVehiculo.PLACA, "A_1", "Formato de placa inválido."),
            Arguments.of(CampoVehiculo.TRANSPORTISTA, "a", "El transportista debe tener entre 2 y 40 caracteres."),
            Arguments.of(CampoVehiculo.TRANSPORTISTA, "a".repeat(41), "El transportista debe tener entre 2 y 40 caracteres."),
            Arguments.of(CampoVehiculo.MERCANCIA, "a", "La mercancía debe tener entre 2 y 40 caracteres."),
            Arguments.of(CampoVehiculo.MERCANCIA, "a".repeat(41), "La mercancía debe tener entre 2 y 40 caracteres."),
            Arguments.of(CampoVehiculo.MUELLE, "M-1", "Use un muelle con formato M-00."),
            Arguments.of(CampoVehiculo.MUELLE, "M-100", "Use un muelle con formato M-00."),
            Arguments.of(CampoVehiculo.MUELLE, "Ｍ-01", "Use un muelle con formato M-00."),
            Arguments.of(CampoVehiculo.MUELLE, "M-٠١", "Use un muelle con formato M-00."),
            Arguments.of(CampoVehiculo.HORA_LLEGADA, "24:00", "Use una hora válida en formato HH:mm."),
            Arguments.of(CampoVehiculo.HORA_LLEGADA, "12:60", "Use una hora válida en formato HH:mm."),
            Arguments.of(CampoVehiculo.HORA_LLEGADA, "8:05", "Use una hora válida en formato HH:mm."),
            Arguments.of(CampoVehiculo.HORA_LLEGADA, "08:05:00", "Use una hora válida en formato HH:mm."),
            Arguments.of(CampoVehiculo.HORA_LLEGADA, "٠٨:٠٥", "Use una hora válida en formato HH:mm."),
            Arguments.of(CampoVehiculo.HORA_LLEGADA, "-1:00", "Use una hora válida en formato HH:mm."));
    }
    @ParameterizedTest @MethodSource("formatos")
    void longitudYFormatoExactos(CampoVehiculo campo, String valor, String esperado) {
        inspeccionCrudaPrecedeDuplicadoYLleno(campo, valor, esperado);
    }
    static Stream<Arguments> validos() {
        return Stream.of(
            Arguments.of(CampoVehiculo.PLACA, " a-1 "), Arguments.of(CampoVehiculo.PLACA, "ABCD-123456"),
            Arguments.of(CampoVehiculo.TRANSPORTISTA, "ab"), Arguments.of(CampoVehiculo.TRANSPORTISTA, "á".repeat(40)),
            Arguments.of(CampoVehiculo.TRANSPORTISTA, "\ud83d\ude80"), Arguments.of(CampoVehiculo.MERCANCIA, "ab"),
            Arguments.of(CampoVehiculo.MERCANCIA, "é".repeat(40)), Arguments.of(CampoVehiculo.MERCANCIA, "\u00a0Café\u2003"),
            Arguments.of(CampoVehiculo.HORA_LLEGADA, "00:00"), Arguments.of(CampoVehiculo.HORA_LLEGADA, "23:59"),
            Arguments.of(CampoVehiculo.MUELLE, "m-00"), Arguments.of(CampoVehiculo.MUELLE, " M-99 "));
    }
    @ParameterizedTest @MethodSource("validos")
    void aceptaBordesValidosSinExcepcionesDelModelo(CampoVehiculo c, String v) {
        var g = new GestorPatioLogistico(1);
        var r = g.registrarVehiculo(cambiar(c, v)); assertEquals(CodigoResultado.OK, r.codigo()); coherente(g, r);
    }
    @Test void acumulaCincoErroresUnicosEnOrden() {
        var r = new GestorPatioLogistico(3).registrarVehiculo(new SolicitudRegistro(null, null, null, null, null));
        assertEquals(5, r.errores().length);
        for (int i=0; i<5; i++) {
            assertEquals(CampoVehiculo.values()[i], r.errores()[i].campo());
            assertEquals(obligatorio(CampoVehiculo.values()[i]), r.errores()[i].mensaje());
        }
    }
    @Test void normalizaRootConLocaleTurcoYConservaTexto() {
        Locale anterior = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            var g = new GestorPatioLogistico(2);
            var r = g.registrarVehiculo(new SolicitudRegistro(" i-01 ", "  Árbol i  ", "  Café  ", " 08:05 ", " m-01 "));
            assertEquals(CodigoResultado.OK, r.codigo());
            assertEquals("I-01", r.valor().getPlaca()); assertEquals("M-01", r.valor().getMuelleSolicitado());
            assertEquals("Árbol i", r.valor().getTransportista()); assertEquals("Café", r.valor().getMercancia());
            assertEquals("08:05", r.valor().getHoraLlegada().toString());
            assertEquals(CodigoResultado.OK, g.buscarPorPlaca(" i-01 ").codigo());
        } finally { Locale.setDefault(anterior); }
    }
}
