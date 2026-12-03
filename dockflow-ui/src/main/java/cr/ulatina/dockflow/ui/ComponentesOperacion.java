package cr.ulatina.dockflow.ui;

import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Composición y columnas de presentación compartidas, sin datos de negocio. */
final class ComponentesOperacion {
    private ComponentesOperacion() { }
    static Label titulo(String texto) { Label l=new Label(texto); l.getStyleClass().add("card-title"); return l; }
    static Label ayuda(String texto) { Label l=new Label(texto); l.setWrapText(true); l.setMinHeight(Region.USE_PREF_SIZE); l.getStyleClass().add("card-help"); return l; }
    static VBox tarjeta(Node... hijos) { VBox v=new VBox(12,hijos); v.getStyleClass().add("card"); v.setMinWidth(0); return v; }
    static Button boton(String texto,String id,String estilo,Runnable accion) {
        Button b=new Button(texto); b.setId(id); b.getStyleClass().add(estilo); b.setOnAction(e -> accion.run()); return b;
    }
    static Label detalleTabla(TableView<?> tabla) {
        Label detalle=ayuda(""); detalle.setId(tabla.getId()+"-detalle");
        detalle.managedProperty().bind(detalle.textProperty().isNotEmpty());
        detalle.visibleProperty().bind(detalle.managedProperty()); detalle.setMinWidth(0); detalle.setMaxWidth(Double.MAX_VALUE);
        tabla.getSelectionModel().selectedIndexProperty().addListener((o,a,b) -> {
            int fila=b.intValue();
            if(fila<0 || fila>=tabla.getItems().size()) { detalle.setText(""); return; }
            StringBuilder texto=new StringBuilder("Fila seleccionada · ");
            for(var columna:tabla.getColumns()) texto.append(columna.getText()).append(": ").append(columna.getCellData(fila)).append(" · ");
            detalle.setText(texto.toString()); detalle.setAccessibleText(texto.toString());
        });
        tabla.setAccessibleHelp("Selecciona una fila con las flechas para leer sus datos completos debajo de la tabla.");
        return detalle;
    }
    static GridPane columnas(Node izquierda,Node derecha,double umbral,double porcentaje) {
        GridPane p=new GridPane(); p.setHgap(14); p.setVgap(14); p.setMinWidth(0);
        ColumnConstraints a=new ColumnConstraints(), b=new ColumnConstraints();
        a.setPercentWidth(100); b.setPercentWidth(0); p.getColumnConstraints().addAll(a,b);
        p.add(izquierda,0,0); p.add(derecha,0,1);
        p.widthProperty().addListener((o,old,w) -> {
            boolean amplio=w.doubleValue()>=umbral;
            a.setPercentWidth(amplio?porcentaje:100); b.setPercentWidth(amplio?100-porcentaje:0);
            GridPane.setColumnIndex(derecha,amplio?1:0); GridPane.setRowIndex(derecha,amplio?0:1);
        }); return p;
    }
    static <T> TableColumn<T,String> columna(String nombre,double ancho,Function<T,String> valor) {
        TableColumn<T,String> c=new TableColumn<>(nombre); c.setPrefWidth(ancho); c.setMinWidth(60);
        c.setSortable(false); c.setReorderable(false);
        EncabezadoTabla.aplicar(c);
        c.setCellValueFactory(v -> new ReadOnlyStringWrapper(valor.apply(v.getValue())));
        c.setCellFactory(t -> new TableCell<>() {
            @Override protected void updateItem(String s,boolean vacia) { super.updateItem(s,vacia); setText(vacia?null:s); setTooltip(vacia?null:new Tooltip(s)); }
        }); return c;
    }
}
