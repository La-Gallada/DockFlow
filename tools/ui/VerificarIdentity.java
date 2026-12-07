package cr.ulatina.dockflow.ui;

import static cr.ulatina.dockflow.ui.VerificarCircularMotion.*;
import javafx.application.Platform;
import javafx.animation.AnimationTimer;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.BooleanSupplier;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

/** M20: controles reales, ventanas JavaFX y fallos de audio inyectados sin tocar negocio. */
public final class VerificarIdentity {
    @SuppressWarnings("unchecked") static void night(boolean value){((ComboBox<String>)n("theme-selector")).setValue(value?"Nocturno":"Claro");layout();}
    static void toggle(String id,boolean value){((CheckBox)n(id)).setSelected(value);}
    static BufferedImage image(Node node){
        SnapshotParameters parameters=new SnapshotParameters();
        parameters.setFill(stage.getScene().getRoot().getStyleClass().contains("night")?Color.web("#102420"):Color.web("#f4f4f0"));
        var source=node.snapshot(parameters,null);int w=(int)source.getWidth(),h=(int)source.getHeight();int[] pixels=new int[w*h];
        source.getPixelReader().getPixels(0,0,w,h,javafx.scene.image.PixelFormat.getIntArgbInstance(),pixels,0,w);
        var result=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);result.setRGB(0,0,w,h,pixels,0,w);return result;
    }
    static void screen(String name)throws Exception{var img=fx(()->{layout();return image(stage.getScene().getRoot());});ImageIO.write(img,"png",out.resolve(name+".png").toFile());}
    static void until(BooleanSupplier condition)throws Exception{
        var done=new CompletableFuture<Void>();fx(()->{new AnimationTimer(){long start;
            public void handle(long now){if(start==0)start=now;try{if(condition.getAsBoolean()){stop();done.complete(null);}else if(now-start>10_000_000_000L){stop();done.completeExceptionally(new AssertionError("Espera de evento agotada"));}}catch(Throwable e){stop();done.completeExceptionally(e);}}
        }.start();return null;});done.get(15,TimeUnit.SECONDS);
    }
    static int attempts(){return ((TableView<?>)n("sim-eventos")).getItems().size();}
    static double luminance(Color c){double[] v={c.getRed(),c.getGreen(),c.getBlue()};for(int i=0;i<3;i++)v[i]=v[i]<=.04045?v[i]/12.92:Math.pow((v[i]+.055)/1.055,2.4);return .2126*v[0]+.7152*v[1]+.0722*v[2];}
    static double contrast(String a,String b){double x=luminance(Color.web(a)),y=luminance(Color.web(b));return (Math.max(x,y)+.05)/(Math.min(x,y)+.05);}
    static void record(String name,List<Runnable> actions)throws Exception{
        List<BufferedImage> frames=new ArrayList<>();List<Long> times=new ArrayList<>();var done=new CompletableFuture<Void>();
        fx(()->{new AnimationTimer(){long start,last;int action;
            public void handle(long now){if(start==0)start=now;long ms=(now-start)/1_000_000;try{
                if(action<actions.size()&&ms>=300+action*600){actions.get(action++).run();layout();}
                if(now-last>100_000_000L){frames.add(image(stage.getScene().getRoot()));times.add(ms);last=now;}
                if(ms>600+actions.size()*600){stop();done.complete(null);}
            }catch(Throwable e){stop();done.completeExceptionally(e);}}
        }.start();return null;});done.get(15,TimeUnit.SECONDS);
        Path dir=out.resolve(name);Files.createDirectories(dir);
        for(int i=0;i<frames.size();i++)ImageIO.write(frames.get(i),"png",dir.resolve(String.format("%04d.png",i)).toFile());
        Files.write(dir.resolve("tiempos-ms.txt"),times.stream().map(Object::toString).toList());check(frames.size()>10,"grabación real "+name);
    }
    @SuppressWarnings("unchecked")
    public static void main(String[] args)throws Exception{
        out=Path.of(args[0]);Files.createDirectories(out);Platform.startup(()->{});Platform.setImplicitExit(false);
        try{
            List<BufferedImage> startupFrames=new ArrayList<>();List<Long> startupTimes=new ArrayList<>();long origin=System.nanoTime();
            fx(()->{app=new DockFlowApplication();stage=new Stage();app.start(stage);stage.setAlwaysOnTop(true);
                check(stage.getScene().getRoot() instanceof SplashView,"splash real en ventana principal");
                startupFrames.add(image(stage.getScene().getRoot()));startupTimes.add((System.nanoTime()-origin)/1_000_000);
                new AnimationTimer(){public void handle(long now){startupFrames.add(image(stage.getScene().getRoot()));startupTimes.add((System.nanoTime()-origin)/1_000_000);if(app.ready().isDone())stop();}}.start();
                return null;});app.ready().get(20,TimeUnit.SECONDS);pulses();
            fx(()->{startupFrames.add(image(stage.getScene().getRoot()));startupTimes.add((System.nanoTime()-origin)/1_000_000);
                check(stage.getScene().getRoot() instanceof AppShell,"splash reemplazado al estar preparada");
                check(Window.getWindows().stream().filter(w->w instanceof Stage&&w.isShowing()).count()==1,"una sola ventana principal");
                check(stage.getIcons().size()==7,"iconos oficiales conservados");
                check(!((CheckBox)n("sound-enabled")).isSelected(),"sonido apagado predeterminado");
                check(((Slider)n("sound-volume")).getValue()==.25,"volumen inicial 25 por ciento");
                check(((CheckBox)n("notifications-enabled")).isSelected(),"avisos activados inicialmente");
                check(!stage.getScene().getRoot().getStyleClass().contains("night"),"tema claro predeterminado");
                route("registro");register("QA-001");register("QA-002");route("turnos");fire("turnos-atender");route("registro");field("PLACA","borrador");return null;});
            Path splash=out.resolve("splash");Files.createDirectories(splash);
            for(int i=0;i<startupFrames.size();i++)ImageIO.write(startupFrames.get(i),"png",splash.resolve(String.format("%04d.png",i)).toFile());
            Files.write(splash.resolve("tiempos-ms.txt"),startupTimes.stream().map(Object::toString).toList());
            String[] routes={"registro","arreglo","simulacion","turnos","historial","configuracion"};
            Map<String,Node> views=fx(()->{Map<String,Node> v=new HashMap<>();for(String r:routes)v.put(r,n("vista-"+r));return v;});
            fx(()->{String amount=text("kpi-cantidad"),free=text("kpi-libres");
                TableView<?> fifo=(TableView<?>)n("tabla-fifo"),history=(TableView<?>)n("historial-tabla");fifo.getSelectionModel().select(0);Object selected=fifo.getSelectionModel().getSelectedItem();int attended=history.getItems().size();String seed=((TextField)n("config-semilla-entrada")).getText();Object speed=((ComboBox<?>)n("sim-intervalo")).getValue();night(true);
                check(stage.getScene().getRoot().getStyleClass().contains("night"),"tema inmediato");
                check(amount.equals(text("kpi-cantidad"))&&free.equals(text("kpi-libres")),"cambio no muta patio");
                check(attended>0&&history.getItems().size()==attended,"historial real conservado al cambiar tema");
                check(fifo.getSelectionModel().getSelectedItem()==selected,"selección FIFO conservada");
                check(seed.equals(((TextField)n("config-semilla-entrada")).getText())&&speed.equals(((ComboBox<?>)n("sim-intervalo")).getValue()),"semilla y velocidad conservadas");
                check(((TextField)n("PLACA")).getText().equals("borrador"),"borrador conservado");
                for(String r:routes){route(r);check(n("vista-"+r)==views.get(r),"vista persistente "+r);}
                toggle("education-enabled",true);route("arreglo");check(n("education-panel").isVisible(),"laboratorio nocturno disponible");
                for(var mode:MotionSettings.Level.values()){level(mode);night(false);night(true);check(n("education-panel").isVisible()&&text("kpi-cantidad").equals(amount),"datos idénticos "+mode);}
                level(MotionSettings.Level.FULL);return null;});
            for(String[] pair:new String[][]{{"#e0eee5","#1b3530"},{"#a7c5b8","#1b3530"},{"#79c5ad","#25443c"},{"#e6b089","#482e25"},{"#ffb6a0","#482e25"},{"#ffffff","#985039"},{"#ffffff","#80402e"},{"#e0eee5","#315c60"}})
                check(contrast(pair[0],pair[1])>=4.5,"contraste "+Arrays.toString(pair)+" = "+String.format(java.util.Locale.ROOT,"%.2f",contrast(pair[0],pair[1])));
            fx(()->{
                Alert dialog=new Alert(Alert.AlertType.CONFIRMATION,"Prueba visual sin operación",ButtonType.OK,ButtonType.CANCEL);dialog.initOwner(stage);DialogosUI.preparar(dialog,"Confirmar");dialog.show();dialog.getDialogPane().applyCss();
                check(dialog.getDialogPane().getStyleClass().contains("night"),"diálogo adopta tema propietario");
                night(false);check(!dialog.getDialogPane().getStyleClass().contains("night"),"diálogo abierto cambia a claro");night(true);check(dialog.getDialogPane().getStyleClass().contains("night"),"diálogo abierto vuelve a nocturno");
                check(((Button)dialog.getDialogPane().lookupButton(ButtonType.CANCEL)).isDefaultButton(),"cancelar conserva prioridad");dialog.close();
                Tooltip tip=new Tooltip("Índice físico, no posición desplazada");tip.show(stage,stage.getX()+300,stage.getY()+120);tip.getScene().getRoot().applyCss();
                check(tip.getScene().getRoot().getStyleClass().contains("night"),"tooltip adopta tema");tip.hide();
                route("configuracion");((ComboBox<?>)n("theme-selector")).show();
                check(Window.getWindows().stream().filter(w->w instanceof PopupWindow&&w.isShowing()).allMatch(w->w.getScene().getRoot().getStyleClass().contains("night")),"selector emergente nocturno");((ComboBox<?>)n("theme-selector")).hide();return null;});
            // Preparación nativa equivalente a M14: dos intentos como máximo; no se reintenta Tab.
            boolean focused=false;
            for(int attempt=1;attempt<=2&&!focused;attempt++) {
                fx(()->{stage.setWidth(1366);stage.setHeight(768);stage.centerOnScreen();route("configuracion");((ScrollPane)n("contenido-scroll")).setVvalue(0);stage.toFront();stage.requestFocus();layout();return null;});pulses();
                fx(()->{var bounds=n("config-semilla-entrada").localToScreen(n("config-semilla-entrada").getBoundsInLocal());var robot=new javafx.scene.robot.Robot();robot.mouseMove(bounds.getCenterX(),bounds.getCenterY());robot.mouseClick(javafx.scene.input.MouseButton.PRIMARY);return null;});pulses();
                focused=fx(()->stage.isFocused()&&n("config-semilla-entrada").isFocused());
                System.out.println("INFO foco nocturno preparación="+attempt+" recibido="+focused);
            }
            check(focused,"campo inicial recibe foco nativo nocturno");
            fx(()->{var robot=new javafx.scene.robot.Robot();robot.keyPress(javafx.scene.input.KeyCode.TAB);robot.keyRelease(javafx.scene.input.KeyCode.TAB);return null;});
            until(()->n("config-reiniciar-semilla").isFocused());check(true,"Tab nativo en tema nocturno");
            fx(()->{var robot=new javafx.scene.robot.Robot();robot.keyPress(javafx.scene.input.KeyCode.SHIFT);robot.keyPress(javafx.scene.input.KeyCode.TAB);robot.keyRelease(javafx.scene.input.KeyCode.TAB);robot.keyRelease(javafx.scene.input.KeyCode.SHIFT);return null;});
            until(()->n("config-semilla-entrada").isFocused());check(true,"Shift Tab nativo en tema nocturno");
            // Gestor aislado: capacidad, foco, cancelación y cierre sin operaciones ficticias en la aplicación.
            fx(()->{PresentationSettings p=new PresentationSettings();MotionManager m=new MotionManager(new MotionSettings());NotificationManager manager=new NotificationManager(p,m);
                Node focus=stage.getScene().getFocusOwner();for(int i=0;i<30;i++)manager.show(NotificationManager.Kind.INFO,"Prueba "+i,"Mensaje observado en prueba");
                check(manager.size()==3&&manager.view().getChildren().size()==3,"máximo tres sin cola");
                check(stage.getScene().getFocusOwner()==focus,"no roba foco");check(!manager.view().isPickOnBounds(),"sin interceptar área exterior");
                ((Button)((HBox)manager.view().getChildren().get(0)).getChildren().get(1)).fire();m.finishAll();check(manager.size()==2,"cierre manual cancelable real");
                p.notifications.set(false);check(manager.size()==0,"desactivar limpia");manager.show(NotificationManager.Kind.ERROR,"Error","prueba");check(manager.size()==0,"desactivado no acumula");
                manager.close();m.close();check(manager.size()==0,"cierre libera avisos");return null;});
            var called=new CountDownLatch(1);var audioSettings=fx(PresentationSettings::new);
            var unavailable=fx(()->new AudioManager(audioSettings,()->{called.countDown();throw new javax.sound.sampled.LineUnavailableException("Dispositivo de prueba ausente");}));
            fx(()->{unavailable.play(AudioManager.Cue.NOTICE);check(called.getCount()==1,"apagado no abre dispositivo");audioSettings.sound.set(true);audioSettings.volume.set(0);unavailable.play(AudioManager.Cue.NOTICE);check(called.getCount()==1,"volumen cero no abre dispositivo");audioSettings.volume.set(.25);unavailable.play(AudioManager.Cue.NOTICE);return null;});
            check(called.await(5,TimeUnit.SECONDS),"fallo de dispositivo ejercitado");until(()->!unavailable.pending());
            check(unavailable.status().contains("no disponible"),"audio ausente no propaga fallo");fx(()->{unavailable.close();return null;});
            fx(()->{route("configuracion");night(true);toggle("sound-enabled",true);((Slider)n("sound-volume")).setValue(.6);toggle("notifications-enabled",false);level(MotionSettings.Level.OFF);
                String amount=text("kpi-cantidad"),seed=((TextField)n("config-semilla-entrada")).getText();fire("presentation-reset");
                check(!stage.getScene().getRoot().getStyleClass().contains("night"),"reset devuelve claro");
                check(((ComboBox<?>)n("motion-level")).getValue()==MotionSettings.Level.FULL,"reset movimiento completo");
                check(!((CheckBox)n("sound-enabled")).isSelected()&&((Slider)n("sound-volume")).getValue()==.25,"reset audio seguro");
                check(!((CheckBox)n("education-enabled")).isSelected()&&((CheckBox)n("notifications-enabled")).isSelected(),"reset preferencias didácticas y avisos");
                check(amount.equals(text("kpi-cantidad"))&&seed.equals(((TextField)n("config-semilla-entrada")).getText()),"reset conserva patio y semilla");
                check(((TextField)n("PLACA")).getText().equals("borrador"),"reset conserva borrador");return null;});
            fx(()->{route("arreglo");capacity(20);route("simulacion");((ComboBox<Double>)n("sim-intervalo")).setValue(.25);fire("sim-iniciar");return null;});
            int initial=fx(VerificarIdentity::attempts);until(()->attempts()>initial);
            fx(()->{int count=attempts();double progress=((ProgressBar)n("sim-tick-progress")).getProgress();night(true);
                check(attempts()==count,"tema no ejecuta paso");check(((ProgressBar)n("sim-tick-progress")).getProgress()==progress,"tema no reinicia reloj");
                check(n("sim-iniciar").isDisabled(),"automático sigue activo");return null;});
            int observed=fx(VerificarIdentity::attempts);until(()->attempts()>=observed+5||!n("sim-iniciar").isDisabled());
            fx(()->{check(attempts()>observed,"eventos continúan tras tema");fire("sim-pausar");check(((ProgressBar)n("sim-tick-progress")).getProgress()==0,"pausa temporal coherente");
                toggle("notifications-enabled",false);toggle("education-enabled",true);return null;});
            var stress=new CompletableFuture<Void>();int[] metrics=new int[4];
            fx(()->{route("arreglo");capacity(20);for(int i=0;i<8;i++)register("MX-00"+i);route("simulacion");field("sim-semilla-entrada","42");fire("sim-reiniciar-semilla");fire("sim-iniciar");
                metrics[0]=attempts();new AnimationTimer(){long start,lastChange,lastTick;int previous=attempts();
                    public void handle(long now){try{
                        if(start==0)start=now;
                        if(attempts()!=previous){if(lastTick!=0&&now-lastTick<120_000_000L)throw new AssertionError("Tick duplicado tras preferencia");lastTick=now;previous=attempts();}
                        if(now-lastChange>400_000_000L){lastChange=now;int old=attempts();night(!stage.getScene().getRoot().getStyleClass().contains("night"));level(MotionSettings.Level.values()[metrics[2]++%3]);if(attempts()!=old)throw new AssertionError("Preferencia ejecutó negocio");}
                        metrics[1]=Math.max(metrics[1],((Pane)n("notifications")).getChildren().size());
                        if(!n("sim-iniciar").isDisabled()) {metrics[3]++;System.out.println("PAUSA M20 "+text("sim-estado"));
                            if(text("sim-estado").contains("dataset agotado")){field("sim-semilla-entrada",""+(42+metrics[3]));fire("sim-reiniciar-semilla");}
                            fire("sim-iniciar");lastTick=0;
                        }
                        if(now-start>20_000_000_000L){stop();fire("sim-pausar");metrics[0]=attempts()-metrics[0];stress.complete(null);}
                    }catch(Throwable error){stop();stress.completeExceptionally(error);}}
                }.start();return null;});stress.get(28,TimeUnit.SECONDS);
            check(metrics[0]>=50,"estrés 20s a 250ms eventos="+metrics[0]);check(metrics[2]>=35,"cambios de tema/Motion durante ejecución="+metrics[2]);check(metrics[1]<=3,"avisos acotados durante estrés");
            fx(()->{level(MotionSettings.Level.FULL);toggle("education-enabled",true);return null;});
            // 48 capturas de la escena real, sin escritorio ni rutas privadas.
            for(boolean dark:new boolean[]{false,true})for(int[] size:new int[][]{{900,620},{1120,720},{1366,768},{1920,1080}})for(String route:routes){
                fx(()->{night(dark);stage.setWidth(size[0]);stage.setHeight(size[1]);route(route);layout();return null;});pulses();
                fx(()->{Node view=n("vista-"+route);check(view.isVisible()&&view.getBoundsInParent().getWidth()<=stage.getScene().getWidth(),"vista/ancho "+route+" "+dark+" "+size[0]);
                    check(((Label)n("titulo-vista")).getTextFill().equals(dark?Color.web("#e0eee5"):Color.web("#173b39")),"color título "+route+" "+dark+" "+size[0]);return null;});
                screen((dark?"noche":"claro")+"-"+route+"-"+size[0]);
            }
            // Contenido completo adicional: incluye los paneles fuera del viewport inicial.
            for(boolean dark:new boolean[]{false,true})for(String route:routes){
                fx(()->{stage.setWidth(1366);stage.setHeight(900);night(dark);route(route);stage.getScene().getRoot().requestFocus();layout();return null;});pulses();
                var full=fx(()->image(n("vista-"+route)));ImageIO.write(full,"png",out.resolve((dark?"noche":"claro")+"-contenido-"+route+".png").toFile());
            }
            fx(()->{stage.setWidth(1120);stage.setHeight(720);route("simulacion");return null;});
            record("tema",List.of(()->night(false),()->night(true),()->night(false),()->night(true)));
            fx(()->{toggle("notifications-enabled",true);route("registro");return null;});
            record("avisos",List.of(()->register("QA-901"),()->register("QA-901"),()->field("PLACA",""),()->fire("registrar"),()->toggle("notifications-enabled",false)));
            fx(()->{route("configuracion");night(true);stage.getScene().getRoot().requestFocus();layout();return null;});pulses();fx(()->{((ScrollPane)n("contenido-scroll")).setVvalue(1);return null;});pulses();screen("configuracion-personalizacion");
            fx(()->{route("simulacion");fire("sim-iniciar");stage.close();app.stop();check(!stage.isShowing(),"cierre con simulación activa");return null;});
            var aborted=fx(()->{var a=new DockFlowApplication();var s=new Stage();a.start(s);s.close();return a;});
            check(aborted.ready().isCompletedExceptionally(),"cerrar splash cancela inicio sin ventana residual");
            System.out.println("TOTAL="+checks);
        } finally {fx(()->{if(app!=null)app.stop();if(stage!=null)stage.close();return null;});Platform.exit();}
    }
}
