package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.servicio.dto.*;
import java.util.function.Consumer;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import static cr.ulatina.dockflow.ui.ComponentesOperacion.*;

/** Bitácora acotada de eventos observados; nunca es fuente del patio ni historial. */
final class VistaSimulacion extends VBox {
    private record Fila(long intento,EventoSimulacion evento) { }
    private final TableView<Fila> eventos=new TableView<>();
    private final Label resultado=new Label("Elige un paso para iniciar la simulación.");
    private final Label patio=new Label();
    private final Label contador=ayuda("0 intentos observados · últimos 200 eventos visibles");
    private long intentos;

    VistaSimulacion(ControladorSimulacion control,Runnable llegada,Runnable salida,Runnable aleatorio,Runnable carga,Consumer<String> informar) {
        super(14); setMinWidth(0);
        Button iniciar=boton("Iniciar / Reanudar","sim-iniciar","primary-button",control::iniciar);
        iniciar.setGraphic(RecursosUI.imagen("icons/actions/simulation-play.png",28,28));
        iniciar.disableProperty().bind(control.activoProperty());
        Button pausa=boton("Pausar","sim-pausar","secondary-button",() -> control.pausar("solicitada por el usuario"));
        pausa.setGraphic(RecursosUI.imagen("icons/actions/simulation-pause.png",28,28));
        pausa.disableProperty().bind(control.activoProperty().not());
        Label estado=new Label(); estado.setId("sim-estado"); estado.getStyleClass().add("yard-state"); estado.textProperty().bind(control.estadoProperty()); estado.setWrapText(true);
        ComboBox<Double> velocidad=new ComboBox<>(); velocidad.setId("sim-intervalo"); velocidad.getItems().addAll(.25,.5,1.0,2.0,5.0); velocidad.setValue(1.0);
        velocidad.setOnAction(e -> control.intervalo(velocidad.getValue()));
        Label intervalo=new Label("Segundos por paso"); intervalo.setLabelFor(velocidad);
        TextField semilla=new TextField("42"); semilla.setId("sim-semilla-entrada"); semilla.getStyleClass().add("field"); semilla.setPrefColumnCount(10);
        Label etiqueta=new Label("Nueva semilla (long)"); etiqueta.setLabelFor(semilla);
        Label aplicada=new Label(); aplicada.setId("sim-semilla-aplicada"); aplicada.textProperty().bind(control.semillaProperty().asString("Semilla aplicada: %d")); aplicada.getStyleClass().add("summary-value");
        Button reiniciar=boton("Reiniciar semilla","sim-reiniciar-semilla","secondary-button",() -> {
            control.antesDeManual();
            try { long valor=Long.parseLong(semilla.getText().strip()); control.reiniciarSemilla(valor); informar.accept("Semilla aplicada: " + valor + ". Cursor y generador restablecidos; patio e historial conservados."); }
            catch(NumberFormatException ex) { informar.accept("Entrada no interpretable: introduce una semilla long válida."); }
        });
        VBox automatico=tarjeta(titulo("Control automático"),ayuda("Un paso aleatorio por tick. Inicio y reanudación siempre explícitos."),
                new FlowPane(10,8,iniciar,pausa),estado,new FlowPane(12,8,new VBox(4,intervalo,velocidad),new VBox(4,etiqueta,semilla)),
                new FlowPane(10,8,reiniciar,aplicada),ayuda("Para reproducir una secuencia, utiliza la misma semilla, el mismo estado inicial y las mismas operaciones."));
        Button entrar=boton("Paso de llegada","sim-llegada","secondary-button",llegada);
        Button salir=boton("Paso de salida","sim-salida","secondary-button",salida);
        VBox ingreso=tarjeta(ilustracion("vehicle-arrival.png"),entrar);
        VBox egreso=tarjeta(ilustracion("vehicle-departure.png"),salir);
        Button azar=boton("Paso aleatorio","sim-aleatorio","secondary-button",aleatorio);
        azar.setGraphic(RecursosUI.imagen("icons/actions/random-step.png",25,25));
        Button demo=boton("Cargar demostración","sim-demostracion","secondary-button",carga);
        patio.setId("sim-patio"); patio.setWrapText(true); patio.getStyleClass().add("yard-state");
        VBox manual=tarjeta(titulo("Acciones manuales"),columnas(ingreso,egreso,300,50),new FlowPane(8,8,azar,demo),
                ayuda("15 candidatos por ciclo de semilla. Una llegada rechazada también consume su candidato."),patio);
        resultado.setId("sim-resultado"); resultado.setWrapText(true); resultado.getStyleClass().add("simulation-status"); resultado.setMinHeight(Region.USE_PREF_SIZE);
        eventos.setId("sim-eventos"); eventos.getStyleClass().add("vehicle-table"); eventos.setPrefHeight(245); eventos.setMinWidth(0);
        eventos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        eventos.getColumns().add(columna("Intento",65,f -> Long.toString(f.intento())));
        eventos.getColumns().add(columna("Evento",90,f -> f.evento().tipo().toString()));
        eventos.getColumns().add(columna("Candidato",100,f -> f.evento().candidato()==null?"—":f.evento().candidato().placa()));
        eventos.getColumns().add(columna("Código",150,f -> f.evento().resultado().codigo().toString()));
        eventos.getColumns().add(columna("Resultado",90,f -> f.evento().resultado().exito()?"Éxito":"Rechazo"));
        eventos.getColumns().add(columna("Mensaje",310,f -> f.evento().resultado().mensaje()));
        eventos.setPlaceholder(ayuda("Aún no se han observado eventos de simulación."));
        contador.setId("sim-intentos");
        getChildren().addAll(columnas(automatico,manual,1000,52),tarjeta(titulo("Bitácora de simulación"),contador,resultado,eventos,
                ayuda("Estadísticas de presentación. La bitácora se vacía sólo al reiniciar la sesión completa; reiniciar semilla o patio no la borra.")));
    }
    private StackPane ilustracion(String nombre) {
        StackPane marco=new StackPane(RecursosUI.imagen("illustrations/simulation/"+nombre,175,85));
        marco.setMinHeight(85); marco.setPrefHeight(85); marco.setMaxHeight(85); return marco;
    }
    void observar(EventoSimulacion e) {
        eventos.getItems().add(new Fila(++intentos,e));
        if(eventos.getItems().size()>200) eventos.getItems().remove(0);
        contador.setText(intentos+" intentos observados · últimos 200 eventos visibles");
        resultado.setText(e.tipo()+" · "+e.resultado().codigo()+" · candidato: "+(e.candidato()==null?"sin candidato":e.candidato().placa())+" · "+e.resultado().mensaje());
    }
    void mostrar(EstadoPatio e) { patio.setText(e.cantidad()+" / "+e.capacidad()+" en espera · "+e.libres()+" libres\nFRENTE "+e.frente()+" · FIN "+e.fin()+" · ÚLTIMO "+(e.vacia()?"—":e.indiceUltimo())); }
    void reiniciarBitacora() { eventos.getItems().clear(); intentos=0; contador.setText("0 intentos observados · últimos 200 eventos visibles"); resultado.setText("Sesión reiniciada. Semilla restaurada a 42."); }
}
