package cr.ulatina.dockflow.ui;

import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/** Identidad inicial en la misma ventana; su duración depende sólo de la preparación. */
final class SplashView extends VBox {
    private final Label status=new Label("Preparando la interfaz local…");
    SplashView(MotionManager motion) {
        setId("splash");getStyleClass().add("splash");setAlignment(Pos.CENTER);
        var logo=RecursosUI.imagen("branding/dockflow-icon-256.png",128,128);
        Label title=new Label("DockFlow"),edition=new Label("Motion Edition"),version=new Label("Candidato 1.1.0");
        title.getStyleClass().add("splash-title");edition.getStyleClass().add("splash-edition");version.getStyleClass().add("splash-version");
        getChildren().addAll(logo,title,edition,version,status);
        FadeTransition fade=new FadeTransition(Duration.millis(motion.level()==MotionSettings.Level.REDUCED?100:220),logo);
        fade.setFromValue(.75);fade.setToValue(1);motion.playVisual(this,fade,()->logo.setOpacity(1));
    }
    void status(String value){status.setText(value);}
}
