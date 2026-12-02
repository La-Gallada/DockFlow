package cr.ulatina.dockflow.servicio;

import cr.ulatina.dockflow.servicio.dto.*;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import static cr.ulatina.dockflow.servicio.EvidenciaServicio.*;

class PatioLogisticoServiceTest {
    @ParameterizedTest @ValueSource(ints={Integer.MIN_VALUE,-1,0,21,Integer.MAX_VALUE})
    void constructorRechazaConfiguracion(int c) {
        assertThrows(IllegalArgumentException.class, () -> new GestorPatioLogistico(c));
    }
    @ParameterizedTest @ValueSource(ints={1,3,8,20})
    void constructorYResetMismaCapacidad(int c) {
        var g = new GestorPatioLogistico(c);
        assertEquals(c, g.obtenerEstado().capacidad()); assertTrue(g.obtenerEstado().vacia());
        g.registrarVehiculo(solicitud("A-01")); g.llamarSiguiente(); g.registrarVehiculo(solicitud("B-02"));
        var r = g.reiniciar(c); assertEquals(CodigoResultado.OK,r.codigo()); assertTrue(r.exito());
        assertNull(r.valor()); assertEquals("Patio reiniciado.",r.mensaje()); coherente(g,r);
        assertEquals(0,r.estado().cantidad()); assertEquals(0,r.estado().frente()); assertEquals(0,r.estado().fin());
        assertEquals(-1,r.estado().indiceUltimo()); assertEquals(0,g.generarReporte().total());
        assertEquals(0,r.estado().totalAtendidos());
    }
    @ParameterizedTest @ValueSource(ints={Integer.MIN_VALUE,-1,0,21,Integer.MAX_VALUE})
    void resetInvalidoConservaEsperaEHistorial(int c) {
        var g = new GestorPatioLogistico(3);
        g.registrarVehiculo(solicitud("A-01")); g.llamarSiguiente(); g.registrarVehiculo(solicitud("B-02"));
        var antes=g.obtenerEstado(); var h=g.generarReporte(); var r=g.reiniciar(c);
        assertEquals(CodigoResultado.CAPACIDAD_INVALIDA,r.codigo()); assertNull(r.valor());
        assertEquals("La capacidad debe estar entre 1 y 20.",r.mensaje()); assertEquals(0,r.errores().length);
        sinCambio(g,antes,h,r);
    }
    @ParameterizedTest @ValueSource(strings={"nula","duplicada","llena","busquedaInvalida","ausente"})
    void rechazosSonAtomicosConHistorial(String caso) {
        var g=new GestorPatioLogistico(1); g.registrarVehiculo(solicitud("H-00")); g.llamarSiguiente();
        g.registrarVehiculo(solicitud("A-01")); var antes=g.obtenerEstado(); var h=g.generarReporte();
        Resultado<?> r=switch(caso) {
            case "nula" -> g.registrarVehiculo(null);
            case "duplicada" -> g.registrarVehiculo(solicitud(" a-01 "));
            case "llena" -> g.registrarVehiculo(solicitud("B-02"));
            case "busquedaInvalida" -> g.buscarPorPlaca(null);
            default -> g.buscarPorPlaca("Z-99");
        };
        CodigoResultado codigo=switch(caso) {
            case "nula","busquedaInvalida" -> CodigoResultado.DATOS_INVALIDOS;
            case "duplicada" -> CodigoResultado.PLACA_DUPLICADA;
            case "llena" -> CodigoResultado.COLA_LLENA;
            default -> CodigoResultado.NO_ENCONTRADO;
        };
        String mensaje=switch(caso) {
            case "nula" -> "La solicitud es obligatoria.";
            case "duplicada" -> "La placa ya está en espera.";
            case "llena" -> "La cola está llena.";
            case "busquedaInvalida" -> "Revise los campos indicados.";
            default -> "La placa no está en espera.";
        };
        assertEquals(codigo,r.codigo()); assertEquals(mensaje,r.mensaje()); assertFalse(r.exito()); assertNull(r.valor());
        assertEquals(caso.equals("busquedaInvalida")?1:0,r.errores().length); sinCambio(g,antes,h,r);
    }
    @Test void vaciaConsultasYAtencionNoCambianHistorial() {
        var g=new GestorPatioLogistico(3); g.registrarVehiculo(solicitud("A-01")); g.llamarSiguiente();
        var antes=g.obtenerEstado(); var h=g.generarReporte();
        for (var r : new Resultado<?>[]{g.llamarSiguiente(),g.consultarFrente()}) {
            assertEquals(CodigoResultado.COLA_VACIA,r.codigo()); assertEquals("La cola está vacía.",r.mensaje());
            sinCambio(g,antes,h,r);
        }
        var r=g.buscarPorPlaca("A-01"); assertEquals(CodigoResultado.NO_ENCONTRADO,r.codigo()); sinCambio(g,antes,h,r);
    }
    @Test void consultaYBusquedaExitosaNoMutanTrasWrap() {
        var g=new GestorPatioLogistico(3);
        for (String p:new String[]{"A-01","B-02","C-03"}) g.registrarVehiculo(solicitud(p));
        var atendido=g.llamarSiguiente(); assertEquals("A-01",atendido.valor().getPlaca());
        assertEquals("Vehículo atendido.",atendido.mensaje()); coherente(g,atendido);
        var entrada=g.registrarVehiculo(solicitud("D-04")); coherente(g,entrada);
        assertEquals("Vehículo registrado.",entrada.mensaje());
        var antes=g.obtenerEstado(); var h=g.generarReporte();
        var frente=g.consultarFrente(); assertEquals("B-02",frente.valor().getPlaca());
        assertEquals("Vehículo del frente consultado.",frente.mensaje()); sinCambio(g,antes,h,frente);
        var r=g.buscarPorPlaca(" d-04 "); assertEquals(CodigoResultado.OK,r.codigo());
        assertEquals("Vehículo encontrado.",r.mensaje()); assertEquals(0,r.valor().indiceFisico());
        assertEquals(2,r.valor().posicionLogica()); vehiculo(entrada.valor(),r.valor().vehiculo()); sinCambio(g,antes,h,r);
    }
    @Test void secuenciaCapacidadTresYBanderasCoincidentes() {
        var g=new GestorPatioLogistico(3);
        comprobar(g,0,0,new String[]{null,null,null},new String[]{});
        g.registrarVehiculo(solicitud("A-01")); comprobar(g,0,1,new String[]{"A-01",null,null},new String[]{"A-01"});
        g.registrarVehiculo(solicitud("B-02")); comprobar(g,0,2,new String[]{"A-01","B-02",null},new String[]{"A-01","B-02"});
        g.registrarVehiculo(solicitud("C-03")); comprobar(g,0,0,new String[]{"A-01","B-02","C-03"},new String[]{"A-01","B-02","C-03"});
        assertEquals(CodigoResultado.COLA_LLENA,g.registrarVehiculo(solicitud("D-04")).codigo());
        g.llamarSiguiente(); comprobar(g,1,0,new String[]{null,"B-02","C-03"},new String[]{"B-02","C-03"});
        g.registrarVehiculo(solicitud("D-04")); comprobar(g,1,1,new String[]{"D-04","B-02","C-03"},new String[]{"B-02","C-03","D-04"});
        g.llamarSiguiente(); comprobar(g,2,1,new String[]{"D-04",null,"C-03"},new String[]{"C-03","D-04"});
        g.llamarSiguiente(); comprobar(g,0,1,new String[]{"D-04",null,null},new String[]{"D-04"});
        g.llamarSiguiente(); comprobar(g,1,1,new String[]{null,null,null},new String[]{});
    }
    private static void comprobar(GestorPatioLogistico g,int frente,int fin,String[] fisico,String[] fifo) {
        var e=g.obtenerEstado(); assertEquals(frente,e.frente()); assertEquals(fin,e.fin());
        assertEquals(fifo.length,e.cantidad()); assertEquals(3-fifo.length,e.libres());
        assertEquals(fifo.length==0,e.vacia()); assertEquals(fifo.length==3,e.llena());
        int ultimo=fifo.length==0?-1:Math.floorMod(fin-1,3); assertEquals(ultimo,e.indiceUltimo());
        var c=e.celdas(); var f=e.ordenFifo();
        for(int i=0;i<3;i++) {
            assertEquals(i,c[i].indice()); assertEquals(fisico[i]!=null,c[i].ocupada());
            assertEquals(fisico[i],c[i].vehiculo()==null?null:c[i].vehiculo().getPlaca());
            assertEquals(i==frente,c[i].esFrente()); assertEquals(i==fin,c[i].esFin());
            assertEquals(i==ultimo,c[i].esUltimo());
            assertEquals(fisico[i]==null?-1:Math.floorMod(i-frente,3),c[i].posicionLogica());
        }
        for(int i=0;i<f.length;i++) assertEquals(fifo[i],f[i].getPlaca());
    }
    @Test void snapshotsAnterioresYArreglosDevueltosNoCambianServicio() {
        var g=new GestorPatioLogistico(1); var vacio=g.obtenerEstado();
        var r=g.registrarVehiculo(solicitud("A-01")); var lleno=r.estado();
        assertTrue(lleno.celdas()[0].esFrente()); assertTrue(lleno.celdas()[0].esFin()); assertTrue(lleno.celdas()[0].esUltimo());
        lleno.celdas()[0]=null; lleno.ordenFifo()[0]=null; estado(lleno,g.obtenerEstado());
        g.llamarSiguiente(); assertEquals(1,lleno.cantidad()); assertEquals(0,vacio.cantidad()); assertEquals(0,vacio.totalAtendidos());
        assertEquals("A-01",lleno.ordenFifo()[0].getPlaca());
        var h=g.generarReporte(); h.registros()[0]=null; assertNotNull(g.generarReporte().registros()[0]);
    }
    @Test void apiPublicaExactaSinSobrecargaAmbigua() {
        assertTrue(PatioLogisticoService.class.isAssignableFrom(GestorPatioLogistico.class));
        var metodos=Arrays.stream(GestorPatioLogistico.class.getDeclaredMethods()).filter(m->Modifier.isPublic(m.getModifiers())).toList();
        assertEquals(8,metodos.size());
        assertEquals(Set.of("registrarVehiculo","llamarSiguiente","consultarFrente","buscarPorPlaca","reiniciar",
                "cargarDatosDemostracion","obtenerEstado","generarReporte"),metodos.stream().map(m->m.getName()).collect(Collectors.toSet()));
        assertEquals(0,GestorPatioLogistico.class.getDeclaredClasses().length);
        assertEquals(CodigoResultado.DATOS_INVALIDOS,new GestorPatioLogistico(1).registrarVehiculo(null).codigo());
    }

    @ParameterizedTest @ValueSource(ints={1,20})
    void cambiaCapacidadSinArrastrarColaNiHistorial(int destino) {
        var g=new GestorPatioLogistico(3);
        g.registrarVehiculo(solicitud("A-01")); g.llamarSiguiente(); g.registrarVehiculo(solicitud("B-02"));
        var viejo=g.obtenerEstado(); var reporte=g.generarReporte(); var r=g.reiniciar(destino);
        assertEquals(CodigoResultado.OK,r.codigo()); coherente(g,r);
        assertEquals(destino,r.estado().capacidad()); assertEquals(destino,r.estado().libres());
        assertEquals(0,r.estado().cantidad()); assertEquals(0,r.estado().totalAtendidos());
        assertEquals(0,r.estado().frente()); assertEquals(0,r.estado().fin()); assertEquals(-1,r.estado().indiceUltimo());
        assertEquals(1,viejo.cantidad()); assertEquals(1,reporte.total());
        assertEquals(CodigoResultado.OK,g.registrarVehiculo(solicitud("B-02")).codigo());
    }
}
