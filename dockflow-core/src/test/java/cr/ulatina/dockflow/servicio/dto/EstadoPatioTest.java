package cr.ulatina.dockflow.servicio.dto;

import cr.ulatina.dockflow.modelo.Vehiculo;
import java.time.LocalTime;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import static cr.ulatina.dockflow.servicio.dto.EstadosDePrueba.*;
import static org.junit.jupiter.api.Assertions.*;

class EstadoPatioTest {
    @ParameterizedTest
    @CsvSource(value = {
        "---||0|0|-1", "A--|A|0|1|0", "AB-|AB|0|2|1", "ABC|ABC|0|0|2",
        "ABC|ABC|0|0|2", "-BC|BC|1|0|2", "DBC|BCD|1|1|0",
        "D-C|CD|2|1|0", "D--|D|0|1|0", "---||1|1|-1",
        "-||0|0|-1", "A|A|0|0|0"
    }, delimiter = '|', emptyValue = "")
    void tablaCircularYCapacidadUno(String fisico, String fifo, int frente, int fin, int ultimo) {
        // CsvSource convierte campos vacíos no citados a null.
        fifo = fifo == null ? "" : fifo;
        EstadoPatio e = estado(fisico, fifo, frente, fin, ultimo);
        assertEquals(frente, e.frente());
        assertEquals(fin, e.fin());
        assertEquals(ultimo, e.indiceUltimo());
        assertEquals(fifo.length(), e.cantidad());
        assertEquals(fisico.length() - fifo.length(), e.libres());
        var celdas = e.celdas();
        var orden = e.ordenFifo();
        for (int i = 0; i < celdas.length; i++) {
            assertEquals(fisico.charAt(i) != '-', celdas[i].ocupada());
            assertEquals(i == frente, celdas[i].esFrente());
            assertEquals(i == fin, celdas[i].esFin());
            assertEquals(i == ultimo, celdas[i].esUltimo());
            assertEquals(fisico.charAt(i) == '-' ? -1 : fifo.indexOf(fisico.charAt(i)),
                    celdas[i].posicionLogica());
        }
        for (int k = 0; k < orden.length; k++) assertEquals(fifo.charAt(k) + "-01", orden[k].getPlaca());
    }

    private static Arguments caso(String nombre, Consumer<Borrador> alterar) {
        return Arguments.of(nombre, alterar);
    }
    static Stream<Arguments> incoherencias() {
        return Stream.of(
            caso("capacidad cero", b -> b.c = 0),
            caso("capacidad superior", b -> b.c = 21),
            caso("I1 cantidad negativa", b -> b.n = -1),
            caso("I1 cantidad mayor que capacidad", b -> b.n = 4),
            caso("I2 frente negativo", b -> b.frente = -1),
            caso("I2 frente fuera", b -> b.frente = 3),
            caso("I2 fin negativo", b -> b.fin = -1),
            caso("I2 fin fuera", b -> b.fin = 3),
            caso("I2 fórmula fin", b -> b.fin = 0),
            caso("I3 ocupación fuera de segmento", b ->
                b.celdas[2] = new CeldaArreglo(2, vehiculo('C'), true, false, true, false, 2)),
            caso("I3 referencia ausente dentro de segmento", b ->
                b.celdas[0] = new CeldaArreglo(0, null, false, true, false, false, -1)),
            caso("I4 orden invertido", b -> b.fifo = new Vehiculo[]{vehiculo('B'), vehiculo('A')}),
            caso("I5 último incorrecto", b -> b.ultimo = 0),
            caso("I6 libres", b -> b.libres = 0),
            caso("I6 llena", b -> b.llena = true),
            caso("I6 vacia", b -> b.vacia = true),
            caso("I6 total", b -> b.total = -1),
            caso("I6 longitud física", b -> b.celdas = new CeldaArreglo[2]),
            caso("I6 longitud lógica", b -> b.fifo = new Vehiculo[1]),
            caso("I6 índice de celda", b ->
                b.celdas[0] = new CeldaArreglo(1, vehiculo('A'), true, true, false, false, 0)),
            caso("I7 frente falso", b ->
                b.celdas[0] = new CeldaArreglo(0, vehiculo('A'), true, false, false, false, 0)),
            caso("I7 fin falso", b ->
                b.celdas[2] = new CeldaArreglo(2, null, false, false, false, false, -1)),
            caso("I7 fin adicional", b ->
                b.celdas[0] = new CeldaArreglo(0, vehiculo('A'), true, true, true, false, 0)),
            caso("I8 último ausente", b ->
                b.celdas[1] = new CeldaArreglo(1, vehiculo('B'), true, false, false, false, 1)),
            caso("I8 último adicional", b ->
                b.celdas[0] = new CeldaArreglo(0, vehiculo('A'), true, true, false, true, 0)),
            caso("I9 posición incorrecta", b ->
                b.celdas[0] = new CeldaArreglo(0, vehiculo('A'), true, true, false, false, 1)),
            caso("arreglo físico null", b -> b.celdas = null),
            caso("arreglo lógico null", b -> b.fifo = null),
            caso("celda null", b -> b.celdas[0] = null),
            caso("vehículo FIFO null", b -> b.fifo[0] = null)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("incoherencias")
    void rechazaInvariante(String nombre, Consumer<Borrador> alterar) {
        var b = new Borrador();
        alterar.accept(b);
        assertThrows(IllegalArgumentException.class, b::construir, nombre);
    }

    static Stream<Arguments> camposDiferentes() {
        return Stream.of(
            Arguments.of("placa", new Vehiculo("Z-01", "Carga ficticia", "Granos", LocalTime.of(8, 0), "M-01")),
            Arguments.of("transportista", new Vehiculo("A-01", "Otro", "Granos", LocalTime.of(8, 0), "M-01")),
            Arguments.of("mercancia", new Vehiculo("A-01", "Carga ficticia", "Papel", LocalTime.of(8, 0), "M-01")),
            Arguments.of("hora", new Vehiculo("A-01", "Carga ficticia", "Granos", LocalTime.of(9, 0), "M-01")),
            Arguments.of("muelle", new Vehiculo("A-01", "Carga ficticia", "Granos", LocalTime.of(8, 0), "M-02"))
        );
    }
    @ParameterizedTest(name = "I11: {0}")
    @MethodSource("camposDiferentes")
    void i11ComparaTodosLosCampos(String campo, Vehiculo distinto) {
        var b = new Borrador();
        if (!campo.equals("placa")) assertEquals(b.fifo[0], distinto, "equals por placa oculta la diferencia");
        b.fifo[0] = distinto;
        assertThrows(IllegalArgumentException.class, b::construir);
    }

    @Test void copiasDeEntradaYSalida() {
        var b = new Borrador();
        var e = b.construir();
        b.celdas[0] = null;
        b.fifo[0] = null;
        assertEquals("A-01", e.celdas()[0].vehiculo().getPlaca());
        assertEquals("A-01", e.ordenFifo()[0].getPlaca());
        var c = e.celdas();
        var o = e.ordenFifo();
        c[0] = null;
        o[0] = null;
        assertNotNull(e.celdas()[0]);
        assertNotNull(e.ordenFifo()[0]);
        assertNotSame(e.celdas(), e.celdas());
        assertNotSame(e.ordenFifo(), e.ordenFifo());
    }

    @Test void admiteLimiteSuperiorYNoInfiereHistorial() {
        String vacias = "-".repeat(20);
        EstadoPatio e = estado(vacias, "", 19, 19, -1);
        assertEquals(20, e.capacidad());
        assertTrue(e.celdas()[19].esFrente());
        assertTrue(e.celdas()[19].esFin());
    }

    @Test void igualdadSemanticaNoExigeIdentidadYUnicidadEsDelServicio() {
        var a = vehiculo('A');
        var c = new CeldaArreglo[]{
            new CeldaArreglo(0, a, true, true, true, false, 0),
            new CeldaArreglo(1, vehiculo('A'), true, false, false, true, 1)
        };
        assertDoesNotThrow(() -> new EstadoPatio(2, 2, 0, 0, 0, 1, true, false,
                c, new Vehiculo[]{vehiculo('A'), vehiculo('A')}, 0));
    }
}
