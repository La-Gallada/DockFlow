package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.servicio.PatioLogisticoService;
import java.util.function.IntConsumer;
import java.util.function.Consumer;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Entrada de representación entera; el servicio valida el rango contractual. */
final class ControlCapacidad extends VBox {
    ControlCapacidad(String prefijo, javafx.beans.property.StringProperty borrador, javafx.beans.property.ReadOnlyIntegerProperty actual, IntConsumer aplicar, Consumer<String> errorEntrada) {
        super(8);
        Label titulo=new Label("Capacidad del patio");
        titulo.getStyleClass().add("card-title");
        TextField entrada=new TextField(Integer.toString(PatioLogisticoService.CAPACIDAD_RECOMENDADA));
        entrada.setId(prefijo+"capacidad-entrada");
        entrada.textProperty().bindBidirectional(borrador);
        entrada.getStyleClass().add("field");
        entrada.setPrefColumnCount(3);
        entrada.setMaxWidth(85);
        Label etiqueta=new Label("Posiciones");
        etiqueta.setLabelFor(entrada);
        Button boton=new Button("Aplicar capacidad");
        boton.setId(prefijo+"aplicar-capacidad");
        boton.getStyleClass().add("danger-button");
        boton.setOnAction(e -> {
            try { aplicar.accept(Integer.parseInt(entrada.getText().strip())); }
            catch (NumberFormatException ex) { errorEntrada.accept("Introduce la capacidad como un número entero."); }
        });
        Label ayuda=new Label("Rango " + PatioLogisticoService.CAPACIDAD_MINIMA + "–" + PatioLogisticoService.CAPACIDAD_MAXIMA
                + " · recomendada " + PatioLogisticoService.CAPACIDAD_RECOMENDADA + ". Vacía cola e historial; conserva la semilla y el cursor de simulación.");
        ayuda.setWrapText(true);
        ayuda.getStyleClass().add("card-help");
        Label vigente=new Label(); vigente.setId(prefijo+"capacidad-actual"); vigente.getStyleClass().add("yard-state");
        vigente.textProperty().bind(actual.asString("Capacidad actual: %d"));
        getChildren().addAll(titulo,vigente, etiqueta, new FlowPane(8,8,entrada,boton),ayuda);
    }
}
