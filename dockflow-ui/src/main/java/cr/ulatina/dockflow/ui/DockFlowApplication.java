package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.servicio.GestorPatioLogistico;
import cr.ulatina.dockflow.servicio.PatioLogisticoService;
import cr.ulatina.dockflow.servicio.SimuladorPatio;
import cr.ulatina.dockflow.servicio.SimuladorPatioDeterminista;
import cr.ulatina.dockflow.servicio.dto.CampoVehiculo;
import cr.ulatina.dockflow.servicio.dto.ErrorCampo;
import cr.ulatina.dockflow.servicio.dto.EstadoPatio;
import cr.ulatina.dockflow.servicio.dto.SolicitudRegistro;
import cr.ulatina.dockflow.servicio.dto.EventoSimulacion;
import cr.ulatina.dockflow.servicio.dto.CeldaArreglo;
import cr.ulatina.dockflow.modelo.Vehiculo;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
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
import javafx.scene.layout.FlowPane;
import javafx.stage.Stage;

import java.util.EnumMap;
import java.util.Map;
import javafx.beans.property.ReadOnlyStringWrapper;

/** Ventana gráfica de registro para la aceptación M08. */
public final class DockFlowApplication extends Application {
    private PatioLogisticoService patio;
    private SimuladorPatio simulador;
    private final Map<CampoVehiculo, TextField> campos = new EnumMap<>(CampoVehiculo.class);
    private final Map<CampoVehiculo, Label> errores = new EnumMap<>(CampoVehiculo.class);
    private final Label cantidad = new Label("0");
    private final Label libres = new Label("8");
    private final Label atendidos = new Label("0");
    private final Label ubicacion = new Label();
    private final Label mensaje = new Label("Listo para registrar el próximo vehículo");
    private final Label estadoConexion = new Label("●  Motor conectado");
    private final TableView<Vehiculo> tablaFifo = new TableView<>();
    private final FlowPane arregloVisual = new FlowPane(10, 10);
    private final TextField campoBusqueda = new TextField();
    private final Label resultadoBusqueda = new Label();
    private final Label resultadoSimulacion = new Label("Elige un paso para iniciar la simulación.");
    private final TextArea reporte = new TextArea();
    private int indiceResaltado = -1;

    @Override
    public void start(Stage ventana) {
        patio = new GestorPatioLogistico(PatioLogisticoService.CAPACIDAD_RECOMENDADA);
        simulador = new SimuladorPatioDeterminista(patio, 42L);
        BorderPane raiz = new BorderPane();
        raiz.getStyleClass().add("app-root");
        raiz.setLeft(crearBarraLateral());
        BorderPane trabajo = new BorderPane(crearContenido(patio));
        mensaje.setId("resultado");
        mensaje.getStyleClass().add("message");
        mensaje.setWrapText(true);
        mensaje.setMaxWidth(Double.MAX_VALUE);
        VBox estadoGlobal = new VBox(mensaje);
        estadoGlobal.getStyleClass().add("global-status");
        trabajo.setBottom(estadoGlobal);
        raiz.setCenter(trabajo);
        raiz.setFocusTraversable(true);

        Scene escena = new Scene(raiz, 1120, 720);
        escena.getStylesheets().add(getClass().getResource("/dockflow.css").toExternalForm());
        ventana.setTitle("DockFlow | Centro de registro");
        ventana.setMinWidth(900);
        ventana.setMinHeight(620);
        ventana.setScene(escena);
        refrescarVistas(patio.obtenerEstado());
        mostrarEstado(patio.obtenerEstado());
        ventana.show();
        raiz.requestFocus();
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
        FlowPane paneles = new FlowPane(18, 18, formulario, resumen);
        formulario.prefWidthProperty().bind(javafx.beans.binding.Bindings
                .when(paneles.widthProperty().lessThan(760))
                .then(paneles.widthProperty()).otherwise(paneles.widthProperty().subtract(318)));
        resumen.prefWidthProperty().bind(javafx.beans.binding.Bindings
                .when(paneles.widthProperty().lessThan(760))
                .then(paneles.widthProperty()).otherwise(300));
        HBox.setHgrow(formulario, Priority.ALWAYS);
        formulario.setMaxWidth(Double.MAX_VALUE);

        TabPane pestañas = new TabPane(
                pestaña("Registro y espera", new VBox(18, paneles, crearTablaFifo())),
                pestaña("Arreglo circular", crearVistaPatio()),
                pestaña("Simulación", crearVistaSimulacion()),
                pestaña("Historial y reporte", crearVistaHistorial()));
        pestañas.getStyleClass().add("main-tabs");
        VBox contenido = new VBox(26, hero, indicadores, pestañas);
        contenido.getStyleClass().add("content");
        contenido.setPadding(new Insets(34, 42, 38, 42));
        ScrollPane desplazamiento = new ScrollPane(contenido);
        desplazamiento.getStyleClass().add("content-scroll");
        desplazamiento.setFitToWidth(true);
        return desplazamiento;
    }

    private Tab pestaña(String titulo, javafx.scene.Node contenido) {
        Tab pestaña = new Tab(titulo, contenido);
        pestaña.setClosable(false);
        return pestaña;
    }

    private VBox crearTablaFifo() {
        configurarTabla();
        Label titulo = new Label("Vehículos en espera · orden FIFO");
        titulo.getStyleClass().add("card-title");
        Label ayuda = new Label("La primera fila representa el próximo vehículo a atender.");
        ayuda.getStyleClass().add("card-help");
        ayuda.setWrapText(true);
        ayuda.setMinHeight(Region.USE_PREF_SIZE);
        VBox tarjeta = new VBox(10, titulo, ayuda, tablaFifo);
        tarjeta.getStyleClass().add("card");
        tablaFifo.setPrefHeight(235);
        return tarjeta;
    }

    private void configurarTabla() {
        TableColumn<Vehiculo, String> turno = columna("Turno", v -> "" + (tablaFifo.getItems().indexOf(v) + 1));
        TableColumn<Vehiculo, String> placa = columna("Placa", Vehiculo::getPlaca);
        TableColumn<Vehiculo, String> transportista = columna("Transportista", Vehiculo::getTransportista);
        TableColumn<Vehiculo, String> mercancia = columna("Mercancía", Vehiculo::getMercancia);
        TableColumn<Vehiculo, String> hora = columna("Llegada", v -> v.getHoraLlegada().toString());
        TableColumn<Vehiculo, String> muelle = columna("Muelle", Vehiculo::getMuelleSolicitado);
        tablaFifo.getColumns().setAll(turno, placa, transportista, mercancia, hora, muelle);
        tablaFifo.getStyleClass().add("vehicle-table");
        tablaFifo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private TableColumn<Vehiculo, String> columna(String titulo, java.util.function.Function<Vehiculo, String> valor) {
        TableColumn<Vehiculo, String> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(dato -> new ReadOnlyStringWrapper(valor.apply(dato.getValue())));
        return columna;
    }

    private VBox crearVistaPatio() {
        campoBusqueda.setPromptText("Buscar por placa");
        campoBusqueda.getStyleClass().add("field");
        Button buscar = new Button("Buscar");
        buscar.getStyleClass().add("secondary-button");
        buscar.setOnAction(evento -> buscarVehiculo());
        resultadoBusqueda.getStyleClass().add("inline-status");
        resultadoBusqueda.setWrapText(true);
        HBox busqueda = new HBox(10, campoBusqueda, buscar);
        HBox.setHgrow(campoBusqueda, Priority.ALWAYS);
        arregloVisual.getStyleClass().add("physical-grid");
        Label titulo = new Label("Vista física del arreglo");
        titulo.getStyleClass().add("card-title");
        Label ayuda = new Label("Cada celda conserva su índice físico y sus banderas FRENTE, FIN y ÚLTIMO.");
        ayuda.getStyleClass().add("card-help");
        ayuda.setWrapText(true);
        ayuda.setMinHeight(Region.USE_PREF_SIZE);
        Button atender = new Button("Atender siguiente");
        atender.getStyleClass().add("secondary-button");
        atender.setOnAction(evento -> procesarResultado(patio.llamarSiguiente(), "Atención"));
        VBox tarjeta = new VBox(15, titulo, ayuda, busqueda, resultadoBusqueda, arregloVisual, atender);
        tarjeta.getStyleClass().add("card");
        return tarjeta;
    }

    private VBox crearVistaSimulacion() {
        Label titulo = new Label("Simulación por pasos");
        titulo.getStyleClass().add("card-title");
        Label ayuda = new Label("Cada botón ejecuta exactamente un paso del simulador determinista.");
        ayuda.getStyleClass().add("card-help");
        ayuda.setWrapText(true);
        ayuda.setMinHeight(Region.USE_PREF_SIZE);
        Button llegada = new Button("↗  Paso de llegada");
        Button salida = new Button("↘  Paso de salida");
        Button aleatorio = new Button("✦  Paso aleatorio");
        Button carga = new Button("▣  Cargar demostración");
        llegada.getStyleClass().addAll("secondary-button", "simulation-button");
        salida.getStyleClass().addAll("secondary-button", "simulation-button");
        aleatorio.getStyleClass().addAll("secondary-button", "simulation-button");
        carga.getStyleClass().addAll("secondary-button", "simulation-button");
        llegada.setOnAction(evento -> procesarEvento(simulador.pasoLlegada()));
        salida.setOnAction(evento -> procesarEvento(simulador.pasoSalida()));
        aleatorio.setOnAction(evento -> procesarEvento(simulador.pasoAleatorio()));
        carga.setOnAction(evento -> procesarResultado(patio.cargarDatosDemostracion(), "Carga de demostración"));
        resultadoSimulacion.setWrapText(true);
        resultadoSimulacion.getStyleClass().add("simulation-status");
        FlowPane controles = new FlowPane(10, 10, llegada, salida, aleatorio, carga);
        VBox tarjeta = new VBox(15, titulo, ayuda, controles, resultadoSimulacion);
        tarjeta.getStyleClass().add("card");
        return tarjeta;
    }

    private VBox crearVistaHistorial() {
        Label titulo = new Label("Historial y reporte");
        titulo.getStyleClass().add("card-title");
        Label ayuda = new Label("Atenciones en orden cronológico, directamente desde generarReporte().");
        ayuda.getStyleClass().add("card-help");
        ayuda.setWrapText(true);
        ayuda.setMinHeight(Region.USE_PREF_SIZE);
        reporte.setEditable(false);
        reporte.setWrapText(true);
        reporte.getStyleClass().add("report-area");
        Button reiniciar = new Button("↻  Reiniciar patio");
        reiniciar.getStyleClass().add("danger-button");
        reiniciar.setOnAction(evento -> confirmarReinicio());
        VBox tarjeta = new VBox(15, titulo, ayuda, reporte, reiniciar);
        tarjeta.getStyleClass().add("card");
        VBox.setVgrow(reporte, Priority.ALWAYS);
        return tarjeta;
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
        ayuda.setWrapText(true);
        ayuda.setMinHeight(Region.USE_PREF_SIZE);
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
        VBox tarjeta = new VBox(22, encabezado, formulario, registrar);
        tarjeta.getStyleClass().add("card");
        return tarjeta;
    }

    private VBox crearResumen() {
        Label titulo = new Label("Estado del patio");
        titulo.getStyleClass().add("card-title");
        Label ayuda = new Label("Lectura en tiempo real del snapshot actual.");
        ayuda.getStyleClass().add("card-help");
        ayuda.setWrapText(true);
        ayuda.setMinHeight(Region.USE_PREF_SIZE);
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
        error.setMinHeight(Region.USE_PREF_SIZE);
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
        mostrarResultado(resultado, "Registro");
        if (resultado.exito()) {
            invalidarBusqueda();
            campos.values().forEach(TextField::clear);
            campos.get(CampoVehiculo.PLACA).requestFocus();
        }
        refrescarVistas(resultado.estado());
    }

    private void procesarResultado(cr.ulatina.dockflow.servicio.dto.Resultado<?> resultado, String contexto) {
        // Este método recibe únicamente operaciones que modifican el patio.
        if (resultado.exito()) invalidarBusqueda();
        mostrarResultado(resultado, contexto);
        mostrarEstado(resultado.estado());
        refrescarVistas(resultado.estado());
    }

    private void procesarEvento(EventoSimulacion evento) {
        var resultado = evento.resultado();
        String candidato = evento.candidato() == null ? "sin candidato" : evento.candidato().placa();
        resultadoSimulacion.setText(evento.tipo() + " · " + resultado.codigo()
                + " · candidato: " + candidato + " · " + resultado.mensaje());
        procesarResultado(resultado, "Simulación · " + evento.tipo() + " · candidato: " + candidato);
    }

    private void buscarVehiculo() {
        var resultado = patio.buscarPorPlaca(campoBusqueda.getText());
        mostrarResultado(resultado, "Búsqueda");
        indiceResaltado = resultado.exito() ? resultado.valor().indiceFisico() : -1;
        resultadoBusqueda.setText(resultado.exito()
                ? "Encontrado en índice físico " + resultado.valor().indiceFisico()
                + " · turno " + (resultado.valor().posicionLogica() + 1)
                : resultado.codigo() + " · " + resultado.mensaje());
        refrescarVistas(resultado.estado());
    }

    private void invalidarBusqueda() {
        indiceResaltado = -1;
        resultadoBusqueda.setText("");
    }

    private void mostrarResultado(cr.ulatina.dockflow.servicio.dto.Resultado<?> resultado, String contexto) {
        mensaje.setText(contexto + (resultado.exito() ? " · Completada · " : " · Rechazada · ")
                + resultado.codigo() + " · " + resultado.mensaje());
        mensaje.setAccessibleText(mensaje.getText());
        mensaje.getStyleClass().removeAll("message-success", "message-error");
        mensaje.getStyleClass().add(resultado.exito() ? "message-success" : "message-error");
    }

    private void confirmarReinicio() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "Se vaciarán la cola y el historial de esta sesión.", ButtonType.OK, ButtonType.CANCEL);
        confirmacion.setTitle("Confirmar reinicio");
        confirmacion.initOwner(mensaje.getScene().getWindow());
        confirmacion.setHeaderText("¿Reiniciar el patio?");
        confirmacion.showAndWait().filter(ButtonType.OK::equals).ifPresent(ok -> {
            var resultado = patio.reiniciar(PatioLogisticoService.CAPACIDAD_RECOMENDADA);
            if (resultado.exito()) simulador.reiniciarSemilla(42L);
            procesarResultado(resultado, "Reinicio de sesión");
            resultadoSimulacion.setText("Sesión reiniciada. Semilla restaurada a 42.");
        });
    }

    private void refrescarVistas(EstadoPatio estado) {
        tablaFifo.getItems().setAll(estado.ordenFifo());
        arregloVisual.getChildren().clear();
        CeldaArreglo[] celdas = estado.celdas();
        for (CeldaArreglo celda : celdas) arregloVisual.getChildren().add(crearCelda(celda));
        var reporteActual = patio.generarReporte();
        reporte.setText(reporteActual.total() == 0 ? "Aún no hay atenciones registradas." : reporteActual.textoPlano());
    }

    private VBox crearCelda(CeldaArreglo celda) {
        Label indice = new Label("ÍNDICE " + celda.indice());
        indice.getStyleClass().add("cell-index");
        Label contenido = new Label(celda.ocupada() ? celda.vehiculo().getPlaca() : "LIBRE");
        contenido.getStyleClass().add("cell-value");
        Label banderas = new Label((celda.esFrente() ? "FRENTE  " : "")
                + (celda.esFin() ? "FIN  " : "") + (celda.esUltimo() ? "ÚLTIMO" : ""));
        banderas.getStyleClass().add("cell-flags");
        VBox caja = new VBox(5, indice, contenido, banderas);
        caja.getStyleClass().addAll("physical-cell", celda.ocupada() ? "physical-cell-filled" : "physical-cell-free");
        if (celda.indice() == indiceResaltado) caja.getStyleClass().add("physical-cell-highlight");
        return caja;
    }

    private void mostrarEstado(EstadoPatio estado) {
        cantidad.setText(String.valueOf(estado.cantidad()));
        libres.setText(String.valueOf(estado.libres()));
        atendidos.setText(String.valueOf(estado.totalAtendidos()));
        ubicacion.setText("Índice " + estado.frente() + "  →  " + estado.fin());
    }

    public static void main(String[] args) { launch(args); }
}
