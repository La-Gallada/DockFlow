package cr.ulatina.dockflow.servicio;

import cr.ulatina.dockflow.servicio.dto.*;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static cr.ulatina.dockflow.servicio.EvidenciaServicio.*;

class HistorialAtencionesTest {
    @Test void reporteVacioTieneFormatoExacto() {
        var g=new GestorPatioLogistico(1);
        assertEquals("REPORTE DE ATENDIDOS\nTotal: 0\nSin atenciones.\n",g.generarReporte().textoPlano());
        assertEquals(0,g.generarReporte().registros().length);
    }
    @Test void creceDesde16PorDuplicacionConReingresosEIndices() throws Exception {
        var g=new GestorPatioLogistico(3);
        Field historial=GestorPatioLogistico.class.getDeclaredField("historial"); historial.setAccessible(true);
        Field arreglo=HistorialAtenciones.class.getDeclaredField("atendidos"); arreglo.setAccessible(true);
        assertEquals(16,((RegistroAtencion[])arreglo.get(historial.get(g))).length);
        for(int i=0;i<65;i++) {
            var s=new SolicitudRegistro("A-01","Transportista "+i,"Carga "+i,"08:05","M-01");
            var entrada=g.registrarVehiculo(s); assertEquals(CodigoResultado.OK,entrada.codigo());
            var salida=g.llamarSiguiente(); assertEquals(CodigoResultado.OK,salida.codigo()); coherente(g,salida);
            assertEquals(i+1,salida.estado().totalAtendidos());
            int esperado=i<16?16:i<32?32:i<64?64:128;
            assertEquals(esperado,((RegistroAtencion[])arreglo.get(historial.get(g))).length);
        }
        var reporte=g.generarReporte(); assertEquals(65,reporte.total());
        var registros=reporte.registros();
        for(int i=0;i<65;i++) {
            assertEquals(i+1,registros[i].orden()); assertEquals(i%3,registros[i].indiceFisicoLiberado());
            var v=registros[i].vehiculo(); assertEquals("A-01",v.getPlaca());
            assertEquals("Transportista "+i,v.getTransportista()); assertEquals("Carga "+i,v.getMercancia());
            assertEquals("08:05",v.getHoraLlegada().toString()); assertEquals("M-01",v.getMuelleSolicitado());
        }
        g.reiniciar(1); assertEquals(0,g.generarReporte().total()); assertEquals(65,reporte.total());
        g.registrarVehiculo(solicitud("A-01")); g.llamarSiguiente(); assertEquals(1,g.generarReporte().registros()[0].orden());
    }
    @Test void reporteEscapaSeparadoresConAcentosYLF() {
        var g=new GestorPatioLogistico(2);
        g.registrarVehiculo(new SolicitudRegistro("A-01","Árbol|Ruta\\Norte","Café\\|Té","00:00","M-99"));
        g.llamarSiguiente();
        g.registrarVehiculo(solicitud("B-02")); g.llamarSiguiente();
        String esperado="REPORTE DE ATENDIDOS\nTotal: 2\n"
            +"1 | A-01 | Árbol\\|Ruta\\\\Norte | Café\\\\\\|Té | 00:00 | M-99 | 0\n"
            +"2 | B-02 | Transportista Ágil | Café | 08:05 | M-01 | 1\n";
        assertEquals(esperado,g.generarReporte().textoPlano());
        assertFalse(g.generarReporte().textoPlano().contains("\r"));
        var antes=g.obtenerEstado(); var h=g.generarReporte(); reporte(h,g.generarReporte()); estado(antes,g.obtenerEstado());
    }
}
