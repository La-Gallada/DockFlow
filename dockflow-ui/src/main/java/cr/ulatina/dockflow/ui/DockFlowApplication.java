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

import javafx.scene.control.TextArea;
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
    private final Label resultadoSimulacion = new Label("Elige un paso para iniciar la simulación.");
    private final TextArea reporte = new TextArea();
    private int indiceResaltado = -1;

    @Override
    public void start(Stage ventana) {
        patio = new GestorPatioLogistico(PatioLogisticoService.CAPACIDAD_RECOMENDADA);
        simulador = new SimuladorPatioDeterminista(patio, 42L);
        AppShell raiz = new AppShell(mensaje);
        raiz.agregarVista("registro", "Registro y espera", "Añade un vehículo a la cola de espera del patio logístico.", crearContenido(patio));
        raiz.agregarVista("arreglo", "Arreglo circular", "Posiciones físicas e índices del snapshot actual.", crearVistaPatio());
        raiz.agregarVista("simulacion", "Simulación", "Ejecuta un paso del simulador determinista.", crearVistaSimulacion());
        raiz.pendiente("turnos", "Turnos y atención", "M11");
        raiz.agregarVista("historial", "Historial y reporte", "Atenciones completadas en el orden contractual.", crearVistaHistorial());
        raiz.pendiente("configuracion", "Configuración", "M12");
        raiz.completarNavegacion();
        raiz.indicadores(indicadores);
        Scene escena = new Scene(raiz, 1120, 720);
        escena.getStylesheets().add(getClass().getResource("/dockflow.css").toExternalForm());
        ventana.setTitle("DockFlow Premium | Gestión de patio");
        ventana.setMinWidth(900);
        ventana.setMinHeight(620);
        ventana.setScene(escena);
        refrescarVistas(patio.obtenerEstado());
        mostrarEstado(patio.obtenerEstado());
        ventana.show();
        raiz.requestFocus();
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
        return new VBox(20, paneles, tablaFifo);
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
        reporte.setPrefHeight(300);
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

    private void consultarFrente() {
        var resultado = patio.consultarFrente();
        mostrarResultado(resultado, "Consulta del frente");
        resumen.mostrarConsulta(resultado);
        mostrarEstado(resultado.estado());
    }
    private void registrar() {
        var resultado = patio.registrarVehiculo(formulario.solicitud());
        mostrarEstado(resultado.estado());
        formulario.mostrarErrores(resultado.errores());
        mostrarResultado(resultado, "Registro");
        if (resultado.exito()) {
            invalidarBusqueda();
            formulario.completarRegistro();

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
        resumen.invalidarConsulta();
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
        tablaFifo.mostrar(estado);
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
        indicadores.mostrar(estado);

        resumen.mostrar(estado);
    }

    public static void main(String[] args) { launch(args); }
}
