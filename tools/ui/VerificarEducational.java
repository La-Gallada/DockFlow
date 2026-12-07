package cr.ulatina.dockflow.ui;

import static cr.ulatina.dockflow.ui.VerificarCircularMotion.*;
import javafx.application.Platform;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.animation.*;
import javafx.event.ActionEvent;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import cr.ulatina.dockflow.servicio.*;
import cr.ulatina.dockflow.servicio.dto.*;

/** Pruebas del análisis y controles reales; nunca sustituye el servicio productivo. */
public final class VerificarEducational {
    static String formula(){return text("education-formula");}
    static String explanation(){return text("education-explanation");}
    @SuppressWarnings("unchecked") static TableView<EducationalEvent.Cell> comparison(){return (TableView<EducationalEvent.Cell>)n("education-comparison");}
    static void enabled(boolean value){((CheckBox)n("education-enabled")).setSelected(value);}
    static void invariants(){var labels=((FlowPane)n("education-invariants")).getChildren();check(labels.size()==8&&labels.stream().allMatch(l->((Label)l).getText().startsWith("✓")),"ocho invariantes calculadas válidas");}
    static void search(String plate){var f=(TextField)stage.getScene().getRoot().lookupAll(".text-field").stream().filter(x->x instanceof TextField t&&"Buscar por placa".equals(t.getPromptText())).findFirst().orElseThrow();f.setText(plate);f.fireEvent(new ActionEvent());}
    static BufferedImage image(Node node){var im=node.snapshot(null,null);int w=(int)im.getWidth(),h=(int)im.getHeight();int[] p=new int[w*h];im.getPixelReader().getPixels(0,0,w,h,javafx.scene.image.PixelFormat.getIntArgbInstance(),p,0,w);var b=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);b.setRGB(0,0,w,h,p,0,w);return b;}
    static void capturePanel(String name) throws Exception {pulses();var img=fx(()->{layout();return image(n("education-panel"));});ImageIO.write(img,"png",out.resolve(name+".png").toFile());}
    static void recordCp() throws Exception {
        fx(()->{route("arreglo");capacity(3);enabled(true);level(MotionSettings.Level.FULL);((TitledPane)n("education-details")).setExpanded(false);layout();return null;});pulses();
        List<Runnable> actions=List.of(()->register("QA-001"),()->register("QA-002"),()->register("QA-003"),()->register("QA-004"),()->fire("circular-atender"),()->register("QA-004"),()->fire("circular-atender"),()->fire("circular-atender"),()->fire("circular-atender"),()->register("QA-001"),()->register("QA-002"),()->register("QA-003"),()->fire("circular-atender"),()->fire("circular-atender"),()->fire("circular-atender"),()->register("QA-004"));
        var frames=new ArrayList<BufferedImage>();var times=new ArrayList<Long>();var done=new CompletableFuture<Void>();
        fx(()->{new AnimationTimer(){long start,last;int index;public void handle(long now){try{if(start==0)start=now;long ms=(now-start)/1_000_000;
            if(index<actions.size()&&ms>=500+index*850){actions.get(index++).run();layout();}
            if(now-last>=100_000_000){frames.add(image(n("education-panel")));times.add(ms);last=now;}
            if(ms>500+actions.size()*850){stop();done.complete(null);}
        }catch(Throwable t){stop();done.completeExceptionally(t);}}}.start();return null;});done.get(22,TimeUnit.SECONDS);
        var dir=out.resolve("CP");Files.createDirectories(dir);for(int i=0;i<frames.size();i++)ImageIO.write(frames.get(i),"png",dir.resolve(String.format("%04d.png",i)).toFile());Files.write(dir.resolve("tiempos-ms.txt"),times.stream().map(Object::toString).toList());check(frames.size()>50,"GIF CP grabación real cuadros="+frames.size());
    }
    public static void main(String[] args)throws Exception{
        out=Path.of(args[0]);Files.createDirectories(out);
        // Fixtures independientes para verificar que las comprobaciones no son constantes verdes.
        var fixture=new GestorPatioLogistico(3);fixture.registrarVehiculo(new SolicitudRegistro("QA-001","Transportes","Granos","08:15","M-01"));
        var state=fixture.obtenerEstado();var cells=state.celdas();var fifo=state.ordenFifo();
        check(EducationalAnalyzer.verify(state,cells,fifo).stream().allMatch(EducationalEvent.Check::valid),"snapshot válido verificado");
        var corrupt=cells.clone();corrupt[0]=null;check(EducationalAnalyzer.verify(state,corrupt,fifo).stream().anyMatch(c->!c.valid()),"corrupción de copia detectada, sin modificar motor");
        var wrong=fifo.clone();wrong[0]=new cr.ulatina.dockflow.modelo.Vehiculo("QA-001","Otro","Granos",java.time.LocalTime.of(8,15),"M-01");
        check(!EducationalAnalyzer.verify(state,cells,wrong).get(5).valid(),"FIFO compara contenido completo, no sólo placa");
        Platform.startup(()->{});
        try{
            fx(()->{app=new DockFlowApplication();stage=new Stage();app.start(stage);stage.setWidth(1366);stage.setHeight(900);stage.setAlwaysOnTop(true);return null;});
            app.ready().get(20,TimeUnit.SECONDS);
            fx(()->{check(!n("education-panel").isVisible(),"didáctico desactivado inicialmente");route("configuracion");enabled(true);route("arreglo");capacity(3);((TitledPane)n("education-details")).setExpanded(true);layout();
                check(n("education-panel").isVisible(),"activación desde control Configuración");check(explanation().contains("reemplaza"),"reinicio no es extracción");invariants();register("QA-001");
                check(formula().equals("FIN = (0 + 1) mod 3 = 1"),"fórmula inserción exacta");check(text("education-before").contains("cantidad 0")&&text("education-after").contains("cantidad 1"),"snapshots anterior posterior");
                check(comparison().getItems().get(0).after().contains("QA-001"),"celda real ocupada");invariants();return null;});capturePanel("insercion");
            fx(()->{register("QA-002");register("QA-003");check(formula().equals("FIN = (2 + 1) mod 3 = 0"),"retorno modular FIN");check(!explanation().contains("reutilizado"),"retorno no equivale a reutilización");register("QA-004");check(text("education-result").contains("COLA_LLENA"),"CP01 rechazo cuarto");check(formula().startsWith("Sin actualización"),"rechazo sin fórmula de éxito");check(comparison().getItems().stream().noneMatch(EducationalEvent.Cell::changed),"rechazo sin posiciones modificadas");invariants();return null;});capturePanel("cp01-cola-llena");
            fx(()->{fire("circular-atender");check(formula().equals("FRENTE = (0 + 1) mod 3 = 1"),"extracción fórmula exacta");check(comparison().getItems().get(0).after().contains("LIBRE"),"celda liberada inmediata");check(comparison().getItems().get(1).after().contains("QA-002"),"B no se desplaza");return null;});capturePanel("extraccion");
            fx(()->{register("QA-004");check(explanation().contains("Índice físico 0 reutilizado"),"CP02 reutilización real");check(text("education-fifo-after").equals("FIFO después: QA-002 → QA-003 → QA-004"),"CP02 FIFO B C D");check(comparison().getItems().get(2).after().contains("QA-003"),"C permanece físicamente");invariants();return null;});capturePanel("cp02-reutilizacion");
            fx(()->{for(String plate:List.of("QA-002","QA-003","QA-004")){fire("circular-atender");check(text("education-fifo-before").startsWith("FIFO antes: "+plate),"CP03 atención FIFO "+plate);invariants();}
                check(text("education-after").contains("ÚLTIMO —"),"vacío sin último");fire("circular-atender");check(text("education-result").contains("COLA_VACIA")&&explanation().contains("sin mutación"),"cola vacía explicada");return null;});capturePanel("cola-vacia");
            fx(()->{for(int cycle=0;cycle<5;cycle++){for(int i=1;i<=3;i++){register("QA-00"+i);check(formula().startsWith("FIN ="),"CP04 fórmula inserción vuelta "+cycle);invariants();}for(int i=0;i<3;i++){fire("circular-atender");check(formula().startsWith("FRENTE ="),"CP04 fórmula salida vuelta "+cycle);invariants();}}
                register("QA-001");register("QA-001");check(text("education-result").contains("PLACA_DUPLICADA")&&formula().startsWith("Sin actualización"),"duplicado no inventa índices");
                field("PLACA","");fire("registrar");check(text("education-result").contains("DATOS_INVALIDOS"),"validación contractual");search("QA-001");check(explanation().contains("posición lógica 0")&&text("education-affected").contains("Consultado"),"búsqueda real");check(text("education-before").equals(text("education-after")),"búsqueda sin mutación");
                search("ZZ-999");check(text("education-result").contains("NO_ENCONTRADO"),"búsqueda ausente");fire("circular-consultar");check(explanation().contains("sin extracción"),"consulta sin extracción");check(text("education-before").equals(text("education-after")),"consulta snapshot intacto");
                capacity(3);register("QA-002");check(!explanation().contains("reutilizado"),"reinicio limpia memoria de reutilización");capacity(20);fire("sim-demostracion");check(text("education-operation").contains("Carga de demostración"),"lote identificado");check(formula().startsWith("Sin actualización")&&explanation().contains("múltiples"),"lote no usa fórmula individual");invariants();return null;});capturePanel("capacidad20-demostracion");
            fx(()->{capacity(1);register("QA-001");check(formula().equals("FIN = (0 + 1) mod 1 = 0"),"capacidad uno fórmula");check(comparison().getItems().get(0).after().contains("FRENTE FIN ÚLTIMO"),"tres punteros coinciden");invariants();return null;});capturePanel("capacidad1");
            for(var motion:MotionSettings.Level.values())fx(()->{capacity(3);level(motion);register("QA-001");check(formula().equals("FIN = (0 + 1) mod 3 = 1"),"información idéntica "+motion);enabled(false);check(!n("education-panel").isManaged(),"desactivar libera espacio "+motion);register("QA-002");enabled(true);check(text("education-after").contains("cantidad 2"),"reactivar muestra último resultado "+motion);invariants();return null;});
            var done=new CompletableFuture<Void>();int[] observed={0};
            fx(()->{capacity(20);for(int i=0;i<8;i++)register("TT-00"+i);field("sim-semilla-entrada","42");fire("sim-reiniciar-semilla");@SuppressWarnings("unchecked") var speed=(ComboBox<Double>)n("sim-intervalo");speed.setValue(.25);level(MotionSettings.Level.FULL);
                @SuppressWarnings("unchecked") var events=(TableView<Object>)n("sim-eventos");
                javafx.collections.ListChangeListener<Object> listener=new javafx.collections.ListChangeListener<>(){public void onChanged(Change<?> c){while(c.next())if(c.wasAdded())for(Object item:c.getAddedSubList()){observed[0]++;check(text("education-after").contains("cantidad "+text("kpi-cantidad")+" ·"),"snapshot inmediato durante automático");invariants();if(observed[0]>=12){Platform.runLater(()->{fire("sim-pausar");events.getItems().removeListener(this);done.complete(null);});}}}};
                events.getItems().addListener(listener);fire("sim-iniciar");return null;});done.get(8,TimeUnit.SECONDS);
            fx(()->{check(observed[0]==12,"doce eventos a 250 ms sin cola de explicaciones");enabled(false);check(n("education-formula").getOpacity()==1,"desactivación limpia efecto");enabled(true);return null;});
            for(int[] size:new int[][]{{900,620},{1120,720},{1366,768},{1920,1080}}){fx(()->{stage.setWidth(size[0]);stage.setHeight(size[1]);layout();return null;});pulses();var img=fx(()->{var b=n("education-panel").localToScene(n("education-panel").getBoundsInLocal());check(b.getMinX()>=0&&b.getMaxX()<=stage.getScene().getWidth(),"laboratorio sin desborde "+size[0]);check(!n("circular-atender").isDisabled(),"controles disponibles "+size[0]);return image(stage.getScene().getRoot());});ImageIO.write(img,"png",out.resolve("arreglo-"+size[0]+".png").toFile());}
            fx(()->{stage.setWidth(1366);stage.setHeight(900);enabled(false);layout();return null;});pulses();ImageIO.write(fx(()->image(stage.getScene().getRoot())),"png",out.resolve("didactico-desactivado.png").toFile());
            fx(()->{route("simulacion");layout();return null;});pulses();ImageIO.write(fx(()->image(stage.getScene().getRoot())),"png",out.resolve("living-yard.png").toFile());
            recordCp();fx(()->{stage.close();app.stop();check(!stage.isShowing(),"cierre normal");return null;});System.out.println("TOTAL="+checks);
        }finally{Platform.exit();}
    }
}
