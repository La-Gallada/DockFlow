package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.modelo.Vehiculo;
import cr.ulatina.dockflow.servicio.dto.EstadoPatio;
import cr.ulatina.dockflow.servicio.dto.Resultado;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Lecturas del snapshot y resultado de consulta; sin inferir estado por índices. */
final class ResumenPatio extends VBox {
    private final Label totales = new Label();
    private final Label frente = new Label();
    private final Label fin = new Label();
    private final Label ultimo = new Label();
    private final Label estado = new Label();
    private final Label consulta = new Label();
    private final ProgressBar ocupacion = new ProgressBar();

    void motion(MotionManager motion) { ocupacion.setSkin(new MotionOccupancySkin(ocupacion,motion)); }
    ResumenPatio(Runnable consultar) {
        super(8);
        getStyleClass().addAll("card", "summary-card");
        setMinWidth(0);
        Label titulo = new Label("Estado del patio");
        titulo.getStyleClass().add("card-title");
        titulo.setTooltip(new Tooltip("Lectura del snapshot actual. Ilustración decorativa; el frente se consulta mediante el botón."));
        VBox texto = new VBox(titulo);
        HBox.setHgrow(texto, Priority.ALWAYS);
        HBox cabecera = new HBox(10, texto);
        cabecera.setAlignment(Pos.CENTER_LEFT);
        totales.setId("resumen-totales");
        totales.getStyleClass().add("summary-label");
        totales.setWrapText(true);
        totales.setMinHeight(Region.USE_PREF_SIZE);
        estado.setId("resumen-estado");
        estado.getStyleClass().add("yard-state");
        frente.setId("resumen-frente");
        fin.setId("resumen-fin");
        ultimo.setId("resumen-ultimo");
        Button boton = new Button("Consultar frente");
        boton.setId("consultar-frente");
        boton.getStyleClass().add("secondary-button");
        boton.setMaxWidth(Double.MAX_VALUE);
        boton.setOnAction(e -> consultar.run());
        consulta.setId("consulta-frente");
        consulta.getStyleClass().add("front-result");
        consulta.setWrapText(true);
        consulta.setMinHeight(Region.USE_PREF_SIZE);
        consulta.visibleProperty().bind(consulta.textProperty().isNotEmpty());
        consulta.managedProperty().bind(consulta.visibleProperty());
        ocupacion.setId("resumen-ocupacion");
        ocupacion.getStyleClass().add("occupancy-bar");
        ocupacion.setMaxWidth(Double.MAX_VALUE);
        HBox acciones = new HBox(12, boton, RecursosUI.imagen("illustrations/shared/cargo-truck-side.png", 150, 42));
        acciones.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(boton, Priority.ALWAYS);
        HBox estadoActual = new HBox(12, estado, totales);
        estadoActual.setAlignment(Pos.CENTER_LEFT);
        getChildren().addAll(cabecera, estadoActual, ocupacion,
                fila("FRENTE", "Próxima extracción", frente),
                fila("FIN", "Siguiente inserción", fin),
                fila("ÚLTIMO", "Última posición ocupada", ultimo), acciones, consulta);
    }

    private HBox fila(String nombre, String descripcion, Label valor) {
        Label etiqueta = new Label(nombre);
        etiqueta.getStyleClass().add("index-name");
        Label ayuda = new Label(descripcion);
        ayuda.getStyleClass().add("summary-label");
        HBox texto = new HBox(10, etiqueta, ayuda);
        texto.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(texto, Priority.ALWAYS);
        valor.getStyleClass().add("summary-value");
        HBox fila = new HBox(10, texto, valor);
        fila.setAlignment(Pos.CENTER_LEFT);
        fila.getStyleClass().add("index-row");
        return fila;
    }

    void mostrar(EstadoPatio snapshot) {
        totales.setText(snapshot.cantidad() + " / " + snapshot.capacidad() + " ocupados"
                + "  ·  " + snapshot.libres() + " libres  ·  " + snapshot.totalAtendidos() + " atendidos");
        frente.setText("Índice " + snapshot.frente());
        fin.setText("Índice " + snapshot.fin());
        ultimo.setText(snapshot.indiceUltimo() < 0 ? "— (−1)" : "Índice " + snapshot.indiceUltimo());
        estado.setText(snapshot.vacia() ? "Patio vacío" : snapshot.llena() ? "Patio lleno" : "Patio operativo");
        ocupacion.setProgress((double) snapshot.cantidad() / snapshot.capacidad());
        ocupacion.setAccessibleText("Ocupación: " + snapshot.cantidad() + " de " + snapshot.capacidad());
        estado.pseudoClassStateChanged(PseudoClass.getPseudoClass("full"), snapshot.llena());
    }

    void mostrarConsulta(Resultado<Vehiculo> resultado) {
        if (!resultado.exito()) {
            consulta.setText(resultado.codigo() + " · " + resultado.mensaje());
            return;
        }
        Vehiculo v = resultado.valor();
        consulta.setText("Próximo: " + v.getPlaca() + "\n" + v.getTransportista() + " · " + v.getMercancia()
                + "\nLlegada " + v.getHoraLlegada() + " · Muelle " + v.getMuelleSolicitado());
    }

    void invalidarConsulta() { consulta.setText(""); }
}
