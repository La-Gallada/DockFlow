package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.servicio.dto.*;
import cr.ulatina.dockflow.modelo.Vehiculo;
import java.util.*;
import java.util.stream.Collectors;

/** Analiza snapshots observados. Nunca invoca operaciones del servicio ni reconstruye la cola. */
final class EducationalAnalyzer {
    enum Operation { INITIAL, INSERT, REMOVE, SEARCH, FRONT, RESET, DEMO }
    private record Capture(EstadoPatio state,CeldaArreglo[] cells,Vehiculo[] fifo) {
        static Capture of(EstadoPatio state){return new Capture(state,state.celdas(),state.ordenFifo());}
    }
    private Capture last;
    private boolean[] freed;
    private long sequence;
    EducationalEvent initialize(EstadoPatio state){last=Capture.of(state);freed=new boolean[state.capacidad()];return build(Operation.INITIAL,null,last);}
    EducationalEvent observe(Operation operation,Resultado<?> result){
        Capture next=Capture.of(result.estado());
        EducationalEvent event=build(operation,result,next);last=next;return event;
    }
    private EducationalEvent build(Operation op,Resultado<?> result,Capture next){
        var before=last.state();var after=next.state();boolean ok=result==null||result.exito();
        boolean reset=op==Operation.RESET&&ok;
        if(reset||freed.length!=after.capacidad())freed=new boolean[after.capacidad()];
        var change=!reset&&before.capacidad()==after.capacidad()
                ? CircularChange.between(before,after,last.cells(),next.cells()) : new CircularChange(-1,-1,false,false);
        var cells=new ArrayList<EducationalEvent.Cell>();var affected=new ArrayList<String>();var reused=new ArrayList<String>();
        boolean unchanged=before.capacidad()==after.capacidad()&&before.cantidad()==after.cantidad()
                &&before.frente()==after.frente()&&before.fin()==after.fin()&&before.totalAtendidos()==after.totalAtendidos();
        for(int i=0;i<Math.max(last.cells().length,next.cells().length);i++){
            CeldaArreglo a=i<last.cells().length?last.cells()[i]:null,b=i<next.cells().length?next.cells()[i]:null;
            boolean content=!same(a==null?null:a.vehiculo(),b==null?null:b.vehiculo())||a==null||b==null;
            boolean changed=content||(a.esFrente()!=b.esFrente()||a.esFin()!=b.esFin()||a.esUltimo()!=b.esUltimo());
            if(content){affected.add(""+i);unchanged=false;}
            cells.add(new EducationalEvent.Cell(i,cell(a),cell(b),changed));
            if(!reset&&a!=null&&b!=null){
                if(a.ocupada()&&!b.ocupada())freed[i]=true;
                if(!a.ocupada()&&b.ocupada()){if(freed[i])reused.add(""+i);freed[i]=false;}
            }
        }
        String formula="Sin actualización modular en esta operación.";
        String explanation;
        if(result!=null&&!ok){
            explanation=(unchanged?"Rechazo sin mutación del patio. ":"Advertencia: los snapshots difieren pese al rechazo. ")+result.mensaje();
            if(result.codigo()==CodigoResultado.COLA_LLENA||result.codigo()==CodigoResultado.COLA_VACIA)
                explanation+=" FRENTE y FIN pueden coincidir tanto en lleno como en vacío; cantidad = "+after.cantidad()+" y N = "+after.capacidad()+" distinguen el estado.";
        }else explanation=switch(op){
            case INITIAL -> "Estado inicial observado. Ejecuta una operación real para comparar sus snapshots.";
            case INSERT -> "Inserción en índice físico "+change.inserted()+". Cantidad "+before.cantidad()+" → "+after.cantidad()+". Los demás vehículos conservan su posición física.";
            case REMOVE -> "Celda física "+change.removed()+" liberada. Cantidad "+before.cantidad()+" → "+after.cantidad()+". Los vehículos restantes no se desplazan.";
            case FRONT -> "Consulta sin extracción: índice físico "+after.frente()+", posición lógica 0. El vehículo continúa en la cola.";
            case SEARCH -> result.valor() instanceof ResultadoBusqueda found
                    ? "Coincidencia: índice físico "+found.indiceFisico()+", posición lógica "+found.posicionLogica()+". Consulta sin mutación; el backend no expone la traza exacta de celdas recorridas."
                    : "Consulta de búsqueda observada.";
            case RESET -> "El servicio reemplaza el arreglo y vacía el historial. N: "+before.capacidad()+" → "+after.capacidad()+". No es una secuencia de extracciones. Memoria didáctica de celdas liberadas reiniciada.";
            case DEMO -> "Carga de demostración: operación de múltiples inserciones. Cantidad "+before.cantidad()+" → "+after.cantidad()+". No equivale a una única inserción; se muestran diferencias finales, no pasos internos inventados.";
        };
        if(ok&&op==Operation.INSERT&&change.inserted()>=0)
            formula="FIN = ("+before.fin()+" + 1) mod "+before.capacidad()+" = "+after.fin();
        if(ok&&op==Operation.REMOVE&&change.removed()>=0)
            formula="FRENTE = ("+before.frente()+" + 1) mod "+before.capacidad()+" = "+after.frente();
        if(ok&&!reset){
            if(change.endWrapped())explanation+=" FIN vuelve al índice 0.";
            if(change.frontWrapped())explanation+=" FRENTE vuelve al índice 0.";
            if(!reused.isEmpty())explanation+=" Índice físico "+String.join(", ",reused)+" reutilizado tras una liberación observada. Sin desplazamiento de elementos.";
        }
        String position=affected.isEmpty()?"Sin cambios de contenido":String.join(", ",affected);
        if(ok&&op==Operation.SEARCH&&result.valor() instanceof ResultadoBusqueda found)position="Consultado: "+found.indiceFisico()+" · lógico "+found.posicionLogica();
        if(ok&&op==Operation.FRONT)position="Consultado: "+after.frente()+" · lógico 0";
        return new EducationalEvent(result==null?sequence:++sequence,name(op),result==null?"Sin operación contractual":result.codigo()+" · "+result.mensaje(),ok,
                summary(before),summary(after),fifo(last.fifo()),fifo(next.fifo()),position,explanation,formula,complexity(op),cells,verify(after,next.cells(),next.fifo()));
    }
    private static String name(Operation op){return switch(op){case INITIAL->"Estado inicial";case INSERT->"Encolar";case REMOVE->"Desencolar";case FRONT->"Consultar frente";case SEARCH->"Buscar por placa";case RESET->"Reiniciar patio";case DEMO->"Carga de demostración";};}
    private static String complexity(Operation op){return switch(op){
        case INSERT->"Motor O(1) · Servicio registrar O(L + n + N)";
        case REMOVE->"Motor O(1) · Servicio atender O(N) amortizado; expansión O(N + h)";
        case FRONT->"Motor O(1) · Servicio consultar O(N), incluido snapshot";
        case SEARCH->"Motor O(n) · Servicio buscar O(L + n + N)";
        case RESET->"Servicio reiniciar O(N nuevo); rechazo O(N actual)";
        case DEMO->"Carga: hasta 15 candidatos con validación, duplicados e inserciones; no O(1)";
        case INITIAL->"Motor: encolar/desencolar/frente O(1); buscar O(n); espacio O(N)";};}
    private static String summary(EstadoPatio e){return "N "+e.capacidad()+" · cantidad "+e.cantidad()+" · FRENTE "+e.frente()+" · FIN "+e.fin()+" · ÚLTIMO "+(e.vacia()?"—":e.indiceUltimo());}
    private static String fifo(Vehiculo[] vehicles){return vehicles.length==0?"Vacía":Arrays.stream(vehicles).map(Vehiculo::getPlaca).collect(Collectors.joining(" → "));}
    private static String cell(CeldaArreglo c){return c==null?"No existe en este arreglo":(c.ocupada()?c.vehiculo().getPlaca():"LIBRE")+" · "+(c.esFrente()?"FRENTE ":"")+(c.esFin()?"FIN ":"")+(c.esUltimo()?"ÚLTIMO":"");}
    private static boolean same(Vehiculo a,Vehiculo b){return a==b||a!=null&&b!=null&&a.getPlaca().equals(b.getPlaca())&&a.getTransportista().equals(b.getTransportista())&&a.getMercancia().equals(b.getMercancia())&&a.getHoraLlegada().equals(b.getHoraLlegada())&&a.getMuelleSolicitado().equals(b.getMuelleSolicitado());}
    /** Comprobaciones de presentación calculadas; no sustituyen el verificador del motor. */
    static List<EducationalEvent.Check> verify(EstadoPatio e,CeldaArreglo[] cells,Vehiculo[] fifo){
        int occupied=0;boolean coherent=cells.length==e.capacidad()&&fifo.length==e.cantidad(),flags=true;
        for(int i=0;i<cells.length;i++){
            var c=cells[i];if(c==null){coherent=false;flags=false;continue;}
            if(c.ocupada())occupied++;
            int logical=e.capacidad()>0?(i-e.frente()+e.capacidad())%e.capacidad():-1;
            boolean expected=logical>=0&&logical<e.cantidad();
            coherent&=c.indice()==i&&c.ocupada()==expected&&c.posicionLogica()==(expected?logical:-1);
            if(expected)coherent&=logical<fifo.length&&same(c.vehiculo(),fifo[logical]);
            flags&=c.esUltimo()==(!e.vacia()&&i==e.indiceUltimo())&&c.esFrente()==(i==e.frente())&&c.esFin()==(i==e.fin());
        }
        return List.of(new EducationalEvent.Check("N > 0",e.capacidad()>0),
                new EducationalEvent.Check("0 ≤ cantidad ≤ N",e.cantidad()>=0&&e.cantidad()<=e.capacidad()),
                new EducationalEvent.Check("FRENTE y FIN dentro del rango",e.frente()>=0&&e.frente()<e.capacidad()&&e.fin()>=0&&e.fin()<e.capacidad()),
                new EducationalEvent.Check("FIN = (FRENTE + cantidad) mod N",e.capacidad()>0&&e.fin()==(e.frente()+e.cantidad())%e.capacidad()),
                new EducationalEvent.Check("Celdas ocupadas = cantidad",occupied==e.cantidad()),
                new EducationalEvent.Check("Correspondencia física / FIFO",coherent),
                new EducationalEvent.Check("ÚLTIMO coherente y banderas",flags&&(e.vacia()||e.indiceUltimo()==(e.fin()-1+e.capacidad())%e.capacidad())),
                new EducationalEvent.Check("Vacía ⇒ ÚLTIMO inexistente",!e.vacia()||e.indiceUltimo()==-1));
    }
}
