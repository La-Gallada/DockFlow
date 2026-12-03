package cr.ulatina.dockflow.ui;

import java.util.function.Consumer;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Conversión local compartida, sin validar ni duplicar comportamiento del simulador. */
final class ControlSemilla extends VBox {
    ControlSemilla(ControladorSimulacion control,String prefijo,Consumer<String> informar) {
        super(8); setMinWidth(0);
        TextField entrada=new TextField(); entrada.setId(prefijo+"-semilla-entrada");
        entrada.getStyleClass().add("field"); entrada.setPrefColumnCount(21); entrada.setMaxWidth(300);
        entrada.textProperty().bindBidirectional(control.entradaSemillaProperty());
        Label etiqueta=new Label("Nueva semilla (long)"); etiqueta.setLabelFor(entrada);
        Label aplicada=new Label(); aplicada.setId(prefijo+"-semilla-aplicada");
        aplicada.textProperty().bind(control.semillaProperty().asString("Semilla aplicada: %d"));
        aplicada.getStyleClass().add("summary-value"); aplicada.setWrapText(true);
        Label error=new Label(); error.setId(prefijo+"-semilla-error"); error.getStyleClass().add("local-input-error");
        error.setWrapText(true); error.managedProperty().bind(error.textProperty().isNotEmpty());
        error.setMinHeight(Region.USE_PREF_SIZE);
        Button aplicar=ComponentesOperacion.boton("Reiniciar semilla",prefijo+"-reiniciar-semilla","secondary-button",() -> {
            control.antesDeManual();
            try {
                long valor=Long.parseLong(entrada.getText().strip()); control.reiniciarSemilla(valor); error.setText("");
                informar.accept("Semilla aplicada: "+valor+". Cursor y generador restablecidos; patio, historial y bitácora conservados.");
            } catch(NumberFormatException ex) {
                error.setText("Introduce un entero long entre −9223372036854775808 y 9223372036854775807.");
                informar.accept("Entrada no interpretable: introduce una semilla long válida.");
            }
        });
        entrada.textProperty().addListener((o,a,b) -> error.setText(""));
        getChildren().addAll(etiqueta,entrada,error,new FlowPane(10,8,aplicar,aplicada),
                ComponentesOperacion.ayuda("Restablece cursor y generador; conserva patio, historial y bitácora. Para reproducir una secuencia usa la misma semilla, estado inicial y operaciones."));
    }
}
