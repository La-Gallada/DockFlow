package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.servicio.GestorPatioLogistico;
import cr.ulatina.dockflow.servicio.PatioLogisticoService;
import cr.ulatina.dockflow.servicio.dto.CampoVehiculo;
import cr.ulatina.dockflow.servicio.dto.ErrorCampo;
import cr.ulatina.dockflow.servicio.dto.EstadoPatio;
import cr.ulatina.dockflow.servicio.dto.SolicitudRegistro;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.EnumMap;
import java.util.Map;

public final class DockFlowApplication extends Application {
    private final Map<CampoVehiculo, TextField> campos = new EnumMap<>(CampoVehiculo.class);
    private final Map<CampoVehiculo, Label> errores = new EnumMap<>(CampoVehiculo.class);
    private final Label ocupacion = new Label();
    private final Label indices = new Label();
    private final Label mensaje = new Label();

    @Override
    public void start(Stage ventana) {
        PatioLogisticoService patio = new GestorPatioLogistico(
                PatioLogisticoService.CAPACIDAD_RECOMENDADA);

        Label titulo = new Label("DockFlow · Registro de vehículos");
        titulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        ocupacion.setId("ocupacion");
        indices.setId("indices");
        mensaje.setId("resultado");
        mensaje.setWrapText(true);

        GridPane formulario = new GridPane();
        formulario.setHgap(16);
        formulario.setVgap(10);
        agregarCampo(formulario, 0, CampoVehiculo.PLACA, "Placa");
        agregarCampo(formulario, 1, CampoVehiculo.TRANSPORTISTA, "Transportista");
        agregarCampo(formulario, 2, CampoVehiculo.MERCANCIA, "Mercancía");
        agregarCampo(formulario, 3, CampoVehiculo.HORA_LLEGADA, "Hora de llegada (HH:mm)");
        agregarCampo(formulario, 4, CampoVehiculo.MUELLE, "Muelle");

        Button registrar = new Button("Registrar vehículo");
        registrar.setId("registrar");
        registrar.setDefaultButton(true);
        registrar.setOnAction(evento -> registrar(patio));
        mostrarEstado(patio.obtenerEstado());

        VBox contenido = new VBox(14, titulo, new Label("Simulación académica"),
                ocupacion, indices, formulario, registrar, mensaje);
        contenido.setPadding(new Insets(24));
        ScrollPane desplazamiento = new ScrollPane(contenido);
        desplazamiento.setFitToWidth(true);
        ventana.setTitle("DockFlow | Aceptación M08");
        ventana.setScene(new Scene(desplazamiento, 620, 520));
        ventana.show();
    }

    private void agregarCampo(GridPane formulario, int fila, CampoVehiculo campo, String texto) {
        TextField entrada = new TextField();
        entrada.setId(campo.name());
        Label etiqueta = new Label(texto);
        etiqueta.setLabelFor(entrada);

        Label error = new Label();
        error.setWrapText(true);
        error.setStyle("-fx-text-fill: #9b1c1c;");
        error.managedProperty().bind(error.visibleProperty());
        error.visibleProperty().bind(error.textProperty().isNotEmpty());
        campos.put(campo, entrada);
        errores.put(campo, error);
        formulario.addRow(fila, etiqueta, new VBox(4, entrada, error));
    }

    private void registrar(PatioLogisticoService patio) {
        var resultado = patio.registrarVehiculo(new SolicitudRegistro(
                campos.get(CampoVehiculo.PLACA).getText(),
                campos.get(CampoVehiculo.TRANSPORTISTA).getText(),
                campos.get(CampoVehiculo.MERCANCIA).getText(),
                campos.get(CampoVehiculo.HORA_LLEGADA).getText(),
                campos.get(CampoVehiculo.MUELLE).getText()));

        mostrarEstado(resultado.estado());
        errores.values().forEach(error -> error.setText(""));
        for (ErrorCampo error : resultado.errores()) {
            errores.get(error.campo()).setText(error.mensaje());
        }
        mensaje.setText(resultado.codigo() + " · " + resultado.mensaje());
        if (resultado.exito()) {
            campos.values().forEach(TextField::clear);
            campos.get(CampoVehiculo.PLACA).requestFocus();
        }
    }

    private void mostrarEstado(EstadoPatio estado) {
        ocupacion.setText("Capacidad: %d    En espera: %d    Libres: %d    Atendidos: %d"
                .formatted(estado.capacidad(), estado.cantidad(), estado.libres(), estado.totalAtendidos()));
        indices.setText("Frente: %d    Fin (siguiente inserción): %d"
                .formatted(estado.frente(), estado.fin()));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
