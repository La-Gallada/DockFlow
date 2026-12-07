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
    private MotionManager motion;
    private EstadoPatio anterior;
    private CeldaArreglo[] anteriores;
    private boolean[] liberadas = new boolean[0];
    private boolean exito, reinicio, buscar;
    private final Pane efectos = new Pane();
    private final Label contexto = new Label("Las posiciones físicas permanecen estables.");
    private final java.util.List<ImageView> apariciones = new java.util.ArrayList<>();
    void motion(MotionManager value) { motion = value; }
    Label contexto() { return contexto; }
    void operacion(boolean success, boolean reset, boolean search) {
        exito = success; reinicio = success && reset; buscar = success && search;
    }
    private void limpiar() {
        if (motion != null) motion.finish(efectos);
        efectos.getChildren().clear();
        apariciones.forEach(n -> n.setOpacity(1)); apariciones.clear();
    }
    private boolean visibleEnRuta() {
        for (javafx.scene.Node n=this; n!=null; n=n.getParent()) if (!n.isVisible()) return false;
        return getScene()!=null;
    }

    VistaArregloCircular(Label detalle) {
        this.detalle = detalle;
        efectos.setId("circular-efectos"); efectos.setManaged(false);
        efectos.setMouseTransparent(true); efectos.setFocusTraversable(false);
        contexto.setId("circular-motion-contexto"); contexto.getStyleClass().add("card-help");
        contexto.setWrapText(true); contexto.setMinHeight(38); contexto.setPrefHeight(38);
        var clip = new javafx.scene.shape.Rectangle();
        clip.widthProperty().bind(widthProperty()); clip.heightProperty().bind(heightProperty());
        efectos.setClip(clip);
        widthProperty().addListener((o,a,b) -> limpiar());
        heightProperty().addListener((o,a,b) -> limpiar());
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
        limpiar();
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
        getChildren().add(efectos);
        requestLayout();
        boolean reemplazo = reinicio || anterior == null || liberadas.length != celdas.length;
        if (reemplazo) {
            liberadas = new boolean[celdas.length];
            contexto.setText("Arreglo preparado · Sin desplazamiento de elementos");
        }
        CircularChange cambio = !reemplazo && exito && !buscar
                ? CircularChange.between(anterior, estado, anteriores, celdas)
                : new CircularChange(-1,-1,false,false);
        int llegada=cambio.inserted(), salida=cambio.removed();
        boolean reutilizada=llegada>=0 && liberadas[llegada];
        if (salida>=0) liberadas[salida]=true;
        if (llegada>=0) liberadas[llegada]=false;
        String texto = llegada>=0 ? (reutilizada ? "Índice físico "+llegada+" reutilizado" : "Llegada · índice físico "+llegada)
                : salida>=0 ? "Salida completada · índice físico "+salida+" libre" : "";
        if (cambio.endWrapped()) texto += " · FIN vuelve al índice 0";
        if (cambio.frontWrapped()) texto += " · FRENTE vuelve al índice 0";
        if (!texto.isEmpty()) contexto.setText(texto+" · Sin desplazamiento de elementos");
        else if (buscar) contexto.setText("Búsqueda · índice físico "+busqueda+" · resultado persistente");
        else if (!reemplazo) contexto.setText("Estado actualizado · Sin desplazamiento de elementos");
        if (!reemplazo && exito && motion!=null && motion.level()!=MotionSettings.Level.OFF && visibleEnRuta()) {
            applyCss(); layout();
            animar(cambio, anteriores, celdas, buscar ? busqueda : -1, reutilizada);
        }
        anterior=estado; anteriores=celdas;
        exito=false; reinicio=false; buscar=false;
    }

    private void animar(CircularChange cambio, CeldaArreglo[] antes, CeldaArreglo[] ahora,
            int encontrado, boolean reutilizada) {
        var conjunto = new javafx.animation.ParallelTransition();
        boolean completo=motion.level()==MotionSettings.Level.FULL;
        var duracion=javafx.util.Duration.millis(completo ? 210 : 110);
        int llegada=cambio.inserted(), salida=cambio.removed();
        for (int i=0;i<ahora.length;i++) {
            boolean bandera=antes!=null && antes.length==ahora.length
                    && !banderas(antes[i]).equals(banderas(ahora[i]));
            if (i!=llegada && i!=salida && i!=encontrado && !bandera) continue;
            Button celda=posiciones[i];
            var marco=new javafx.scene.shape.Rectangle(celda.getWidth()-8,celda.getHeight()-8);
            marco.setArcWidth(18); marco.setArcHeight(18);
            marco.getStyleClass().add(i==encontrado || reutilizada ? "visual-warning" : "visual-success");
            marco.setFill(javafx.scene.paint.Color.TRANSPARENT);
            marco.setStroke(javafx.scene.paint.Color.web(i==encontrado || reutilizada ? "#b86a4c" : "#147c72"));
            marco.setStrokeWidth(i==llegada || i==salida ? 4 : 2);
            marco.relocate(celda.getLayoutX()+4,celda.getLayoutY()+4);
            efectos.getChildren().add(marco);
            var fade=new javafx.animation.FadeTransition(duracion,marco);
            fade.setFromValue(1); fade.setToValue(0); conjunto.getChildren().add(fade);
            if (i==llegada) {
                for (var n:((VBox)celda.getGraphic()).getChildren()) if (n instanceof ImageView imagen) {
                    apariciones.add(imagen);
                    var entrada=new javafx.animation.FadeTransition(duracion,imagen);
                    entrada.setFromValue(.25); entrada.setToValue(1); conjunto.getChildren().add(entrada);
                }
            }
            if (i==salida && completo) {
                var imagen=RecursosUI.imagen("illustrations/circular/truck-top-down.png",22,40);
                var etiqueta=new Label("Fuera de la cola"); etiqueta.getStyleClass().add("card-help");
                var fantasma=new VBox(2,imagen,etiqueta); fantasma.setAlignment(Pos.CENTER);
                fantasma.setId("circular-salida-decorativa"); fantasma.setMouseTransparent(true);
                fantasma.setFocusTraversable(false); fantasma.setManaged(false);
                // Se representa fuera de la celda ya libre, hacia el centro de la carretera.
                                double x=celda.getLayoutX()+celda.getWidth()/2, y=celda.getLayoutY()+celda.getHeight()/2;
                double dx=getWidth()/2-x, dy=getHeight()/2-y, distancia=Math.hypot(dx,dy);
                double avance=Math.max(celda.getWidth(),celda.getHeight())/2+42;
                double gx=x+dx/distancia*avance-52, gy=y+dy/distancia*avance-32;
                if (ahora.length>8) { gx=getWidth()/2-52; gy=getHeight()/2-140; }
                fantasma.resizeRelocate(gx,gy,104,65);
                efectos.getChildren().add(fantasma);
                var fadeGhost=new javafx.animation.FadeTransition(duracion,fantasma);
                fadeGhost.setFromValue(.8); fadeGhost.setToValue(0);
                var salidaGhost=new javafx.animation.TranslateTransition(duracion,fantasma);
                salidaGhost.setFromY(0); salidaGhost.setToY(-18);
                conjunto.getChildren().addAll(fadeGhost,salidaGhost);
            }
        }
        if (!conjunto.getChildren().isEmpty()) {
            var luz=new javafx.scene.shape.Ellipse(getWidth()/2,getHeight()/2,85,48);
            luz.getStyleClass().add(reutilizada?"visual-warning":"visual-success");
            luz.setFill(javafx.scene.paint.Color.TRANSPARENT);
            luz.setStroke(javafx.scene.paint.Color.web(reutilizada ? "#b86a4c" : "#147c72")); luz.setStrokeWidth(3);
            efectos.getChildren().add(luz);
            var fade=new javafx.animation.FadeTransition(duracion,luz); fade.setFromValue(.7); fade.setToValue(0);
            conjunto.getChildren().add(fade);
            motion.playVisual(efectos,conjunto,() -> {
                efectos.getChildren().clear(); apariciones.forEach(n -> n.setOpacity(1)); apariciones.clear();
            });
        }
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
