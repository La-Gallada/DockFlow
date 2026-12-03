package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.servicio.dto.RegistroAtencion;
import javafx.scene.control.TableView;

/** Copia de presentación del reporte contractual, sin deduplicación ni reordenación. */
final class TablaAtendidos extends TableView<RegistroAtencion> {
    TablaAtendidos(String id) {
        setId(id); setMinWidth(0); setPrefHeight(300);
        getStyleClass().add("vehicle-table");
        setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        setPlaceholder(ComponentesOperacion.ayuda("Sin atenciones completadas en esta sesión."));
        getColumns().add(ComponentesOperacion.columna("Orden",65,r -> ""+r.orden()));
        getColumns().add(ComponentesOperacion.columna("Placa",95,r -> r.vehiculo().getPlaca()));
        getColumns().add(ComponentesOperacion.columna("Transportista",155,r -> r.vehiculo().getTransportista()));
        getColumns().add(ComponentesOperacion.columna("Mercancía",130,r -> r.vehiculo().getMercancia()));
        getColumns().add(ComponentesOperacion.columna("Llegada",85,r -> r.vehiculo().getHoraLlegada().toString()));
        getColumns().add(ComponentesOperacion.columna("Muelle",80,r -> r.vehiculo().getMuelleSolicitado()));
        getColumns().add(ComponentesOperacion.columna("Índice liberado",115,r -> ""+r.indiceFisicoLiberado()));
    }
    void mostrar(RegistroAtencion[] registros,int limite) {
        getItems().clear();
        for (int i=Math.max(0,registros.length-limite);i<registros.length;i++) getItems().add(registros[i]);
    }
}
