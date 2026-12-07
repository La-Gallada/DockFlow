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
    private final MotionManager motion;
    private final StackPane vistas = new StackPane();
    private final VBox contenido = new VBox(10);
    private final ScrollPane scroll = new ScrollPane(contenido);
    private final VBox lateral = new VBox(10);
    private final ScrollPane navegacion = new ScrollPane(lateral);
    private final Map<String, Node> paginas = new LinkedHashMap<>();
    private final Map<String, ToggleButton> botones = new LinkedHashMap<>();
    private final ToggleGroup grupo = new ToggleGroup();
    private final Label titulo = new Label();
    private final Label descripcion = new Label();
    private final VBox encabezado = new VBox(6, titulo, descripcion);

    AppShell(Label mensaje, MotionManager motion) {
        this.motion = motion;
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
        HBox contexto = new HBox(16, ruta, conexion);
        contexto.setAlignment(Pos.CENTER_LEFT);
        encabezado.getChildren().setAll(contexto, titulo, descripcion);
        encabezado.setMinWidth(0);
        HBox.setHgrow(encabezado, Priority.ALWAYS);
        var ilustracion = RecursosUI.imagen("illustrations/shared/sidebar-warehouse-truck.png", 220, 140);
        ilustracion.setId("header-ilustracion");
        ilustracion.fitHeightProperty().bind(javafx.beans.binding.Bindings.when(widthProperty().greaterThan(1500)).then(140).otherwise(90));
        StackPane escena = new StackPane(ilustracion);
        escena.setAlignment(Pos.CENTER);
        escena.setMinWidth(220);
        escena.setPrefWidth(220);
        escena.setMaxWidth(220);
        escena.minHeightProperty().bind(ilustracion.fitHeightProperty());
        escena.prefHeightProperty().bind(ilustracion.fitHeightProperty());
        escena.maxHeightProperty().bind(ilustracion.fitHeightProperty());
        escena.visibleProperty().bind(widthProperty().greaterThan(1200));
        escena.managedProperty().bind(escena.visibleProperty());
        HBox hero = new HBox(16, encabezado, escena);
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
        navegacion.setId("sidebar-scroll");
        lateral.setId("sidebar-content");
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
        contenido.setPadding(new Insets(ancho < 1050 ? 14 : 18));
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
            // La acción de navegación abandona el control de la vista anterior.
            // Evita que ScrollPane vuelva a desplazar una vista por restaurar su foco oculto.
            boton.requestFocus();
            paginas.forEach((clave, pagina) -> {
                pagina.setVisible(clave.equals(id));
                pagina.setManaged(clave.equals(id));
            });
            boton.setSelected(true);
            titulo.setText(nombre.equals("Registro y espera") ? "Registrar vehículo" : nombre);
            descripcion.setText(detalle);
            scroll.setVvalue(0);
            if (getScene() != null) motion.navigate(vista, boton.getGraphic());
        });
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
        info.setOnAction(e -> mostrarAcerca());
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
        var ilustracion = RecursosUI.imagen("illustrations/shared/sidebar-warehouse-truck.png", 224, 142);
        ilustracion.setId("sidebar-ilustracion");
        ilustracion.fitHeightProperty().bind(javafx.beans.binding.Bindings.min(142,
                javafx.beans.binding.Bindings.max(76, heightProperty().subtract(700))));
        StackPane paisaje = new StackPane(ilustracion);
        paisaje.setAlignment(Pos.CENTER);
        paisaje.setMinSize(224, Region.USE_PREF_SIZE);
        paisaje.setMaxWidth(224);
        paisaje.prefHeightProperty().bind(ilustracion.fitHeightProperty());
        paisaje.setMaxHeight(Region.USE_PREF_SIZE);
        paisaje.getStyleClass().add("sidebar-landscape");
        VBox.setMargin(paisaje, new Insets(0, -4, 0, -4));
        paisaje.visibleProperty().bind(heightProperty().greaterThan(740));
        paisaje.managedProperty().bind(paisaje.visibleProperty());
        lateral.getChildren().add(lateral.getChildren().size() - 2, paisaje);
        botones.get("registro").fire();
    }

    void mostrarAcerca() {
        Alert dialogo = new Alert(Alert.AlertType.INFORMATION,
                "Proyecto académico del curso de Estructuras de Datos. Cola circular estática implementada manualmente mediante arreglos.\n\n"
                + "Universidad Latina de Costa Rica · Ingeniería en Sistemas.\n"
                + "Profesor: Leandro Arturo Castillo Rivera. III cuatrimestre de 2026.\n"
                + "Proyecto Práctico 03: DockFlow Premium.\n\n"
                + "Java 21 · JavaFX 21 · arquitectura multimódulo.\n\n"
                + "Integrantes: Alejandro Marin; Christopher Phillips; Allison Valeria Sancho.\n\n"
                + "Identidad e implementación gráfica original: Val.\nContinuación Premium: Astra, bajo dirección de E1.\n"
                + "La distribución nominal de contribuciones adicionales permanece pendiente de confirmación.\n\n"
                + "Simulación local; sin conexión a infraestructura logística real.", ButtonType.OK);
        dialogo.initOwner(getScene().getWindow()); dialogo.setTitle("Acerca de DockFlow");
        dialogo.setHeaderText("DockFlow Premium 1.1.0\nMotion Edition"); DialogosUI.preparar(dialogo,"Cerrar"); dialogo.showAndWait();
    }
    VBox lateral() { return lateral; }
    Map<String, ToggleButton> botones() { return botones; }
    VBox encabezado() { return encabezado; }
    Label titulo() { return titulo; }
    Label descripcion() { return descripcion; }
    void estadoAutomatico(Node nodo) { ((VBox)((BorderPane)getCenter()).getBottom()).getChildren().add(0,nodo); }
    void indicadores(Node nodo) { contenido.getChildren().add(1, nodo); }
    void notificaciones(Node nodo) {
        BorderPane trabajo=(BorderPane)getCenter();
        // Zona reservada: nunca se superpone a datos o controles del patio.
        ScrollPane avisos=new ScrollPane(nodo);
        avisos.setId("notification-region");avisos.setFitToWidth(true);
        avisos.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        avisos.setMinHeight(112);avisos.setPrefHeight(112);avisos.setMaxHeight(112);
        avisos.getStyleClass().add("content-scroll");
        avisos.setFocusTraversable(false);
        avisos.visibleProperty().bind(javafx.beans.binding.Bindings.isNotEmpty(((Pane)nodo).getChildren()));
        avisos.managedProperty().bind(avisos.visibleProperty());
        VBox zona=new VBox(scroll,avisos);zona.setMinHeight(0);
        VBox.setVgrow(scroll,Priority.ALWAYS);
        trabajo.setCenter(zona);
    }
}
