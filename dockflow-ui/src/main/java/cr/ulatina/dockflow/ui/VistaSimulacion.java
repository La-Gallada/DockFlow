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
    private final ProgressBar ocupacion=new ProgressBar(0);
    private final Label contador=ayuda("0 intentos observados · últimos 200 eventos visibles");
    private long intentos;
    private final LivingYardView yard;
    private final MotionManager motion;

    VistaSimulacion(ControladorSimulacion control,Runnable llegada,Runnable salida,Runnable aleatorio,Runnable carga,Consumer<String> informar,MotionManager motion) {
        super(14); setMinWidth(0);this.motion=motion;yard=new LivingYardView(motion,control,visibleProperty());
        Button iniciar=boton("Iniciar / Reanudar","sim-iniciar","primary-button",control::iniciar);
        iniciar.setGraphic(RecursosUI.imagen("icons/actions/simulation-play.png",28,28));
        iniciar.disableProperty().bind(control.activoProperty());
        Button pausa=boton("Pausar","sim-pausar","secondary-button",() -> control.pausar("solicitada por el usuario"));
        pausa.setGraphic(RecursosUI.imagen("icons/actions/simulation-pause.png",28,28));
        pausa.disableProperty().bind(control.activoProperty().not());
        Label estado=new Label(); estado.setId("sim-estado"); estado.getStyleClass().add("yard-state"); estado.textProperty().bind(control.estadoProperty()); estado.setWrapText(true);
        VBox automatico=tarjeta(titulo("Control automático"),ayuda("Un paso aleatorio por tick. Inicio y reanudación siempre explícitos."),
                new FlowPane(10,8,iniciar,pausa),estado,new SimulationProgressIndicator(control),new ControlVelocidad(control,"sim-intervalo"),
                new ControlSemilla(control,"sim",informar));
        Button entrar=boton("Paso de llegada","sim-llegada","secondary-button",llegada);
        Button salir=boton("Paso de salida","sim-salida","secondary-button",salida);


        Button azar=boton("Paso aleatorio","sim-aleatorio","secondary-button",aleatorio);
        azar.setGraphic(RecursosUI.imagen("icons/actions/random-step.png",25,25));
        Button demo=boton("Cargar demostración","sim-demostracion","secondary-button",carga);
        patio.setId("sim-patio"); patio.setWrapText(true); patio.getStyleClass().add("yard-state");
        ocupacion.setId("sim-ocupacion");ocupacion.getStyleClass().add("occupancy-bar");ocupacion.setMaxWidth(Double.MAX_VALUE);
        ocupacion.setSkin(new MotionOccupancySkin(ocupacion,motion));
        ocupacion.setAccessibleText("Ocupación real del patio; el relleno visual interpola brevemente.");
        VBox manual=tarjeta(titulo("Patio en movimiento"),yard,new FlowPane(8,8,entrar,salir,azar,demo),
                ayuda("15 candidatos por ciclo de semilla. Una llegada rechazada también consume su candidato."),patio,ocupacion);
        resultado.setId("sim-resultado"); resultado.setWrapText(true); resultado.getStyleClass().add("simulation-status"); resultado.setMinHeight(Region.USE_PREF_SIZE);
        eventos.setId("sim-eventos"); eventos.getStyleClass().add("vehicle-table"); eventos.setPrefHeight(245); eventos.setMinWidth(0);
        eventos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        eventos.getColumns().add(columna("Intento",65,f -> Long.toString(f.intento())));
        eventos.getColumns().add(columna("Evento",90,f -> f.evento().tipo().toString()));
        eventos.getColumns().add(columna("Candidato",100,f -> f.evento().candidato()==null?"—":f.evento().candidato().placa()));
        eventos.getColumns().add(columna("Código",150,f -> f.evento().resultado().codigo().toString()));
        eventos.getColumns().add(columna("Resultado",90,f -> f.evento().resultado().exito()?"Éxito":"Rechazo"));
        eventos.getColumns().add(columna("Mensaje",310,f -> f.evento().resultado().mensaje()));
        eventos.setRowFactory(table -> new TableRow<>() {
            private long highlighted=-1;
            @Override protected void updateItem(Fila item,boolean empty){
                motion.finish(this);super.updateItem(item,empty);
                pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("event-new"),false);
                if(empty || item==null)return;
                if(item.intento()==intentos && highlighted!=item.intento() && MotionManager.visible(eventos)){
                    highlighted=item.intento();
                    pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("event-new"),true);
                    var fade=new javafx.animation.FadeTransition(javafx.util.Duration.millis(motion.level()==MotionSettings.Level.FULL?210:110),this);
                    fade.setFromValue(.85);fade.setToValue(1);
                    motion.playVisual(this,fade,()->{setOpacity(1);pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("event-new"),false);});
                }
            }
        });
        @SuppressWarnings("unchecked") var eventColumn=(TableColumn<Fila,String>)(TableColumn<?,?>)eventos.getColumns().get(1);
        eventColumn.setPrefWidth(106);
        eventColumn.setCellFactory(column->new TableCell<>(){
            @Override protected void updateItem(String value,boolean empty){
                super.updateItem(value,empty);setText(empty?null:value);setGraphic(null);
                if(!empty && value!=null){var row=getTableRow().getItem();Label icon=new Label(row!=null&&!row.evento().resultado().exito()?"!":value.equals("LLEGADA")?"↗":"↘");
                    icon.getStyleClass().add("event-icon");icon.setAccessibleText("Icono de evento");setGraphic(icon);}
            }
        });
        eventos.setPlaceholder(ayuda("Aún no se han observado eventos de simulación."));
        contador.setId("sim-intentos");
        getChildren().addAll(columnas(automatico,manual,1000,52),tarjeta(titulo("Bitácora de simulación"),contador,resultado,eventos,detalleTabla(eventos),
                ayuda("Estadísticas de presentación. La bitácora se vacía sólo al reiniciar la sesión completa; reiniciar semilla o patio no la borra.")));
    }
    void observar(EventoSimulacion e) {
        eventos.getItems().add(new Fila(++intentos,e));
        if(eventos.getItems().size()>200) eventos.getItems().remove(0);
        yard.observe(e);
        contador.setText(intentos+" intentos observados · últimos 200 eventos visibles");
        resultado.setText(e.tipo()+" · "+e.resultado().codigo()+" · candidato: "+(e.candidato()==null?"sin candidato":e.candidato().placa())+" · "+e.resultado().mensaje());
    }
    void mostrar(EstadoPatio e) { yard.clear(); ocupacion.setProgress((double)e.cantidad()/e.capacidad());patio.setText((e.vacia()?"Patio vacío":e.llena()?"Patio lleno":"Patio operativo")+" · "+e.cantidad()+" / "+e.capacidad()+" en espera · "+e.libres()+" libres\nFRENTE "+e.frente()+" · FIN "+e.fin()+" · ÚLTIMO "+(e.vacia()?"—":e.indiceUltimo())); }
    void reiniciarBitacora() { yard.reset(); eventos.getItems().clear(); intentos=0; contador.setText("0 intentos observados · últimos 200 eventos visibles"); resultado.setText("Sesión reiniciada. Semilla restaurada a 42."); }
}
