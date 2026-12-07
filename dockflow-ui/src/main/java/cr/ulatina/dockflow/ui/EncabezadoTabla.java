package cr.ulatina.dockflow.ui;

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/** Iconografía compartida de presentación; nunca cambia datos, orden ni selección. */
final class EncabezadoTabla {
    private EncabezadoTabla() { }

    static void aplicar(TableColumn<?,?> columna) {
        String nombre=columna.getText();
        Node icono=icono(nombre);
        icono.getStyleClass().add("table-heading-icon");
        icono.setMouseTransparent(true);
        Label texto=new Label(nombre); texto.getStyleClass().add("table-heading-text");
        texto.setWrapText(true); texto.setMinWidth(0); texto.setMaxWidth(Double.MAX_VALUE);
        texto.setAccessibleText(nombre); texto.setTooltip(new Tooltip(nombre));
        HBox cabecera=new HBox(5,icono,texto); cabecera.setAlignment(Pos.CENTER_LEFT);
        cabecera.getStyleClass().add("table-heading"); cabecera.setMinWidth(0);
        cabecera.prefWidthProperty().bind(columna.widthProperty().subtract(10));
        cabecera.maxWidthProperty().bind(cabecera.prefWidthProperty());
        HBox.setHgrow(texto,Priority.ALWAYS);
        Text medida=new Text(nombre); medida.setFont(Font.font("Segoe UI",FontWeight.BOLD,12));
        // En columnas estrechas se retira decoración antes de comprimir el título.
        icono.visibleProperty().bind(columna.widthProperty().greaterThanOrEqualTo(medida.getLayoutBounds().getWidth()+33));
        icono.managedProperty().bind(icono.visibleProperty());
        columna.setGraphic(cabecera);
    }

    private static Node icono(String nombre) {
        String recurso=switch(nombre) {
            case "Placa","Candidato" -> "license-plate";
            case "Transportista" -> "carrier-id";
            case "Mercancía" -> "cargo-pallet";
            case "Llegada" -> "arrival-time";
            case "Muelle" -> "loading-dock";
            default -> null;
        };
        if(recurso!=null) return RecursosUI.imagen("icons/fields/"+recurso+".png",18,18);
        if(nombre.equals("Turno") || nombre.equals("Orden") || nombre.equals("Intento")) {
            Group lista=new Group();
            for(int i=0;i<3;i++) {
                Text numero=new Text(0,5+i*6,Integer.toString(i+1)); numero.getStyleClass().add("vector-accent-text"); numero.setFont(Font.font("Segoe UI",FontWeight.BOLD,7)); numero.setFill(Color.web("#147c72"));
                Line linea=new Line(7,3+i*6,18,3+i*6); linea.getStyleClass().add("vector-accent"); linea.setStroke(Color.web("#147c72")); linea.setStrokeWidth(1.4);
                lista.getChildren().addAll(numero,linea);
            }
            return lista;
        }
        SVGPath forma=new SVGPath();
        forma.setContent(switch(nombre) {
            case "Evento" -> "M1 5 H16 M12 1 L16 5 L12 9 M17 13 H2 M6 9 L2 13 L6 17";
            case "Código" -> "M6 3 L1 9 L6 15 M12 3 L17 9 L12 15 M10 2 L8 16";
            case "Resultado" -> "M3 9 L7 13 L15 4";
            case "Mensaje" -> "M2 2 H16 V13 H7 L2 17 Z M5 6 H13 M5 9 H11";
            default -> "M2 2 H7 V7 H2 Z M11 2 H16 V7 H11 Z M2 11 H7 V16 H2 Z M11 11 H16 V16 H11 Z";
        });
        forma.getStyleClass().add("vector-accent"); forma.setFill(Color.TRANSPARENT); forma.setStroke(Color.web("#147c72")); forma.setStrokeWidth(1.4);
        return forma;
    }
}
