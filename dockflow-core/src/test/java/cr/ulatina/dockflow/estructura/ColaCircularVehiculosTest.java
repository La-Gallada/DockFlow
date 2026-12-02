package cr.ulatina.dockflow.estructura;

import cr.ulatina.dockflow.modelo.Vehiculo;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Caracterización básica del comportamiento original; no define el contrato de M04. */
class ColaCircularVehiculosTest {
    private Vehiculo vehiculo(String placa) {
        return new Vehiculo(placa, "Transportista ficticio", "Carga", LocalTime.of(8, 0), "M-01");
    }

    @Test
    void iniciaVaciaConCapacidadFija() {
        var cola = new ColaCircularVehiculos(3);
        assertEquals(3, cola.getCapacidad());
        assertEquals(0, cola.getCantidad());
        assertEquals(3, cola.getPosicionesLibres());
        assertTrue(cola.estaVacia());
        assertFalse(cola.estaLlena());
        assertNull(cola.consultarFrente());
        assertNull(cola.desencolar());
    }

    @Test
    void encolaConsultaYDesencolaLaMismaInstancia() {
        var cola = new ColaCircularVehiculos(3);
        var a = vehiculo("A-01");
        assertTrue(cola.encolar(a));
        assertSame(a, cola.consultarFrente());
        assertEquals(1, cola.getCantidad());
        assertSame(a, cola.desencolar());
        assertTrue(cola.estaVacia());
        assertNull(cola.consultarFrente());
    }

    @Test
    void cp01RechazaUnCuartoVehiculoSinAlterarLaColaLlena() {
        var cola = new ColaCircularVehiculos(3);
        var a = vehiculo("A-01");
        var b = vehiculo("B-02");
        var c = vehiculo("C-03");
        assertTrue(cola.encolar(a));
        assertTrue(cola.encolar(b));
        assertTrue(cola.encolar(c));
        assertFalse(cola.encolar(vehiculo("D-04")));
        assertTrue(cola.estaLlena());
        assertEquals(3, cola.getCantidad());
        assertEquals(0, cola.getPosicionesLibres());
        assertArrayEquals(new Vehiculo[]{a, b, c}, cola.obtenerEnOrdenFIFO());
    }

    @Test
    void cp02ReutilizaLaPosicionLiberadaAlDarLaVuelta() {
        var cola = new ColaCircularVehiculos(3);
        var a = vehiculo("A-01");
        var b = vehiculo("B-02");
        var c = vehiculo("C-03");
        var d = vehiculo("D-04");
        assertTrue(cola.encolar(a));
        assertTrue(cola.encolar(b));
        assertTrue(cola.encolar(c));
        assertSame(a, cola.desencolar());
        assertTrue(cola.encolar(d));
        assertSame(d, cola.obtenerSnapshotArreglo()[0]);
        assertEquals(1, cola.getFrenteIndice());
        assertEquals(1, cola.getFinIndice());
        assertArrayEquals(new Vehiculo[]{b, c, d}, cola.obtenerEnOrdenFIFO());
    }

    @Test
    void cp03DesencolaEnOrdenFifoDespuesDeLaReutilizacion() {
        var cola = new ColaCircularVehiculos(3);
        var a = vehiculo("A-01");
        var b = vehiculo("B-02");
        var c = vehiculo("C-03");
        var d = vehiculo("D-04");
        assertTrue(cola.encolar(a));
        assertTrue(cola.encolar(b));
        assertTrue(cola.encolar(c));
        assertSame(a, cola.desencolar());
        assertTrue(cola.encolar(d));
        assertSame(b, cola.desencolar());
        assertSame(c, cola.desencolar());
        assertSame(d, cola.desencolar());
        assertNull(cola.desencolar());
        assertTrue(cola.estaVacia());
    }

    @Test
    void cp04VaciaYVuelveALlenarLaMismaCola() {
        var cola = new ColaCircularVehiculos(3);
        for (int vuelta = 0; vuelta < 2; vuelta++) {
            var a = vehiculo("A-01");
            var b = vehiculo("B-02");
            var c = vehiculo("C-03");
            assertTrue(cola.encolar(a));
            assertTrue(cola.encolar(b));
            assertTrue(cola.encolar(c));
            assertTrue(cola.estaLlena());
            assertSame(a, cola.desencolar());
            assertSame(b, cola.desencolar());
            assertSame(c, cola.desencolar());
            assertTrue(cola.estaVacia());
            assertEquals(0, cola.getCantidad());
        }
    }
}
