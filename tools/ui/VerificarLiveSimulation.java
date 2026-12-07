package cr.ulatina.dockflow.ui;

import static cr.ulatina.dockflow.ui.VerificarCircularMotion.*;
import javafx.application.Platform;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

/** Sonda M18: controles reales, snapshots reales y observación del reloj público de presentación. */
public final class VerificarLiveSimulation {
    static TableView<?> events(){return (TableView<?>)n("sim-eventos");}
    static Pane yard(){return (Pane)n("living-yard-effects");}
    static double progress(){return ((ProgressBar)n("sim-tick-progress")).getProgress();}
    static int attempts(){return Integer.parseInt(text("sim-intentos").split(" ")[0]);}
    @SuppressWarnings("unchecked") static void speed(double value){((ComboBox<Double>)n("sim-intervalo")).setValue(value);}
    static void seed(long value){field("sim-semilla-entrada",""+value);fire("sim-reiniciar-semilla");}
    static BufferedImage image(){
        var im=stage.getScene().snapshot(null);int w=(int)im.getWidth(),h=(int)im.getHeight();int[] p=new int[w*h];
        im.getPixelReader().getPixels(0,0,w,h,javafx.scene.image.PixelFormat.getIntArgbInstance(),p,0,w);
        var b=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);b.setRGB(0,0,w,h,p,0,w);return b;
    }
    static int nodes(Node n){int c=1;if(n instanceof Parent p)for(Node x:p.getChildrenUnmodifiable())c+=nodes(x);return c;}
    static void recordLive(MotionSettings.Level value) throws Exception {
        fx(()->{route("arreglo");capacity(20);route("simulacion");seed(42);level(value);stage.setWidth(1366);stage.setHeight(900);layout();return null;});pulses();
        var frames=new ArrayList<BufferedImage>();var times=new ArrayList<Long>();var done=new CompletableFuture<Void>();
        fx(()->{new AnimationTimer(){long start,last;int action;
            public void handle(long now){try{
                if(start==0)start=now;long ms=(now-start)/1_000_000;
                if(action==0&&ms>=300){fire("sim-llegada");action++;}
                if(action==1&&ms>=850){fire("sim-salida");action++;}
                if(action==2&&ms>=1350){fire("sim-demostracion");speed(.5);fire("sim-iniciar");action++;}
                if(action==3&&ms>=2300){speed(.25);action++;}
                if(action==4&&ms>=3400){fire("sim-pausar");action++;}
                if(now-last>=50_000_000){frames.add(image());times.add(ms);last=now;}
                if(ms>=3800){stop();done.complete(null);}
            }catch(Throwable t){stop();done.completeExceptionally(t);}}
        }.start();return null;});done.get(12,TimeUnit.SECONDS);
        Path dir=out.resolve(value.name());Files.createDirectories(dir);
        for(int i=0;i<frames.size();i++)ImageIO.write(frames.get(i),"png",dir.resolve(String.format("%04d.png",i)).toFile());
        Files.write(dir.resolve("tiempos-ms.txt"),times.stream().map(Object::toString).toList());
        check(frames.size()>20,"grabación JavaFX llegada/salida/automático/velocidad "+value+" cuadros="+frames.size());
    }
    public static void main(String[] args) throws Exception {
        out=Path.of(args[0]);Files.createDirectories(out);Platform.startup(()->{});
        try{
            fx(()->{app=new DockFlowApplication();stage=new Stage();app.start(stage);stage.setWidth(1366);stage.setHeight(768);stage.setAlwaysOnTop(true);return null;});
            app.ready().get(20,TimeUnit.SECONDS);
            fx(()->{route("arreglo");capacity(20);route("simulacion");layout();return null;});pulses();
            fx(()->{seed(42);fire("sim-llegada");
                check(text("kpi-cantidad").equals("1")&&text("kpi-libres").equals("19"),"KPI inmediatos");
                check(text("kpi-cantidad-anterior").equals("antes 0"),"dígito anterior real");
                check(text("kpi-capacidad-anterior").isEmpty(),"KPI sin cambio no animado");
                check(n("living-yard-vehicle")!=null,"llegada exitosa decorativa");
                check(yard().getChildren().size()==2&&yard().isMouseTransparent(),"decoración acotada sin interacción");
                check(events().getItems().size()==1,"bitácora inmediata");check(((ProgressBar)n("sim-ocupacion")).getProgress()==.05,"barra de simulación inmediata");
                fire("sim-salida");check(text("kpi-cantidad").equals("0")&&text("kpi-atendidos").equals("1"),"salida KPI inmediata");
                check(n("living-yard-vehicle")!=null,"salida decorativa");
                fire("sim-salida");check(n("living-yard-vehicle")==null,"rechazo sin camión exitoso");
                check(text("living-yard-event").contains("COLA_VACIA"),"feedback contractual de rechazo");
                check(progress()==0,"pausa contractual sin cuenta activa");
                level(MotionSettings.Level.OFF);check(yard().getChildren().isEmpty(),"OFF cancela residuos");
                fire("sim-llegada");check(yard().getChildren().isEmpty()&&text("kpi-cantidad-anterior").isEmpty(),"OFF instantáneo");
                route("registro");check(((ProgressBar)n("resumen-ocupacion")).getProgress()==1.0/20,"ocupación autoritativa inmediata");
                route("simulacion");level(MotionSettings.Level.REDUCED);fire("sim-llegada");check(n("living-yard-vehicle")==null&&yard().getChildren().size()==1,"reducido sin desplazamiento");
                level(MotionSettings.Level.FULL);fire("sim-llegada");route("turnos");check(yard().getChildren().isEmpty(),"navegación limpia efectos");route("simulacion");
                for(int i=0;i<210;i++)fire("sim-salida");check(events().getItems().size()==200,"límite 200 conservado");
                events().getSelectionModel().select(100);Object selected=events().getSelectionModel().getSelectedItem();fire("sim-salida");
                check(events().getSelectionModel().getSelectedItem()==selected,"selección conservada al retirar fila antigua");return null;});
            for(double interval:new double[]{.25,.5,1,2,5}){
                var tick=new CompletableFuture<Void>();long[] start={0};int[] before={0};
                fx(()->{seed(42);speed(interval);before[0]=attempts();start[0]=System.nanoTime();
                    javafx.collections.ListChangeListener<Object> listener=new javafx.collections.ListChangeListener<>(){
                        public void onChanged(Change<?> c){if(attempts()==before[0])Platform.runLater(()->{if(attempts()>before[0]){fire("sim-pausar");tick.complete(null);}});}
                    };
                    // El listener se elimina al completar; no participa en el motor.
                    @SuppressWarnings("unchecked") var items=(javafx.collections.ObservableList<Object>)(Object)events().getItems();
                    items.addListener(listener);tick.whenComplete((a,b)->Platform.runLater(()->items.removeListener(listener)));
                    fire("sim-iniciar");fire("sim-iniciar");check(attempts()==before[0],"inicio sin tick inmediato "+interval);return null;});
                pulses();fx(()->{check(progress()>0&&progress()<1,"progreso del Timeline "+interval);return null;});
                tick.get(8,TimeUnit.SECONDS);
                fx(()->{check(attempts()==before[0]+1,"un evento por tick "+interval);check(progress()==0,"pausa detiene progreso "+interval);return null;});
                check((System.nanoTime()-start[0])/1e9>=interval*.85,"intervalo efectivo "+interval);
            }
            // 35 segundos de actividad a 250 ms, reanudación explícita tras pausas contractuales.
            var stress=new CompletableFuture<Void>();int[] metrics=new int[7];
            fx(()->{route("arreglo");capacity(20);for(int i=0;i<8;i++)register("ST-00"+i);route("simulacion");seed(42);speed(.25);fire("sim-iniciar");
                metrics[0]=attempts();new AnimationTimer(){long start,last;int previous, navigation;
                    public void handle(long now){try{
                        if(start==0){start=now;previous=attempts();}
                        if(attempts()!=previous){if(last!=0&&now-last<100_000_000)throw new AssertionError("ticks duplicados");last=now;previous=attempts();}
                        long elapsed=(now-start)/1_000_000; if(elapsed/2000>navigation){navigation=(int)(elapsed/2000);route(navigation%2==0?"simulacion":"turnos");}
                        if(elapsed>12000&&metrics[5]==0)metrics[5]=nodes(stage.getScene().getRoot()); if(elapsed>30000)metrics[6]=nodes(stage.getScene().getRoot());
                        metrics[1]=Math.max(metrics[1],yard().getChildren().size());metrics[2]=Math.max(metrics[2],nodes(stage.getScene().getRoot()));
                        if(!n("sim-iniciar").isDisabled()){
                            metrics[3]++;System.out.println("PAUSA CONTRACTUAL "+text("sim-estado"));seed(42+metrics[3]);
                            int count=Integer.parseInt(text("kpi-cantidad"));
                            if(count==0)register("ST-"+String.format("%03d",metrics[3]));
                            if(count==20)fire("sim-salida");
                            previous=attempts();last=0;fire("sim-iniciar");
                        }
                        if((now-start)>35_000_000_000L){stop();fire("sim-pausar");metrics[4]=attempts()-metrics[0];stress.complete(null);}
                    }catch(Throwable t){stop();stress.completeExceptionally(t);}}
                }.start();return null;});stress.get(42,TimeUnit.SECONDS);
            fx(()->{check(metrics[4]>=100,"estrés 35s actividad suficiente: "+metrics[4]);check(metrics[1]<=2,"máximo dos nodos decorativos: "+metrics[1]);
                check(events().getItems().size()==200,"bitácora acotada tras estrés");check(metrics[6]<=metrics[5]+40,"nodos estabilizados: "+metrics[5]+" -> "+metrics[6]);route("simulacion");level(MotionSettings.Level.OFF);check(yard().getChildren().isEmpty(),"limpieza tras estrés");return null;});
            System.out.println("STRESS eventos="+metrics[4]+" pausas="+metrics[3]+" nodosMax="+metrics[2]);
            fx(()->{seed(42);speed(5);fire("sim-iniciar");int count=attempts();speed(.5);check(attempts()==count&&progress()==0,"cambio de velocidad reinicia intervalo sin paso adicional");route("turnos");check(n("sim-iniciar").isDisabled(),"navegar conserva simulación activa");route("simulacion");fire("sim-pausar");check(progress()==0,"pausa explícita tras navegación");return null;});
            for(int[] size:new int[][]{{900,620},{1120,720},{1366,768},{1920,1080}}){
                fx(()->{stage.setWidth(size[0]);stage.setHeight(size[1]);layout();return null;});pulses();
                var im=fx(()->{check(n("living-yard-scene").getBoundsInParent().getWidth()>0,"escena visible "+size[0]);
                    for(String id:List.of("sim-iniciar","sim-pausar","sim-llegada","sim-salida","sim-eventos")){
                        var b=n(id).localToScene(n(id).getBoundsInLocal());check(b.getMinX()>=0&&b.getMaxX()<=stage.getScene().getWidth()+1,"sin recorte horizontal "+id+" "+size[0]);}
                    return image();});ImageIO.write(im,"png",out.resolve("simulacion-"+size[0]+"x"+size[1]+".png").toFile());
            }
            for(var level:MotionSettings.Level.values())recordLive(level);
            fx(()->{level(MotionSettings.Level.FULL);fire("sim-iniciar");stage.close();app.stop();check(!stage.isShowing()&&progress()==0&&yard().getChildren().isEmpty(),"cierre con simulación activa limpia reloj y efectos");return null;});
            System.out.println("TOTAL="+checks);
        }finally{Platform.exit();}
    }
}


