package cr.ulatina.dockflow.servicio;

import cr.ulatina.dockflow.consola.ConsolaDemo;
import cr.ulatina.dockflow.demo.DatosDemostracion;
import cr.ulatina.dockflow.servicio.dto.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static cr.ulatina.dockflow.servicio.EvidenciaServicio.*;

class EscenariosIntegralesTest {
    @Test void aud07CargaPreviaOchoDuplicadosYCandidatoVisible() {
        var g = new GestorPatioLogistico(8); var sim = new SimuladorPatioDeterminista(g, 42);
        assertEquals(8, g.cargarDatosDemostracion().valor());
        var datos = DatosDemostracion.crearSolicitudes(); var antes = g.obtenerEstado(); var historia = g.generarReporte();
        for (int i = 0; i < 8; i++) {
            var e = sim.pasoLlegada(); assertEquals(datos[i], e.candidato());
            assertEquals(CodigoResultado.PLACA_DUPLICADA, e.resultado().codigo());
            sinCambio(g, antes, historia, e.resultado());
        }
        sim.pasoSalida(); var e = sim.pasoLlegada(); assertEquals("DF-009", e.candidato().placa());
        assertEquals(CodigoResultado.OK, e.resultado().codigo());
        assertEquals("DF-009", e.resultado().estado().celdas()[0].vehiculo().getPlaca());
    }

    @Test void cargaIntercaladaNoReiniciaCursorNiConsultaHistorialParaExcluir() {
        var g = new GestorPatioLogistico(3); var sim = new SimuladorPatioDeterminista(g, 42);
        sim.pasoLlegada(); sim.pasoSalida(); // DF-001 atendido.
        assertEquals(3, g.cargarDatosDemostracion().valor()); // Reingresa DF-001, DF-002, DF-003.
        assertEquals(1, g.generarReporte().total());
        var antes = g.obtenerEstado(); var historia = g.generarReporte();
        var e = sim.pasoLlegada(); assertEquals("DF-002", e.candidato().placa());
        assertEquals(CodigoResultado.PLACA_DUPLICADA, e.resultado().codigo()); sinCambio(g, antes, historia, e.resultado());
        sim.pasoSalida(); sim.pasoSalida(); sim.pasoSalida();
        assertEquals(4, g.generarReporte().total());
        assertEquals("DF-003", sim.pasoLlegada().candidato().placa());
    }

    @Test void reiniciosCoordinadosRepitenEventosPorContenido() {
        var g = new GestorPatioLogistico(3); var sim = new SimuladorPatioDeterminista(g, 42);
        EventoSimulacion[] primera = new EventoSimulacion[80];
        for (int i = 0; i < primera.length; i++) primera[i] = sim.pasoAleatorio();
        var reportePrimero = g.generarReporte();
        assertEquals(CodigoResultado.OK, g.reiniciar(3).codigo()); sim.reiniciarSemilla(42);
        for (var previo : primera) {
            var actual = sim.pasoAleatorio(); assertEquals(previo.tipo(), actual.tipo());
            assertEquals(previo.candidato(), actual.candidato());
            assertEquals(previo.resultado().codigo(), actual.resultado().codigo());
            assertEquals(previo.resultado().mensaje(), actual.resultado().mensaje());
            vehiculo(previo.resultado().valor(), actual.resultado().valor());
            estado(previo.resultado().estado(), actual.resultado().estado());
        }
        reporte(reportePrimero, g.generarReporte());
    }

    @Test void consolaFinitaReproducibleSinEntradaYConReporteCompleto() {
        String primera = ejecutarConsola(); assertEquals(primera, ejecutarConsola());
        assertTrue(primera.contains("CP-01..04")); assertTrue(primera.contains("AUD-07"));
        assertTrue(primera.contains("candidato=DF-004 COLA_LLENA"));
        assertTrue(primera.contains("candidato=DF-005 OK cantidad=3 frente=1 fin=1"));
        assertEquals(8, primera.lines().filter(l -> l.contains("PLACA_DUPLICADA")).count());
        assertTrue(primera.contains("Dataset de simulación agotado.")); assertTrue(primera.contains("COLA_VACIA"));
        assertTrue(primera.contains("Total: 15")); assertTrue(primera.contains("15 | DF-015 |"));
    }

    private static String ejecutarConsola() {
        var previo = System.out; var entrada = System.in;
        var bytes = new ByteArrayOutputStream();
        try (var salida = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(salida); System.setIn(new ByteArrayInputStream(new byte[0]));
            ConsolaDemo.main(new String[0]);
        } finally { System.setOut(previo); System.setIn(entrada); }
        return bytes.toString(StandardCharsets.UTF_8);
    }
}
