package cr.ulatina.dockflow.ui;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/** Dos representaciones del mismo intervalo; el controlador conserva el único reloj. */
final class ControlVelocidad extends VBox {
    ControlVelocidad(ControladorSimulacion control,String id) {
        super(6);
        ComboBox<Double> selector=new ComboBox<>(); selector.setId(id);
        selector.getStyleClass().add("interval-selector");
        selector.getItems().addAll(.25,.5,1.0,2.0,5.0);
        selector.setValue(control.intervaloProperty().get());
        selector.valueProperty().addListener((o,a,b) -> { if(b!=null) control.intervalo(b); });
        control.intervaloProperty().addListener((o,a,b) -> selector.setValue(b));
        Label etiqueta=new Label("Segundos por paso"); etiqueta.setLabelFor(selector);
        getChildren().addAll(etiqueta,selector);
    }
}
