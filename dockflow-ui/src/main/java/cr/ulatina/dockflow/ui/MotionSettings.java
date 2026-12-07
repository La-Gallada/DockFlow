package cr.ulatina.dockflow.ui;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

/** Preferencia de presentación por sesión, independiente del patio. */
final class MotionSettings {
    enum Level {
        FULL("Completo"), REDUCED("Reducido"), OFF("Desactivado");
        private final String label;
        Level(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }
    private final ObjectProperty<Level> level = new SimpleObjectProperty<>(Level.FULL);
    ObjectProperty<Level> levelProperty() { return level; }
    Level level() { return level.get(); }
}
