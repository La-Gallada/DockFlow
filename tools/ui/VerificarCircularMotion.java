package cr.ulatina.dockflow.ui;

import javafx.application.Platform;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.stage.*;
import javafx.animation.*;
import javafx.util.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.nio.file.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

/** Controles reales y capturas de ejecución; no accede al servicio de la aplicación. */
public final class VerificarCircularMotion {
    static Stage stage; static DockFlowApplication app; static Path out; static int checks;
    static <T> T fx(Callable<T> work) throws Exception {
        var task=new FutureTask<T>(work); Platform.runLater(task); return task.get(15,TimeUnit.SECONDS);
    }
    static void check(boolean value,String name) {
        if(!value) throw new AssertionError(name);
        System.out.println("PASS "+(++checks)+" "+name);
    }
    static Node n(String id) { return stage.getScene().getRoot().lookup("#"+id); }
    static void fire(String id) { ((ButtonBase)n(id)).fire(); }
    static void route(String name) { fire("nav-"+name); }
    static void field(String id,String value) { ((TextField)n(id)).setText(value); }
    static String text(String id) { return ((Label)n(id)).getText(); }
    static Pane effects() { return (Pane)n("circular-efectos"); }
    static Button cell(int i) { return (Button)n("circular-"+i); }
    static void register(String plate) {
        field("PLACA",plate); field("TRANSPORTISTA","Prueba Motion"); field("MERCANCIA","Granos");
        field("HORA_LLEGADA","08:15"); field("MUELLE","M-01"); fire("registrar");
    }
    static void capacity(int value) {
        field("capacidad-entrada",""+value);
        Platform.runLater(() -> {
            for(var window:List.copyOf(Window.getWindows())) if(window.getScene()!=null && window.getScene().getRoot() instanceof DialogPane d)
                ((Button)d.lookupButton(ButtonType.OK)).fire();
        });
        fire("aplicar-capacidad");
    }
    @SuppressWarnings("unchecked") static void level(MotionSettings.Level value) {
        ((ComboBox<MotionSettings.Level>)n("motion-level")).setValue(value);
    }
    static void layout() { stage.getScene().getRoot().applyCss(); stage.getScene().getRoot().layout(); }
    static BufferedImage capture() {
        var image=n("circulo").getParent().snapshot(null,null);
        int w=(int)image.getWidth(),h=(int)image.getHeight(); int[] pixels=new int[w*h];
        image.getPixelReader().getPixels(0,0,w,h,javafx.scene.image.PixelFormat.getIntArgbInstance(),pixels,0,w);
        BufferedImage result=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);result.setRGB(0,0,w,h,pixels,0,w);return result;
    }
    static void shot(String name) throws Exception { var img=fx(()->{layout();return capture();}); ImageIO.write(img,"png",out.resolve(name+".png").toFile()); }
    static void pulses() throws Exception {
        CompletableFuture<Void> ready=new CompletableFuture<>();
        fx(()->{new AnimationTimer(){int count; public void handle(long now){if(++count==3){stop();ready.complete(null);}}}.start();return null;});
        ready.get(5,TimeUnit.SECONDS);
    }
    static void record(MotionSettings.Level value) throws Exception {
        fx(()->{capacity(3);route("arreglo");level(value);register("QA-001");register("QA-002");register("QA-003");layout();return null;});
        pulses();
        List<BufferedImage> frames=new ArrayList<>(); List<Long> times=new ArrayList<>();
        CompletableFuture<Void> done=new CompletableFuture<>();
        fx(()->{
            new AnimationTimer(){long start,last; boolean removed,added;
                public void handle(long now){
                    if(start==0)start=now; long elapsed=(now-start)/1_000_000;
                    if(!removed && elapsed>=500){fire("circular-atender");removed=true;}
                    if(!added && elapsed>=1150){register("QA-004");added=true;}
                    if(now-last>=33_000_000){frames.add(capture());times.add(elapsed);last=now;}
                    if(elapsed>=1900){stop();done.complete(null);}
                }
            }.start();return null;
        });
        done.get(10,TimeUnit.SECONDS);
        Path dir=out.resolve(value.name());Files.createDirectories(dir);
        for(int i=0;i<frames.size();i++)ImageIO.write(frames.get(i),"png",dir.resolve(String.format("%04d.png",i)).toFile());
        Files.write(dir.resolve("tiempos-ms.txt"),times.stream().map(Object::toString).toList());
        check(frames.size()>10,"grabación real "+value+" cuadros="+frames.size());
    }
    public static void main(String[] args) throws Exception {
        out=Path.of(args[0]);Files.createDirectories(out);Platform.startup(()->{});
        try {
            fx(()->{app=new DockFlowApplication();stage=new Stage();app.start(stage);stage.setWidth(1366);stage.setHeight(768);stage.setAlwaysOnTop(true);return null;});
            app.ready().get(20,TimeUnit.SECONDS);
            fx(()->{route("arreglo");capacity(3);layout();register("QA-001");
                check(cell(0).getAccessibleText().contains("QA-001"),"inserción autoritativa inmediata");
                check(!effects().getChildren().isEmpty(),"llegada animada");
                register("QA-002"); register("QA-003");
                check(text("circular-motion-contexto").contains("FIN vuelve al índice 0"),"retorno FIN real");
                check(!text("circular-motion-contexto").contains("reutilizado"),"retorno no equivale a reutilización");
                register("QA-004"); check(effects().getChildren().isEmpty(),"CP01 rechazo sin animación exitosa");
                check(cell(0).getAccessibleText().contains("FRENTE FIN"),"llena con punteros coincidentes");return null;});
            shot("cp01-llena-tres");
            fx(()->{double x=cell(1).getLayoutX(),y=cell(1).getLayoutY();fire("circular-atender");layout();
                check(cell(0).getAccessibleText().contains("LIBRE"),"extracción libre inmediata");
                check(n("circular-salida-decorativa")!=null,"salida decorativa separada");
                check(effects().isMouseTransparent() && !effects().isFocusTraversable(),"capa no intercepta interacción");
                check(cell(1).getLayoutX()==x && cell(1).getLayoutY()==y,"B conserva coordenadas físicas");
                register("QA-004");layout();
                check(cell(0).getAccessibleText().contains("QA-004"),"CP02 índice cero ocupado por D");
                check(text("circular-motion-contexto").contains("Índice físico 0 reutilizado"),"mensaje de reutilización efectiva");
                check(n("circular-salida-decorativa")==null,"nuevo snapshot elimina salida obsoleta");
                check(cell(1).getAccessibleText().contains("posición lógica 0") && cell(2).getAccessibleText().contains("posición lógica 1") && cell(0).getAccessibleText().contains("posición lógica 2"),"FIFO B C D");return null;});
            shot("cp02-reutilizacion-fifo-bcd");
            fx(()->{for(String plate:List.of("QA-002","QA-003","QA-004")){
                    check(java.util.stream.IntStream.range(0,3).mapToObj(VerificarCircularMotion::cell).anyMatch(c->c.getAccessibleText().contains("FRENTE") && c.getAccessibleText().contains(plate)),"CP03 frente real "+plate);fire("circular-atender");check(text("resultado").contains("Completada"),"CP03 atención "+plate);} 
                check(cell(0).getAccessibleText().contains("LIBRE"),"CP03 vaciado");
                for(int loop=0;loop<5;loop++){for(int i=1;i<=3;i++)register("QA-00"+i);for(int i=0;i<3;i++)fire("circular-atender");}
                check(text("kpi-cantidad").equals("0"),"CP04 cinco vueltas sin reiniciar");
                register("QA-001"); level(MotionSettings.Level.OFF);
                check(effects().getChildren().isEmpty(),"cambiar nivel limpia nodos");
                register("QA-002");check(effects().getChildren().isEmpty(),"desactivado sin residuos");
                level(MotionSettings.Level.REDUCED);fire("circular-atender");check(n("circular-salida-decorativa")==null && !effects().getChildren().isEmpty(),"reducido sólo pulso sin camión desplazado");
                level(MotionSettings.Level.FULL);register("QA-003");route("historial");check(effects().getChildren().isEmpty(),"navegación cancela efectos");
                route("arreglo");capacity(3);register("QA-001");capacity(3);
                check(effects().getChildren().isEmpty(),"reinicio durante animación limpia");
                register("QA-001");check(!text("circular-motion-contexto").contains("reutilizado"),"reinicio limpia memoria visual");
                capacity(1);register("QA-001");check(cell(0).getAccessibleText().contains("FRENTE FIN ÚLTIMO"),"capacidad uno tres marcadores");
                fire("circular-atender");check(!cell(0).getAccessibleText().contains("ÚLTIMO"),"vacía sin último");
                capacity(20);check(effects().getChildren().isEmpty() && n("circular-19")!=null,"cambio capacidad cancela y representa veinte");
                for(int i=0;i<20;i++)register("ZZ-"+String.format("%03d",i));
                check(effects().getChildren().size()<=6,"veinte operaciones rápidas con efectos acotados");return null;});
            shot("capacidad20");
            for(int cap:new int[]{1,3,8,20})for(int[] size:new int[][]{{900,620},{1120,720},{1366,768},{1920,1080}}){
                fx(()->{capacity(cap);stage.setWidth(size[0]);stage.setHeight(size[1]);layout();return null;});pulses();
                fx(()->{var circle=n("circulo");for(int i=0;i<cap;i++){var b=cell(i).getBoundsInParent();check(b.getMinX()>=0 && b.getMaxX()<=circle.getLayoutBounds().getWidth()+1,"límites celda "+i+" N="+cap+" "+size[0]);}return null;});
            }
            fx(()->{stage.setWidth(1366);stage.setHeight(768);capacity(1);register("QA-001");layout();return null;});shot("capacidad1");
            for(var value:MotionSettings.Level.values())record(value);
            // El único reloj de negocio es el controlador de la aplicación. Se observa su tabla.
            CompletableFuture<Void> ticks=new CompletableFuture<>();
            List<Long> tickTimes=new ArrayList<>();
            fx(()->{capacity(20);route("arreglo");level(MotionSettings.Level.FULL);
                for(int i=0;i<8;i++)register("TT-"+String.format("%03d",i));
                @SuppressWarnings("unchecked") var speed=(ComboBox<Double>)n("sim-intervalo");speed.setValue(.25);
                var table=(TableView<?>)n("sim-eventos");
                table.getItems().addListener((javafx.collections.ListChangeListener<Object>)change->{
                    while(change.next())if(change.wasAdded()){
                        tickTimes.add(System.nanoTime());
                        if(tickTimes.size()==8){Platform.runLater(()->{fire("sim-pausar");ticks.complete(null);});}
                    }
                });
                for(int i=0;i<5;i++)fire("sim-iniciar");return null;});
            ticks.get(8,TimeUnit.SECONDS);
            fx(()->{check(tickTimes.size()==8,"250 ms: ocho eventos, inicio repetido sin duplicar reloj");
                check(effects().getChildren().size()<=8,"250 ms: decoraciones acotadas");
                check(text("sim-estado").startsWith("Pausada"),"pausa real del controlador");return null;});
            for(int i=1;i<tickTimes.size();i++)check(tickTimes.get(i)-tickTimes.get(i-1)>100_000_000L,"sin ticks duplicados intervalo "+i);
            CompletableFuture<Void> settled=new CompletableFuture<>();
            fx(()->{var delay=new PauseTransition(Duration.millis(350));delay.setOnFinished(e->settled.complete(null));delay.play();return null;});
            settled.get(2,TimeUnit.SECONDS);
            fx(()->{check(effects().getChildren().isEmpty(),"finalización natural retira efectos");check(tickTimes.size()==8,"sin ticks durante pausa");return null;});
            fx(()->{level(MotionSettings.Level.FULL);capacity(3);register("QA-001");
                var search=stage.getScene().getRoot().lookupAll(".text-field").stream().filter(n->n instanceof TextField t && "Buscar por placa".equals(t.getPromptText())).map(TextField.class::cast).findFirst().orElseThrow();
                search.setText("QA-001");
                stage.getScene().getRoot().lookupAll(".button").stream().filter(n->n instanceof Button b && b.getText().equals("Buscar")).map(Button.class::cast).findFirst().orElseThrow().fire();
                check(cell(0).getStyleClass().contains("circle-found")&&!effects().getChildren().isEmpty(),"búsqueda persistente y pulso temporal");
                level(MotionSettings.Level.OFF);check(cell(0).getStyleClass().contains("circle-found"),"cancelar pulso conserva resultado");
                level(MotionSettings.Level.FULL);fire("circular-atender");check(!cell(0).getStyleClass().contains("circle-found"),"mutación invalida búsqueda");
                fire("sim-iniciar");check(n("automatico-global").isVisible(),"automático activo antes del cierre");
                stage.close();app.stop();check(effects().getChildren().isEmpty(),"cierre elimina decoraciones");check(text("sim-estado").contains("aplicación cerrada"),"cierre detiene controlador");return null;});
            System.out.println("TOTAL="+checks);
        } finally {Platform.exit();}
    }
}
