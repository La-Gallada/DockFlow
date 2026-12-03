package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.servicio.dto.CeldaArreglo;
import cr.ulatina.dockflow.servicio.dto.EstadoPatio;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

/** Proyección del snapshot: la coordenada depende sólo del índice y capacidad. */
final class VistaArregloCircular extends Pane {
    private final ImageView carretera = RecursosUI.imagen("illustrations/circular/circular-road.png", 540, 400);
    private final ImageView almacen = RecursosUI.imagen("illustrations/circular/central-warehouse.png", 190, 120);
    private final Label centro = new Label();
    private final Label detalle;
    private Button[] posiciones = new Button[0];
    private int seleccionado = -1;

    VistaArregloCircular(Label detalle) {
        this.detalle = detalle;
        setId("circulo");
        setMinWidth(0);
        setPrefHeight(580);
        setMinHeight(580);
        centro.getStyleClass().add("circle-center");
        centro.setWrapText(true);
        centro.setAlignment(Pos.CENTER);
        centro.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
    }

    void mostrar(EstadoPatio estado, int busqueda) {
        if (seleccionado >= estado.capacidad()) seleccionado = -1;
        CeldaArreglo[] celdas = estado.celdas();
        posiciones = new Button[celdas.length];
        getChildren().setAll(carretera, almacen, centro);
        centro.setText((estado.vacia() ? "PATIO VACÍO" : estado.llena() ? "PATIO LLENO" : "PATIO OPERATIVO")
                + "\n" + estado.cantidad() + " / " + estado.capacidad() + " ocupados\n↻ Índices en sentido horario");
        boolean compacto = celdas.length > 8;
        for (CeldaArreglo celda : celdas) {
            Button boton = new Button();
            boton.setId("circular-" + celda.indice());
            boton.getStyleClass().addAll("circle-cell", celda.ocupada() ? "circle-occupied" : "circle-free");
            if (compacto) boton.getStyleClass().add("circle-compact");
            if (celda.esFrente()) boton.getStyleClass().add("circle-front");
            if (celda.indice() == busqueda) boton.getStyleClass().add("circle-found");
            boton.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("selected"), celda.indice() == seleccionado);
            String descripcion = describir(celda);
            boton.setAccessibleText(descripcion);
            boton.setTooltip(new Tooltip(descripcion));
            Label indice = new Label((compacto ? "" : "Índice ") + celda.indice());
            indice.getStyleClass().add("circle-index");
            indice.setMaxWidth(Double.MAX_VALUE);
            indice.setAlignment(Pos.CENTER);
            VBox contenido = new VBox(2, indice);
            contenido.setAlignment(Pos.CENTER);
            if (celda.ocupada()) contenido.getChildren().add(RecursosUI.imagen("illustrations/circular/truck-top-down.png", compacto ? 12 : 26, compacto ? 24 : 46));
            if (!compacto) {
                Label placa = new Label(celda.ocupada() ? celda.vehiculo().getPlaca() : "LIBRE");
                placa.getStyleClass().add("circle-plate");
                placa.setMaxWidth(106);
                placa.setAlignment(Pos.CENTER);
                contenido.getChildren().add(placa);
                Label banderas = new Label(banderas(celda));
                banderas.getStyleClass().add("circle-flags");
                banderas.setWrapText(true);
                banderas.setMinHeight(Region.USE_PREF_SIZE);
                banderas.setMaxWidth(108);
                banderas.setAlignment(Pos.CENTER);
                contenido.getChildren().add(banderas);
            }
            boton.setGraphic(contenido);
            boton.setOnAction(e -> {
                seleccionado = celda.indice();
                for (int i=0; i<posiciones.length; i++) posiciones[i].pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("selected"), i==seleccionado);
                detalle.setText(descripcion);
            });
            posiciones[celda.indice()] = boton;
            getChildren().add(boton);
        }
        detalle.setText(seleccionado < 0 ? "Selecciona una posición para consultar su detalle físico." : describir(celdas[seleccionado]));
        requestLayout();
    }

    static String banderas(CeldaArreglo c) {
        return (c.esFrente() ? "FRENTE " : "") + (c.esFin() ? "FIN " : "") + (c.esUltimo() ? "ÚLTIMO" : "");
    }

    static String describir(CeldaArreglo c) {
        return "Índice " + c.indice() + " · " + (c.ocupada() ? "OCUPADO · " + c.vehiculo().getPlaca()
                + " · posición lógica " + c.posicionLogica() + " · turno " + (c.posicionLogica()+1) : "LIBRE") + "\n" + banderas(c);
    }

    @Override protected void layoutChildren() {
        double w=getWidth(), h=getHeight(), cx=w/2, cy=h/2;
        boolean compacto=posiciones.length>8;
        double bw=compacto?42:120, bh=compacto?54:posiciones.length==1?160:128;
        double radio=Math.min((w-bw)/2-14,(h-bh)/2-14);
        carretera.setFitWidth(2*radio+40);
        carretera.setFitHeight(2*radio+40);
        carretera.relocate(cx-carretera.getBoundsInLocal().getWidth()/2, cy-carretera.getBoundsInLocal().getHeight()/2);
        almacen.relocate(cx-almacen.getBoundsInLocal().getWidth()/2,cy-70);
        centro.resizeRelocate(cx-115,cy+35,230,85);
        double rx=radio, ry=radio;
        for(int i=0;i<posiciones.length;i++) {
            double angulo=-Math.PI/2+2*Math.PI*i/posiciones.length;
            posiciones[i].resizeRelocate(cx+rx*Math.cos(angulo)-bw/2,cy+ry*Math.sin(angulo)-bh/2,bw,bh);
        }
    }
}
