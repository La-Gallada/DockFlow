package cr.ulatina.dockflow.servicio.dto;

import java.util.Locale;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

/** Comprueba las premisas Java de AUD-01/02/17, no implementa ni ejecuta el validador M06. */
class PoliticaUnicodeTest {
    static Stream<Arguments> espacios() {
        return Stream.of(
            Arguments.of("", true), Arguments.of("  ", true),
            Arguments.of("\u2003\u2003", true), Arguments.of("\u3000", true),
            Arguments.of("\u2028", true), Arguments.of("\u1680", true),
            Arguments.of("\u00A0\u00A0", false), Arguments.of("\u2007", false),
            Arguments.of("\u202F", false));
    }
    @ParameterizedTest @MethodSource("espacios")
    void isBlankNoAbarcaTodosLosSeparadores(String crudo, boolean blankJava) {
        assertEquals(blankJava, crudo.isBlank());
        assertTrue(crudo.codePoints().allMatch(cp -> Character.isWhitespace(cp) || Character.isSpaceChar(cp)));
        // Ambos grupos son obligatorios por la política documentada, sin normalizar todavía.
        var solicitud = new SolicitudRegistro(crudo, crudo, crudo, crudo, crudo);
        assertEquals(crudo, solicitud.transportista());
    }
    static Stream<String> controles() {
        return Stream.of("\u0007Carga", "Carga\t", "\t", "\r\n", "\u007f", "\u0085");
    }
    @ParameterizedTest @MethodSource("controles")
    void controlesSeDetectanEnCrudo(String crudo) {
        assertTrue(crudo.codePoints().anyMatch(Character::isISOControl));
        assertEquals(crudo, new SolicitudRegistro(crudo, null, null, null, null).placa());
    }
    @Test void trimPuedeOcultarDefectoYFormatNoEsControlIso() {
        assertEquals("Carga", "\u0007Carga\t".trim());
        assertEquals(Character.FORMAT, Character.getType('\u202E'));
        assertEquals(Character.FORMAT, Character.getType('\u200B'));
        assertFalse(Character.isISOControl('\u202E'));
        assertFalse("\u202E".isBlank());
        assertTrue(Character.isHighSurrogate('\uD800'));
        assertEquals(1, "\uD83D\uDE80".codePointCount(0, 2));
    }
    @Test void normalizacionRootNoDependeDelLocaleTurco() {
        Locale anterior = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertEquals("I-01", " i-01 ".trim().toUpperCase(Locale.ROOT));
            assertFalse("ß-1".matches("[A-Za-z0-9-]+"));
            assertEquals("SS-1", "ß-1".toUpperCase(Locale.ROOT));
        } finally {
            Locale.setDefault(anterior);
        }
    }
}
