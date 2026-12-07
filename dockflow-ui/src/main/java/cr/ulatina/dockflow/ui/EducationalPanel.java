package cr.ulatina.dockflow.ui;
import javafx.beans.property.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.animation.FadeTransition;
import javafx.util.Duration;
import static cr.ulatina.dockflow.ui.ComponentesOperacion.*;

/** Laboratorio plegable de la última operación; ninguna cola de explicaciones pendientes. */
final class EducationalPanel extends TitledPane {
    private final BooleanProperty enabled=new SimpleBooleanProperty(false);
    private final Label operation=label("education-operation"),result=label("education-result"),
            before=label("education-before"),after=label("education-after"),formula=label("education-formula"),
            explanation=label("education-explanation"),affected=label("education-affected"),
            fifoBefore=label("education-fifo-before"),fifoAfter=label("education-fifo-after"),complexity=label("education-complexity");
    private final TableView<EducationalEvent.Cell> comparison=new TableView<>();
    private final FlowPane invariants=new FlowPane(10,6);
    private final MotionManager motion;
    EducationalPanel(MotionManager motion){
        this.motion=motion;setId("education-panel");setText("Laboratorio algorítmico · última operación observada");
        getStyleClass().add("education-panel");setAnimated(false);setExpanded(true);setMinWidth(0);
        visibleProperty().bind(enabled);managedProperty().bind(enabled);
        enabled.addListener((o,a,b)->{motion.finish(formula);if(b)setExpanded(true);});
        expandedProperty().addListener((o,a,b)->motion.finish(formula));
        operation.getStyleClass().add("card-title");formula.getStyleClass().add("education-formula");
        result.getStyleClass().add("inline-status");complexity.getStyleClass().add("education-complexity");
        var states=columnas(new VBox(4,titulo("ANTES"),before),new VBox(4,titulo("DESPUÉS"),after),720,50);
        comparison.setId("education-comparison");comparison.getStyleClass().add("vehicle-table");comparison.setMinWidth(0);comparison.setPrefHeight(158);
        comparison.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        comparison.getColumns().add(columna("Índice",72,c->Integer.toString(c.index())));
        comparison.getColumns().add(columna("Antes",230,EducationalEvent.Cell::before));
        comparison.getColumns().add(columna("Después",230,EducationalEvent.Cell::after));
        comparison.setRowFactory(t->new TableRow<>(){
            @Override protected void updateItem(EducationalEvent.Cell cell,boolean empty){super.updateItem(cell,empty);
                pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("changed"),!empty&&cell!=null&&cell.changed());}
        });
        comparison.setAccessibleText("Comparación física anterior y posterior. Filas resaltadas: contenido o banderas modificados. Flechas para recorrer todos los índices.");
        invariants.setId("education-invariants");
        var details=new TitledPane("FIFO, invariantes y costos del servicio",new VBox(8,fifoBefore,fifoAfter,invariants,complexity,
                ayuda("N: capacidad · n: vehículos presentes · h: atenciones · L: longitud de entrada · T: longitud del reporte. Reporte O(h + T); espacio del arreglo O(N), historial O(h). El refresco de la interfaz añade su propio costo. No son tiempos de animación."),
                ayuda("Comprobaciones calculadas desde el snapshot; no sustituyen el verificador del motor. No se conoce la traza interna de búsqueda.")));
        details.setId("education-details");details.setExpanded(false);details.setAnimated(false);details.getStyleClass().add("education-details");
        VBox content=new VBox(8,operation,result,states,formula,explanation,affected,comparison,details);
        content.setMinWidth(0);content.getStyleClass().add("education-content");setContent(content);
    }
    BooleanProperty enabledProperty(){return enabled;}
    void show(EducationalEvent e){
        motion.finish(formula);
        operation.setText("#"+e.sequence()+" · "+e.operation());result.setText(e.result());
        before.setText(e.before());after.setText(e.after());formula.setText(e.formula());explanation.setText(e.explanation());
        affected.setText("Índice físico · "+e.affected());fifoBefore.setText("FIFO antes: "+e.fifoBefore());fifoAfter.setText("FIFO después: "+e.fifoAfter());complexity.setText(e.complexity());
        result.getStyleClass().removeAll("education-success","education-warning");result.getStyleClass().add(e.success()?"education-success":"education-warning");
        comparison.getItems().setAll(e.cells());invariants.getChildren().clear();
        for(var check:e.checks()){
            var label=label(null);label.setText((check.valid()?"✓ ":"! ")+check.name());
            label.getStyleClass().add(check.valid()?"education-success":"education-warning");invariants.getChildren().add(label);
        }
        if(isExpanded()&&MotionManager.visible(this)&&motion.level()!=MotionSettings.Level.OFF){
            FadeTransition fade=new FadeTransition(Duration.millis(motion.level()==MotionSettings.Level.FULL?210:110),formula);
            fade.setFromValue(.8);fade.setToValue(1);motion.playVisual(formula,fade,()->formula.setOpacity(1));
        }
    }
    private static Label label(String id){Label l=ayuda("");l.setId(id);l.setMinWidth(0);l.setMaxWidth(Double.MAX_VALUE);return l;}
}
