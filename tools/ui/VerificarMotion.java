package cr.ulatina.dockflow.ui;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import java.util.concurrent.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

/** Sonda M16 adicional; no sustituye ni modifica las 297 comprobaciones. */
public final class VerificarMotion {
    static int checks;
    static <T> T fx(Callable<T> work) throws Exception {
        var task = new FutureTask<T>(work); Platform.runLater(task); return task.get(10,TimeUnit.SECONDS);
    }
    static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS " + (++checks) + " " + name);
    }
    public static void main(String[] args) throws Exception {
        Platform.startup(() -> {});
        try {
            fx(() -> {
                MotionSettings settings = new MotionSettings(); MotionManager manager = new MotionManager(settings);
                Button node = new Button("Prueba"); node.setOpacity(.8); node.setTranslateY(2);
                Scene scene = new Scene(new StackPane(node)); manager.install(scene);
                manager.navigate(node,null); check(manager.activeCount()==1,"transición única");
                for(int i=0;i<500;i++) manager.navigate(node,null);
                check(manager.activeCount()==1,"500 interrupciones sin acumulación");
                settings.levelProperty().set(MotionSettings.Level.OFF);
                check(manager.activeCount()==0 && node.getOpacity()==.8 && node.getTranslateY()==2,"desactivar restaura inmediatamente");
                manager.navigate(node,null); check(manager.activeCount()==0,"desactivado no programa animaciones");
                settings.levelProperty().set(MotionSettings.Level.REDUCED); manager.navigate(node,null);
                check(node.getTranslateY()==2,"reducido sin desplazamiento");
                manager.close(); check(manager.activeCount()==0 && node.getOpacity()==.8,"cierre cancela y restaura");
                manager.feedback(node); check(manager.activeCount()==0,"cierre impide nuevos efectos");
                return null;
            });
            var app = fx(DockFlowApplication::new);
            var stage = fx(() -> { Stage s=new Stage(); app.start(s); return s; });
            app.ready().get(20,TimeUnit.SECONDS);
            fx(() -> {
                var root=stage.getScene().getRoot();
                var field=(TextField) root.lookup("#PLACA");
                if(field==null) field=(TextField)root.lookupAll(".text-field").stream().filter(n->n instanceof TextField t && t.getPromptText().contains("ABC")).findFirst().orElseThrow();
                field.setText("QA-009");
                var original=root.lookup("#vista-registro");
                for(int i=0;i<100;i++) {
                    ((ToggleButton)root.lookup("#nav-configuracion")).fire();
                    ((ToggleButton)root.lookup("#nav-registro")).fire();
                }
                check(original==root.lookup("#vista-registro"),"vistas persistentes tras 200 navegaciones");
                check(field.getText().equals("QA-009"),"formulario conservado");
                ((ToggleButton)root.lookup("#nav-configuracion")).fire();
                @SuppressWarnings("unchecked") var selector=(ComboBox<MotionSettings.Level>)root.lookup("#motion-level");
                check(selector!=null && selector.getValue()==MotionSettings.Level.FULL,"control real y valor inicial");
                for(var level:MotionSettings.Level.values()) {
                    selector.setValue(level);
                    ((ToggleButton)root.lookup("#nav-arreglo")).fire();
                    check(root.lookup("#vista-arreglo").isVisible(),"navegación inmediata "+level);
                }
                ((ToggleButton)root.lookup("#nav-configuracion")).fire();
                stage.setWidth(1366); stage.setHeight(768);
                root.applyCss(); root.layout();
                ((ScrollPane)root.lookup("#contenido-scroll")).setVvalue(1);
                return null;
            });
            // Captura en un pulso posterior al layout, sin esperas arbitrarias.
            CompletableFuture<Void> shot=new CompletableFuture<>();
            fx(() -> { new javafx.animation.AnimationTimer() {
                int pulses;
                public void handle(long now) {
                    if(++pulses<3) return; stop();
                    try {
                        var img=stage.getScene().snapshot(null);
                        BufferedImage out=new BufferedImage((int)img.getWidth(),(int)img.getHeight(),BufferedImage.TYPE_INT_ARGB);
                        for(int y=0;y<out.getHeight();y++) for(int x=0;x<out.getWidth();x++) out.setRGB(x,y,img.getPixelReader().getArgb(x,y));
                        ImageIO.write(out,"png",Path.of(args[0],"m16-configuracion.png").toFile()); shot.complete(null);
                    } catch(Exception e) { shot.completeExceptionally(e); }
                }
            }.start(); return null; });
            shot.get(10,TimeUnit.SECONDS);
            fx(() -> { stage.close(); app.stop(); check(!stage.isShowing(),"cierre real"); return null; });
            System.out.println("TOTAL="+checks);
        } finally { Platform.exit(); }
    }
}
