package cr.ulatina.dockflow.ui;

import javafx.animation.*;
import javafx.beans.property.*;
import javafx.beans.value.ChangeListener;
import javafx.scene.control.*;
import javafx.scene.layout.Region;
import javafx.util.Duration;

/** El valor público es autoritativo; sólo el relleno de esta skin interpola. */
final class MotionOccupancySkin extends SkinBase<ProgressBar> {
    private final Region track=new Region(), fill=new Region();
    private final DoubleProperty displayed=new SimpleDoubleProperty();
    private final MotionManager motion;
    private final ChangeListener<Number> changed=(o,a,b)->show(b.doubleValue());
    MotionOccupancySkin(ProgressBar control,MotionManager motion) {
        super(control);this.motion=motion;
        track.getStyleClass().add("motion-occupancy-track");fill.getStyleClass().add("motion-occupancy-fill");
        track.setMouseTransparent(true);fill.setMouseTransparent(true);getChildren().addAll(track,fill);
        displayed.addListener((o,a,b)->control.requestLayout());
        displayed.set(Math.max(0,control.getProgress()));
        control.progressProperty().addListener(changed);
    }
    private void show(double value) {
        double target=Math.max(0,Math.min(1,value)), old=displayed.get();
        motion.finish(fill);
        fill.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("full"),target==1);
        if(!MotionManager.visible(getSkinnable()) || motion.level()==MotionSettings.Level.OFF){displayed.set(target);return;}
        var animation=new Timeline(new KeyFrame(Duration.ZERO,new KeyValue(displayed,old)),
                new KeyFrame(Duration.millis(motion.level()==MotionSettings.Level.FULL?210:110),new KeyValue(displayed,target,Interpolator.EASE_OUT)));
        motion.playVisual(fill,animation,()->displayed.set(target));
    }
    @Override protected void layoutChildren(double x,double y,double w,double h) {
        track.resizeRelocate(x,y,w,h);fill.resizeRelocate(x,y,w*displayed.get(),h);
    }
    @Override public void dispose(){motion.finish(fill);getSkinnable().progressProperty().removeListener(changed);super.dispose();}
}
