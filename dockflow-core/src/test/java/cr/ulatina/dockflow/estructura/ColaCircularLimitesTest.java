package cr.ulatina.dockflow.estructura;

import cr.ulatina.dockflow.modelo.Vehiculo;
import java.time.LocalTime;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class ColaCircularLimitesTest {
    static Vehiculo vehiculo(String placa) {
        return new Vehiculo(placa, "Carga ficticia", "Granos", LocalTime.of(8, 0), "M-01");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void rechazaCapacidadesInvalidas(int capacidad) {
        assertThrows(IllegalArgumentException.class, () -> new ColaCircularVehiculos(capacidad));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 3, 21, 64})
    void vueltasCompletasSinDesplazamientoYConLiberacion(int capacidad) {
        var cola = new ColaCircularVehiculos(capacidad);
        for (int vuelta = 0; vuelta < 5; vuelta++) {
            Vehiculo[] esperados = new Vehiculo[capacidad];
            for (int i = 0; i < capacidad; i++) {
                esperados[i] = vehiculo("T-" + vuelta + "-" + i);
                assertTrue(cola.encolar(esperados[i]));
                assertTrue(cola.invariantesValidas());
            }
            assertEquals(cola.getFrenteIndice(), cola.getFinIndice());
            assertTrue(cola.estaLlena());
            assertEquals(capacidad - 1, cola.getIndiceUltimo());
            Vehiculo[] antes = cola.obtenerSnapshotArreglo();
            assertFalse(cola.encolar(vehiculo("RECHAZADO")));
            assertThrows(IllegalArgumentException.class, () -> cola.encolar(null));
            assertArrayEquals(antes, cola.obtenerSnapshotArreglo());
            assertEquals(0, cola.getFrenteIndice());
            assertEquals(0, cola.getFinIndice());
            assertEquals(capacidad, cola.getCantidad());
            for (int i = 0; i < capacidad; i++) {
                assertSame(esperados[i], cola.consultarFrente());
                assertEquals(capacidad - i, cola.getCantidad());
                assertSame(esperados[i], cola.desencolar());
                Vehiculo[] fisico = cola.obtenerSnapshotArreglo();
                assertNull(fisico[i]);
                for (int j = i + 1; j < capacidad; j++) assertSame(esperados[j], fisico[j]);
                assertTrue(cola.invariantesValidas());
            }
            assertNull(cola.desencolar());
            assertNull(cola.consultarFrente());
            assertEquals(-1, cola.getIndiceUltimo());
            assertEquals(0, cola.getCantidad());
        }
    }

    @Test
    void busquedaExactaFifoTrasReutilizarYConDuplicadosDelMotor() {
        var cola = new ColaCircularVehiculos(3);
        var a = vehiculo("A-01");
        var b = vehiculo("B-02");
        var c = vehiculo("C-03");
        cola.encolar(a); cola.encolar(b); cola.encolar(c);
        assertSame(a, cola.desencolar());
        assertTrue(cola.encolar(vehiculo("B-02")));
        // El motor admite duplicados: debe devolver B en índice 1 antes que B en 0.
        assertEquals(1, cola.buscarPorPlaca("B-02"));
        assertEquals(2, cola.buscarPorPlaca("C-03"));
        assertEquals(0, cola.getIndiceUltimo());
        assertEquals(2, cola.obtenerPosicionLogica(0));
        assertEquals(0, cola.obtenerPosicionLogica(1));
        assertEquals(1, cola.obtenerPosicionLogica(2));
        var antes = cola.obtenerSnapshotArreglo();
        for (String clave : new String[]{null, "", "b-02", " B-02 ", "A-01", "NO-99"}) {
            assertEquals(-1, cola.buscarPorPlaca(clave));
        }
        assertArrayEquals(antes, cola.obtenerSnapshotArreglo());
        assertEquals(1, cola.getFrenteIndice());
        assertEquals(1, cola.getFinIndice());
        assertEquals(3, cola.getCantidad());
        assertSame(b, cola.desencolar());
        assertEquals(0, cola.buscarPorPlaca("B-02"));
        assertEquals(-1, cola.obtenerPosicionLogica(1));
        assertTrue(cola.invariantesValidas());
    }

    @ParameterizedTest
    @ValueSource(ints = {Integer.MIN_VALUE, -1, 3, Integer.MAX_VALUE})
    void indiceFueraDeRangoNoEncuentraPosicion(int indice) {
        assertEquals(-1, new ColaCircularVehiculos(3).obtenerPosicionLogica(indice));
    }

    @Test
    void snapshotsSonDefensivosYLimpiarRestableceTodo() {
        var cola = new ColaCircularVehiculos(3);
        var a = vehiculo("A-01");
        cola.encolar(a);
        assertThrows(IllegalArgumentException.class, () -> cola.encolar(null));
        assertSame(a, cola.consultarFrente());
        assertEquals(1, cola.getCantidad());
        assertEquals(1, cola.getFinIndice());
        var fisico = cola.obtenerSnapshotArreglo();
        var fifo = cola.obtenerEnOrdenFIFO();
        fisico[0] = null; fifo[0] = null;
        assertSame(a, cola.consultarFrente());
        cola.limpiar();
        assertEquals(0, cola.getFrenteIndice());
        assertEquals(0, cola.getFinIndice());
        assertEquals(0, cola.getCantidad());
        assertEquals(3, cola.getPosicionesLibres());
        assertEquals(-1, cola.getIndiceUltimo());
        assertEquals(-1, cola.buscarPorPlaca("A-01"));
        assertEquals(0, cola.obtenerEnOrdenFIFO().length);
        for (int i = 0; i < 3; i++) {
            assertNull(cola.obtenerSnapshotArreglo()[i]);
            assertEquals(-1, cola.obtenerPosicionLogica(i));
        }
        cola.limpiar();
        assertTrue(cola.invariantesValidas());
        assertTrue(cola.encolar(a));
        assertSame(a, cola.desencolar());
        assertTrue(cola.invariantesValidas());
    }

    @ParameterizedTest
    @ValueSource(strings = {"cantidadNegativa", "cantidadExcesiva", "frenteNegativo", "frenteExcesivo",
            "finNegativo", "finExcesivo", "formula", "residuo", "hueco"})
    void verificadorRechazaCorrupcionControladaSoloEnPruebas(String caso) throws Exception {
        var cola = new ColaCircularVehiculos(3);
        cola.encolar(vehiculo("A-01"));
        switch (caso) {
            case "cantidadNegativa" -> modificar(cola, "cantidad", -1);
            case "cantidadExcesiva" -> modificar(cola, "cantidad", 4);
            case "frenteNegativo" -> modificar(cola, "frente", -1);
            case "frenteExcesivo" -> modificar(cola, "frente", 3);
            case "finNegativo" -> modificar(cola, "fin", -1);
            case "finExcesivo" -> modificar(cola, "fin", 3);
            case "formula" -> modificar(cola, "fin", 2);
            default -> {
                Field campo = ColaCircularVehiculos.class.getDeclaredField("arreglo");
                campo.setAccessible(true);
                Vehiculo[] arreglo = (Vehiculo[]) campo.get(cola);
                if (caso.equals("residuo")) arreglo[2] = vehiculo("B-02");
                else arreglo[0] = null;
            }
        }
        assertFalse(cola.invariantesValidas(), caso);
    }

    private static void modificar(ColaCircularVehiculos cola, String nombre, int valor) throws Exception {
        Field campo = ColaCircularVehiculos.class.getDeclaredField(nombre);
        campo.setAccessible(true);
        campo.setInt(cola, valor);
    }
}
