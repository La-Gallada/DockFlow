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

    ResumenPatio(Runnable consultar) {
        super(12);
        getStyleClass().addAll("card", "summary-card");
        setMinWidth(0);
        Label titulo = new Label("Estado del patio");
        titulo.getStyleClass().add("card-title");
        Label ayuda = new Label("Lectura del snapshot actual.");
        ayuda.getStyleClass().add("card-help");
        VBox texto = new VBox(4, titulo, ayuda);
        HBox.setHgrow(texto, Priority.ALWAYS);
        HBox cabecera = new HBox(10, texto, RecursosUI.imagen("illustrations/shared/cargo-truck-side.png", 70, 60));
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
        getChildren().addAll(cabecera, totales, estado,
                fila("FRENTE", "Próxima extracción", frente),
                fila("FIN", "Siguiente inserción", fin),
                fila("ÚLTIMO", "Última posición ocupada", ultimo), boton, consulta);
    }

    private HBox fila(String nombre, String descripcion, Label valor) {
        Label etiqueta = new Label(nombre);
        etiqueta.getStyleClass().add("index-name");
        Label ayuda = new Label(descripcion);
        ayuda.getStyleClass().add("summary-label");
        VBox texto = new VBox(1, etiqueta, ayuda);
        HBox.setHgrow(texto, Priority.ALWAYS);
        valor.getStyleClass().add("summary-value");
        HBox fila = new HBox(10, texto, valor);
        fila.setAlignment(Pos.CENTER_LEFT);
        fila.getStyleClass().add("index-row");
        return fila;
    }

    void mostrar(EstadoPatio snapshot) {
        totales.setText("Capacidad " + snapshot.capacidad() + "  ·  En espera " + snapshot.cantidad()
                + "\nLibres " + snapshot.libres() + "  ·  Atendidos " + snapshot.totalAtendidos());
        frente.setText("Índice " + snapshot.frente());
        fin.setText("Índice " + snapshot.fin());
        ultimo.setText(snapshot.indiceUltimo() < 0 ? "— (−1)" : "Índice " + snapshot.indiceUltimo());
        estado.setText("LLENA: " + (snapshot.llena() ? "Sí" : "No") + "   ·   VACÍA: " + (snapshot.vacia() ? "Sí" : "No"));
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
