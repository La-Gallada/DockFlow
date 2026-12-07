package cr.ulatina.dockflow.ui;

import javafx.beans.binding.Bindings;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/** Lectura de currentTime del único Timeline de negocio; nunca programa un paso. */
final class SimulationProgressIndicator extends VBox {
    SimulationProgressIndicator(ControladorSimulacion control){
        super(4);
        Label text=new Label();text.setId("sim-next-step");text.setWrapText(true);text.getStyleClass().add("card-help");
        ProgressBar progress=new ProgressBar(0);progress.setId("sim-tick-progress");progress.setMaxWidth(Double.MAX_VALUE);
        progress.getStyleClass().add("occupancy-bar");progress.progressProperty().bind(control.progresoProperty());
        progress.setAccessibleText("Progreso temporal del único reloj automático");
        text.textProperty().bind(Bindings.createStringBinding(()->control.activoProperty().get()
                ? String.format(java.util.Locale.ROOT,"Próximo paso en %.2f s · intervalo %.2f s",(1-control.progresoProperty().get())*control.intervaloProperty().get(),control.intervaloProperty().get())
                : "Sin cuenta regresiva · automático detenido o pausado",control.activoProperty(),control.progresoProperty(),control.intervaloProperty()));
        getChildren().addAll(text,progress);
    }
}
