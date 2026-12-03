package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.servicio.dto.*;
import java.util.EnumMap;
import java.util.Map;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Formulario de presentación: envía texto crudo y muestra errores del servicio. */
final class FormularioRegistro extends VBox {
    private final Map<CampoVehiculo, TextField> campos = new EnumMap<>(CampoVehiculo.class);
    private final Map<CampoVehiculo, Label> errores = new EnumMap<>(CampoVehiculo.class);
    private final Map<CampoVehiculo, HBox> marcos = new EnumMap<>(CampoVehiculo.class);

    FormularioRegistro(Runnable registrar) {
        super(8);
        getStyleClass().addAll("card", "registration-card");
        setMinWidth(0);
        Label simbolo = new Label("＋");
        simbolo.getStyleClass().add("card-icon");
        Label titulo = new Label("Datos del vehículo");
        titulo.getStyleClass().add("card-title");
        Label ayuda = new Label("Todos los campos son obligatorios (*).");
        ayuda.getStyleClass().add("card-help");
        ayuda.setWrapText(true);
        ayuda.setMinHeight(Region.USE_PREF_SIZE);
        HBox cabecera = new HBox(12, simbolo, new VBox(4, titulo, ayuda));
        cabecera.setAlignment(Pos.CENTER_LEFT);
        GridPane grid = new GridPane();
        grid.setHgap(18);
        grid.setVgap(6);
        ColumnConstraints izquierda = new ColumnConstraints();
        izquierda.setPercentWidth(50);
        ColumnConstraints derecha = new ColumnConstraints();
        derecha.setPercentWidth(50);
        grid.getColumnConstraints().addAll(izquierda, derecha);
        campo(grid, 0, 0, CampoVehiculo.PLACA, "Placa", "Ej. ABC-123", "license-plate", registrar);
        campo(grid, 1, 0, CampoVehiculo.TRANSPORTISTA, "Transportista", "Nombre del transportista", "carrier-id", registrar);
        campo(grid, 0, 1, CampoVehiculo.MERCANCIA, "Mercancía", "Tipo de carga", "cargo-pallet", registrar);
        campo(grid, 1, 1, CampoVehiculo.HORA_LLEGADA, "Hora de llegada", "HH:mm", "arrival-time", registrar);
        campo(grid, 0, 2, CampoVehiculo.MUELLE, "Muelle asignado", "Ej. M-01", "loading-dock", registrar);
        Button accion = new Button("Registrar vehículo   →");
        accion.setGraphic(RecursosUI.imagen("icons/navigation/truck-white.png", 25, 25));
        accion.setId("registrar");
        accion.getStyleClass().add("primary-button");
        accion.setMaxWidth(Double.MAX_VALUE);
        accion.setOnAction(e -> registrar.run());
        getChildren().addAll(cabecera, grid, accion);
        // En una tarjeta estrecha, aprovechar la sexta celda sin reducir el texto.
        widthProperty().addListener((o, anterior, ancho) -> {
            boolean compacta = ancho.doubleValue() < 620;
            if (compacta && accion.getParent() != grid) {
                getChildren().remove(accion);
                grid.add(accion, 1, 2);
                GridPane.setValignment(accion, javafx.geometry.VPos.BOTTOM);
            } else if (!compacta && accion.getParent() == grid) {
                grid.getChildren().remove(accion);
                getChildren().add(accion);
            }
        });
    }

    private void campo(GridPane grid, int columna, int fila, CampoVehiculo campo,
                       String texto, String ejemplo, String recurso, Runnable registrar) {
        TextField entrada = new TextField();
        entrada.setId(campo.name());
        entrada.setPromptText(ejemplo);
        entrada.setMinWidth(0);
        entrada.getStyleClass().add("field");
        entrada.setOnAction(e -> registrar.run());
        HBox marco = new HBox(8, RecursosUI.imagen("icons/fields/" + recurso + ".png", 28, 28), entrada);
        marco.setAlignment(Pos.CENTER_LEFT);
        marco.getStyleClass().add("input-frame");
        HBox.setHgrow(entrada, Priority.ALWAYS);
        entrada.focusedProperty().addListener((o, a, foco) -> marco.pseudoClassStateChanged(PseudoClass.getPseudoClass("input-focused"), foco));
        Label etiqueta = new Label(texto + " *");
        etiqueta.setLabelFor(entrada);
        etiqueta.getStyleClass().add("field-label");
        Label error = new Label();
        error.getStyleClass().add("field-error");
        error.setWrapText(true);
        error.setMinHeight(Region.USE_PREF_SIZE);
        error.visibleProperty().bind(error.textProperty().isNotEmpty());
        error.managedProperty().bind(error.visibleProperty());
        VBox bloque = new VBox(4, etiqueta, marco, error);
        bloque.setMinWidth(0);
        grid.add(bloque, columna, fila);
        campos.put(campo, entrada);
        errores.put(campo, error);
        marcos.put(campo, marco);
    }

    SolicitudRegistro solicitud() {
        return new SolicitudRegistro(campos.get(CampoVehiculo.PLACA).getText(),
                campos.get(CampoVehiculo.TRANSPORTISTA).getText(), campos.get(CampoVehiculo.MERCANCIA).getText(),
                campos.get(CampoVehiculo.HORA_LLEGADA).getText(), campos.get(CampoVehiculo.MUELLE).getText());
    }

    void mostrarErrores(ErrorCampo[] lista) {
        errores.values().forEach(error -> error.setText(""));
        campos.values().forEach(campo -> campo.setAccessibleHelp(""));
        marcos.values().forEach(marco -> marco.pseudoClassStateChanged(PseudoClass.getPseudoClass("invalid"), false));
        for (ErrorCampo error : lista) {
            errores.get(error.campo()).setText(error.mensaje());
            campos.get(error.campo()).setAccessibleHelp(error.mensaje());
            marcos.get(error.campo()).pseudoClassStateChanged(PseudoClass.getPseudoClass("invalid"), true);
        }
    }

    void completarRegistro() {
        campos.values().forEach(TextField::clear);
        campos.get(CampoVehiculo.PLACA).requestFocus();
    }
}
