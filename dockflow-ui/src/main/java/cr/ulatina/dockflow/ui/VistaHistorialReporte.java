package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.servicio.dto.ReporteAtendidos;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.stage.*;

/** Reporte contractual exacto; selección y escritura de archivo sólo en la interfaz. */
final class VistaHistorialReporte extends VBox {
    private final TablaAtendidos tabla=new TablaAtendidos("historial-tabla");
    private final TextArea texto=new TextArea();
    private final Label total=new Label();
    private Function<Window,File> seleccionarArchivo=this::seleccionar;
    VistaHistorialReporte(Runnable reiniciar,Runnable pausar,Consumer<String> informar) {
        super(14); setMinWidth(0);
        total.setId("historial-total"); total.getStyleClass().add("yard-state");
        texto.setId("reporte-texto"); texto.setEditable(false); texto.setWrapText(true);
        texto.setPrefHeight(300); texto.getStyleClass().add("report-area");
        var copiar=ComponentesOperacion.boton("Copiar reporte","reporte-copiar","secondary-button",() -> {
            pausar.run(); ClipboardContent contenido=new ClipboardContent(); contenido.putString(texto.getText());
            if (Clipboard.getSystemClipboard().setContent(contenido)) informar.accept("Reporte copiado exactamente al portapapeles.");
            else informar.accept("Error de presentación: no se pudo copiar el reporte.");
        });
        var exportar=ComponentesOperacion.boton("Exportar TXT","reporte-exportar","primary-button",() -> {
            pausar.run(); exportar(informar);
        });
        var historial=ComponentesOperacion.tarjeta(ComponentesOperacion.titulo("Historial de atenciones"),total,tabla,ComponentesOperacion.detalleTabla(tabla),
                ComponentesOperacion.ayuda("Orden de atención contractual. Una placa puede aparecer nuevamente después de un reingreso válido."));
        var reporte=ComponentesOperacion.tarjeta(ComponentesOperacion.titulo("Reporte textual"),
                ComponentesOperacion.ayuda("Contenido íntegro del servicio. Exportación UTF-8, sin añadir fechas ni cabeceras."),texto,
                new FlowPane(10,8,copiar,exportar));
        getChildren().addAll(ComponentesOperacion.columnas(historial,reporte,1100,60),
                ComponentesOperacion.tarjeta(ComponentesOperacion.titulo("Sesión local"),
                        ComponentesOperacion.ayuda("El reinicio completo borra cola, historial y bitácora; restaura capacidad 8 y semilla 42. Requiere confirmación."),
                        ComponentesOperacion.boton("Reiniciar sesión","sesion-reiniciar","danger-button",reiniciar)));
    }
    private File seleccionar(Window ventana) {
        FileChooser selector=new FileChooser(); selector.setTitle("Exportar reporte contractual");
        selector.setInitialFileName("DockFlow-reporte.txt");
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Texto UTF-8 (*.txt)","*.txt"));
        return selector.showSaveDialog(ventana);
    }
    private void exportar(Consumer<String> informar) {
        String contenido=texto.getText();
        File archivo=seleccionarArchivo.apply(getScene().getWindow());
        if (archivo==null) { informar.accept("Exportación cancelada; sesión conservada."); return; }
        try {
            boolean existe=Files.exists(archivo.toPath());
            if (existe) {
                Alert confirmacion=new Alert(Alert.AlertType.CONFIRMATION,"El archivo ya existe. ¿Reemplazar su contenido con el reporte contractual?",ButtonType.OK,ButtonType.CANCEL);
                confirmacion.initOwner(getScene().getWindow()); confirmacion.setHeaderText("Confirmar reemplazo");
                DialogosUI.preparar(confirmacion,"Confirmar reemplazo");
                if (confirmacion.showAndWait().filter(ButtonType.OK::equals).isEmpty()) { informar.accept("Exportación cancelada; archivo conservado."); return; }
            }
            Files.writeString(archivo.toPath(),contenido,StandardCharsets.UTF_8,
                    existe?StandardOpenOption.TRUNCATE_EXISTING:StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE);
            informar.accept("Reporte exportado exactamente en UTF-8.");
        } catch (IOException | SecurityException e) { informar.accept("Error de presentación: no se pudo escribir el reporte. Comprueba permisos y destino."); }
    }
    void mostrar(ReporteAtendidos reporte) {
        total.setText(reporte.total()+" atenciones completadas en esta sesión");
        tabla.mostrar(reporte.registros(),Integer.MAX_VALUE); texto.setText(reporte.textoPlano());
    }
}
