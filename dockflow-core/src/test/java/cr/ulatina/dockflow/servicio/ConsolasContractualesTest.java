package cr.ulatina.dockflow.servicio;

import cr.ulatina.dockflow.consola.CentroDistribucionColaCircular;
import cr.ulatina.dockflow.consola.PruebaConsola;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

/** Ejecuta consumidores reales con entrada controlada; restaura recursos globales. */
class ConsolasContractualesTest {
    private static String ejecutar(String entrada, boolean menu) {
        var in=System.in; var out=System.out; var bytes=new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(entrada.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(bytes,true,StandardCharsets.UTF_8));
            if(menu) CentroDistribucionColaCircular.main(new String[0]); else PruebaConsola.main(new String[0]);
            return bytes.toString(StandardCharsets.UTF_8);
        } finally { System.setIn(in);System.setOut(out); }
    }
    @ParameterizedTest @ValueSource(strings={"","no entero\n","1\n","1\nA-01\n","7\n","7\nabc\n"})
    void eofEInputIncompletoTerminanSinExcepcion(String entrada) {
        assertDoesNotThrow(()->ejecutar(entrada,true));
    }
    @Test void menuUsaValidadorYRootEnLocaleTurco() {
        Locale previo=Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            String salida=ejecutar("7\n3\n1\n i-01 \nTransporte\nCafé\n08:05\nm-01\n3\n1\nA-01\nTransporte\nCafé\n24:00\nM-01\n0\n",true);
            assertTrue(salida.contains("I-01"));assertFalse(salida.contains("İ-01"));
            assertTrue(salida.contains("Use una hora válida en formato HH:mm."));
            assertTrue(salida.contains("Saliendo"));
        } finally {Locale.setDefault(previo);}
    }
    @Test void demoConservaEscenariosYReporteContractual() {
        String salida=ejecutar("",false);
        for(String cp:new String[]{"CP-01","CP-02","CP-03","CP-04"}) assertTrue(salida.contains(cp));
        assertTrue(salida.contains("La cola está llena."));
        assertTrue(salida.contains("REPORTE DE ATENDIDOS\nTotal: 4\n"));
        assertTrue(salida.contains("DF-004"));
    }
}
