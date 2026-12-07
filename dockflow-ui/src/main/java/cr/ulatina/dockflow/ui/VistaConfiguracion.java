package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.servicio.dto.EstadoPatio;
import java.util.function.Consumer;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import static cr.ulatina.dockflow.ui.ComponentesOperacion.*;

/** Configuración de la sesión existente, sin preferencias ficticias ni nuevos servicios. */
final class VistaConfiguracion extends VBox {
    private final Label sesion=new Label();
    VistaConfiguracion(ControlCapacidad capacidad,ControladorSimulacion control,Runnable reiniciarPatio,
            Runnable reiniciarSesion,Runnable acerca,Consumer<String> informar, MotionSettings motion, javafx.beans.property.BooleanProperty educational) {
        super(14); setMinWidth(0);
        var capacidadPanel=tarjeta(capacidad);
        var semillaPanel=tarjeta(titulo("Semilla reproducible"),new ControlSemilla(control,"config",informar));
        var velocidad=tarjeta(titulo("Ritmo de simulación"),new ControlVelocidad(control,"config-intervalo"),
                ayuda("Intervalo real entre pasos aleatorios. Se comparte con Simulación; cambiarlo no ejecuta un paso ni mide rendimiento logístico."));
        Label ejecucion=new Label(); ejecucion.textProperty().bind(control.estadoProperty());
        ejecucion.setWrapText(true); ejecucion.getStyleClass().add("yard-state");
        sesion.setId("config-sesion"); sesion.setWrapText(true); sesion.getStyleClass().add("front-result");
        var estado=tarjeta(titulo("Sesión local"),sesion,ejecucion,
                ayuda("Simulación académica · sin conexión a infraestructura logística real."),
                boton("Acerca de DockFlow","config-acerca","secondary-button",acerca));
        var patio=tarjeta(titulo("Reiniciar sólo el patio"),
                ayuda("Elimina vehículos en espera e historial. Mantiene capacidad actual, semilla, cursor, generador, velocidad y bitácora."),
                boton("Reiniciar patio","config-reiniciar-patio","danger-button",reiniciarPatio));
        var completa=tarjeta(titulo("Reiniciar sesión completa"),
                ayuda("Vacía cola, historial y bitácora. Restaura capacidad 8 y semilla 42. Conserva el intervalo seleccionado y queda pausada."),
                boton("Reiniciar sesión completa","config-reiniciar-sesion","danger-button",reiniciarSesion));
        getChildren().addAll(columnas(capacidadPanel,semillaPanel,1000,48),columnas(velocidad,estado,1000,48),
                tarjeta(titulo("Administración de reinicios"),
                        ayuda("Las confirmaciones destructivas son obligatorias. El automático se pausa antes del diálogo; cancelar conserva los datos y no lo reanuda."),
                        columnas(patio,completa,1000,48)), preferencias(motion,educational));
    }
    private static VBox preferencias(MotionSettings motion, javafx.beans.property.BooleanProperty educational) {
        var selector = new javafx.scene.control.ComboBox<MotionSettings.Level>();
        selector.getItems().setAll(MotionSettings.Level.values());
        selector.setId("motion-level");
        selector.setValue(motion.level());
        selector.valueProperty().bindBidirectional(motion.levelProperty());
        selector.getStyleClass().add("interval-selector");
        Label label = new Label("Nivel de movimiento");
        label.setLabelFor(selector);
        selector.setAccessibleText("Nivel de movimiento");
        var didactico=new javafx.scene.control.CheckBox("Activar laboratorio algorítmico en Arreglo circular");
        didactico.setId("education-enabled");didactico.setWrapText(true);didactico.selectedProperty().bindBidirectional(educational);
        return tarjeta(titulo("Motion Edition · Movimiento y aprendizaje"), label, selector,didactico,
                ayuda("Completo: transición breve entre vistas. Reducido: sólo énfasis suave, sin desplazamientos. Desactivado: estados inmediatos. Preferencia de esta sesión; no modifica vehículos, semilla ni historial."));
    }
    void mostrar(EstadoPatio e) {
        sesion.setText("Capacidad "+e.capacidad()+" · "+e.cantidad()+" en espera · "+e.libres()+" libres\n"
                +e.totalAtendidos()+" atenciones completadas · "+(e.vacia()?"Patio vacío":e.llena()?"Patio lleno":"Patio operativo"));
    }
}
