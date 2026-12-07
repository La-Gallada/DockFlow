package cr.ulatina.dockflow.ui;

import javafx.beans.value.ChangeListener;
import javafx.collections.ListChangeListener;
import javafx.scene.Parent;
import javafx.stage.*;

/** Un tema por ventana propietaria; incluye ventanas emergentes sin duplicar vistas. */
final class ThemeManager implements AutoCloseable {
    private final Window owner;
    private final PresentationSettings settings;
    private final MotionManager motion;
    private final ChangeListener<Boolean> preference = (o,a,b) -> refresh();
    private final ListChangeListener<Window> windows = change -> {
        while(change.next()) if(change.wasAdded()) for(Window w:change.getAddedSubList()) apply(w);
    };
    ThemeManager(Window owner, PresentationSettings settings, MotionManager motion) {
        this.owner=owner; this.settings=settings; this.motion=motion;
        settings.night.addListener(preference); Window.getWindows().addListener(windows); refresh();
    }
    private boolean owned(Window window) {
        for(Window w=window;w!=null;w=w instanceof PopupWindow p?p.getOwnerWindow():w instanceof Stage s?s.getOwner():null)
            if(w==owner)return true;
        return false;
    }
    private void apply(Window window) {
        if(owned(window) && window.getScene()!=null) {
            String css=ThemeManager.class.getResource("/motion-identity.css").toExternalForm();
            if(!window.getScene().getStylesheets().contains(css))window.getScene().getStylesheets().add(css);
            applyRoot(window.getScene().getRoot(),settings.night.get());
        }
    }
    static void applyRoot(Parent root,boolean night) {
        if(night) {if(!root.getStyleClass().contains("night"))root.getStyleClass().add("night");}
        else root.getStyleClass().remove("night");
    }
    private void refresh() {
        motion.finishAll(); apply(owner); for(Window w:Window.getWindows())apply(w);
        if(owner.getScene()!=null)motion.feedback(owner.getScene().getRoot().lookup("#titulo-vista"));
    }
    @Override public void close() { settings.night.removeListener(preference);Window.getWindows().removeListener(windows); }
}
