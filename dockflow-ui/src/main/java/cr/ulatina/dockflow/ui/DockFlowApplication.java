package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.servicio.GestorPatioLogistico;
import cr.ulatina.dockflow.servicio.PatioLogisticoService;
import cr.ulatina.dockflow.servicio.SimuladorPatio;
import cr.ulatina.dockflow.servicio.SimuladorPatioDeterminista;

import cr.ulatina.dockflow.servicio.dto.EstadoPatio;

import cr.ulatina.dockflow.servicio.dto.EventoSimulacion;
import cr.ulatina.dockflow.servicio.dto.CeldaArreglo;

import javafx.application.Application;

import javafx.scene.Scene;
import javafx.scene.control.Button;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

import javafx.scene.control.TextField;

import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.layout.FlowPane;
import javafx.stage.Stage;

/** Coordinación de la sesión JavaFX. Continúa la implementación original de Val. */
public final class DockFlowApplication extends Application {
    /** Crea la aplicación para su inicialización por el lanzador de JavaFX. */
    public DockFlowApplication() { }

    private PatioLogisticoService patio;
    private SimuladorPatio simulador;
    private final FormularioRegistro formulario = new FormularioRegistro(this::registrar);
    private final PanelIndicadores indicadores = new PanelIndicadores();
    private final ResumenPatio resumen = new ResumenPatio(this::consultarFrente);
    private final Label mensaje = new Label("Listo para registrar el próximo vehículo");

    private final TablaFifo tablaFifo = new TablaFifo();
    private final FlowPane arregloVisual = new FlowPane(10, 10);
    private final TextField campoBusqueda = new TextField();
    private final Label resultadoBusqueda = new Label();
    private final Label detalleCircular = new Label();
    private final Label indicesCirculares = new Label();
    private final Label consultaCircular = new Label();
    private final VistaArregloCircular circulo = new VistaArregloCircular(detalleCircular);
    private final TablaFifo fifoCircular = new TablaFifo("tabla-fifo-circular");
    private AppShell shell;
    private final MotionSettings motionSettings = new MotionSettings();
    private final MotionManager motion = new MotionManager(motionSettings);
    private final PresentationSettings presentation = new PresentationSettings();
    private final AudioManager audio = new AudioManager(presentation);
    private final NotificationManager notifications = new NotificationManager(presentation,motion);
    private ThemeManager theme;
    private SplashView splash;
    private javafx.animation.AnimationTimer startup;
    private boolean closed;
    private final java.util.concurrent.CompletableFuture<Void> ready = new java.util.concurrent.CompletableFuture<>();
    /**
     * Señala la preparación de la ventana, sin permitir completar la señal interna.
     * @return copia del resultado de inicialización para herramientas de verificación
     */
    public java.util.concurrent.CompletableFuture<Void> ready() { return ready.copy(); }
    private final EducationalAnalyzer educationalAnalyzer = new EducationalAnalyzer();
    private final EducationalPanel education = new EducationalPanel(motion);
    private ControladorSimulacion controlSimulacion;
    private VistaSimulacion vistaSimulacion;
    private VistaTurnosAtencion vistaTurnos;
    private VistaHistorialReporte vistaHistorial;
    private VistaConfiguracion vistaConfiguracion;
    private final javafx.beans.property.IntegerProperty capacidadActual = new javafx.beans.property.SimpleIntegerProperty(8);
    private final javafx.beans.property.StringProperty capacidadBorrador = new javafx.beans.property.SimpleStringProperty("8");
    private int indiceResaltado = -1;

    @Override
    public void start(Stage ventana) {
        ventana.setTitle("DockFlow · Motion Edition");
        ventana.getIcons().add(RecursosUI.imagen("branding/dockflow-icon-256.png",256,256).getImage());
        splash=new SplashView(motion);
        Scene initial=new Scene(splash,1120,720);
        initial.getStylesheets().add(getClass().getResource("/motion-identity.css").toExternalForm());
        ventana.setScene(initial);ventana.setOnHidden(e->stop());ventana.show();
        // Cada pulso prepara un grupo real de controles y permite renderizar entre grupos.
        // No existe duración mínima ni una operación de negocio diferida por una animación.
        startup=new javafx.animation.AnimationTimer(){
            private int phase;
            private boolean preparing;
            @Override public void handle(long now){
                if(closed || preparing)return;
                preparing=true;
                try {
                    switch(phase++) {
                        case 0 -> { splash.status("Preparando la sesión local…");prepareSession(); }
                        case 1 -> { splash.status("Preparando registro y arreglo circular…");prepareViews(); }
                        case 2 -> { splash.status("Preparando controles y navegación…");completeViews(); }
                        default -> { stop();present(ventana);ready.complete(null); }
                    }
                }
                catch(Throwable failure){ready.completeExceptionally(failure);DockFlowApplication.this.stop();ventana.close();throw new IllegalStateException("No se pudo preparar DockFlow",failure);}
                finally {preparing=false;}
            }
        };startup.start();
    }

    private void prepareSession() {
        patio = new GestorPatioLogistico(PatioLogisticoService.CAPACIDAD_RECOMENDADA);
        simulador = new SimuladorPatioDeterminista(patio, 42L);
        controlSimulacion = new ControladorSimulacion(simulador, this::procesarEvento);
        vistaSimulacion = new VistaSimulacion(controlSimulacion,
                () -> controlSimulacion.manual(simulador::pasoLlegada),
                () -> controlSimulacion.manual(simulador::pasoSalida),
                () -> controlSimulacion.manual(simulador::pasoAleatorio),
                () -> { controlSimulacion.antesDeManual(); procesarResultado(patio.cargarDatosDemostracion(), "Carga de demostración", EducationalAnalyzer.Operation.DEMO); }, this::informarPresentacion,motion);
        vistaTurnos = new VistaTurnosAtencion(this::consultarFrente,this::atenderSiguiente,
                () -> shell.botones().get("historial").fire());
        vistaHistorial = new VistaHistorialReporte(this::confirmarReinicio,controlSimulacion::antesDeManual,this::informarPresentacion);
    }
    private void prepareViews() {
        AppShell raiz = new AppShell(mensaje, motion);
        shell = raiz;
        circulo.motion(motion);
        indicadores.motion(motion);resumen.motion(motion);
        raiz.agregarVista("registro", "Registro y espera", "Añade un vehículo a la cola de espera del patio logístico.", crearContenido(patio));
        raiz.agregarVista("arreglo", "Arreglo circular", "Posiciones físicas e índices del snapshot actual.", crearVistaPatio());
    }
    private void completeViews() {
        AppShell raiz=shell;
        raiz.agregarVista("simulacion", "Simulación", "Control manual y automático del simulador determinista.", vistaSimulacion);
        raiz.agregarVista("turnos", "Turnos y atención", "Consulta el frente y completa atenciones en orden FIFO.", vistaTurnos);
        raiz.agregarVista("historial", "Historial y reporte", "Atenciones completadas en el orden contractual.", vistaHistorial);
        vistaConfiguracion = new VistaConfiguracion(crearControlCapacidad("config-"),controlSimulacion,
                () -> confirmarCapacidad(patio.obtenerEstado().capacidad()),this::confirmarReinicio,raiz::mostrarAcerca,this::informarPresentacion, motionSettings, education.enabledProperty());
        vistaConfiguracion.personalizar(presentation,motionSettings,education.enabledProperty(),audio);
        raiz.agregarVista("configuracion", "Configuración", "Capacidad, simulación y reinicios de la sesión local.", vistaConfiguracion);
        raiz.completarNavegacion();
        raiz.indicadores(indicadores);
        Label automatico = new Label(); automatico.textProperty().bind(controlSimulacion.estadoProperty());
        automatico.setId("automatico-global-estado"); automatico.getStyleClass().add("summary-value");
        FlowPane barraAutomatica = new FlowPane(12,6,automatico,
                ComponentesOperacion.boton("Pausar simulación","automatico-global-pausa","secondary-button",() -> controlSimulacion.pausar("solicitada desde navegación global")));
        barraAutomatica.setId("automatico-global");
        barraAutomatica.visibleProperty().bind(controlSimulacion.activoProperty());
        barraAutomatica.managedProperty().bind(barraAutomatica.visibleProperty());
        raiz.estadoAutomatico(barraAutomatica);
        raiz.notificaciones(notifications.view());
    }
    private void present(Stage ventana) {
        AppShell raiz=shell;
        Scene escena = new Scene(raiz, 1120, 720);
        escena.getStylesheets().add(getClass().getResource("/dockflow.css").toExternalForm());
        ventana.setTitle("DockFlow Premium 1.1.0 · Motion Edition | Gestión de patio");
        ventana.getIcons().clear();
        for (int tamano : new int[]{16,32,48,64,128,256,512}) {
            var icono = RecursosUI.imagen("branding/dockflow-icon-"+tamano+".png",tamano,tamano).getImage();
            ventana.getIcons().add(icono);
        }
        ventana.setMinWidth(900);
        ventana.setMinHeight(620);
        ventana.setScene(escena);
        motion.finish(splash);splash=null;
        theme=new ThemeManager(ventana,presentation,motion);
        motion.install(escena);
        education.show(educationalAnalyzer.initialize(patio.obtenerEstado()));
        refrescarVistas(patio.obtenerEstado());
        mostrarEstado(patio.obtenerEstado());
        ventana.setOnHidden(e -> stop());
        ventana.show();
        raiz.requestFocus();
        audio.play(AudioManager.Cue.STARTUP);
    }

    private VBox crearContenido(PatioLogisticoService patio) {

        javafx.scene.layout.GridPane paneles = new javafx.scene.layout.GridPane();
        paneles.setHgap(18);
        paneles.setVgap(18);
        paneles.setMinWidth(0);
        var izquierda = new javafx.scene.layout.ColumnConstraints();
        var derecha = new javafx.scene.layout.ColumnConstraints();
        izquierda.setPercentWidth(100);
        derecha.setPercentWidth(0);
        paneles.getColumnConstraints().addAll(izquierda, derecha);
        paneles.add(formulario, 0, 0);
        paneles.add(resumen, 0, 1);
        formulario.setMaxWidth(Double.MAX_VALUE);
        resumen.setMaxWidth(Double.MAX_VALUE);
        paneles.widthProperty().addListener((o, a, b) -> {
            boolean estrecho = b.doubleValue() < 840;
            izquierda.setPercentWidth(estrecho ? 100 : 57);
            derecha.setPercentWidth(estrecho ? 0 : 43);
            javafx.scene.layout.GridPane.setColumnIndex(resumen, estrecho ? 0 : 1);
            javafx.scene.layout.GridPane.setRowIndex(resumen, estrecho ? 1 : 0);
        });
        return new VBox(10, paneles, tablaFifo);
    }

    private VBox crearVistaPatio() {
        campoBusqueda.setPromptText("Buscar por placa");
        campoBusqueda.setAccessibleText("Buscar vehículo por placa");
        campoBusqueda.getStyleClass().add("field");
        Button buscar = new Button("Buscar");
        buscar.getStyleClass().add("secondary-button");
        buscar.setOnAction(evento -> buscarVehiculo());
        campoBusqueda.setOnAction(evento -> buscarVehiculo());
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
        atender.setOnAction(evento -> atenderSiguiente());
        atender.setId("circular-atender");
        Button consultar = new Button("Consultar frente");
        consultar.setId("circular-consultar");
        consultar.getStyleClass().add("secondary-button");
        consultar.setOnAction(e -> consultarFrente());
        Button registrar = new Button("Ir a Registro");
        registrar.getStyleClass().add("secondary-button");
        registrar.setOnAction(e -> shell.botones().get("registro").fire());
        busqueda.setPrefWidth(360);
        FlowPane acciones = new FlowPane(10, 8, busqueda, atender, consultar, registrar);
        VBox barra = new VBox(8, acciones, resultadoBusqueda, consultaCircular);
        barra.getStyleClass().add("card");
        consultaCircular.setId("circular-consulta");
        consultaCircular.setWrapText(true);
        consultaCircular.managedProperty().bind(consultaCircular.textProperty().isNotEmpty());
        resultadoBusqueda.managedProperty().bind(resultadoBusqueda.textProperty().isNotEmpty());
        Label tituloCircular = new Label("Vista del arreglo circular");
        tituloCircular.getStyleClass().add("card-title");
        VBox grafico = new VBox(8, tituloCircular, circulo.contexto(), circulo);
        grafico.getStyleClass().add("card");
        grafico.setMinWidth(0);
        Label leyenda = new Label("FRENTE · próxima extracción\nFIN · siguiente inserción, incluso si está llena\nÚLTIMO · última posición lógica ocupada\n\nOcupación: placa, celda física y detalle\nBorde terracota: búsqueda\nBorde verde grueso: frente\nContorno azul: selección\n\nLas posiciones físicas no se desplazan al atender. Las banderas pueden coincidir.");
        leyenda.setWrapText(true);
        leyenda.getStyleClass().add("circle-legend");
        indicesCirculares.setId("circular-indices");
        indicesCirculares.setWrapText(true);
        indicesCirculares.getStyleClass().add("yard-state");
        detalleCircular.setId("circular-detalle");
        detalleCircular.setWrapText(true);
        detalleCircular.getStyleClass().add("front-result");
        VBox lateral = new VBox(16, indicesCirculares, leyenda, detalleCircular,
                crearControlCapacidad(""));
        lateral.getStyleClass().add("card");
        lateral.setMinWidth(0);
        javafx.scene.layout.GridPane composicion = new javafx.scene.layout.GridPane();
        composicion.setHgap(14); composicion.setVgap(14);
        var izquierda = new javafx.scene.layout.ColumnConstraints();
        var derecha = new javafx.scene.layout.ColumnConstraints();
        izquierda.setPercentWidth(100); derecha.setPercentWidth(0);
        composicion.getColumnConstraints().addAll(izquierda,derecha);
        composicion.add(grafico,0,0); composicion.add(lateral,0,1);
        composicion.widthProperty().addListener((o,a,b) -> {
            boolean amplia=b.doubleValue()>=1000;
            izquierda.setPercentWidth(amplia?66:100); derecha.setPercentWidth(amplia?34:0);
            javafx.scene.layout.GridPane.setColumnIndex(lateral,amplia?1:0);
            javafx.scene.layout.GridPane.setRowIndex(lateral,amplia?0:1);
        });
        VBox fisico = new VBox(8,titulo,ayuda,arregloVisual);
        fisico.getStyleClass().add("card");
        fifoCircular.setId("fifo-circular-panel");
        return new VBox(12, barra, education, composicion, fisico, fifoCircular);
    }

    private void consultarFrente() {
        controlSimulacion.antesDeManual();
        var resultado = patio.consultarFrente();
        education.show(educationalAnalyzer.observe(EducationalAnalyzer.Operation.FRONT,resultado));
        mostrarResultado(resultado, "Consulta del frente");
        resumen.mostrarConsulta(resultado);
        consultaCircular.setText(resultado.exito() ? "Próximo: " + resultado.valor().getPlaca() + " · "
                + resultado.valor().getTransportista() + " · " + resultado.valor().getMercancia()
                + " · " + resultado.valor().getHoraLlegada() + " · " + resultado.valor().getMuelleSolicitado()
                : resultado.codigo() + " · " + resultado.mensaje());
        mostrarEstado(resultado.estado());
    }
    private void registrar() {
        controlSimulacion.antesDeManual();
        var resultado = patio.registrarVehiculo(formulario.solicitud());
        circulo.operacion(resultado.exito(), false, false);
        mostrarEstado(resultado.estado());
        education.show(educationalAnalyzer.observe(EducationalAnalyzer.Operation.INSERT,resultado));
        formulario.mostrarErrores(resultado.errores());
        mostrarResultado(resultado, "Registro");
        if (resultado.exito()) {
            invalidarBusqueda();
            formulario.completarRegistro();

        }
        refrescarVistas(resultado.estado());
    }

    private void procesarResultado(cr.ulatina.dockflow.servicio.dto.Resultado<?> resultado, String contexto, EducationalAnalyzer.Operation operation) {
        education.show(educationalAnalyzer.observe(operation,resultado));
        circulo.operacion(resultado.exito(), contexto.equals("Reinicio de sesión") || contexto.equals("Cambio de capacidad"), false);
        // Este método recibe únicamente operaciones que modifican el patio.
        if (resultado.exito()) invalidarBusqueda();
        mostrarResultado(resultado, contexto);
        mostrarEstado(resultado.estado());
        refrescarVistas(resultado.estado());
    }

    private void procesarEvento(EventoSimulacion evento) {
        var resultado = evento.resultado();
        String candidato = evento.candidato() == null ? "sin candidato" : evento.candidato().placa();

        procesarResultado(resultado, "Simulación · " + evento.tipo() + " · candidato: " + candidato,
                evento.tipo()==cr.ulatina.dockflow.servicio.dto.TipoEvento.LLEGADA ? EducationalAnalyzer.Operation.INSERT : EducationalAnalyzer.Operation.REMOVE);
        vistaSimulacion.observar(evento);
    }

    private void buscarVehiculo() {
        controlSimulacion.antesDeManual();
        var resultado = patio.buscarPorPlaca(campoBusqueda.getText());
        education.show(educationalAnalyzer.observe(EducationalAnalyzer.Operation.SEARCH,resultado));
        circulo.operacion(resultado.exito(), false, true);
        mostrarResultado(resultado, "Búsqueda");
        indiceResaltado = resultado.exito() ? resultado.valor().indiceFisico() : -1;
        resultadoBusqueda.setText(resultado.exito()
                ? resultado.valor().vehiculo().getPlaca() + " · Encontrado en índice físico " + resultado.valor().indiceFisico()
                + " · posición lógica " + resultado.valor().posicionLogica()
                + " · turno " + (resultado.valor().posicionLogica() + 1)
                : resultado.codigo() + " · " + resultado.mensaje());
        refrescarVistas(resultado.estado());
    }

    private void invalidarBusqueda() {
        indiceResaltado = -1;
        resumen.invalidarConsulta();
        consultaCircular.setText("");
        resultadoBusqueda.setText("");
    }

    private void mostrarResultado(cr.ulatina.dockflow.servicio.dto.Resultado<?> resultado, String contexto) {
        mensaje.setText(contexto + (resultado.exito() ? " · Completada · " : " · Rechazada · ")
                + resultado.codigo() + " · " + resultado.mensaje());
        mensaje.setAccessibleText(mensaje.getText());
        mensaje.getStyleClass().removeAll("message-success", "message-error");
        mensaje.getStyleClass().add(resultado.exito() ? "message-success" : "message-error");
        boolean automatico=controlSimulacion.activoProperty().get();
        // Los éxitos automáticos ya están en bitácora/KPI. Sólo alertas relevantes interrumpen visualmente.
        boolean pausaContractual=!resultado.exito() && (resultado.codigo().name().equals("COLA_LLENA")
                || resultado.codigo().name().equals("COLA_VACIA") || resultado.codigo().name().equals("NO_ENCONTRADO"));
        if(!automatico || pausaContractual) {
            notifications.show(resultado.exito()?NotificationManager.Kind.SUCCESS:NotificationManager.Kind.WARNING,
                    contexto,resultado.codigo()+" · "+resultado.mensaje());
            if(!automatico)audio.play(!resultado.exito()?AudioManager.Cue.WARNING:contexto.equals("Registro")?AudioManager.Cue.REGISTER:contexto.equals("Atención")?AudioManager.Cue.ATTEND:AudioManager.Cue.NOTICE);
        }
    }

    private void confirmarReinicio() {
        controlSimulacion.pausar("confirmación de reinicio");
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "Se eliminarán los vehículos en espera, el historial y la bitácora. Se restauran capacidad 8 y semilla 42. Se conserva el intervalo de simulación; el automático permanece pausado.", ButtonType.OK, ButtonType.CANCEL);
        confirmacion.setTitle("Confirmar reinicio");
        confirmacion.initOwner(mensaje.getScene().getWindow());
        confirmacion.setHeaderText("¿Reiniciar la sesión y restaurar semilla 42?");
        DialogosUI.preparar(confirmacion,"Confirmar reinicio de sesión");
        confirmacion.showAndWait().filter(ButtonType.OK::equals).ifPresent(ok -> {
            var resultado = patio.reiniciar(PatioLogisticoService.CAPACIDAD_RECOMENDADA);
            if (resultado.exito()) { controlSimulacion.reiniciarSemilla(42L); vistaSimulacion.reiniciarBitacora(); }
            procesarResultado(resultado, "Reinicio de sesión", EducationalAnalyzer.Operation.RESET);
        });
    }

    private void refrescarVistas(EstadoPatio estado) {
        tablaFifo.mostrar(estado);
        fifoCircular.mostrar(estado);
        circulo.mostrar(estado, indiceResaltado);
        indicesCirculares.setText("Capacidad " + estado.capacidad() + " · " + estado.cantidad() + " ocupadas · " + estado.libres() + " libres\n"
                + "FRENTE " + estado.frente() + "  ·  FIN " + estado.fin() + "  ·  ÚLTIMO " + (estado.vacia()?"—":estado.indiceUltimo())
                + "\n" + (estado.vacia()?"Patio vacío":estado.llena()?"Patio lleno":"Patio operativo"));
        arregloVisual.getChildren().clear();
        CeldaArreglo[] celdas = estado.celdas();
        for (CeldaArreglo celda : celdas) arregloVisual.getChildren().add(crearCelda(celda));
        var reporteActual = patio.generarReporte();
        vistaHistorial.mostrar(reporteActual);
        vistaTurnos.mostrar(estado,reporteActual);
        vistaSimulacion.mostrar(estado);
    }

    private VBox crearCelda(CeldaArreglo celda) {
        Label indice = new Label("ÍNDICE " + celda.indice());
        indice.getStyleClass().add("cell-index");
        Label contenido = new Label(celda.ocupada() ? celda.vehiculo().getPlaca() : "LIBRE");
        contenido.getStyleClass().add("cell-value");
        Label banderas = new Label((celda.esFrente() ? "FRENTE  " : "")
                + (celda.esFin() ? "FIN  " : "") + (celda.esUltimo() ? "ÚLTIMO" : ""));
        banderas.getStyleClass().add("cell-flags");
        Label logica = new Label(celda.ocupada() ? "Lógica " + celda.posicionLogica() + " · turno " + (celda.posicionLogica()+1) : "Sin posición lógica");
        logica.getStyleClass().add("summary-label");
        VBox caja = new VBox(5, indice, contenido, logica, banderas);
        caja.setId("fisica-" + celda.indice());
        caja.getStyleClass().addAll("physical-cell", celda.ocupada() ? "physical-cell-filled" : "physical-cell-free");
        if (celda.indice() == indiceResaltado) caja.getStyleClass().add("physical-cell-highlight");
        return caja;
    }

    private void mostrarEstado(EstadoPatio estado) {
        indicadores.mostrar(estado);

        resumen.mostrar(estado);
        if (capacidadActual.get()!=estado.capacidad()) {
            capacidadActual.set(estado.capacidad()); capacidadBorrador.set(Integer.toString(estado.capacidad()));
        }
        vistaConfiguracion.mostrar(estado);
    }

    private ControlCapacidad crearControlCapacidad(String prefijo) {
        return new ControlCapacidad(prefijo,capacidadBorrador,capacidadActual,this::confirmarCapacidad,this::mostrarErrorCapacidad);
    }
    private void confirmarCapacidad(int capacidad) {
        controlSimulacion.pausar("confirmación de reinicio");
        Alert dialogo = new Alert(Alert.AlertType.CONFIRMATION,
                "Se eliminarán la cola y el historial. Se conservan semilla, cursor, generador, velocidad y bitácora. El automático permanece pausado.", ButtonType.OK, ButtonType.CANCEL);
        dialogo.setTitle("Cambiar capacidad");
        dialogo.setHeaderText("¿Reiniciar el patio con capacidad " + capacidad + "?");
        dialogo.initOwner(mensaje.getScene().getWindow());
        DialogosUI.preparar(dialogo,"Confirmar reinicio del patio");
        dialogo.showAndWait().filter(ButtonType.OK::equals).ifPresent(ok -> procesarResultado(patio.reiniciar(capacidad), "Cambio de capacidad", EducationalAnalyzer.Operation.RESET));
    }

    private void mostrarErrorCapacidad(String texto) {
        controlSimulacion.antesDeManual();
        mensaje.setText("Capacidad · Entrada no interpretable · " + texto);
        mensaje.setAccessibleText(mensaje.getText());
        mensaje.getStyleClass().removeAll("message-success", "message-error");
        mensaje.getStyleClass().add("message-error");
    }

    private void atenderSiguiente() {
        controlSimulacion.antesDeManual();
        procesarResultado(patio.llamarSiguiente(), "Atención", EducationalAnalyzer.Operation.REMOVE);
    }
    private void informarPresentacion(String texto) {
        mensaje.setText(texto); mensaje.setAccessibleText(texto);
        mensaje.getStyleClass().removeAll("message-success","message-error");
        mensaje.getStyleClass().add(texto.startsWith("Entrada") || texto.startsWith("Error") ? "message-error" : "message-success");
        boolean error=texto.startsWith("Entrada")||texto.startsWith("Error");
        notifications.show(error?NotificationManager.Kind.ERROR:NotificationManager.Kind.INFO,error?"Revisar operación":"Información",texto);
        audio.play(error?AudioManager.Cue.WARNING:AudioManager.Cue.NOTICE);
    }
    @Override public void stop() {
        closed=true;if(startup!=null)startup.stop();
        if(controlSimulacion!=null)controlSimulacion.cerrar();
        notifications.close();audio.close();if(theme!=null)theme.close();motion.close();
        if(!ready.isDone())ready.completeExceptionally(new IllegalStateException("Inicio cancelado"));
    }

    /**
     * Inicia el ciclo de vida de la aplicación JavaFX.
     * @param args argumentos recibidos por el lanzador
     */
    public static void main(String[] args) { launch(args); }
}
