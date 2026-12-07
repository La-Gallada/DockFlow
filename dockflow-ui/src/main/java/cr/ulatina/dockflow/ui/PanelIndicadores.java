package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.servicio.dto.EstadoPatio;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

/** Cuatro lecturas del mismo snapshot; ninguna métrica histórica inventada. */
final class PanelIndicadores extends GridPane {
    private final Label cantidad = valor("kpi-cantidad");
    private final Label libres = valor("kpi-libres");
    private final Label atendidos = valor("kpi-atendidos");
    private final Label capacidad = valor("kpi-capacidad");

    private MotionManager motion;
    private final java.util.Map<Label,Label> anteriores=new java.util.IdentityHashMap<>();
    private final java.util.Map<Label,HBox> tarjetas=new java.util.IdentityHashMap<>();
    void motion(MotionManager value){motion=value;}
    PanelIndicadores() {
        setHgap(14);
        setVgap(14);

        setMinWidth(0);
        getChildren().addAll(
                tarjeta("En espera", cantidad, "vehículos en cola", "vehicles-waiting", "stat-cyan"),
                tarjeta("Espacios libres", libres, "disponibles ahora", "free-spaces", "stat-violet"),
                tarjeta("Atendidos", atendidos, "total de la sesión", "vehicles-served", "stat-orange"),
                tarjeta("Capacidad", capacidad, "espacios del patio", "yard-capacity", "stat-teal"));
        adaptar(2);
        widthProperty().addListener((o, a, b) -> adaptar(b.doubleValue() >= 900 ? 4 : 2));
    }

    private int columnasActuales;
    private void adaptar(int columnas) {
        if (columnasActuales == columnas) return;
        columnasActuales = columnas;
        getColumnConstraints().clear();
        for (int i = 0; i < columnas; i++) {
            ColumnConstraints columna = new ColumnConstraints();
            columna.setPercentWidth(100.0 / columnas);
            getColumnConstraints().add(columna);
        }
        for (int i = 0; i < getChildren().size(); i++) {
            setColumnIndex(getChildren().get(i), i % columnas);
            setRowIndex(getChildren().get(i), i / columnas);
        }
    }
    private static Label valor(String id) {
        Label valor = new Label();
        valor.setId(id);
        valor.getStyleClass().add("stat-value");
        return valor;
    }

    private HBox tarjeta(String titulo, Label valor, String detalle, String imagen, String clase) {
        Label nombre = new Label(titulo);
        nombre.getStyleClass().add("stat-label");
        Label ayuda = new Label(detalle);
        ayuda.getStyleClass().add("stat-detail");
        Label anterior=new Label();anterior.getStyleClass().add("kpi-previous");
        anterior.setId(valor.getId()+"-anterior");anterior.setMouseTransparent(true);anterior.setFocusTraversable(false);
        anterior.setMinWidth(0);anterior.setWrapText(true);
        HBox numeros=new HBox(8,valor,anterior);numeros.setAlignment(Pos.CENTER_LEFT);
        VBox texto = new VBox(1, nombre, numeros, ayuda);
        anteriores.put(valor,anterior);
        texto.setMinWidth(0);
        HBox tarjeta = new HBox(8, RecursosUI.imagen("icons/kpi/" + imagen + ".png", 76, 76), texto);
        tarjeta.getStyleClass().addAll("stat-card", clase);
        tarjeta.setAlignment(Pos.CENTER_LEFT);
        tarjeta.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        tarjeta.setMinWidth(0);
        tarjeta.setPrefHeight(96);
        tarjetas.put(valor,tarjeta);
        return tarjeta;
    }

    private void actualizar(Label label,int value){
        String previous=label.getText(), next=Integer.toString(value);
        if(next.equals(previous))return;
        label.setText(next); // Autoritativo antes de cualquier transición.
        HBox card=tarjetas.get(label);Label ghost=anteriores.get(label);
        if(motion==null)return;
        motion.finish(card);
        if(previous.isEmpty() || motion.level()==MotionSettings.Level.OFF || !MotionManager.visible(this))return;
        boolean up=value>Integer.parseInt(previous);
        var state=javafx.css.PseudoClass.getPseudoClass(up?"increased":"decreased");
        card.pseudoClassStateChanged(state,true);ghost.setText("antes "+previous);ghost.setOpacity(1);
        var fade=new javafx.animation.FadeTransition(javafx.util.Duration.millis(motion.level()==MotionSettings.Level.FULL?210:110),ghost);
        fade.setFromValue(1);fade.setToValue(0);
        var group=new javafx.animation.ParallelTransition(fade);
        if(motion.level()==MotionSettings.Level.FULL){
            var shift=new javafx.animation.TranslateTransition(javafx.util.Duration.millis(210),ghost);
            shift.setFromY(up?4:-4);shift.setToY(0);group.getChildren().add(shift);
        }
        motion.playVisual(card,group,()->{card.pseudoClassStateChanged(state,false);ghost.setText("");ghost.setOpacity(1);ghost.setTranslateY(0);});
    }
    void mostrar(EstadoPatio estado) {
        actualizar(cantidad,estado.cantidad());
        actualizar(libres,estado.libres());
        actualizar(atendidos,estado.totalAtendidos());
        actualizar(capacidad,estado.capacidad());
    }
}
