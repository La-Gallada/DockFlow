package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.servicio.dto.EstadoPatio;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

/** Cuatro lecturas del mismo snapshot; ninguna métrica histórica inventada. */
final class PanelIndicadores extends TilePane {
    private final Label cantidad = valor("kpi-cantidad");
    private final Label libres = valor("kpi-libres");
    private final Label atendidos = valor("kpi-atendidos");
    private final Label capacidad = valor("kpi-capacidad");

    PanelIndicadores() {
        setHgap(14);
        setVgap(14);
        setPrefTileHeight(108);
        setMinWidth(0);
        getChildren().addAll(
                tarjeta("En espera", cantidad, "vehículos en cola", "vehicles-waiting", "stat-cyan"),
                tarjeta("Espacios libres", libres, "disponibles ahora", "free-spaces", "stat-violet"),
                tarjeta("Atendidos", atendidos, "total de la sesión", "vehicles-served", "stat-orange"),
                tarjeta("Capacidad", capacidad, "espacios del patio", "yard-capacity", "stat-teal"));
        widthProperty().addListener((o, a, b) -> {
            int columnas = b.doubleValue() >= 900 ? 4 : 2;
            setPrefColumns(columnas);
            setPrefTileWidth(Math.max(0, (b.doubleValue() - (columnas - 1) * getHgap()) / columnas));
        });
    }

    private static Label valor(String id) {
        Label valor = new Label();
        valor.setId(id);
        valor.getStyleClass().add("stat-value");
        return valor;
    }

    private HBox tarjeta(String titulo, Label valor, String detalle, String imagen, String clase) {
        Label nombre = new Label(titulo);
        nombre.getStyleClass().add("stat-label");
        Label ayuda = new Label(detalle);
        ayuda.getStyleClass().add("stat-detail");
        VBox texto = new VBox(1, nombre, valor, ayuda);
        texto.setMinWidth(0);
        HBox tarjeta = new HBox(12, RecursosUI.imagen("icons/kpi/" + imagen + ".png", 58, 58), texto);
        tarjeta.getStyleClass().addAll("stat-card", clase);
        tarjeta.setAlignment(Pos.CENTER_LEFT);
        tarjeta.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        return tarjeta;
    }

    void mostrar(EstadoPatio estado) {
        cantidad.setText(Integer.toString(estado.cantidad()));
        libres.setText(Integer.toString(estado.libres()));
        atendidos.setText(Integer.toString(estado.totalAtendidos()));
        capacidad.setText(Integer.toString(estado.capacidad()));
    }
}
