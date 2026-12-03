package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.servicio.GestorPatioLogistico;
import cr.ulatina.dockflow.servicio.PatioLogisticoService;
import cr.ulatina.dockflow.servicio.dto.CampoVehiculo;
import cr.ulatina.dockflow.servicio.dto.ErrorCampo;
import cr.ulatina.dockflow.servicio.dto.EstadoPatio;
import cr.ulatina.dockflow.servicio.dto.SolicitudRegistro;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.EnumMap;
import java.util.Map;

/** Ventana gráfica de registro para la aceptación M08. */
public final class DockFlowApplication extends Application {
    private final Map<CampoVehiculo, TextField> campos = new EnumMap<>(CampoVehiculo.class);
    private final Map<CampoVehiculo, Label> errores = new EnumMap<>(CampoVehiculo.class);
    private final Label cantidad = new Label("0");
    private final Label libres = new Label("8");
    private final Label atendidos = new Label("0");
    private final Label ubicacion = new Label();
    private final Label mensaje = new Label("Listo para registrar el próximo vehículo");
    private final Label estadoConexion = new Label("●  Motor conectado");

    @Override
    public void start(Stage ventana) {
        PatioLogisticoService patio = new GestorPatioLogistico(
                PatioLogisticoService.CAPACIDAD_RECOMENDADA);
        BorderPane raiz = new BorderPane();
        raiz.getStyleClass().add("app-root");
        raiz.setLeft(crearBarraLateral());
        raiz.setCenter(crearContenido(patio));

        Scene escena = new Scene(raiz, 1120, 720);
        escena.getStylesheets().add(getClass().getResource("/dockflow.css").toExternalForm());
        ventana.setTitle("DockFlow | Centro de registro");
        ventana.setMinWidth(900);
        ventana.setMinHeight(620);
        ventana.setScene(escena);
        mostrarEstado(patio.obtenerEstado());
        ventana.show();
    }

    private VBox crearBarraLateral() {
        Label simbolo = new Label("◆");
        simbolo.getStyleClass().add("brand-mark");
        Label marca = new Label("DockFlow");
        marca.getStyleClass().add("brand-name");
        Label subtitulo = new Label("Gestión de patio");
        subtitulo.getStyleClass().add("brand-subtitle");
        VBox identidad = new VBox(2, marca, subtitulo);
        HBox encabezado = new HBox(10, simbolo, identidad);
        encabezado.setAlignment(Pos.CENTER_LEFT);

        Label seccion = new Label("OPERACIÓN");
        seccion.getStyleClass().add("sidebar-caption");
        Label activo = new Label("▣  Registro de vehículos");
        activo.getStyleClass().addAll("sidebar-item", "sidebar-item-active");
        Label futuro = new Label("◷  Turnos y atención");
        futuro.getStyleClass().add("sidebar-item-muted");

        Region espacio = new Region();
        VBox.setVgrow(espacio, Priority.ALWAYS);
        Label entorno = new Label("ENTORNO");
        entorno.getStyleClass().add("sidebar-caption");
        Label modo = new Label("●  Simulación académica");
        modo.getStyleClass().add("sidebar-mode");
        Label version = new Label("M08 · Vista de aceptación");
        version.getStyleClass().add("sidebar-version");
        VBox barra = new VBox(26, encabezado, seccion, activo, futuro, espacio, entorno, modo, version);
        barra.getStyleClass().add("sidebar");
        barra.setPadding(new Insets(30, 22, 24, 22));
        barra.setPrefWidth(240);
        return barra;
    }

    private ScrollPane crearContenido(PatioLogisticoService patio) {
        Label ruta = new Label("CENTRO DE CONTROL  /  REGISTRO");
        ruta.getStyleClass().add("eyebrow");
        Label titulo = new Label("Registrar vehículo");
        titulo.getStyleClass().add("page-title");
        Label descripcion = new Label("Añade un vehículo a la cola de espera del patio logístico.");
        descripcion.getStyleClass().add("page-description");
        estadoConexion.getStyleClass().add("connection-pill");
        VBox copy = new VBox(7, ruta, titulo, descripcion);
        HBox hero = new HBox(18, copy, estadoConexion);
        hero.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(copy, Priority.ALWAYS);

        HBox indicadores = new HBox(14,
                tarjetaIndicador("EN ESPERA", cantidad, "vehículos en cola", "stat-cyan"),
                tarjetaIndicador("ESPACIOS LIBRES", libres, "disponibles ahora", "stat-violet"),
                tarjetaIndicador("ATENDIDOS", atendidos, "total de la sesión", "stat-orange"));
        indicadores.setFillHeight(true);

        VBox formulario = crearFormulario(patio);
        VBox resumen = crearResumen();
        HBox paneles = new HBox(18, formulario, resumen);
        HBox.setHgrow(formulario, Priority.ALWAYS);
        formulario.setMaxWidth(Double.MAX_VALUE);

        VBox contenido = new VBox(26, hero, indicadores, paneles);
        contenido.getStyleClass().add("content");
        contenido.setPadding(new Insets(34, 42, 38, 42));
        ScrollPane desplazamiento = new ScrollPane(contenido);
        desplazamiento.getStyleClass().add("content-scroll");
        desplazamiento.setFitToWidth(true);
        return desplazamiento;
    }

    private VBox tarjetaIndicador(String titulo, Label valor, String detalle, String color) {
        Label nombre = new Label(titulo);
        nombre.getStyleClass().add("stat-label");
        valor.getStyleClass().add("stat-value");
        Label texto = new Label(detalle);
        texto.getStyleClass().add("stat-detail");
        VBox tarjeta = new VBox(7, nombre, valor, texto);
        tarjeta.getStyleClass().addAll("stat-card", color);
        HBox.setHgrow(tarjeta, Priority.ALWAYS);
        tarjeta.setMaxWidth(Double.MAX_VALUE);
        return tarjeta;
    }

    private VBox crearFormulario(PatioLogisticoService patio) {
        Label icono = new Label("＋");
        icono.getStyleClass().add("card-icon");
        Label titulo = new Label("Datos del vehículo");
        titulo.getStyleClass().add("card-title");
        Label ayuda = new Label("Completa la información para generar un nuevo turno.");
        ayuda.getStyleClass().add("card-help");
        VBox encabezado = new VBox(3, new HBox(10, icono, titulo), ayuda);

        GridPane formulario = new GridPane();
        formulario.getStyleClass().add("form-grid");
        formulario.setHgap(18);
        formulario.setVgap(14);
        formulario.getColumnConstraints().addAll(new ColumnConstraints(), new ColumnConstraints());
        formulario.getColumnConstraints().get(0).setPercentWidth(50);
        formulario.getColumnConstraints().get(1).setPercentWidth(50);
        agregarCampo(formulario, 0, 0, CampoVehiculo.PLACA, "Placa", "Ej. ABC-123");
        agregarCampo(formulario, 1, 0, CampoVehiculo.TRANSPORTISTA, "Transportista", "Nombre del transportista");
        agregarCampo(formulario, 0, 1, CampoVehiculo.MERCANCIA, "Mercancía", "Tipo de carga");
        agregarCampo(formulario, 1, 1, CampoVehiculo.HORA_LLEGADA, "Hora de llegada", "Formato HH:mm");
        agregarCampo(formulario, 0, 2, CampoVehiculo.MUELLE, "Muelle asignado", "Ej. M-01");

        Button registrar = new Button("Registrar vehículo   →");
        registrar.setId("registrar");
        registrar.getStyleClass().add("primary-button");
        registrar.setDefaultButton(true);
        registrar.setOnAction(evento -> registrar(patio));
        mensaje.setId("resultado");
        mensaje.getStyleClass().add("message");
        mensaje.setWrapText(true);
        VBox tarjeta = new VBox(22, encabezado, formulario, registrar, mensaje);
        tarjeta.getStyleClass().add("card");
        return tarjeta;
    }

    private VBox crearResumen() {
        Label titulo = new Label("Estado del patio");
        titulo.getStyleClass().add("card-title");
        Label ayuda = new Label("Lectura en tiempo real del snapshot actual.");
        ayuda.getStyleClass().add("card-help");
        ubicacion.getStyleClass().add("location-value");
        Label frente = new Label("FRENTE");
        frente.getStyleClass().add("location-label");
        Label fin = new Label("FIN · siguiente inserción");
        fin.getStyleClass().add("location-label");
        HBox fila = new HBox(10, frente, ubicacion);
        fila.setAlignment(Pos.CENTER_LEFT);
        VBox mapa = new VBox(12, fila, new HBox(10, fin, new Label("listo")));
        mapa.getStyleClass().add("location-box");
        Label pie = new Label("Los indicadores se actualizan directamente desde el backend.");
        pie.getStyleClass().add("card-footnote");
        VBox tarjeta = new VBox(12, titulo, ayuda, mapa, pie);
        tarjeta.getStyleClass().addAll("card", "summary-card");
        tarjeta.setPrefWidth(300);
        tarjeta.setMinWidth(270);
        return tarjeta;
    }

    private void agregarCampo(GridPane formulario, int columna, int fila,
                              CampoVehiculo campo, String texto, String sugerencia) {
        TextField entrada = new TextField();
        entrada.setId(campo.name());
        entrada.setPromptText(sugerencia);
        entrada.getStyleClass().add("field");
        Label etiqueta = new Label(texto);
        etiqueta.setLabelFor(entrada);
        etiqueta.getStyleClass().add("field-label");
        Label error = new Label();
        error.getStyleClass().add("field-error");
        error.setWrapText(true);
        error.managedProperty().bind(error.visibleProperty());
        error.visibleProperty().bind(error.textProperty().isNotEmpty());
        campos.put(campo, entrada);
        errores.put(campo, error);
        formulario.add(new VBox(6, etiqueta, entrada, error), columna, fila);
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
        for (ErrorCampo error : resultado.errores()) errores.get(error.campo()).setText(error.mensaje());
        mensaje.setText((resultado.exito() ? "✓  " : "!  ") + resultado.codigo() + "  ·  " + resultado.mensaje());
        mensaje.getStyleClass().removeAll("message-success", "message-error");
        mensaje.getStyleClass().add(resultado.exito() ? "message-success" : "message-error");
        if (resultado.exito()) {
            campos.values().forEach(TextField::clear);
            campos.get(CampoVehiculo.PLACA).requestFocus();
        }
    }

    private void mostrarEstado(EstadoPatio estado) {
        cantidad.setText(String.valueOf(estado.cantidad()));
        libres.setText(String.valueOf(estado.libres()));
        atendidos.setText(String.valueOf(estado.totalAtendidos()));
        ubicacion.setText("Índice " + estado.frente() + "  →  " + estado.fin());
    }

    public static void main(String[] args) { launch(args); }
}
