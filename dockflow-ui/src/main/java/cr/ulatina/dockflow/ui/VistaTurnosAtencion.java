package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.servicio.dto.*;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

/** Atención completada y FIFO del mismo snapshot que Registro y Arreglo. */
final class VistaTurnosAtencion extends VBox {
    private final Label placa=new Label(),datos=new Label(),indices=new Label();
    private final TablaFifo fifo=new TablaFifo("tabla-fifo-turnos");
    private final TablaAtendidos recientes=new TablaAtendidos("turnos-recientes");
    VistaTurnosAtencion(Runnable consultar,Runnable atender,Runnable historial) {
        super(14); setMinWidth(0);
        placa.setId("turnos-placa"); placa.setWrapText(true); placa.getStyleClass().add("next-plate");
        datos.setId("turnos-datos"); datos.setWrapText(true); datos.getStyleClass().add("front-result");
        indices.setId("turnos-indices"); indices.setWrapText(true); indices.getStyleClass().add("yard-state");
        var frente=ComponentesOperacion.tarjeta(ComponentesOperacion.titulo("Próximo vehículo por atender"),
                new HBox(18,RecursosUI.imagen("illustrations/shared/cargo-truck-side.png",200,100),placa),datos,
                new FlowPane(10,8,ComponentesOperacion.boton("Consultar frente","turnos-consultar","secondary-button",consultar),
                        ComponentesOperacion.boton("Atender siguiente","turnos-atender","primary-button",atender)));
        var estado=ComponentesOperacion.tarjeta(ComponentesOperacion.titulo("Orden y posiciones"),indices,
                ComponentesOperacion.ayuda("FRENTE: próxima extracción. FIN: siguiente inserción. ÚLTIMO: última posición lógica ocupada."),
                ComponentesOperacion.ayuda("Atender extrae el frente y registra una atención completada. La ilustración es decorativa."));
        recientes.setPrefHeight(170);
        getChildren().addAll(ComponentesOperacion.columnas(frente,estado,1000,62),fifo,
                ComponentesOperacion.tarjeta(ComponentesOperacion.titulo("Últimas tres atenciones de la sesión"),recientes,ComponentesOperacion.detalleTabla(recientes),
                        ComponentesOperacion.boton("Ver historial completo","turnos-historial","secondary-button",historial)));
    }
    void mostrar(EstadoPatio estado,ReporteAtendidos reporte) {
        fifo.mostrar(estado); recientes.mostrar(reporte.registros(),3);
        if (estado.vacia()) { placa.setText("Patio vacío"); datos.setText("No hay vehículos en espera. Puedes consultar o intentar atender para obtener el resultado del servicio."); }
        else {
            var v=estado.ordenFifo()[0]; placa.setText(v.getPlaca());
            datos.setText("Transportista: "+v.getTransportista()+"\nMercancía: "+v.getMercancia()+"\nLlegada: "+v.getHoraLlegada()+" · Muelle: "+v.getMuelleSolicitado());
        }
        indices.setText("FRENTE "+estado.frente()+"  ·  FIN "+estado.fin()+"  ·  ÚLTIMO "+(estado.vacia()?"—":estado.indiceUltimo())
                +"\n"+estado.cantidad()+" en espera · "+estado.libres()+" libres · capacidad "+estado.capacidad()
                +"\n"+(estado.vacia()?"Patio vacío":estado.llena()?"Patio lleno":"Patio operativo"));
    }
}
