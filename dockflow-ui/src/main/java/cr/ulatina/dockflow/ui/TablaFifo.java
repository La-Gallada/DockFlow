package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.modelo.Vehiculo;
import cr.ulatina.dockflow.servicio.dto.EstadoPatio;
import java.util.List;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/** Filas de presentación numeradas desde el orden lógico del snapshot. */
final class TablaFifo extends VBox {
    record Fila(int turno, Vehiculo vehiculo) { }
    private final TableView<Fila> tabla = new TableView<>();

    TablaFifo() {
        this("tabla-fifo");
    }

    TablaFifo(String id) {
        super(8);
        getStyleClass().add("card");
        setMinWidth(0);
        Label titulo = new Label("Vehículos en espera · orden FIFO");
        titulo.getStyleClass().add("card-title");
        Label ayuda = new Label("La primera fila representa el próximo vehículo a atender.");
        ayuda.getStyleClass().add("card-help");
        ayuda.setWrapText(true);
        Label vacio = new Label("No hay vehículos en espera.\nRegistra uno para iniciar la cola.");
        vacio.setId("fifo-vacio");
        vacio.getStyleClass().add("card-help");
        vacio.setWrapText(true);
        tabla.setPlaceholder(vacio);
        tabla.setId(id);
        tabla.setMinWidth(0);
        tabla.getStyleClass().add("vehicle-table");
        tabla.setRowFactory(t -> new TableRow<>() {
            @Override protected void updateItem(Fila fila, boolean vacia) {
                super.updateItem(fila, vacia);
                boolean proximo = !vacia && fila != null && fila.turno() == 1;
                pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("front"), proximo);
                setAccessibleHelp(proximo ? "Próximo vehículo por atender" : "");
            }
        });
        tabla.getColumns().setAll(List.of(
                columna("Turno", f -> Integer.toString(f.turno()), 64),
                columna("Placa", f -> f.vehiculo().getPlaca(), 100),
                columna("Transportista", f -> f.vehiculo().getTransportista(), 170),
                columna("Mercancía", f -> f.vehiculo().getMercancia(), 140),
                columna("Llegada", f -> f.vehiculo().getHoraLlegada().toString(), 90),
                columna("Muelle", f -> f.vehiculo().getMuelleSolicitado(), 90)));
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        getChildren().addAll(titulo, ayuda, tabla,ComponentesOperacion.detalleTabla(tabla));
    }

    private TableColumn<Fila, String> columna(String nombre, Function<Fila, String> dato, double ancho) {
        TableColumn<Fila, String> columna = new TableColumn<>(nombre);
        columna.setSortable(false);
        columna.setReorderable(false);
        columna.setMinWidth(nombre.equals("Turno") ? 58 : 80);
        columna.setPrefWidth(ancho);
        EncabezadoTabla.aplicar(columna);
        columna.setCellValueFactory(c -> new ReadOnlyStringWrapper(dato.apply(c.getValue())));
        columna.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String texto, boolean vacia) {
                super.updateItem(texto, vacia);
                setText(vacia ? null : texto);
                setTooltip(vacia || texto == null ? null : new Tooltip(texto));
            }
        });
        return columna;
    }

    void mostrar(EstadoPatio estado) {
        Vehiculo[] orden = estado.ordenFifo();
        tabla.getItems().clear();
        for (int i = 0; i < orden.length; i++) tabla.getItems().add(new Fila(i + 1, orden[i]));
        tabla.setPrefHeight(orden.length == 0 ? 140 : Math.min(350, 44 + 38 * Math.max(3, orden.length)));
    }
}
