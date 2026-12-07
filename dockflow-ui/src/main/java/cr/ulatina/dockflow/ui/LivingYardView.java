package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.servicio.dto.*;
import javafx.animation.*;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableBooleanValue;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.*;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/** Escena ilustrativa acotada: un evento observado, nunca un almacén de vehículos. */
final class LivingYardView extends VBox {
    private final Pane scene=new Pane(), effects=new Pane();
    private final Label event=new Label("Sin eventos observados. La escena es ilustrativa.");
    private final MotionManager motion;
    LivingYardView(MotionManager motion,ControladorSimulacion control,ObservableBooleanValue visible){
        super(5);this.motion=motion;setMinWidth(0);setId("living-yard");
        scene.setId("living-yard-scene");scene.getStyleClass().add("living-yard-scene");
        scene.setMinHeight(125);scene.setPrefHeight(145);scene.setMaxHeight(145);
        var warehouse=RecursosUI.imagen("illustrations/circular/central-warehouse.png",185,112);
        warehouse.layoutXProperty().bind(scene.widthProperty().divide(2).subtract(92.5));warehouse.setLayoutY(0);
        warehouse.setEffect(new javafx.scene.effect.DropShadow(9,Color.web("#254b43",.22)));
        Rectangle road=new Rectangle();road.getStyleClass().add("yard-road");road.setHeight(22);road.setFill(Color.web("#d1dfd7"));road.setLayoutY(123);road.widthProperty().bind(scene.widthProperty());
        Line stripe=new Line(0,134,0,134);stripe.endXProperty().bind(scene.widthProperty());stripe.setStroke(Color.WHITE);stripe.setStrokeWidth(2);stripe.getStrokeDashArray().addAll(16.0,12.0);
        Ellipse glow=new Ellipse(79,43);glow.centerXProperty().bind(scene.widthProperty().divide(2));glow.setCenterY(55);glow.setFill(Color.web("#79c5ad"));
        // Un observador del reloj existente; no AnimationTimer ni otro Timeline de negocio.
        glow.opacityProperty().bind(Bindings.createDoubleBinding(()-> control.activoProperty().get() && visible.getValue()
                && motion.level()==MotionSettings.Level.FULL ? .12+.1*Math.sin(Math.PI*control.progresoProperty().get()) : 0,
                control.activoProperty(),visible,motion.levelProperty(),control.progresoProperty()));
        effects.setId("living-yard-effects");effects.setManaged(false);effects.setMouseTransparent(true);effects.setFocusTraversable(false);
        var clip=new Rectangle();clip.widthProperty().bind(scene.widthProperty());clip.heightProperty().bind(scene.heightProperty());effects.setClip(clip);
        Rectangle paving=new Rectangle();paving.getStyleClass().add("yard-paving");paving.setHeight(50);paving.setArcWidth(18);paving.setArcHeight(18);paving.setFill(Color.web("#b9cdc1"));
        paving.widthProperty().bind(scene.widthProperty().multiply(.66));paving.layoutXProperty().bind(scene.widthProperty().multiply(.17));paving.setLayoutY(79);
        paving.setEffect(new javafx.scene.effect.DropShadow(5,Color.web("#254b43",.12)));
        Pane greenery=new Pane();greenery.setMouseTransparent(true);
        for(double side:new double[]{.08,.92})for(int i=0;i<3;i++){Circle shrub=new Circle(10-i,Color.web(i%2==0?"#779c83":"#9bb69a"));shrub.getStyleClass().add("yard-shrub");shrub.centerXProperty().bind(scene.widthProperty().multiply(side).add((i-1)*9));shrub.setCenterY(89+i*5);greenery.getChildren().add(shrub);}
        scene.getChildren().addAll(glow,paving,road,stripe,greenery,warehouse,effects);
        event.setId("living-yard-event");event.setWrapText(true);event.setMinHeight(Region.USE_PREF_SIZE);event.getStyleClass().add("card-help");
        getChildren().addAll(scene,event);
        scene.widthProperty().addListener((o,a,b)->clear());
    }
    void clear(){motion.finish(effects);effects.getChildren().clear();}
    void reset(){clear();event.setText("Sin eventos observados. La escena es ilustrativa.");}
    void observe(EventoSimulacion e){
        clear();
        boolean ok=e.resultado().exito();
        String plate=ok?e.resultado().valor().getPlaca():e.candidato()==null?"sin candidato":e.candidato().placa();
        event.setText((ok?"✓ ":"! ")+e.tipo()+" · "+plate+" · "+e.resultado().codigo()+" · Ilustración del evento");
        if(!MotionManager.visible(this) || motion.level()==MotionSettings.Level.OFF)return;
        Duration time=Duration.millis(motion.level()==MotionSettings.Level.FULL?210:110);
        var all=new ParallelTransition();
        if(ok && motion.level()==MotionSettings.Level.FULL){
            var truck=RecursosUI.imagen("illustrations/shared/cargo-truck-side.png",112,38);
            var label=new Label(plate);label.getStyleClass().add("yard-plate");
            var vehicle=new VBox(1,label,truck);vehicle.setAlignment(Pos.CENTER);vehicle.setManaged(false);
            vehicle.setId("living-yard-vehicle");vehicle.setMouseTransparent(true);vehicle.setFocusTraversable(false);
            vehicle.resizeRelocate(Math.max(2,scene.getWidth()/2-56),80,112,60);effects.getChildren().add(vehicle);
            boolean arrival=e.tipo()==TipoEvento.LLEGADA;
            var travel=new TranslateTransition(time,vehicle);travel.setFromX(arrival?-70:0);travel.setToX(arrival?0:70);
            travel.setInterpolator(Interpolator.EASE_OUT);
            var fade=new FadeTransition(time,vehicle);fade.setFromValue(arrival?.2:1);fade.setToValue(arrival?1:0);
            all.getChildren().addAll(travel,fade);
        }
        Rectangle border=new Rectangle(Math.max(0,scene.getWidth()-6),Math.max(0,scene.getHeight()-6));border.relocate(3,3);
        border.getStyleClass().add(ok?"visual-success":"visual-warning");border.setFill(Color.TRANSPARENT);border.setStroke(Color.web(ok?"#147c72":"#a45338"));border.setStrokeWidth(3);border.setArcWidth(18);border.setArcHeight(18);
        effects.getChildren().add(border);var fade=new FadeTransition(time,border);fade.setFromValue(1);fade.setToValue(0);all.getChildren().add(fade);
        motion.playVisual(effects,all,()->effects.getChildren().clear());
    }
}
