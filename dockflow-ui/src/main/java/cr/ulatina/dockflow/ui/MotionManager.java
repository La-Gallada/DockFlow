package cr.ulatina.dockflow.ui;

import java.util.IdentityHashMap;
import java.util.Map;
import javafx.animation.*;
import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.MouseEvent;
import javafx.util.Duration;

/** Efectos acotados de presentación. Nunca recibe servicios ni ejecuta negocio. */
final class MotionManager implements AutoCloseable {
    private record Effect(Animation animation, Runnable restore) { }
    private final Map<Node, Effect> active = new IdentityHashMap<>();
    private final MotionSettings settings;
    private Scene scene;
    private boolean closed;
    private final ChangeListener<MotionSettings.Level> preference = (o,a,b) -> finishAll();
    private final ChangeListener<Node> focus = (o,a,b) -> feedback(control(b));
    private final EventHandler<MouseEvent> mouse = e -> {
        Node node = e.getTarget() instanceof Node n ? control(n) : null;
        if (e.getTarget() != node) return;
        feedback(node);
    };
    private final EventHandler<MouseEvent> press = e -> {
        if (e.getTarget() instanceof Node n) feedback(control(n));
    };
    MotionManager(MotionSettings settings) {
        this.settings = settings;
        settings.levelProperty().addListener(preference);
    }
    void install(Scene value) {
        if (scene != null) throw new IllegalStateException("Motion ya instalado");
        scene = value;
        scene.addEventFilter(MouseEvent.MOUSE_ENTERED_TARGET, mouse);
        scene.addEventFilter(MouseEvent.MOUSE_PRESSED, press);
        scene.focusOwnerProperty().addListener(focus);
    }
    private static Node control(Node node) {
        while (node != null) {
            if (node instanceof ButtonBase || node instanceof TextInputControl || node instanceof ComboBoxBase<?>) return node;
            node = node.getParent();
        }
        return null;
    }
    void navigate(Node view, Node indicator) {
        finishAll();
        animate(view, MotionTokens.NORMAL, settings.level() == MotionSettings.Level.FULL ? 4 : 0);
        feedback(indicator);
    }
    void feedback(Node node) {
        if (node != null && !node.isDisabled() && node.isVisible()) animate(node, MotionTokens.MICRO, 0);
    }
    private void animate(Node node, Duration duration, double displacement) {
        finish(node);
        if (closed || settings.level() == MotionSettings.Level.OFF) return;
        // No escala ni altera tamaño, layout, foco, selección o disponibilidad.
        double opacity = node.getOpacity(), y = node.getTranslateY();
        Runnable restore = () -> { node.setOpacity(opacity); node.setTranslateY(y); };
        Timeline animation = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(node.opacityProperty(), opacity * .96),
                    new KeyValue(node.translateYProperty(), y + displacement)),
            new KeyFrame(settings.level() == MotionSettings.Level.REDUCED ? MotionTokens.MICRO : duration,
                    new KeyValue(node.opacityProperty(), opacity, Interpolator.EASE_OUT),
                    new KeyValue(node.translateYProperty(), y, Interpolator.EASE_OUT)));
        active.put(node, new Effect(animation, restore));
        animation.setOnFinished(e -> { active.remove(node); restore.run(); });
        animation.play();
    }
    static boolean visible(Node node) {
        if(node==null || node.getScene()==null)return false;
        for(Node n=node;n!=null;n=n.getParent())if(!n.isVisible())return false;
        return true;
    }
    javafx.beans.property.ReadOnlyObjectProperty<MotionSettings.Level> levelProperty(){return settings.levelProperty();}
    MotionSettings.Level level() { return settings.level(); }
    /** Registra exclusivamente animación y limpieza visual, sin callbacks de negocio. */
    void playVisual(Node owner, Animation animation, Runnable cleanup) {
        finish(owner);
        if (closed || settings.level() == MotionSettings.Level.OFF) { cleanup.run(); return; }
        active.put(owner, new Effect(animation, cleanup));
        animation.setOnFinished(e -> { active.remove(owner); cleanup.run(); });
        animation.play();
    }
    void finish(Node node) {
        Effect effect = active.remove(node);
        if (effect != null) { effect.animation().stop(); effect.restore().run(); }
    }
    void finishAll() {
        for (Node node : active.keySet().toArray(Node[]::new)) finish(node);
    }
    int activeCount() { return active.size(); }
    @Override public void close() {
        closed = true;
        finishAll();
        settings.levelProperty().removeListener(preference);
        if (scene != null) {
            scene.removeEventFilter(MouseEvent.MOUSE_ENTERED_TARGET, mouse);
            scene.removeEventFilter(MouseEvent.MOUSE_PRESSED, press);
            scene.focusOwnerProperty().removeListener(focus);
            scene = null;
        }
    }
}

