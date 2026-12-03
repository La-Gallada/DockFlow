package cr.ulatina.dockflow.ui;

import java.util.LinkedHashMap;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Contenedor de navegación. Conserva las vistas; no crea ni posee servicios. */
final class AppShell extends BorderPane {
    private final StackPane vistas = new StackPane();
    private final VBox contenido = new VBox(22);
    private final ScrollPane scroll = new ScrollPane(contenido);
    private final VBox lateral = new VBox(10);
    private final ScrollPane navegacion = new ScrollPane(lateral);
    private final Map<String, Node> paginas = new LinkedHashMap<>();
    private final Map<String, ToggleButton> botones = new LinkedHashMap<>();
    private final ToggleGroup grupo = new ToggleGroup();
    private final Label titulo = new Label();
    private final Label descripcion = new Label();
    private final VBox encabezado = new VBox(6, titulo, descripcion);

    AppShell(Label mensaje) {
        getStyleClass().add("app-root");
        setFocusTraversable(true);
        setMinSize(0, 0);
        titulo.getStyleClass().add("page-title");
        titulo.setId("titulo-vista");
        descripcion.getStyleClass().add("page-description");
        descripcion.setWrapText(true);
        contenido.getStyleClass().add("content");
        contenido.setFillWidth(true);
        contenido.setMaxWidth(1480);
        contenido.setMinWidth(0);
        Label ruta = new Label("CENTRO DE CONTROL  /  SESIÓN LOCAL");
        ruta.getStyleClass().add("eyebrow");
        Label conexion = new Label("●  Motor local · sesión activa");
        conexion.getStyleClass().add("connection-pill");
        encabezado.getChildren().setAll(ruta, titulo, descripcion, conexion);
        encabezado.setMinWidth(0);
        HBox.setHgrow(encabezado, Priority.ALWAYS);
        var ilustracion = RecursosUI.imagen("illustrations/shared/sidebar-warehouse-truck.png", 235, 132);
        ilustracion.visibleProperty().bind(widthProperty().greaterThan(1200));
        ilustracion.managedProperty().bind(ilustracion.visibleProperty());
        HBox hero = new HBox(24, encabezado, ilustracion);
        hero.setAlignment(Pos.CENTER_LEFT);
        hero.getStyleClass().add("page-header");
        contenido.getChildren().addAll(hero, vistas);
        vistas.setMinWidth(0);
        scroll.setFitToWidth(true);
        scroll.setMinHeight(0);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("content-scroll");
        scroll.setId("contenido-scroll");
        mensaje.setId("resultado");
        mensaje.getStyleClass().add("message");
        mensaje.setWrapText(true);
        mensaje.setMinHeight(Region.USE_PREF_SIZE);
        mensaje.setMaxWidth(Double.MAX_VALUE);
        VBox estado = new VBox(mensaje);
        estado.getStyleClass().add("global-status");
        BorderPane trabajo = new BorderPane(scroll);
        trabajo.setBottom(estado);
        trabajo.setMinSize(0, 0);
        setCenter(trabajo);
        lateral.getStyleClass().add("sidebar");
        Label marca = new Label("DockFlow");
        marca.getStyleClass().add("brand-name");
        Label subtitulo = new Label("Gestión de patio");
        subtitulo.getStyleClass().add("brand-subtitle");
                javafx.scene.shape.Rectangle diamante = new javafx.scene.shape.Rectangle(24, 24, javafx.scene.paint.Color.WHITE);
        diamante.setRotate(45);
        javafx.scene.shape.Rectangle acento = new javafx.scene.shape.Rectangle(12, 12, javafx.scene.paint.Color.web("#b86a4c"));
        acento.setRotate(45);
        acento.setTranslateX(9);
        acento.setTranslateY(9);
        StackPane simbolo = new StackPane(diamante, acento);
        simbolo.setMinSize(38, 38);
        HBox identidad = new HBox(12, simbolo, new VBox(3, marca, subtitulo));
        identidad.setAlignment(Pos.CENTER_LEFT);
        identidad.getStyleClass().add("brand");
        Label seccion = new Label("OPERACIÓN");
        seccion.getStyleClass().add("sidebar-caption");
        lateral.getChildren().addAll(identidad, seccion);
        navegacion.setFitToWidth(true);
        navegacion.setFitToHeight(true);
        navegacion.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        navegacion.getStyleClass().add("sidebar-scroll");
        navegacion.setMinHeight(0);
        setLeft(navegacion);
        widthProperty().addListener((o, a, b) -> adaptar(b.doubleValue()));
        adaptar(1120);
    }

    private void adaptar(double ancho) {
        navegacion.setPrefWidth(248);
        navegacion.setMinWidth(248);
        navegacion.setMaxWidth(248);
        lateral.setPadding(new Insets(26, 16, 20, 16));
        contenido.setPadding(new Insets(ancho < 1050 ? 18 : 28));
    }

    void agregarVista(String id, String nombre, String detalle, Node vista) {
        vista.setId("vista-" + id);
        vista.setVisible(false);
        vista.setManaged(false);
        paginas.put(id, vista);
        vistas.getChildren().add(vista);
        ToggleButton boton = new ToggleButton(nombre);
        boton.setId("nav-" + id);
        boton.getStyleClass().add("nav-button");
        boton.setToggleGroup(grupo);
        boton.setMaxWidth(Double.MAX_VALUE);
        boton.setAlignment(Pos.CENTER_LEFT);
        boton.setOnAction(e -> {
            paginas.forEach((clave, pagina) -> {
                pagina.setVisible(clave.equals(id));
                pagina.setManaged(clave.equals(id));
            });
            boton.setSelected(true);
            titulo.setText(nombre.equals("Registro y espera") ? "Registrar vehículo" : nombre);
            descripcion.setText(detalle);
            scroll.setVvalue(0);
        });
        botones.put(id, boton);
        lateral.getChildren().add(boton);
    }

    void pendiente(String id, String nombre, String fase) {
        ToggleButton boton = new ToggleButton(nombre + "\nDisponible en " + fase);
        boton.setId("nav-" + id);
        boton.getStyleClass().add("nav-button");
        boton.setMaxWidth(Double.MAX_VALUE);
        boton.setAlignment(Pos.CENTER_LEFT);
        boton.setDisable(true);
        boton.setWrapText(true);
        boton.setMinHeight(64);
        boton.setPrefHeight(64);
        botones.put(id, boton);
        lateral.getChildren().add(boton);
    }

    void completarNavegacion() {
        Region espacio = new Region();
        VBox.setVgrow(espacio, Priority.ALWAYS);
        Label modo = new Label("●  Simulación académica");
        modo.getStyleClass().add("sidebar-mode");
        Button info = new Button("Acerca de DockFlow");
        info.getStyleClass().add("sidebar-info");
        info.setOnAction(e -> {
            Alert dialogo = new Alert(Alert.AlertType.INFORMATION,
                    "Proyecto académico de Estructuras de Datos. Cola circular estática manual.\n\n"
                    + "Identidad e implementación gráfica original: Val.\nContinuación Premium: Astra, bajo dirección del equipo.\n\n"
                    + "Simulación local; sin conexión a infraestructura logística real.", ButtonType.OK);
            dialogo.initOwner(getScene().getWindow());
            dialogo.setTitle("Acerca de DockFlow");
            dialogo.setHeaderText("DockFlow · Gestión de patio");
            dialogo.showAndWait();
        });
        lateral.getChildren().addAll(espacio, modo, info);
        botones.get("registro").setGraphic(RecursosUI.imagen("icons/navigation/truck-white.png", 24, 24));
        botones.get("turnos").setGraphic(RecursosUI.imagen("icons/navigation/calendar-white.png", 24, 24));
        botones.get("historial").setGraphic(RecursosUI.imagen("icons/navigation/reports-white.png", 24, 24));
        botones.get("configuracion").setGraphic(RecursosUI.imagen("icons/navigation/settings-white.png", 24, 24));
        javafx.scene.shape.Circle circulo = new javafx.scene.shape.Circle(9);
        circulo.setFill(javafx.scene.paint.Color.TRANSPARENT);
        circulo.setStroke(javafx.scene.paint.Color.WHITE);
        circulo.setStrokeWidth(2);
        botones.get("arreglo").setGraphic(new StackPane(circulo));
        javafx.scene.shape.Polygon paso = new javafx.scene.shape.Polygon(0, 0, 0, 18, 15, 9);
        paso.setFill(javafx.scene.paint.Color.TRANSPARENT);
        paso.setStroke(javafx.scene.paint.Color.WHITE);
        paso.setStrokeWidth(2);
        botones.get("simulacion").setGraphic(new StackPane(paso));
        info.setGraphic(RecursosUI.imagen("icons/navigation/about-white.png", 22, 22));
        var ilustracion = RecursosUI.imagen("illustrations/shared/sidebar-warehouse-truck.png", 216, 150);
        ilustracion.fitWidthProperty().bind(lateral.widthProperty().subtract(24));
        ilustracion.visibleProperty().bind(heightProperty().greaterThan(800));
        ilustracion.managedProperty().bind(ilustracion.visibleProperty());
        lateral.getChildren().add(lateral.getChildren().size() - 2, ilustracion);
        botones.get("registro").fire();
    }

    VBox lateral() { return lateral; }
    Map<String, ToggleButton> botones() { return botones; }
    VBox encabezado() { return encabezado; }
    Label titulo() { return titulo; }
    Label descripcion() { return descripcion; }
    void indicadores(Node nodo) { contenido.getChildren().add(1, nodo); }
}
