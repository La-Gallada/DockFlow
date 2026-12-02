package cr.ulatina.dockflow.servicio;

import cr.ulatina.dockflow.demo.DatosDemostracion;
import cr.ulatina.dockflow.servicio.dto.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import static cr.ulatina.dockflow.servicio.EvidenciaServicio.*;

class DatosDemostracionTest {
    @Test void quinceFilasExactasUnicasYValidasConArregloNuevo() {
        // Fixture de especificación en test; la única definición productiva es DatosDemostracion.
        String[] transportistas={"Carga Norte","Carga Sur","Ruta Este","Ruta Oeste","Puerto Azul","Valle Verde",
            "Sierra Clara","Costa Dorada","Camino Central","Transporte Roble","Transporte Cedro","Transporte Pino",
            "Ruta del Sol","Ruta de Luna","Patio Horizonte"};
        String[] mercancias={"Granos","Frutas","Papel","Madera","Envases","Verduras","Textiles","Herramientas",
            "Libros","Cerámica","Café","Cacao","Empaques","Semillas","Repuestos"};
        String[] horas={"08:00","08:05","08:10","08:15","08:20","08:25","08:30","08:35","08:40","08:45","08:50","08:55","09:00","09:05","09:10"};
        var datos=DatosDemostracion.crearSolicitudes(); var otros=DatosDemostracion.crearSolicitudes();
        assertNotSame(datos,otros); assertEquals(15,datos.length); var g=new GestorPatioLogistico(20);
        for(int i=0;i<15;i++) {
            var s=datos[i]; assertEquals("DF-"+String.format(java.util.Locale.ROOT,"%03d",i+1),s.placa());
            assertEquals(transportistas[i],s.transportista()); assertEquals(mercancias[i],s.mercancia());
            assertEquals(horas[i],s.horaLlegada()); assertEquals("M-0"+(i%4+1),s.muelle());
            assertEquals(0,ValidadorVehiculo.validar(s).length);
            assertEquals(CodigoResultado.OK,g.registrarVehiculo(s).codigo());
            for(int j=0;j<i;j++) assertNotEquals(datos[j].placa(),s.placa());
        }
        datos[0]=null; assertNotNull(otros[0]); assertNotNull(DatosDemostracion.crearSolicitudes()[0]);
    }
    @ParameterizedTest @ValueSource(ints={1,3,8,20})
    void cargaRepetidaRespetaCapacidadYCodigos(int c) {
        var g=new GestorPatioLogistico(c); var r=g.cargarDatosDemostracion(); int n=Math.min(c,15);
        assertEquals(CodigoResultado.OK,r.codigo()); assertEquals(n,r.valor());
        assertEquals("Se incorporaron "+n+" vehículos de demostración.",r.mensaje()); coherente(g,r);
        var esperados=DatosDemostracion.crearSolicitudes(); var fifo=r.estado().ordenFifo();
        for(int i=0;i<n;i++) vehiculo(ValidadorVehiculo.construir(esperados[i]),fifo[i]);
        var antes=g.obtenerEstado(); var h=g.generarReporte(); var repetida=g.cargarDatosDemostracion();
        assertEquals(c<=15?CodigoResultado.COLA_LLENA:CodigoResultado.PLACA_DUPLICADA,repetida.codigo());
        assertEquals(c<=15?"La cola está llena.":"Todos los vehículos de demostración están en espera.",repetida.mensaje());
        assertNull(repetida.valor()); assertEquals(0,repetida.errores().length); sinCambio(g,antes,h,repetida);
    }
    @Test void cargaParcialOmiteDuplicadosNoReemplazaNiCambiaHistorial() {
        var g=new GestorPatioLogistico(5); g.registrarVehiculo(solicitud("H-01"));g.llamarSiguiente();
        g.registrarVehiculo(solicitud("X-01"));
        var personalizado=new SolicitudRegistro("DF-002","Otro transportista","Otra carga","23:59","M-99");
        g.registrarVehiculo(personalizado); var h=g.generarReporte(); var r=g.cargarDatosDemostracion();
        assertEquals(3,r.valor()); assertEquals(CodigoResultado.OK,r.codigo()); coherente(g,r); reporte(h,g.generarReporte());
        var fifo=r.estado().ordenFifo(); String[] placas={"X-01","DF-002","DF-001","DF-003","DF-004"};
        for(int i=0;i<5;i++) assertEquals(placas[i],fifo[i].getPlaca());
        vehiculo(ValidadorVehiculo.construir(personalizado),fifo[1]);
    }
    @Test void cargaReingresaAtendidoDesdeFilaCeroSinCursor() {
        var g=new GestorPatioLogistico(8); g.cargarDatosDemostracion();
        var atendido=g.llamarSiguiente().valor(); assertEquals("DF-001",atendido.getPlaca());
        var h=g.generarReporte(); var r=g.cargarDatosDemostracion(); assertEquals(1,r.valor());
        assertEquals("DF-001",r.estado().ordenFifo()[7].getPlaca()); reporte(h,g.generarReporte());
        assertEquals(0,g.buscarPorPlaca("DF-001").valor().indiceFisico());
    }

    @ParameterizedTest @ValueSource(ints={8,20})
    void cargaRechazadaConHistorialNoMuta(int c) {
        var g=new GestorPatioLogistico(c);
        g.registrarVehiculo(solicitud("H-01"));g.llamarSiguiente();g.cargarDatosDemostracion();
        var antes=g.obtenerEstado();var h=g.generarReporte();var r=g.cargarDatosDemostracion();
        assertEquals(c==8?CodigoResultado.COLA_LLENA:CodigoResultado.PLACA_DUPLICADA,r.codigo());
        sinCambio(g,antes,h,r);
    }
}
