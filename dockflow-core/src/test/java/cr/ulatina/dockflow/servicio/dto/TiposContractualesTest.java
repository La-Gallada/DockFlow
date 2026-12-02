package cr.ulatina.dockflow.servicio.dto;

import cr.ulatina.dockflow.modelo.Vehiculo;
import cr.ulatina.dockflow.servicio.PatioLogisticoService;
import cr.ulatina.dockflow.servicio.SimuladorPatio;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static cr.ulatina.dockflow.servicio.dto.EstadosDePrueba.*;
import static org.junit.jupiter.api.Assertions.*;

class TiposContractualesTest {
    static Arguments caso(String n, Executable e) { return Arguments.of(n, e); }
    static Stream<Arguments> invalidos() {
        return Stream.of(
            caso("ErrorCampo null", () -> new ErrorCampo(null, "Error")),
            caso("ErrorCampo mensaje null", () -> new ErrorCampo(CampoVehiculo.PLACA, null)),
            caso("ErrorCampo mensaje vacío", () -> new ErrorCampo(CampoVehiculo.PLACA, "")),
            caso("ErrorCampo mensaje Unicode blank", () -> new ErrorCampo(CampoVehiculo.PLACA, "\u2003")),
            caso("Celda índice negativo", () -> new CeldaArreglo(-1, null, false, false, false, false, -1)),
            caso("Celda índice superior", () -> new CeldaArreglo(20, null, false, false, false, false, -1)),
            caso("I10 ocupada null", () -> new CeldaArreglo(0, null, true, true, true, true, 0)),
            caso("I10 libre con vehículo", () -> new CeldaArreglo(0, vehiculo('A'), false, true, true, false, -1)),
            caso("Celda posición negativa ocupada", () -> new CeldaArreglo(0, vehiculo('A'), true, true, false, true, -1)),
            caso("Celda posición superior", () -> new CeldaArreglo(0, vehiculo('A'), true, true, false, true, 20)),
            caso("I9 libre con posición", () -> new CeldaArreglo(0, null, false, true, true, false, 0)),
            caso("I8 libre último", () -> new CeldaArreglo(0, null, false, true, true, true, -1)),
            caso("Busqueda null", () -> new ResultadoBusqueda(null, 0, 0)),
            caso("Busqueda físico negativo", () -> new ResultadoBusqueda(vehiculo('A'), -1, 0)),
            caso("Busqueda físico superior", () -> new ResultadoBusqueda(vehiculo('A'), 20, 0)),
            caso("Busqueda lógico negativo", () -> new ResultadoBusqueda(vehiculo('A'), 0, -1)),
            caso("Busqueda lógico superior", () -> new ResultadoBusqueda(vehiculo('A'), 0, 20)),
            caso("Atención orden", () -> new RegistroAtencion(0, vehiculo('A'), 0)),
            caso("Atención null", () -> new RegistroAtencion(1, null, 0)),
            caso("Atención índice negativo", () -> new RegistroAtencion(1, vehiculo('A'), -1)),
            caso("Atención índice superior", () -> new RegistroAtencion(1, vehiculo('A'), 20)),
            caso("Reporte total negativo", () -> new ReporteAtendidos(-1, new RegistroAtencion[0], "")),
            caso("Reporte registros null", () -> new ReporteAtendidos(0, null, "")),
            caso("Reporte texto null", () -> new ReporteAtendidos(0, new RegistroAtencion[0], null)),
            caso("Reporte longitud", () -> new ReporteAtendidos(1, new RegistroAtencion[0], "")),
            caso("Reporte elemento null", () -> new ReporteAtendidos(1, new RegistroAtencion[]{null}, "")),
            caso("Reporte orden", () -> new ReporteAtendidos(1, new RegistroAtencion[]{new RegistroAtencion(2, vehiculo('A'), 0)}, "")),
            caso("Evento tipo null", () -> new EventoSimulacion(null, Resultado.ok(vehiculo('A'), "OK", vacio()), null)),
            caso("Evento resultado null", () -> new EventoSimulacion(TipoEvento.SALIDA, null, null)),
            caso("Evento OK sin valor", () -> new EventoSimulacion(TipoEvento.SALIDA,
                new Resultado<Vehiculo>(true, CodigoResultado.OK, "OK", null, new ErrorCampo[0], vacio()), null))
        );
    }
    @ParameterizedTest(name = "{0}") @MethodSource("invalidos")
    void rechazaConstruccionInvalida(String nombre, Executable accion) {
        assertThrows(IllegalArgumentException.class, accion, nombre);
    }

    static Stream<Arguments> eventos() {
        return Stream.of(TipoEvento.values()).flatMap(tipo ->
            Stream.of(CodigoResultado.values()).flatMap(codigo ->
                Stream.of(false, true).map(candidato -> Arguments.of(tipo, codigo, candidato))));
    }
    @ParameterizedTest @MethodSource("eventos")
    void matrizCompletaDeEventos(TipoEvento tipo, CodigoResultado codigo, boolean disponible) {
        var candidato = disponible ? new SolicitudRegistro("A-01", "Carga", "Granos", "08:00", "M-01") : null;
        Resultado<Vehiculo> r = codigo == CodigoResultado.OK
                ? Resultado.ok(vehiculo('A'), "OK", vacio())
                : Resultado.rechazo(codigo, "Rechazo", vacio());
        // Tabla contractual explícita, sin ejecutar servicio ni simulador.
        String combinacion = tipo + "/" + codigo + "/" + disponible;
        boolean valida = Stream.of(
            "LLEGADA/OK/true", "LLEGADA/COLA_LLENA/true", "LLEGADA/PLACA_DUPLICADA/true",
            "LLEGADA/DATOS_INVALIDOS/true", "LLEGADA/NO_ENCONTRADO/false",
            "SALIDA/OK/false", "SALIDA/COLA_VACIA/false").anyMatch(combinacion::equals);
        if (valida) {
            var evento = assertDoesNotThrow(() -> new EventoSimulacion(tipo, r, candidato));
            assertSame(candidato, evento.candidato());
            assertSame(r, evento.resultado());
            assertEquals(tipo, evento.tipo());
        } else assertThrows(IllegalArgumentException.class, () -> new EventoSimulacion(tipo, r, candidato));
    }

    @Test void solicitudPreservaTextoCrudoSinValidador() {
        var s = new SolicitudRegistro(null, "\u0007Carga\t", "\u2003\u2003", "99:99", "\u202E");
        assertNull(s.placa());
        assertEquals("\u0007Carga\t", s.transportista());
        assertEquals("\u2003\u2003", s.mercancia());
        assertEquals("99:99", s.horaLlegada());
        assertEquals("\u202E", s.muelle());
    }

    @Test void reporteCopiaEntradaSalidaYPermiteReingreso() {
        var v = vehiculo('A');
        var entrada = new RegistroAtencion[]{new RegistroAtencion(1, v, 0), new RegistroAtencion(2, v, 1)};
        var r = new ReporteAtendidos(2, entrada, "Reporte");
        entrada[0] = null;
        assertEquals(1, r.registros()[0].orden());
        var salida = r.registros();
        salida[1] = null;
        assertEquals(2, r.registros()[1].orden());
        assertEquals(1, r.registros()[1].indiceFisicoLiberado());
        assertNotSame(r.registros(), r.registros());
        assertEquals(0, new ReporteAtendidos(0, new RegistroAtencion[0], "Sin atenciones.").total());
        assertEquals(19, new ResultadoBusqueda(v, 19, 19).indiceFisico());
        assertEquals(19, new RegistroAtencion(1, v, 19).indiceFisicoLiberado());
    }

    @Test void firmasInterfacesYConstantes() throws Exception {
        assertTrue(PatioLogisticoService.class.isInterface());
        assertTrue(SimuladorPatio.class.isInterface());
        assertEquals(8, PatioLogisticoService.class.getDeclaredMethods().length);
        assertEquals(4, SimuladorPatio.class.getDeclaredMethods().length);
        String dto = "cr.ulatina.dockflow.servicio.dto.";
        String model = "cr.ulatina.dockflow.modelo.Vehiculo";
        assertFirma(PatioLogisticoService.class, "registrarVehiculo", dto+"Resultado<"+model+">", SolicitudRegistro.class);
        assertFirma(PatioLogisticoService.class, "llamarSiguiente", dto+"Resultado<"+model+">");
        assertFirma(PatioLogisticoService.class, "consultarFrente", dto+"Resultado<"+model+">");
        assertFirma(PatioLogisticoService.class, "buscarPorPlaca", dto+"Resultado<"+dto+"ResultadoBusqueda>", String.class);
        assertFirma(PatioLogisticoService.class, "reiniciar", dto+"Resultado<java.lang.Void>", int.class);
        assertFirma(PatioLogisticoService.class, "cargarDatosDemostracion", dto+"Resultado<java.lang.Integer>");
        assertFirma(PatioLogisticoService.class, "obtenerEstado", dto+"EstadoPatio");
        assertFirma(PatioLogisticoService.class, "generarReporte", dto+"ReporteAtendidos");
        for (String nombre : new String[]{"pasoLlegada", "pasoSalida", "pasoAleatorio"})
            assertFirma(SimuladorPatio.class, nombre, dto+"EventoSimulacion");
        assertFirma(SimuladorPatio.class, "reiniciarSemilla", "void", long.class);
        assertEquals(1, PatioLogisticoService.CAPACIDAD_MINIMA);
        assertEquals(20, PatioLogisticoService.CAPACIDAD_MAXIMA);
        assertEquals(8, PatioLogisticoService.CAPACIDAD_RECOMENDADA);
        assertEquals(3, PatioLogisticoService.class.getDeclaredFields().length);
        for (var campo : PatioLogisticoService.class.getDeclaredFields()) {
            assertEquals(int.class, campo.getType());
            assertTrue(Modifier.isPublic(campo.getModifiers()));
            assertTrue(Modifier.isStatic(campo.getModifiers()));
            assertTrue(Modifier.isFinal(campo.getModifiers()));
        }
    }
    private static void assertFirma(Class<?> tipo, String nombre, String retorno, Class<?>... params) throws Exception {
        var m = tipo.getDeclaredMethod(nombre, params);
        assertTrue(Modifier.isPublic(m.getModifiers()));
        assertTrue(Modifier.isAbstract(m.getModifiers()));
        assertFalse(m.isDefault());
        assertEquals(retorno, m.getGenericReturnType().getTypeName());
    }

    @Test void tiposPublicosYVehiculoFinal() {
        Class<?>[] records = {SolicitudRegistro.class, ErrorCampo.class, Resultado.class, EstadoPatio.class,
            CeldaArreglo.class, ResultadoBusqueda.class, RegistroAtencion.class, ReporteAtendidos.class, EventoSimulacion.class};
        for (var tipo : records) {
            assertTrue(tipo.isRecord());
            assertTrue(Modifier.isPublic(tipo.getModifiers()));
        }
        assertArrayEquals(new String[]{"PLACA", "TRANSPORTISTA", "MERCANCIA", "HORA_LLEGADA", "MUELLE"},
            Arrays.stream(CampoVehiculo.values()).map(Enum::name).toArray(String[]::new));
        assertEquals(7, CodigoResultado.values().length);
        assertEquals(2, TipoEvento.values().length);
        assertTrue(Modifier.isFinal(Vehiculo.class.getModifiers()));
        for (var campo : Vehiculo.class.getDeclaredFields()) {
            if (!Modifier.isStatic(campo.getModifiers())) {
                assertTrue(Modifier.isPrivate(campo.getModifiers()));
                assertTrue(Modifier.isFinal(campo.getModifiers()));
            }
        }
        assertFalse(Arrays.stream(Vehiculo.class.getDeclaredMethods()).anyMatch(m -> m.getName().startsWith("set")));
    }
}
