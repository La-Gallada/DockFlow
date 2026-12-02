package cr.ulatina.dockflow.servicio.dto;

import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.EnumSource;
import static cr.ulatina.dockflow.servicio.dto.EstadosDePrueba.*;
import static org.junit.jupiter.api.Assertions.*;

class ResultadoTest {
    static ErrorCampo error(CampoVehiculo c) { return new ErrorCampo(c, "Error"); }
    static Stream<Arguments> invalidos() {
        var e = vacio();
        var p = error(CampoVehiculo.PLACA);
        var m = error(CampoVehiculo.MUELLE);
        return Stream.of(
            caso("código null", () -> new Resultado<>(false, null, "Error", null, new ErrorCampo[0], e)),
            caso("mensaje null", () -> Resultado.ok(1, null, e)),
            caso("mensaje blank", () -> Resultado.ok(1, "\u2003", e)),
            caso("estado null", () -> Resultado.ok(1, "OK", null)),
            caso("éxito con rechazo", () -> new Resultado<>(true, CodigoResultado.COLA_LLENA, "X", null, new ErrorCampo[0], e)),
            caso("fallo con OK", () -> new Resultado<>(false, CodigoResultado.OK, "X", null, new ErrorCampo[0], e)),
            caso("fallo con valor", () -> new Resultado<>(false, CodigoResultado.COLA_VACIA, "X", 1, new ErrorCampo[0], e)),
            caso("errores null", () -> Resultado.datosInvalidos(null, "X", e)),
            caso("error null", () -> Resultado.datosInvalidos(new ErrorCampo[]{null}, "X", e)),
            caso("orden", () -> Resultado.datosInvalidos(new ErrorCampo[]{m, p}, "X", e)),
            caso("duplicado", () -> Resultado.datosInvalidos(new ErrorCampo[]{p, p}, "X", e)),
            caso("errores con OK", () -> new Resultado<>(true, CodigoResultado.OK, "X", 1, new ErrorCampo[]{p}, e)),
            caso("errores con otro rechazo", () -> new Resultado<>(false, CodigoResultado.COLA_LLENA, "X", null, new ErrorCampo[]{p}, e)),
            caso("ok null", () -> Resultado.ok(null, "X", e)),
            caso("rechazo OK", () -> Resultado.rechazo(CodigoResultado.OK, "X", e)),
            caso("rechazo null", () -> Resultado.rechazo(null, "X", e))
        );
    }
    static Arguments caso(String nombre, Executable accion) { return Arguments.of(nombre, accion); }

    @ParameterizedTest(name = "{0}") @MethodSource("invalidos")
    void rechazaInvariantesGenericas(String nombre, Executable accion) {
        assertThrows(IllegalArgumentException.class, accion, nombre);
    }

    @Test void fabricasYVoid() {
        var e = vacio();
        var r = Resultado.ok(3, "Tres", e);
        assertTrue(r.exito());
        assertEquals(CodigoResultado.OK, r.codigo());
        assertEquals(3, r.valor());
        assertSame(e, r.estado());
        assertEquals(0, r.errores().length);
        Resultado<Void> sinValor = Resultado.okSinValor("Reiniciado", e);
        assertTrue(sinValor.exito());
        assertNull(sinValor.valor());
        assertSame(e, sinValor.estado());
        // Límite explícito del record público: no puede conocer T borrado.
        Resultado<Integer> directo = new Resultado<>(true, CodigoResultado.OK, "OK", null, new ErrorCampo[0], e);
        assertNull(directo.valor());
    }

    @ParameterizedTest @EnumSource(value = CodigoResultado.class, names = "OK", mode = EnumSource.Mode.EXCLUDE)
    void rechazoConCadaCodigo(CodigoResultado codigo) {
        var r = Resultado.rechazo(codigo, "Rechazado", vacio());
        assertFalse(r.exito());
        assertEquals(codigo, r.codigo());
        assertNull(r.valor());
        assertEquals(0, r.errores().length);
        assertNotNull(r.estado());
    }

    @Test void copiaErroresEntradaYSalidaYAceptaTodosLosCampos() {
        ErrorCampo[] entrada = Stream.of(CampoVehiculo.values()).map(ResultadoTest::error).toArray(ErrorCampo[]::new);
        var r = Resultado.datosInvalidos(entrada, "Datos inválidos", vacio());
        entrada[0] = null;
        assertEquals(CampoVehiculo.PLACA, r.errores()[0].campo());
        var salida = r.errores();
        salida[0] = null;
        assertEquals(5, r.errores().length);
        assertNotNull(r.errores()[0]);
        assertNotSame(r.errores(), r.errores());
        assertEquals(0, Resultado.datosInvalidos(new ErrorCampo[0], "Solicitud nula", vacio()).errores().length);
    }

    @Test void constructorNoInfiereOperacion() {
        var r = Resultado.ok(vehiculo('Z'), "Atendido", vacio());
        assertEquals("Z-01", r.valor().getPlaca()); // No debe estar en el snapshot tras atender.
        assertEquals(0, r.estado().cantidad());
    }
}
