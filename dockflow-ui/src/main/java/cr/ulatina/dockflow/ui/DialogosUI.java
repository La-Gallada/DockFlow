package cr.ulatina.dockflow.ui;

import javafx.scene.control.*;

/** Acabado compartido; conserva ButtonType para las respuestas estándar de JavaFX. */
final class DialogosUI {
    private DialogosUI() { }
    static void preparar(Alert dialogo,String confirmar) {
        var panel=dialogo.getDialogPane();
        panel.getStylesheets().add(DialogosUI.class.getResource("/dockflow.css").toExternalForm());
        panel.getStyleClass().add("premium-dialog");
        if(panel.lookupButton(ButtonType.OK) instanceof Button ok) {
            ok.setText(confirmar); ok.getStyleClass().add("primary-button");
            if(panel.lookupButton(ButtonType.CANCEL) instanceof Button cancelar) {
                ok.setDefaultButton(false); cancelar.setText("Cancelar"); cancelar.setDefaultButton(true);
                cancelar.getStyleClass().add("secondary-button");
                dialogo.setOnShown(e -> cancelar.requestFocus());
            }
        }
    }
}
