package cr.ulatina.dockflow.ui;

import javafx.beans.property.*;

/** Preferencias de esta ejecución; no almacenan datos del patio. */
final class PresentationSettings {
    final BooleanProperty night = new SimpleBooleanProperty(false);
    final BooleanProperty notifications = new SimpleBooleanProperty(true);
    final BooleanProperty sound = new SimpleBooleanProperty(false);
    final DoubleProperty volume = new SimpleDoubleProperty(.25);
    void reset(MotionSettings motion, BooleanProperty educational) {
        night.set(false); notifications.set(true); sound.set(false); volume.set(.25);
        motion.levelProperty().set(MotionSettings.Level.FULL); educational.set(false);
    }
}
