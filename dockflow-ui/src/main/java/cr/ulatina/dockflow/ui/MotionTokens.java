package cr.ulatina.dockflow.ui;

import javafx.util.Duration;

/** Duraciones compartidas; no definen cadencias de negocio. */
final class MotionTokens {
    static final Duration MICRO = Duration.millis(110);
    static final Duration FAST = Duration.millis(170);
    static final Duration NORMAL = Duration.millis(210);
    private MotionTokens() { }
}
