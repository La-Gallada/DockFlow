package cr.ulatina.dockflow.ui;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/** Caché de imágenes de presentación. Los ImageView nunca se comparten entre padres. */
final class RecursosUI {
    private static final Map<String, Image> IMAGENES = new HashMap<>();
    private RecursosUI() { }

    static ImageView imagen(String ruta, double ancho, double alto) {
        Image imagen = IMAGENES.computeIfAbsent(ruta, clave -> {
            var url = Objects.requireNonNull(RecursosUI.class.getResource("/" + clave), "Recurso ausente: " + clave);
            Image cargada = new Image(url.toExternalForm(), false);
            if (cargada.isError()) throw new IllegalStateException("No se pudo cargar " + clave, cargada.getException());
            return cargada;
        });
        ImageView vista = new ImageView(imagen);
        vista.setPreserveRatio(true);
        vista.setSmooth(true);
        vista.setFitWidth(ancho);
        vista.setFitHeight(alto);
        vista.setMouseTransparent(true);
        return vista;
    }
}
