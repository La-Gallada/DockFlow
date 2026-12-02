package cr.ulatina.dockflow.estructura;

import cr.ulatina.dockflow.modelo.Vehiculo;
import java.util.Random;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

/** Oráculo exclusivo de test: arreglo lineal con desplazamientos, independiente del motor circular. */
class ColaCircularOraculoTest {
    static final int PASOS = 10_000;
    static Stream<Arguments> escenarios() {
        return Stream.of(1, 2, 3, 8, 21, 64).flatMap(c ->
                Stream.of(0L, 42L, 20261202L).map(s -> Arguments.of(c, s)));
    }

    @ParameterizedTest(name = "capacidad={0}, semilla={1}")
    @MethodSource("escenarios")
    void contrastaCadaOperacionConArregloLineal(int capacidad, long semilla) {
        var cola = new ColaCircularVehiculos(capacidad);
        Vehiculo[] lineal = new Vehiculo[capacidad];
        int n = 0;
        long entradas = 0, salidas = 0;
        var azar = new Random(semilla);
        for (int paso = 0; paso < PASOS; paso++) {
            String contexto = "c=" + capacidad + ", semilla=" + semilla + ", paso=" + paso;
            int operacion = azar.nextInt(100);
            if (operacion < 45) {
                var v = ColaCircularLimitesTest.vehiculo("DF-" + paso);
                boolean aceptado = n < capacidad;
                assertEquals(aceptado, cola.encolar(v), contexto);
                if (aceptado) { lineal[n++] = v; entradas++; }
            } else if (operacion < 80) {
                var esperado = n == 0 ? null : lineal[0];
                assertSame(esperado, cola.desencolar(), contexto);
                if (n > 0) {
                    for (int i = 1; i < n; i++) lineal[i - 1] = lineal[i];
                    lineal[--n] = null;
                    salidas++;
                }
            } else if (operacion < 86) {
                assertSame(n == 0 ? null : lineal[0], cola.consultarFrente(), contexto);
            } else if (operacion < 92) {
                int posicion = n == 0 ? -1 : azar.nextInt(n);
                String placa = posicion < 0 ? "AUSENTE" : lineal[posicion].getPlaca();
                int esperado = posicion < 0 ? -1 : (int) ((salidas + posicion) % capacidad);
                assertEquals(esperado, cola.buscarPorPlaca(placa), contexto);
                assertEquals(-1, cola.buscarPorPlaca("AUSENTE"), contexto);
            } else if (operacion < 98) {
                assertThrows(IllegalArgumentException.class, () -> cola.encolar(null), contexto);
            } else {
                cola.limpiar();
                for (int i = 0; i < capacidad; i++) lineal[i] = null;
                n = 0; entradas = 0; salidas = 0;
            }
            assertEquals(capacidad, cola.getCapacidad(), contexto);
            assertEquals(n, cola.getCantidad(), contexto);
            assertEquals(capacidad - n, cola.getPosicionesLibres(), contexto);
            assertEquals(n == 0, cola.estaVacia(), contexto);
            assertEquals(n == capacidad, cola.estaLlena(), contexto);
            assertEquals((int) (salidas % capacidad), cola.getFrenteIndice(), contexto);
            assertEquals((int) (entradas % capacidad), cola.getFinIndice(), contexto);
            assertEquals(n == 0 ? -1 : (int) ((entradas - 1) % capacidad), cola.getIndiceUltimo(), contexto);
            assertTrue(cola.invariantesValidas(), contexto);
            Vehiculo[] fifo = cola.obtenerEnOrdenFIFO();
            Vehiculo[] fisico = cola.obtenerSnapshotArreglo();
            assertEquals(n, fifo.length, contexto);
            assertEquals(capacidad, fisico.length, contexto);
            for (int k = 0; k < n; k++) {
                // Identidad prueba todos los campos inmutables, no equals por placa.
                assertSame(lineal[k], fifo[k], contexto);
            }
            for (int i = 0; i < capacidad; i++) {
                int k = Math.floorMod(i - (int) (salidas % capacidad), capacidad);
                assertSame(k < n ? lineal[k] : null, fisico[i], contexto);
                assertEquals(k < n ? k : -1, cola.obtenerPosicionLogica(i), contexto);
            }
        }
    }
}
