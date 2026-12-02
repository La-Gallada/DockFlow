package cr.ulatina.dockflow.servicio;

import cr.ulatina.dockflow.modelo.Vehiculo;
import cr.ulatina.dockflow.servicio.dto.*;
import static org.junit.jupiter.api.Assertions.*;

/** Comparaciones por contenido completo; nunca equals de arrays/records ni sólo placa. */
final class EvidenciaServicio {
    static SolicitudRegistro solicitud(String placa) {
        return new SolicitudRegistro(placa, "Transportista Ágil", "Café", "08:05", "M-01");
    }
    static void vehiculo(Vehiculo a, Vehiculo b) {
        if (a == null || b == null) { assertSame(a, b); return; }
        assertEquals(a.getPlaca(), b.getPlaca());
        assertEquals(a.getTransportista(), b.getTransportista());
        assertEquals(a.getMercancia(), b.getMercancia());
        assertEquals(a.getHoraLlegada(), b.getHoraLlegada());
        assertEquals(a.getMuelleSolicitado(), b.getMuelleSolicitado());
    }
    static void estado(EstadoPatio a, EstadoPatio b) {
        assertEquals(a.capacidad(), b.capacidad()); assertEquals(a.cantidad(), b.cantidad());
        assertEquals(a.libres(), b.libres()); assertEquals(a.frente(), b.frente()); assertEquals(a.fin(), b.fin());
        assertEquals(a.indiceUltimo(), b.indiceUltimo()); assertEquals(a.llena(), b.llena());
        assertEquals(a.vacia(), b.vacia()); assertEquals(a.totalAtendidos(), b.totalAtendidos());
        CeldaArreglo[] ac = a.celdas(), bc = b.celdas(); assertEquals(ac.length, bc.length);
        for (int i = 0; i < ac.length; i++) {
            assertEquals(ac[i].indice(), bc[i].indice()); assertEquals(ac[i].ocupada(), bc[i].ocupada());
            assertEquals(ac[i].esFrente(), bc[i].esFrente()); assertEquals(ac[i].esFin(), bc[i].esFin());
            assertEquals(ac[i].esUltimo(), bc[i].esUltimo()); assertEquals(ac[i].posicionLogica(), bc[i].posicionLogica());
            vehiculo(ac[i].vehiculo(), bc[i].vehiculo());
        }
        Vehiculo[] af = a.ordenFifo(), bf = b.ordenFifo(); assertEquals(af.length, bf.length);
        for (int i = 0; i < af.length; i++) vehiculo(af[i], bf[i]);
    }
    static void reporte(ReporteAtendidos a, ReporteAtendidos b) {
        assertEquals(a.total(), b.total()); assertEquals(a.textoPlano(), b.textoPlano());
        RegistroAtencion[] ar = a.registros(), br = b.registros(); assertEquals(ar.length, br.length);
        for (int i = 0; i < ar.length; i++) {
            assertEquals(ar[i].orden(), br[i].orden());
            assertEquals(ar[i].indiceFisicoLiberado(), br[i].indiceFisicoLiberado());
            vehiculo(ar[i].vehiculo(), br[i].vehiculo());
        }
    }
    static void sinCambio(GestorPatioLogistico g, EstadoPatio antes, ReporteAtendidos reporte, Resultado<?> r) {
        assertNotNull(r); estado(antes, g.obtenerEstado()); estado(g.obtenerEstado(), r.estado());
        reporte(reporte, g.generarReporte());
    }
    static void coherente(GestorPatioLogistico g, Resultado<?> r) { estado(g.obtenerEstado(), r.estado()); }
}
