package cr.ulatina.dockflow.servicio;

import cr.ulatina.dockflow.demo.DatosDemostracion;
import cr.ulatina.dockflow.servicio.dto.*;
import java.util.Random;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import static cr.ulatina.dockflow.servicio.EvidenciaServicio.*;

class SimuladorPatioTest {
    static Stream<Arguments> escenarios() {
        return Stream.of(1, 3, 8, 20).flatMap(c -> Stream.of(0L, 42L, -1L, Long.MIN_VALUE, Long.MAX_VALUE)
                .map(s -> Arguments.of(c, s)));
    }

    @Test void servicioNuloEsErrorDeConfiguracion() {
        assertThrows(IllegalArgumentException.class, () -> new SimuladorPatioDeterminista(null, 0));
    }

    @Test void datasetCompletoAgotamientoRepetidoYSalidaPosterior() {
        var g = new GestorPatioLogistico(20);
        var sim = new SimuladorPatioDeterminista(g, 42);
        var datos = DatosDemostracion.crearSolicitudes();
        for (var candidato : datos) {
            var e = sim.pasoLlegada();
            assertEquals(TipoEvento.LLEGADA, e.tipo()); assertEquals(candidato, e.candidato());
            assertEquals(CodigoResultado.OK, e.resultado().codigo());
            vehiculo(ValidadorVehiculo.construir(candidato), e.resultado().valor());
            coherente(g, e.resultado());
        }
        var antes = g.obtenerEstado(); var historia = g.generarReporte();
        for (int i = 0; i < 3; i++) {
            var e = sim.pasoLlegada();
            assertNull(e.candidato()); assertEquals(TipoEvento.LLEGADA, e.tipo());
            assertEquals(CodigoResultado.NO_ENCONTRADO, e.resultado().codigo());
            assertEquals("Dataset de simulación agotado.", e.resultado().mensaje());
            assertNull(e.resultado().valor()); assertEquals(0, e.resultado().errores().length);
            sinCambio(g, antes, historia, e.resultado());
        }
        for (var candidato : datos) {
            var e = sim.pasoSalida(); assertEquals(TipoEvento.SALIDA, e.tipo()); assertNull(e.candidato());
            vehiculo(ValidadorVehiculo.construir(candidato), e.resultado().valor()); coherente(g, e.resultado());
        }
        antes = g.obtenerEstado(); historia = g.generarReporte();
        var vacia = sim.pasoSalida(); assertEquals(CodigoResultado.COLA_VACIA, vacia.resultado().codigo());
        sinCambio(g, antes, historia, vacia.resultado());
    }

    @Test void rechazoConsumeCandidatoYNoMutaPatio() {
        var g = new GestorPatioLogistico(1); var sim = new SimuladorPatioDeterminista(g, 0);
        sim.pasoLlegada(); var antes = g.obtenerEstado(); var historia = g.generarReporte();
        var lleno = sim.pasoLlegada(); assertEquals("DF-002", lleno.candidato().placa());
        assertEquals(CodigoResultado.COLA_LLENA, lleno.resultado().codigo());
        sinCambio(g, antes, historia, lleno.resultado());
        sim.pasoSalida(); assertEquals("DF-003", sim.pasoLlegada().candidato().placa());
        sim.reiniciarSemilla(0); sim.pasoLlegada(); sim.pasoLlegada();
        antes = g.obtenerEstado(); historia = g.generarReporte();
        var duplicado = sim.pasoLlegada(); assertEquals(CodigoResultado.PLACA_DUPLICADA, duplicado.resultado().codigo());
        assertEquals("DF-003", duplicado.candidato().placa()); sinCambio(g, antes, historia, duplicado.resultado());
        sim.pasoSalida(); assertEquals("DF-004", sim.pasoLlegada().candidato().placa());
    }

    @Test void semillaReiniciaCursorPeroConservaPatioEHistorial() {
        var g = new GestorPatioLogistico(3); var sim = new SimuladorPatioDeterminista(g, 42);
        sim.pasoLlegada(); sim.pasoSalida(); sim.pasoLlegada();
        var antes = g.obtenerEstado(); var historia = g.generarReporte();
        sim.reiniciarSemilla(Long.MIN_VALUE); estado(antes, g.obtenerEstado()); reporte(historia, g.generarReporte());
        var e = sim.pasoLlegada(); assertEquals("DF-001", e.candidato().placa());
        assertEquals(CodigoResultado.OK, e.resultado().codigo());
        sim.reiniciarSemilla(42); antes = g.obtenerEstado(); historia = g.generarReporte();
        e = sim.pasoLlegada(); assertEquals(CodigoResultado.PLACA_DUPLICADA, e.resultado().codigo());
        sinCambio(g, antes, historia, e.resultado());
    }

    /** Oráculo de elección: Random separado y servicio manual, sin usar otro simulador. */
    @ParameterizedTest @MethodSource("escenarios")
    void secuenciaExactaConIntervencionesYReinicios(int capacidad, long semilla) {
        var real = new GestorPatioLogistico(capacidad); var manual = new GestorPatioLogistico(capacidad);
        var sim = new SimuladorPatioDeterminista(real, semilla); var random = new Random(semilla);
        var datos = DatosDemostracion.crearSolicitudes(); int q = 0;
        for (int i = 0; i < 300; i++) {
            if (i == 40 || i == 140) { // Reset del patio no modifica cursor ni PRNG.
                real.reiniciar(capacidad); manual.reiniciar(capacidad);
            }
            if (i == 70) { real.reiniciar(0); manual.reiniciar(0); }
            if (i == 100 || i == 200) { // Sólo semilla: historial y espera permanecen.
                var antes = real.obtenerEstado(); var historia = real.generarReporte();
                sim.reiniciarSemilla(semilla); random = new Random(semilla); q = 0;
                estado(antes, real.obtenerEstado()); reporte(historia, real.generarReporte());
            }
            if (i == 50 || i == 150) { real.cargarDatosDemostracion(); manual.cargarDatosDemostracion(); }
            // Llegadas/salidas explícitas no consumen PRNG. El resto consume un booleano, incluso agotado.
            boolean llegada = i % 11 == 0 || (i % 11 != 1 && random.nextBoolean());
            var antes = real.obtenerEstado(); var historia = real.generarReporte();
            EventoSimulacion e = i % 11 == 0 ? sim.pasoLlegada() : i % 11 == 1 ? sim.pasoSalida() : sim.pasoAleatorio();
            assertEquals(llegada ? TipoEvento.LLEGADA : TipoEvento.SALIDA, e.tipo());
            Resultado<?> esperado;
            if (!llegada) { esperado = manual.llamarSiguiente(); assertNull(e.candidato()); }
            else if (q < datos.length) {
                var candidato = datos[q++]; assertEquals(candidato, e.candidato());
                esperado = manual.registrarVehiculo(candidato);
            } else {
                assertNull(e.candidato());
                esperado = Resultado.rechazo(CodigoResultado.NO_ENCONTRADO,
                        "Dataset de simulación agotado.", manual.obtenerEstado());
            }
            assertEquals(esperado.codigo(), e.resultado().codigo());
            assertEquals(esperado.mensaje(), e.resultado().mensaje());
            assertEquals(esperado.exito(), e.resultado().exito()); assertEquals(0, e.resultado().errores().length);
            vehiculo((cr.ulatina.dockflow.modelo.Vehiculo) esperado.valor(), e.resultado().valor());
            estado(manual.obtenerEstado(), e.resultado().estado()); coherente(real, e.resultado());
            reporte(manual.generarReporte(), real.generarReporte());
            if (!e.resultado().exito()) sinCambio(real, antes, historia, e.resultado());
        }
    }
}
