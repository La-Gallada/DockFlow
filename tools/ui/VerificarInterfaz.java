import cr.ulatina.dockflow.ui.DockFlowApplication;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javafx.stage.Window;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

/** Regresión gráfica HF01. Acciona controles reales; no muta el servicio directamente.
 * Ejecutar fuera de JUnit con JavaFX disponible y un directorio externo para evidencias. */
public final class VerificarInterfaz {
    private static Stage stage;

    /** Espera una propiedad de foco; el tiempo límite sólo detecta una entrega fallida. */
    private static boolean esperarFoco(javafx.beans.value.ObservableBooleanValue propiedad,
                                      Runnable accion) throws Exception {
        CompletableFuture<Boolean> cambio = new CompletableFuture<>();
        javafx.beans.value.ChangeListener<Boolean> listener = (o, antes, ahora) -> {
            if (ahora) cambio.complete(true);
        };
        fx(() -> {
            propiedad.addListener(listener);
            accion.run();
            if (propiedad.get()) cambio.complete(true);
            return null;
        });
        try { return cambio.get(3, TimeUnit.SECONDS); }
        catch (TimeoutException e) { return false; }
        finally { fx(() -> { propiedad.removeListener(listener); return null; }); }
    }

    /** Dos pulsos reales permiten completar el layout tras activar o redimensionar. */
    private static void esperarPulsos() throws Exception {
        CompletableFuture<Void> listo = new CompletableFuture<>();
        fx(() -> {
            new javafx.animation.AnimationTimer() {
                private int pulsos;
                @Override public void handle(long ahora) {
                    if (++pulsos == 2) { stop(); listo.complete(null); }
                }
            }.start();
            Platform.requestNextPulse();
            return null;
        });
        listo.get(3, TimeUnit.SECONDS);
    }

    /** Como máximo dos preparaciones nativas; nunca reintenta Tab ni Shift+Tab. */
    private static void prepararFocoSemilla() throws Exception {
        for (int intento = 1; intento <= 2; intento++) {
            fx(() -> {
                stage.setWidth(1366); stage.setHeight(768); stage.centerOnScreen();
                ((ScrollPane)node("contenido-scroll")).setVvalue(0);
                return null;
            });
            boolean activa = esperarFoco(stage.focusedProperty(), () -> {
                stage.setAlwaysOnTop(true); stage.toFront(); stage.requestFocus();
            });
            esperarPulsos();
            boolean disponible = fx(() -> {
                var campo = field("config-semilla-entrada");
                var b = campo.localToScreen(campo.getBoundsInLocal());
                return activa && campo.isVisible() && !campo.isDisabled() && campo.isFocusTraversable()
                        && b != null && javafx.stage.Screen.getScreens().stream().anyMatch(s ->
                        s.getVisualBounds().contains(b.getCenterX(), b.getCenterY()));
            });
            boolean recibido = disponible && esperarFoco(fx(() -> field("config-semilla-entrada").focusedProperty()), () -> {
                var campo = field("config-semilla-entrada");
                var b = campo.localToScreen(campo.getBoundsInLocal());
                var robot = new javafx.scene.robot.Robot();
                robot.mouseMove(b.getCenterX(), b.getCenterY());
                robot.mouseClick(javafx.scene.input.MouseButton.PRIMARY);
            });
            String diagnostico = "INFO preparación foco intento=" + intento + " activa=" + activa
                    + " disponible=" + disponible + " recibido=" + recibido + fx(() ->
                    " propietario=" + (stage.getScene().getFocusOwner() == null ? "ninguno"
                    : stage.getScene().getFocusOwner().getId()));
            results.add(diagnostico); System.out.println(diagnostico);
            if (recibido) return;
        }
        // Las tres aserciones originales se ejecutan incluso si Windows no entregó el foco.
    }

    /** Espera el cambio real de foco nativo, no un retraso arbitrario de captura. */
    private static boolean teclaHastaFoco(String destino,boolean inversa) throws Exception {
        CompletableFuture<Boolean> alcanzado=new CompletableFuture<>();
        javafx.beans.value.ChangeListener<Boolean> listener=(o,a,b) -> { if(b) alcanzado.complete(true); };
        fx(() -> {
            node(destino).focusedProperty().addListener(listener);
            var robot=new javafx.scene.robot.Robot();
            if(inversa)robot.keyPress(javafx.scene.input.KeyCode.SHIFT);
            robot.keyPress(javafx.scene.input.KeyCode.TAB);robot.keyRelease(javafx.scene.input.KeyCode.TAB);
            if(inversa)robot.keyRelease(javafx.scene.input.KeyCode.SHIFT);
            return null;
        });
        try { return alcanzado.get(3,TimeUnit.SECONDS); }
        catch(TimeoutException e) { return false; }
        finally { fx(() -> {node(destino).focusedProperty().removeListener(listener);return null;}); }
    }

    private static void configConfirm(String id,boolean confirm,String imageName) throws Exception {
        tab(5);
        fx(() -> {
            Platform.runLater(() -> {
                for(Window w:new ArrayList<>(Window.getWindows())) if(w.getScene()!=null && w.getScene().getRoot() instanceof DialogPane d) {
                    if(imageName!=null) {
                        check("M12 diálogo pausado y cancelar predeterminado "+imageName,!node("automatico-global").isVisible() && ((Button)d.lookupButton(ButtonType.CANCEL)).isDefaultButton());
                        try {
                            d.applyCss(); d.layout(); var img=d.snapshot(null,null);
                            BufferedImage png=new BufferedImage((int)img.getWidth(),(int)img.getHeight(),BufferedImage.TYPE_INT_ARGB);
                            for(int y=0;y<png.getHeight();y++)for(int x=0;x<png.getWidth();x++)png.setRGB(x,y,img.getPixelReader().getArgb(x,y));
                            ImageIO.write(png,"png",output.resolve(imageName+".png").toFile());
                        } catch(Exception e) { throw new RuntimeException(e); }
                    }
                    ((Button)d.lookupButton(confirm?ButtonType.OK:ButtonType.CANCEL)).fire(); break;
                }
            });
            ((Button)node(id)).fire(); return null;
        });
    }
    private static void configCapacity(String value,boolean confirm) throws Exception {
        fx(() -> { field("config-capacidad-entrada").setText(value); return null; });
        configConfirm("config-aplicar-capacidad",confirm,null);
    }
    private static void configSeed(String value) throws Exception {
        fx(() -> { field("config-semilla-entrada").setText(value); return null; }); click("config-reiniciar-semilla");
    }
    @SuppressWarnings("unchecked")
    private static void m12() throws Exception {
        fx(() -> { stage.show();stage.setWidth(1366);stage.setHeight(768);return null; });
        reset(true); tab(5); capture("m12-01-configuracion");
        check("M12 siete iconos Stage desde classpath",fx(() -> stage.getIcons().size()==7 && stage.getIcons().stream().allMatch(i -> !i.isError() && i.getWidth()==i.getHeight() && i.getUrl().contains("branding/dockflow-icon-"))));
        check("M12 seis rutas habilitadas",fx(() -> nodes().stream().filter(n -> n.getId()!=null && n.getId().startsWith("nav-")).count()==6
                && nodes().stream().filter(n -> n.getId()!=null && n.getId().startsWith("nav-")).noneMatch(Node::isDisabled)));
        fx(() -> { field("config-capacidad-entrada").setText("3");return null; });
        check("M12 borrador capacidad compartido",fx(() -> field("capacidad-entrada").getText().equals("3")));
        configCapacity("3",true); check("M12 capacidad aplicada sincronizada",fx(() -> label("config-capacidad-actual").getText().endsWith("3") && label("capacidad-actual").getText().endsWith("3") && label("kpi-capacidad").getText().equals("3")));
        register("QA-501"); search("QA-501"); tab(2); click("sim-llegada"); search("QA-501");
        String stable=fx(VerificarInterfaz::snapshot);
        speed(5); click("sim-iniciar");
        configConfirm("config-reiniciar-patio",false,"m12-02-confirmacion-patio-cancelada");
        check("M12 cancelar reinicio patio conserva datos y búsqueda",fx(() -> snapshot().equals(stable) && highlights()==1 && !node("automatico-global").isVisible()));
        click("sim-llegada"); check("M12 cancelar conserva cursor observado",fx(() -> message().getText().contains("DF-002")));
        configConfirm("config-reiniciar-patio",true,"m12-03-confirmacion-patio");
        check("M12 reinicio exclusivo patio conserva capacidad y bitácora",fx(() -> label("kpi-capacidad").getText().equals("3") && fifo().getItems().isEmpty() && table("sim-eventos").getItems().size()==2));
        click("sim-llegada");check("M12 patio reiniciado conserva cursor",fx(() -> message().getText().contains("DF-003")));
        String valid=fx(VerificarInterfaz::snapshot); configCapacity("0",true);
        check("M12 capacidad cero rechazada por contrato",fx(() -> snapshot().equals(valid) && message().getText().contains("CAPACIDAD_INVALIDA")));
        configCapacity("21",true);check("M12 capacidad superior rechazada por contrato",fx(() -> snapshot().equals(valid) && message().getText().contains("CAPACIDAD_INVALIDA")));
        fx(() -> { field("config-capacidad-entrada").setText("no");return null; }); click("config-aplicar-capacidad");
        check("M12 capacidad no entera es error local",fx(() -> snapshot().equals(valid) && message().getText().contains("Entrada no interpretable")));
        configCapacity("1",true);check("M12 capacidad uno sincronizada",fx(() -> label("capacidad-actual").getText().endsWith("1") && label("kpi-capacidad").getText().equals("1")));
        configCapacity("20",true);check("M12 capacidad veinte sincronizada",fx(() -> label("config-capacidad-actual").getText().endsWith("20") && field("capacidad-entrada").getText().equals("20")));
        register("QA-502");tab(4);click("turnos-atender");register("QA-503");
        String conserved=fx(VerificarInterfaz::snapshot);tab(5);
        for(String value:new String[]{"12345","-77","-9223372036854775808","9223372036854775807"}) {
            configSeed(value);check("M12 semilla válida sincronizada "+value,fx(() -> label("sim-semilla-aplicada").getText().endsWith(value) && label("config-semilla-aplicada").getText().endsWith(value) && field("sim-semilla-entrada").getText().equals(value) && snapshot().equals(conserved)));
        }
        configSeed("9223372036854775808");check("M12 semilla inválida muestra error local sin mutación",fx(() -> !label("config-semilla-error").getText().isEmpty() && label("sim-semilla-aplicada").getText().endsWith("9223372036854775807") && snapshot().equals(conserved)));
        capture("m12-04-semilla-invalida"); configSeed("42");
        int events=fx(() -> table("sim-eventos").getItems().size());
        for(double v:new double[]{.25,.5,1,2,5}) {
            fx(() -> { ((ComboBox<Double>)node("config-intervalo")).setValue(v);return null; });
            check("M12 intervalo Configuración a Simulación "+v,fx(() -> ((ComboBox<?>)node("sim-intervalo")).getValue().equals(v) && table("sim-eventos").getItems().size()==events));
        }
        speed(.5); check("M12 intervalo Simulación a Configuración",fx(() -> ((ComboBox<?>)node("config-intervalo")).getValue().equals(.5)));
        speed(5); click("sim-iniciar");
        configConfirm("config-reiniciar-sesion",false,"m12-05-confirmacion-sesion-cancelada");
        check("M12 cancelar sesión conserva cola e historial",fx(() -> snapshot().equals(conserved) && table("sim-eventos").getItems().size()==events));
        configConfirm("config-reiniciar-sesion",true,"m12-06-confirmacion-sesion");
        check("M12 sesión completa capacidad ocho semilla42 e historial/bitácora vacíos",fx(() -> label("kpi-capacidad").getText().equals("8") && label("sim-semilla-aplicada").getText().endsWith("42") && fifo().getItems().isEmpty() && table("historial-tabla").getItems().isEmpty() && table("sim-eventos").getItems().isEmpty()));
        check("M12 sesión completa conserva intervalo y queda pausada",fx(() -> ((ComboBox<?>)node("config-intervalo")).getValue().equals(5.0) && !node("automatico-global").isVisible()));
        for(int i=0;i<5;i++)for(int view=0;view<6;view++)tab(view);
        check("M12 navegación repetida no crea eventos ni sesión",fx(() -> table("sim-eventos").getItems().isEmpty() && fifo().getItems().isEmpty()));
        tab(2);speed(.25);nextTick(true);check("M12 tras treinta navegaciones sólo un tick",fx(() -> table("sim-eventos").getItems().size()==1 && fifo().getItems().size()==1));
        for(int[] size:new int[][]{{900,620},{1120,720},{1366,768},{1920,1080}}) {
            fx(() -> { stage.setWidth(size[0]);stage.setHeight(size[1]);return null; });
            for(int view=0;view<6;view++) {
                final String[] routes={"registro","arreglo","simulacion","historial","turnos","configuracion"}; final int v=view;
                tab(view);capture("m12-size-"+size[0]+"-"+routes[view]);
                check("M12 navegación y ancho "+size[0]+" "+routes[view],fx(() -> {
                    ScrollPane scroll=(ScrollPane)node("contenido-scroll");
                    return node("vista-"+routes[v]).isVisible() && ((ToggleButton)node("nav-"+routes[v])).isSelected()
                            && globalVisible() && scroll.getContent().getBoundsInLocal().getWidth()<=scroll.getViewportBounds().getWidth()+1;
                }));
                check("M12 ilustraciones completas "+size[0]+" "+routes[view],fx(() -> {
                    for(String id:new String[]{"header-ilustracion","sidebar-ilustracion"}) {
                        var imagen=(javafx.scene.image.ImageView)node(id);
                        var marco=imagen.getParent();
                        if(!imagen.isPreserveRatio() || imagen.getViewport()!=null || imagen.getClip()!=null || marco.getClip()!=null) return false;
                        if(marco.isVisible()) {
                            var b=imagen.getBoundsInParent();
                            if(b.getMinX() < -1 || b.getMinY() < -1 || b.getMaxX()>((javafx.scene.layout.Region)marco).getWidth()+1 || b.getMaxY()>((javafx.scene.layout.Region)marco).getHeight()+1) return false;
                            if(id.startsWith("sidebar")) {
                                var lateral=(javafx.scene.layout.Region)marco.getParent();
                                var ib=imagen.localToScene(imagen.getBoundsInLocal());
                                var lb=lateral.localToScene(lateral.getLayoutBounds());
                                if(ib.getMinX()-lb.getMinX()<10 || lb.getMaxX()-ib.getMaxX()<10 || Math.abs((ib.getMinX()+ib.getMaxX())-(lb.getMinX()+lb.getMaxX()))>2) return false;
                            }
                        }
                    }
                    return true;
                }));
                if(view!=5) check("M12 encabezados compartidos sin reordenar "+size[0]+" "+routes[view],fx(() ->
                        node("vista-"+routes[v]).lookupAll(".table-view").stream().map(TableView.class::cast).allMatch(t ->
                                t.getColumns().stream().allMatch(obj -> {
                                    var c=(TableColumn<?,?>)obj;
                                    if(c.isSortable() || c.isReorderable() || !(c.getGraphic() instanceof javafx.scene.layout.HBox h))return false;
                                    return h.getChildren().size()==2 && h.getChildren().get(1) instanceof Label l && l.getText().equals(c.getText())
                                            && l.isWrapText() && h.getBoundsInLocal().getWidth()<=c.getWidth()+1;
                                }))));
                fx(() -> { ((ScrollPane)node("contenido-scroll")).setVvalue(1);return null; });
                capture("m12-size-"+size[0]+"-"+routes[view]+"-detalle");
            }
        }
        check("M12 textura permanente classpath cover sin repetición",fx(() -> {
            var fondo=((javafx.scene.layout.Region)node("sidebar-scroll")).getBackground();
            return !fondo.getFills().isEmpty() && fondo.getImages().size()==1
                    && !fondo.getImages().get(0).getImage().isError()
                    && fondo.getImages().get(0).getImage().getUrl().contains("branding/sidebar-texture.png")
                    && fondo.getImages().get(0).getSize().isCover()
                    && fondo.getImages().get(0).getRepeatX()==javafx.scene.layout.BackgroundRepeat.NO_REPEAT
                    && fondo.getImages().get(0).getRepeatY()==javafx.scene.layout.BackgroundRepeat.NO_REPEAT;
        }));
        tab(5);fx(() -> { stage.setAlwaysOnTop(true);stage.toFront();stage.requestFocus();node("nav-registro").requestFocus();return null; });
        capture("m12-navegacion-foco-y-seleccion");
        check("M12 foco punteado distinto de selección activa",fx(() -> {
            var foco=(ToggleButton)node("nav-registro");var activo=(ToggleButton)node("nav-configuracion");
            return foco.isFocused() && !foco.isSelected() && activo.isSelected()
                    && !foco.getBorder().getStrokes().get(0).getTopStyle().getDashArray().isEmpty()
                    && activo.getBorder().getStrokes().get(0).getTopStyle().getDashArray().isEmpty();
        }));
        prepararFocoSemilla();
        capture("m12-07-foco-semilla");
        check("M12 semilla con etiqueta asociada y foco",fx(() -> field("config-semilla-entrada").isFocused() && nodes().stream().anyMatch(n -> n instanceof Label l && l.getLabelFor()==field("config-semilla-entrada"))));
        boolean tabAlcanzado=teclaHastaFoco("config-reiniciar-semilla",false);
        capture("m12-08-teclado-tab");
        check("M12 Tab alcanza reiniciar semilla",tabAlcanzado && fx(() -> node("config-reiniciar-semilla").isFocused()));
        boolean inversoAlcanzado=teclaHastaFoco("config-semilla-entrada",true);
        capture("m12-09-teclado-shift-tab");check("M12 Shift Tab regresa a semilla",inversoAlcanzado && fx(() -> field("config-semilla-entrada").isFocused()));
        fx(() -> {stage.setAlwaysOnTop(false);return null;});
        fx(() -> { Platform.runLater(() -> { for(Window w:new ArrayList<>(Window.getWindows()))if(w.getScene()!=null && w.getScene().getRoot() instanceof DialogPane d) {
            check("M12 Acerca verificable sin etiqueta release",d.getContentText().contains("Java 21") && d.getContentText().contains("Val") && !d.getContentText().contains("backend-v1.0")
                    && d.getContentText().contains("Alejandro Marin; Christopher Phillips; Allison Valeria Sancho")); ((Button)d.lookupButton(ButtonType.OK)).fire();
        }}); ((Button)node("config-acerca")).fire();return null; });
        check("M12 24 imágenes productivas cargadas",fx(() -> nodes().stream().filter(javafx.scene.image.ImageView.class::isInstance).map(javafx.scene.image.ImageView.class::cast).allMatch(i -> i.isPreserveRatio() && !i.getImage().isError())));
        reset(true);configCapacity("20",true);tab(0);
        String largo="Transportista de prueba "+"X".repeat(16);
        fx(() -> {
            field("PLACA").setText("LONG-123456");field("TRANSPORTISTA").setText(largo);field("MERCANCIA").setText("M".repeat(40));
            field("HORA_LLEGADA").setText("23:59");field("MUELLE").setText("M-99");button("Registrar vehículo").fire();return null;
        });
        check("M12 textos largos válidos conservados",fx(() -> fifo().getItems().size()==1 && fifo().getColumns().get(2).getCellData(0).equals(largo)));
        fx(() -> { fifo().getSelectionModel().select(0);return null; });
        check("M12 detalle FIFO permite leer valores completos",fx(() -> label("tabla-fifo-detalle").getText().contains(largo) && label("tabla-fifo-detalle").getText().contains("M".repeat(40))));
        for(int i=0;i<45;i++) { tab(4);click("turnos-atender");register("QA-888"); }
        tab(3);fx(() -> { table("historial-tabla").getSelectionModel().select(0);return null; });
        check("M12 historial extenso conserva reingresos y detalle",fx(() -> table("historial-tabla").getItems().size()==45 && label("historial-tabla-detalle").getText().contains(largo)));
        fx(() -> { stage.setWidth(900);stage.setHeight(620);return null; });capture("m12-10-historial-extenso-900");
        fx(() -> { ((ScrollPane)node("contenido-scroll")).setVvalue(1);return null; });capture("m12-11-reporte-extenso-900");
        tab(2);fx(() -> { for(int i=0;i<201;i++)((Button)node("sim-salida")).fire();table("sim-eventos").getSelectionModel().select(199);return null; });
        capture("m12-12-bitacora-extensa-900");
        fx(() -> { ((ScrollPane)node("contenido-scroll")).setVvalue(1);return null; });capture("m12-13-bitacora-detalle-900");
        check("M12 bitácora extensa conserva límite y detalle textual",fx(() -> table("sim-eventos").getItems().size()==200 && label("sim-eventos-detalle").getText().contains("COLA_VACIA") && globalVisible()));
        configCapacity("20",true);tab(2);click("sim-demostracion");
        for(int i=0;i<15;i++)click("sim-llegada");
        for(int i=1;i<=5;i++)register("MAX-00"+i);
        tab(1);capture("m12-14-capacidad20-llena-900");
        check("M12 veinte ocupadas sin desbordamiento global",fx(() -> label("kpi-cantidad").getText().equals("20") && globalVisible()));
        speed(5);click("sim-iniciar");tab(5);capture("m12-15-automatico-global-900");
        check("M12 pausa global disponible en configuración pequeña",fx(() -> node("automatico-global-pausa").isVisible() && globalVisible()));
        click("automatico-global-pausa");
    }

    private static void click(String id) throws Exception { fx(() -> { ((Button)node(id)).fire(); return null; }); }
    private static TableView<?> table(String id) { return (TableView<?>)node(id); }
    private static String report() { return ((TextArea)node("reporte-texto")).getText(); }
    private static void seed(String value) throws Exception { fx(() -> { field("sim-semilla-entrada").setText(value); ((Button)node("sim-reiniciar-semilla")).fire(); return null; }); }
    @SuppressWarnings("unchecked") private static void speed(double seconds) throws Exception {
        fx(() -> { ((ComboBox<Double>)node("sim-intervalo")).setValue(seconds); return null; });
    }
    private static void waitFx(double seconds) throws Exception {
        CompletableFuture<Void> done=new CompletableFuture<>();
        fx(() -> { var timer=new javafx.animation.PauseTransition(javafx.util.Duration.seconds(seconds)); timer.setOnFinished(e -> done.complete(null)); timer.play(); return null; });
        done.get(6,TimeUnit.SECONDS);
    }
    private static void nextTick(boolean pause) throws Exception {
        CompletableFuture<Void> event=new CompletableFuture<>();
        fx(() -> {
            var list=table("sim-eventos").getItems();
            javafx.collections.ListChangeListener<Object> listener=new javafx.collections.ListChangeListener<>() {
                public void onChanged(Change<?> c) {
                    if(pause) ((Button)node("automatico-global-pausa")).fire();
                    Platform.runLater(() -> { list.removeListener(this); event.complete(null); });
                }
            };
            list.addListener(listener); ((Button)node("sim-iniciar")).fire(); return null;
        });
        event.get(8,TimeUnit.SECONDS);
    }
    private static void exportDestination(java.io.File file) throws Exception {
        fx(() -> {
            Object view=node("vista-historial"); var selector=view.getClass().getDeclaredField("seleccionarArchivo"); selector.setAccessible(true);
            selector.set(view,(java.util.function.Function<Window,java.io.File>)w -> file); return null;
        });
    }
    private static void m11() throws Exception {
        reset(true); tab(2);
        fx(() -> { stage.setWidth(1366); stage.setHeight(768); return null; });
        capture("m11-01-simulacion-inicial");
        check("M11 Turnos habilitada y Configuración disponible en M12",fx(() -> !node("nav-turnos").isDisabled() && !node("nav-configuracion").isDisabled()));
        click("sim-llegada");
        check("M11 llegada única, candidato real y KPI",fx(() -> table("sim-eventos").getItems().size()==1 && label("kpi-cantidad").getText().equals("1") && message().getText().contains("DF-001")));
        capture("m11-02-llegada"); click("sim-salida");
        check("M11 salida e historial actualizados",fx(() -> table("historial-tabla").getItems().size()==1 && label("kpi-atendidos").getText().equals("1")));
        capture("m11-03-salida"); click("sim-aleatorio");
        check("M11 aleatorio produce un evento observado",fx(() -> table("sim-eventos").getItems().size()==3));
        capture("m11-04-aleatorio");
        String before=fx(VerificarInterfaz::snapshot); seed("-9223372036854775808");
        check("M11 semilla long negativa conserva patio e historial",fx(() -> snapshot().equals(before) && label("sim-semilla-aplicada").getText().contains("-9223372036854775808")));
        capture("m11-05-semilla"); seed("9223372036854775808");
        check("M11 conversión local fuera de rango sin código inventado",fx(() -> message().getText().startsWith("Entrada no interpretable") && snapshot().equals(before)));
        reset(true); tab(2); click("sim-aleatorio");
        String first=fx(() -> label("sim-resultado").getText()); reset(true); tab(2); click("sim-aleatorio");
        check("M11 misma semilla, estado y secuencia reproducen evento",fx(() -> label("sim-resultado").getText().equals(first)));
        reset(true); tab(2); click("sim-demostracion"); click("sim-llegada");
        check("M11 candidato duplicado es rechazo y consume candidato",fx(() -> table("sim-eventos").getColumns().get(3).getCellData(0).equals("PLACA_DUPLICADA") && label("kpi-cantidad").getText().equals("8")));
        click("sim-llegada"); check("M11 candidato siguiente tras rechazo",fx(() -> message().getText().contains("DF-002")));
        reset(true); capacity("20",true); tab(2);
        for(int i=0;i<16;i++) click("sim-llegada");
        check("M11 quince candidatos y agotamiento contractual",fx(() -> table("sim-eventos").getItems().size()==16 && label("kpi-cantidad").getText().equals("15") && message().getText().contains("NO_ENCONTRADO")));
        capture("m11-06-dataset-agotado"); click("sim-salida");
        check("M11 salidas disponibles tras agotamiento",fx(() -> label("kpi-cantidad").getText().equals("14") && message().getText().contains("Completada")));
        speed(.25); nextTick(false);
        check("M11 pausa automática por dataset agotado",fx(() -> label("sim-estado").getText().contains("dataset agotado") && !node("automatico-global").isVisible()));
        reset(true); capacity("1",true); register("QA-777"); tab(2); nextTick(false);
        check("M11 pausa automática COLA_LLENA",fx(() -> label("sim-estado").getText().contains("COLA_LLENA") && label("kpi-cantidad").getText().equals("1")));
        reset(true); seed("4096"); tab(2); nextTick(false);
        check("M11 pausa automática COLA_VACIA",fx(() -> label("sim-estado").getText().contains("COLA_VACIA")));
        reset(true); tab(2); speed(5); click("sim-iniciar");
        check("M11 inicio sin paso inmediato y control global",fx(() -> table("sim-eventos").getItems().isEmpty() && node("automatico-global").isVisible() && node("sim-iniciar").isDisabled()));
        capture("m11-07-automatico-activo"); tab(4);
        check("M11 navegación mantiene ejecución sin pasos extra",fx(() -> node("automatico-global").isVisible() && table("sim-eventos").getItems().isEmpty()));
        speed(2); check("M11 cambio intervalo conserva estado sin evento",fx(() -> label("sim-estado").getText().contains("2.0") && table("sim-eventos").getItems().isEmpty()));
        click("automatico-global-pausa"); tab(2); capture("m11-08-pausa-velocidad");
        speed(.25); nextTick(true);
        check("M11 un evento por tick y reanudación explícita",fx(() -> table("sim-eventos").getItems().size()==1 && label("kpi-cantidad").getText().equals("1")));
        waitFx(.7);
        check("M11 ausencia de eventos mientras pausado",fx(() -> table("sim-eventos").getItems().size()==1));
        speed(5); click("sim-iniciar"); click("sim-iniciar"); click("sim-llegada");
        check("M11 inicio repetido no duplica reloj y manual pausa",fx(() -> !node("automatico-global").isVisible() && table("sim-eventos").getItems().size()==2));
        search("DF-001"); String saved=fx(VerificarInterfaz::snapshot); click("sim-iniciar"); reset(false);
        check("M11 diálogo pausa y cancelar preserva snapshot, semilla y búsqueda",fx(() -> !node("automatico-global").isVisible() && snapshot().equals(saved) && highlights()==1 && label("sim-semilla-aplicada").getText().contains("42")));
        tab(2); click("sim-llegada"); check("M11 cancelar conserva cursor",fx(() -> message().getText().contains("DF-003")));
        click("sim-iniciar"); capacity("3",false);
        check("M11 cambio capacidad cancelado pausa automático",fx(() -> !node("automatico-global").isVisible() && label("kpi-capacidad").getText().equals("8")));
        capacity("3",true); tab(2); click("sim-llegada");
        check("M11 reinicio patio conserva cursor y bitácora",fx(() -> message().getText().contains("DF-004") && table("sim-eventos").getItems().size()==4));
        reset(true); register("QA-701"); register("QA-702"); tab(4);
        String queue=fx(VerificarInterfaz::snapshot); click("turnos-consultar");
        check("M11 consulta Turnos sin mutación y datos completos",fx(() -> snapshot().equals(queue) && label("turnos-placa").getText().equals("QA-701") && label("turnos-datos").getText().contains("08:15")));
        capture("m11-09-turnos-frente"); click("turnos-atender");
        check("M11 atención FIFO libera índice cero y actualiza recientes",fx(() -> label("turnos-placa").getText().equals("QA-702") && table("turnos-recientes").getItems().size()==1 && table("historial-tabla").getColumns().get(6).getCellData(0).equals("0")));
        click("turnos-atender"); register("QA-701"); tab(4); click("turnos-atender");
        check("M11 reingreso y dos atenciones legítimas misma placa",fx(() -> table("historial-tabla").getItems().size()==3 && table("historial-tabla").getColumns().get(1).getCellData(0).equals("QA-701") && table("historial-tabla").getColumns().get(1).getCellData(2).equals("QA-701")));
        click("turnos-atender"); check("M11 atender vacío resultado contractual",fx(() -> message().getText().contains("COLA_VACIA") && label("turnos-placa").getText().equals("Patio vacío")));
        capture("m11-10-turnos-vacio"); click("turnos-historial");
        check("M11 acceso real al historial completo",fx(() -> node("vista-historial").isVisible()));
        check("M11 historial siete columnas cronológicas sin ordenación",fx(() -> table("historial-tabla").getColumns().size()==7 && table("historial-tabla").getColumns().stream().allMatch(c -> !c.isSortable() && !c.isReorderable())));
        capture("m11-11-historial"); click("reporte-copiar");
        check("M11 copia exacta al portapapeles real",fx(() -> javafx.scene.input.Clipboard.getSystemClipboard().getString().equals(report()) && !((TextArea)node("reporte-texto")).isEditable()));
        String exact=fx(VerificarInterfaz::report);
        Path target=output.resolve("reporte-exportado.txt"); Files.deleteIfExists(target); exportDestination(target.toFile()); click("reporte-exportar");
        check("M11 exportación UTF-8 exacta sin cabeceras añadidas",Arrays.equals(Files.readAllBytes(target),exact.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        capture("m11-12-exportacion"); exportDestination(null); click("reporte-exportar");
        check("M11 cancelar selector conserva reporte y archivo",fx(() -> report().equals(exact) && message().getText().contains("cancelada")) && Files.readString(target).equals(exact));
        exportDestination(output.resolve("directorio-inexistente/reporte.txt").toFile()); click("reporte-exportar");
        check("M11 error de escritura visible sin mutación",fx(() -> report().equals(exact) && message().getText().startsWith("Error de presentación")));
        exportDestination(target.toFile());
        fx(() -> { Platform.runLater(() -> { for(Window w:new ArrayList<>(Window.getWindows())) if(w.getScene()!=null && w.getScene().getRoot() instanceof DialogPane d) ((Button)d.lookupButton(ButtonType.CANCEL)).fire(); }); ((Button)node("reporte-exportar")).fire(); return null; });
        check("M11 sobrescritura requiere confirmación y cancelar conserva archivo",Files.readString(target).equals(exact));
        for(int[] size:new int[][]{{900,620},{1120,720},{1366,768},{1920,1080}}) {
            fx(() -> { stage.setWidth(size[0]);stage.setHeight(size[1]);return null; });
            for(int view:new int[]{2,4,3}) {
                tab(view); capture("m11-size-"+size[0]+"-vista-"+view);
                check("M11 estado global y ancho accesibles "+size[0]+" vista "+view,fx(() -> {
                    ScrollPane scroll=(ScrollPane)node("contenido-scroll"); return globalVisible() && scroll.getContent().getBoundsInLocal().getWidth()<=scroll.getViewportBounds().getWidth()+1;
                }));
                fx(() -> { ((ScrollPane)node("contenido-scroll")).setVvalue(1); return null; });
                capture("m11-size-"+size[0]+"-vista-"+view+"-detalle");
                check("M11 desplazamiento conserva acciones y estado "+size[0]+" vista "+view,fx(() -> globalVisible() && ((ScrollPane)node("contenido-scroll")).getVvalue()==1));
            }
        }
        tab(2); click("sim-pausar");
        fx(() -> { ((Button)node("sim-iniciar")).requestFocus(); return null; });
        capture("m11-foco");
        check("M11 foco visible en control automático",fx(() -> node("sim-iniciar").isFocused() && ((Button)node("sim-iniciar")).getBorder()!=null));
        reset(true); tab(3); capture("m11-13-historial-vacio");
        check("M11 reinicio completo limpia historial, bitácora y restaura semilla",fx(() -> table("historial-tabla").getItems().isEmpty() && table("sim-eventos").getItems().isEmpty() && label("sim-semilla-aplicada").getText().contains("42")));
        tab(2); fx(() -> { for(int i=0;i<201;i++) ((Button)node("sim-salida")).fire(); return null; });
        check("M11 bitácora acotada con intentos explícitos",fx(() -> table("sim-eventos").getItems().size()==200 && label("sim-intentos").getText().startsWith("201") && table("sim-eventos").getColumns().get(0).getCellData(0).equals("2")));
        speed(5); click("sim-iniciar");
        check("M11 cierre detiene Timeline activo",fx(() -> { Label state=label("sim-estado"); stage.close(); return state.getText().contains("aplicación cerrada"); }));
    }
    private static Path output;
    private static int passed, failed;
    private static final List<String> results = new ArrayList<>();

    private static <T> T fx(Callable<T> action) throws Exception {
        CompletableFuture<T> result = new CompletableFuture<>();
        Platform.runLater(() -> {
            try { result.complete(action.call()); }
            catch (Throwable error) { result.completeExceptionally(error); }
        });
        return result.get(20, TimeUnit.SECONDS);
    }

    private static List<Node> nodes() {
        List<Node> result = new ArrayList<>();
        visit(stage.getScene().getRoot(), result, Collections.newSetFromMap(new IdentityHashMap<>()));
        return result;
    }

    private static void visit(Node node, List<Node> result, Set<Node> seen) {
        if (node == null || !seen.add(node)) return;
        result.add(node);
        if (node instanceof ScrollPane scroll) visit(scroll.getContent(), result, seen);
        if (node instanceof TabPane tabs) for (Tab tab : tabs.getTabs()) visit(tab.getContent(), result, seen);
        if (node instanceof Parent parent) for (Node child : parent.getChildrenUnmodifiable()) visit(child, result, seen);
    }

    private static Button button(String text) {
        return nodes().stream().filter(n -> n instanceof Button b && b.getText().contains(text))
                .map(Button.class::cast).findFirst().orElseThrow();
    }

    private static Label message() {
        return (Label) nodes().stream().filter(n -> "resultado".equals(n.getId())).findFirst().orElseThrow();
    }

    private static TextField field(String id) {
        return (TextField) nodes().stream().filter(n -> id.equals(n.getId())).findFirst().orElseThrow();
    }

    private static void tab(int index) throws Exception {
        String[] rutas = {"registro", "arreglo", "simulacion", "historial", "turnos", "configuracion"};
        fx(() -> {
            ((ToggleButton)nodes().stream().filter(n -> ("nav-" + rutas[index]).equals(n.getId())).findFirst().orElseThrow()).fire();
            return null;
        });
    }

    private static Label label(String id) {
        return (Label)nodes().stream().filter(n -> id.equals(n.getId())).findFirst().orElseThrow();
    }

    private static TableView<?> fifo() {
        return (TableView<?>)nodes().stream().filter(n -> "tabla-fifo".equals(n.getId())).findFirst().orElseThrow();
    }

    private static String inputs() {
        return String.join("|", field("PLACA").getText(), field("TRANSPORTISTA").getText(),
                field("MERCANCIA").getText(), field("HORA_LLEGADA").getText(), field("MUELLE").getText());
    }
    private static void press(String text) throws Exception {
        fx(() -> { button(text).fire(); return null; });
    }

    private static void register(String plate) throws Exception {
        tab(0);
        fx(() -> {
            field("PLACA").setText(plate);
            field("TRANSPORTISTA").setText("Carga Prueba");
            field("MERCANCIA").setText("Granos");
            field("HORA_LLEGADA").setText("08:15");
            field("MUELLE").setText("M-01");
            button("Registrar vehículo").fire(); return null;
        });
    }

    private static void search(String plate) throws Exception {
        tab(1);
        fx(() -> {
            TextField search = nodes().stream().filter(n -> n instanceof TextField t
                    && "Buscar por placa".equals(t.getPromptText())).map(TextField.class::cast).findFirst().orElseThrow();
            search.setText(plate); button("Buscar").fire(); return null;
        });
    }

    private static String searchText() {
        return nodes().stream().filter(n -> n instanceof Label && n.getStyleClass().contains("inline-status"))
                .map(n -> ((Label)n).getText()).findFirst().orElseThrow();
    }

    private static long highlights() {
        return nodes().stream().filter(n -> n.getStyleClass().contains("physical-cell-highlight")).count();
    }

    private static String snapshot() {
        StringBuilder value = new StringBuilder();
        for (Node n : nodes()) {
            if (n instanceof Label label && (n.getStyleClass().contains("stat-value")
                    || n.getStyleClass().contains("cell-value") || n.getStyleClass().contains("cell-flags")))
                value.append(label.getText()).append('|');
            if (n instanceof TextArea area) value.append(area.getText());
        }
        return value.toString();
    }

    private static void check(String name, boolean condition) {
        if (condition) passed++; else failed++;
        String line = (condition ? "PASS " : "FAIL ") + name;
        results.add(line); System.out.println(line);
    }

    private static void cleared(String operation) throws Exception {
        check(operation + ": búsqueda invalidada", fx(() -> highlights() == 0 && searchText().isEmpty()));
    }

    private static boolean globalVisible() {
        Label label = message();
        for (Node n = label; n != null; n = n.getParent()) {
            if (!n.isVisible() || n instanceof ScrollPane || n instanceof TabPane) return false;
        }
        Bounds bounds = label.localToScene(label.getBoundsInLocal());
        return bounds.getMinY() >= 0 && bounds.getMaxY() <= stage.getScene().getHeight()
                && bounds.getMinX() >= 0 && bounds.getMaxX() <= stage.getScene().getWidth();
    }

    private static void capture(String name) throws Exception {
        Thread.sleep(180); // Dejar completar layout/pulso antes de comprobar límites o capturar.
        fx(() -> {
            stage.getScene().getRoot().applyCss(); stage.getScene().getRoot().layout();
            WritableImage image = stage.getScene().snapshot(null);
            BufferedImage png = new BufferedImage((int)image.getWidth(), (int)image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for (int y=0; y<png.getHeight(); y++) for (int x=0; x<png.getWidth(); x++)
                png.setRGB(x,y,image.getPixelReader().getArgb(x,y));
            ImageIO.write(png,"png",output.resolve(name+".png").toFile()); return null;
        });
    }

    private static void reset(boolean confirm) throws Exception {
        tab(3);
        fx(() -> {
            Platform.runLater(() -> {
                for (Window window : new ArrayList<>(Window.getWindows())) {
                    if (window.getScene() != null && window.getScene().getRoot() instanceof DialogPane dialog) {
                        ((Button)dialog.lookupButton(confirm ? ButtonType.OK : ButtonType.CANCEL)).fire();
                        break;
                    }
                }
            });
            button("Reiniciar sesión").fire(); return null;
        });
    }

    private static Node node(String id) {
        return nodes().stream().filter(n -> id.equals(n.getId())).findFirst().orElseThrow();
    }

    private static void capacity(String value, boolean confirm) throws Exception {
        tab(1);
        fx(() -> {
            field("capacidad-entrada").setText(value);
            Platform.runLater(() -> {
                for (Window window : new ArrayList<>(Window.getWindows())) {
                    if (window.getScene()!=null && window.getScene().getRoot() instanceof DialogPane dialog) {
                        if (value.equals("3") && confirm) {
                            dialog.applyCss(); dialog.layout();
                            WritableImage image=window.getScene().snapshot(null);
                            BufferedImage png=new BufferedImage((int)image.getWidth(),(int)image.getHeight(),BufferedImage.TYPE_INT_ARGB);
                            for(int y=0;y<png.getHeight();y++) for(int x=0;x<png.getWidth();x++) png.setRGB(x,y,image.getPixelReader().getArgb(x,y));
                            try { ImageIO.write(png,"png",output.resolve("m10-confirmacion-capacidad.png").toFile()); }
                            catch(java.io.IOException e) { throw new RuntimeException(e); }
                        }
                        ((Button)dialog.lookupButton(confirm?ButtonType.OK:ButtonType.CANCEL)).fire();
                        break;
                    }
                }
            });
            ((Button)node("aplicar-capacidad")).fire(); return null;
        });
    }

    private static String physical(int index) {
        return ((Label)node("fisica-"+index).lookup(".cell-value")).getText();
    }

    private static String circularFifo() {
        TableView<?> table=(TableView<?>)node("tabla-fifo-circular");
        StringJoiner join=new StringJoiner(",");
        for(int i=0;i<table.getItems().size();i++) join.add(table.getColumns().get(1).getCellData(i).toString());
        return join.toString();
    }

    private static void circleCapture(String name) throws Exception {
        tab(1);
        fx(() -> {
            ScrollPane scroll=(ScrollPane)node("contenido-scroll");
            stage.getScene().getRoot().applyCss(); stage.getScene().getRoot().layout();
            Bounds b=node("circulo").localToScene(node("circulo").getBoundsInLocal());
            Bounds content=scroll.getContent().localToScene(scroll.getContent().getBoundsInLocal());
            double range=scroll.getContent().getBoundsInLocal().getHeight()-scroll.getViewportBounds().getHeight();
            stage.getScene().getRoot().requestFocus();
            scroll.setVvalue(Math.max(0,(b.getMinY()-content.getMinY()-35)/range));
            return null;
        });
        capture(name);
    }

    private static void attend() throws Exception {
        tab(1); fx(() -> { ((Button)node("circular-atender")).fire(); return null; });
    }

    private static void m10() throws Exception {
        fx(() -> { stage.setWidth(1448); stage.setHeight(1086); return null; });
        capacity("8",true); circleCapture("m10-vacio-capacidad8");
        check("M10 ocho posiciones vacías y sin último",fx(() -> node("circulo").lookupAll(".circle-cell").size()==8
                && label("circular-indices").getText().contains("ÚLTIMO —") && node("circular-0").getAccessibleText().contains("FRENTE FIN")));
        capacity("3",true);
        register("QA-001"); register("QA-002"); register("QA-003");
        String before=fx(VerificarInterfaz::snapshot);
        register("QA-004");
        check("CP-01 cuarto rechazado sin mutación",fx(() -> message().getText().contains("COLA_LLENA") && snapshot().equals(before) && circularFifo().equals("QA-001,QA-002,QA-003")));
        circleCapture("m10-cp01-llena");
        var posicionB=fx(() -> node("circular-1").getBoundsInParent());
        attend();
        check("CP-02 extracción libera sólo índice cero",fx(() -> physical(0).equals("LIBRE") && physical(1).equals("QA-002") && physical(2).equals("QA-003")));
        register("QA-004"); circleCapture("m10-cp02-reutilizacion");
        check("CP-02 reutiliza físico cero y FIFO B C D",fx(() -> physical(0).equals("QA-004") && circularFifo().equals("QA-002,QA-003,QA-004")
                && label("circular-indices").getText().contains("FRENTE 1  ·  FIN 1  ·  ÚLTIMO 0")));
        check("CP-02 posiciones gráficas estables",fx(() -> node("circular-1").getBoundsInParent().equals(posicionB)));
        fx(() -> { ((ScrollPane)node("contenido-scroll")).setVvalue(1); return null; });
        capture("m10-cp02-fifo");
        search("qa-004"); circleCapture("m10-busqueda-exitosa");
        check("M10 búsqueda placa índice lógica y turno",fx(() -> searchText().contains("QA-004") && searchText().contains("físico 0") && searchText().contains("lógica 2") && searchText().contains("turno 3")
                && node("circular-0").getStyleClass().contains("circle-found")));
        fx(() -> { ((Button)node("circular-2")).fire(); node("circular-2").requestFocus(); return null; });
        capture("m10-seleccion-busqueda-frente");
        check("M10 selección foco frente y búsqueda distintos",fx(() -> node("circular-2").isFocused()
                && node("circular-2").getPseudoClassStates().contains(javafx.css.PseudoClass.getPseudoClass("selected"))
                && node("circular-0").getStyleClass().contains("circle-found") && node("circular-1").getStyleClass().contains("circle-front")
                && label("circular-detalle").getText().contains("QA-003")));
        String searched=fx(VerificarInterfaz::snapshot);
        fx(() -> { ((Button)node("circular-consultar")).fire(); return null; });
        check("M10 consulta circular no muta ni borra búsqueda",fx(() -> snapshot().equals(searched) && highlights()==1 && label("circular-consulta").getText().contains("QA-002")));
        register("QA-004");
        check("M10 duplicado preserva búsqueda circular",fx(() -> message().getText().contains("PLACA_DUPLICADA") && node("circular-0").getStyleClass().contains("circle-found")));
        search("ZZ-999"); circleCapture("m10-busqueda-inexistente");
        check("M10 ausencia limpia ambas vistas",fx(() -> highlights()==0 && node("circulo").lookupAll(".circle-found").isEmpty() && searchText().contains("NO_ENCONTRADO")));
        search("QA-004");
        for(String plate:new String[]{"QA-002","QA-003","QA-004"}) {
            fx(() -> { ((Button)node("circular-consultar")).fire(); return null; });
            check("CP-03 próximo exacto " + plate,fx(() -> label("circular-consulta").getText().startsWith("Próximo: "+plate)));
            attend();
            if (plate.equals("QA-002")) check("M10 atención invalida búsqueda circular",fx(() -> highlights()==0 && node("circulo").lookupAll(".circle-found").isEmpty() && searchText().isEmpty()));
        }
        circleCapture("m10-cp03-vacia");
        tab(3); capture("m10-cp03-historial"); tab(1);
        check("CP-03 todas libres e historial cuatro atenciones",fx(() -> physical(0).equals("LIBRE") && physical(1).equals("LIBRE") && physical(2).equals("LIBRE") && label("kpi-atendidos").getText().equals("4")));
        String history=fx(VerificarInterfaz::snapshot);
        capacity("8",false);
        check("M10 cancelar capacidad conserva historial no vacío",fx(() -> snapshot().equals(history) && label("kpi-atendidos").getText().equals("4")));
        for(int round=0;round<5;round++) {
            String[] plates=new String[3];
            for(int j=0;j<3;j++) { plates[j]=String.format("QC-%03d",round*3+j); register(plates[j]); }
            final String expected=String.join(",",plates);
            check("CP-04 FIFO vuelta "+round,fx(() -> circularFifo().equals(expected)));
            for(int j=0;j<3;j++) attend();
            check("CP-04 sin desbordamiento vuelta "+round,fx(() -> label("circular-indices").getText().contains("FRENTE 1  ·  FIN 1  ·  ÚLTIMO —") && circularFifo().isEmpty()));
        }
        circleCapture("m10-cp04-cinco-vueltas");
        capacity("1",true); register("UN-001"); circleCapture("m10-capacidad1-coincidencia");
        check("M10 cambio confirmado limpia historial",fx(() -> label("kpi-atendidos").getText().equals("0")));
        check("M10 capacidad uno tres banderas simultáneas",fx(() -> node("circulo").lookupAll(".circle-cell").size()==1 && node("circular-0").getAccessibleText().contains("FRENTE FIN ÚLTIMO")));
        check("M10 tres banderas visibles sin elipsis",fx(() -> node("circular-0").lookup(".circle-flags").lookup(".text") instanceof javafx.scene.text.Text text && text.getText().contains("ÚLTIMO")));
        attend(); attend();
        check("M10 vacío contractual y dos banderas",fx(() -> message().getText().contains("COLA_VACIA") && node("circular-0").getAccessibleText().contains("FRENTE FIN") && !node("circular-0").getAccessibleText().contains("ÚLTIMO")));
        capacity("20",true);
        for(int i=0;i<20;i++) register(String.format("VE-%03d",i));
        circleCapture("m10-capacidad20");
        check("M10 veinte posiciones reales con vehículos",fx(() -> node("circulo").lookupAll(".circle-cell").size()==20 && node("circulo").lookupAll(".circle-occupied").size()==20 && label("kpi-capacidad").getText().equals("20")));
        for(int[] size:new int[][]{{900,620},{1120,720},{1366,768},{1920,1080}}) {
            fx(() -> { stage.setWidth(size[0]); stage.setHeight(size[1]); return null; });
            circleCapture("m10-cap20-ventana-"+size[0]);
            check("M10 marcadores sin solapamiento "+size[0],fx(() -> {
                var cells=node("circulo").lookupAll(".circle-cell").stream().toList();
                for(int i=0;i<cells.size();i++) for(int j=i+1;j<cells.size();j++) if(cells.get(i).getBoundsInParent().intersects(cells.get(j).getBoundsInParent())) return false;
                return cells.stream().allMatch(n -> n.getBoundsInParent().getMinX()>=0 && n.getBoundsInParent().getMaxX()<=node("circulo").getBoundsInLocal().getWidth());
            }));
            check("M10 estado global visible "+size[0],fx(VerificarInterfaz::globalVisible));
        }
        search("VE-005");
        String full=fx(VerificarInterfaz::snapshot);
        capacity("3",false);
        check("M10 cancelar preserva estado historial y búsqueda",fx(() -> snapshot().equals(full) && highlights()==1 && label("kpi-capacidad").getText().equals("20")));
        capacity("0",true);
        check("M10 capacidad inválida contractual sin mutación",fx(() -> message().getText().contains("CAPACIDAD_INVALIDA") && snapshot().equals(full) && highlights()==1));
        capacity("21",true);
        check("M10 máximo contractual rechazado sin mutación",fx(() -> message().getText().contains("CAPACIDAD_INVALIDA") && snapshot().equals(full) && highlights()==1));
        fx(() -> { field("capacidad-entrada").setText("abc"); ((Button)node("aplicar-capacidad")).fire(); return null; });
        check("M10 entrada no entera accesible sin operación destructiva",fx(() -> message().getText().contains("Entrada no interpretable") && message().getAccessibleText().equals(message().getText()) && snapshot().equals(full)));
        reset(true); tab(2); press("Paso de llegada");
        capacity("3",true); tab(2); press("Paso de llegada");
        check("M10 reinicio patio conserva cursor del simulador",fx(() -> message().getText().contains("DF-002") && label("kpi-cantidad").getText().equals("1") && label("kpi-capacidad").getText().equals("3")));
        capacity("8",false); tab(2); press("Paso de llegada");
        check("M10 cancelación conserva cursor",fx(() -> message().getText().contains("DF-003") && label("kpi-capacidad").getText().equals("3")));
        tab(0);
        check("M10 registro comparte FIFO y capacidad con simulación",fx(() -> fifo().getItems().size()==2 && circularFifo().equals("DF-002,DF-003")));
        reset(true);
        String[] secuencia=new String[4];
        for(int i=0;i<4;i++) { tab(2); press("Paso aleatorio"); secuencia[i]=fx(() -> message().getText().split(" · ")[1]+message().getText().split(" · ")[2]); }
        reset(true); tab(2); press("Paso aleatorio"); press("Paso aleatorio"); capacity("3",true);
        for(int i=2;i<4;i++) {
            tab(2); press("Paso aleatorio"); final String esperado=secuencia[i];
            check("M10 reinicio patio preserva secuencia aleatoria paso "+i,fx(() -> (message().getText().split(" · ")[1]+message().getText().split(" · ")[2]).equals(esperado)));
        }
        capacity("8",true); tab(2); press("Cargar demostración");
        fx(() -> { stage.setWidth(1448); stage.setHeight(1086); return null; });
        circleCapture("m10-capacidad8-premium");
        tab(1); fx(() -> { stage.getScene().getRoot().requestFocus(); return null; }); capture("m10-pantalla-completa");
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("Indique directorio externo de evidencias");
        output = Path.of(args[0]); Files.createDirectories(output);
        CountDownLatch started = new CountDownLatch(1);
        Platform.startup(() -> { Platform.setImplicitExit(false); started.countDown(); });
        started.await();
        try {
            var application = fx(() -> { stage = new Stage(); var instance=new DockFlowApplication(); instance.start(stage); return instance; });
            application.ready().get(20, TimeUnit.SECONDS);
            boolean ventanaActiva = esperarFoco(stage.focusedProperty(), () -> {
                stage.setAlwaysOnTop(true); stage.toFront(); stage.requestFocus();
            });
            fx(() -> { stage.getScene().getRoot().requestFocus(); return null; });
            results.add("INFO M16 foco nativo inicial=" + ventanaActiva);
            capture("01-inicio");
            check("inicio sin desplazamiento accidental", fx(() -> ((ScrollPane)nodes().stream()
                    .filter(n -> n.getStyleClass().contains("content-scroll")).findFirst().orElseThrow()).getVvalue() == 0));
            register("QA-001");
            search("qa-001");
            check("búsqueda normalizada con índice y turno", fx(() -> highlights()==1 && searchText().contains("físico 0") && searchText().contains("turno 1")));
            capture("02-busqueda");
            press("Atender siguiente");
            cleared("atención exitosa");
            capture("03-atendido-sin-resaltado");
            // Dar una vuelta completa al arreglo mediante los controles, sin acceso al motor.
            for (int i=2;i<=8;i++) { register("QA-00"+i); tab(1); press("Atender siguiente"); }
            register("QA-009");
            check("índice cero reutilizado sin resaltado heredado",fx(() -> highlights()==0 && nodes().stream()
                    .filter(n -> n.getStyleClass().contains("cell-value")).map(n -> ((Label)n).getText()).findFirst().orElseThrow().equals("QA-009")));
            search("QA-009");
            check("nueva búsqueda en posición reutilizada",fx(() -> highlights()==1 && searchText().contains("físico 0")));
            String before = fx(VerificarInterfaz::snapshot);
            String found = fx(VerificarInterfaz::searchText);
            register("QA-009");
            check("duplicado conserva entrada, patio y búsqueda",fx(() -> message().getText().contains("PLACA_DUPLICADA")
                    && field("PLACA").getText().equals("QA-009") && highlights()==1 && searchText().equals(found) && snapshot().equals(before)));
            capture("04-duplicado-conserva-busqueda");
            register("QA-010"); cleared("registro exitoso");
            search("QA-009"); tab(2); press("Cargar demostración"); cleared("carga con cambios");
            capture("05-carga-global");
            search("QA-009");
            String full = fx(VerificarInterfaz::snapshot);
            register("QA-099");
            check("cola llena conserva patio y resaltado",fx(() -> message().getText().contains("COLA_LLENA") && highlights()==1 && snapshot().equals(full)));
            tab(2); press("Cargar demostración");
            check("carga rechazada conserva resaltado",fx(() -> message().getText().contains("COLA_LLENA") && highlights()==1 && snapshot().equals(full)));
            press("Paso de llegada");
            check("candidato consumido y duplicado no invalidan búsqueda",fx(() -> message().getText().contains("PLACA_DUPLICADA") && highlights()==1 && snapshot().equals(full)));
            press("Paso de salida"); cleared("salida simulada exitosa");
            search("QA-010");
            String unchanged = fx(VerificarInterfaz::snapshot);
            reset(false);
            check("cancelación conserva patio y búsqueda",fx(() -> highlights()==1 && snapshot().equals(unchanged)));
            reset(true); cleared("reinicio confirmado");
            tab(1); press("Atender siguiente");
            check("cola vacía visible desde Arreglo",fx(() -> message().getText().contains("COLA_VACIA") && globalVisible()));
            capture("06-cola-vacia-global");
            tab(2); press("Paso de llegada");
            search("DF-001"); tab(2); press("Paso de llegada"); cleared("llegada simulada exitosa");
            search("DF-001"); search("ZZ-999");
            check("ausencia no conserva resaltado",fx(() -> highlights()==0 && searchText().contains("NO_ENCONTRADO")));
            tab(0);
            fx(() -> { field("PLACA").setText(""); field("TRANSPORTISTA").setText(""); field("MERCANCIA").setText("");
                field("HORA_LLEGADA").setText(""); field("MUELLE").setText(""); button("Registrar vehículo").fire(); return null; });
            check("cinco errores locales conservados",fx(() -> nodes().stream().filter(n -> n instanceof Label l
                    && n.getStyleClass().contains("field-error") && !l.getText().isEmpty()).count()==5));
            capture("07-validacion");
            for (int[] size : new int[][]{{900,620},{1120,720},{1366,768},{1920,1080}}) {
                fx(() -> { stage.setWidth(size[0]); stage.setHeight(size[1]); return null; });
                for (int index=0;index<4;index++) {
                    tab(index); capture("size-"+size[0]+"-tab-"+index);
                    check("estado global visible "+size[0]+"x"+size[1]+" vista "+index,fx(VerificarInterfaz::globalVisible));
                }
            }
            esperarFoco(stage.focusedProperty(), () -> { stage.toFront(); stage.requestFocus(); });
            tab(0); fx(() -> { button("Registrar vehículo").requestFocus(); return null; });
            capture("08-foco");
            check("botón con borde de foco explícito",fx(() -> button("Registrar vehículo").isFocused()
                    && button("Registrar vehículo").getBorder()!=null && !button("Registrar vehículo").getBorder().getStrokes().isEmpty()));
            // M09 añade cobertura sin retirar ninguna de las 35 condiciones de HF01.
            check("M09 navegación única sin pestañas", fx(() -> nodes().stream().noneMatch(TabPane.class::isInstance)));
            check("M09 rutas completas sin disponibilidades futuras en M12", fx(() -> nodes().stream()
                    .filter(n -> "nav-configuracion".equals(n.getId()))
                    .allMatch(n -> !n.isDisabled() && !((ToggleButton)n).getText().contains("Disponible en"))));
            String persisted = fx(VerificarInterfaz::snapshot);
            fx(() -> { field("PLACA").setText("BORRADOR"); field("TRANSPORTISTA").setText("  Transportista sin enviar  "); return null; });
            String rawInputs = fx(VerificarInterfaz::inputs);
            for (int index : new int[]{1,2,3,0}) {
                tab(index);
                check("M09 navegación conserva snapshot vista " + index, fx(() -> snapshot().equals(persisted)));
            }
            check("M09 formulario rechazado y errores persisten al navegar", fx(() -> inputs().equals(rawInputs)
                    && nodes().stream().filter(n -> n instanceof Label l && n.getStyleClass().contains("field-error") && !l.getText().isEmpty()).count()==5));
            check("M09 FIFO sin ordenación ni reordenación", fx(() -> fifo().getColumns().stream().allMatch(c -> !c.isSortable() && !c.isReorderable())));
            check("M09 filas FIFO y turnos del snapshot", fx(() -> fifo().getItems().size()==2
                    && fifo().getColumns().get(0).getCellData(0).equals("1") && fifo().getColumns().get(0).getCellData(1).equals("2")
                    && fifo().getColumns().get(1).getCellData(0).equals("DF-001") && fifo().getColumns().get(1).getCellData(1).equals("DF-002")));
            search("DF-001"); tab(0); press("Consultar frente");
            check("M09 consultar frente conserva patio y búsqueda", fx(() -> snapshot().equals(persisted) && highlights()==1
                    && label("consulta-frente").getText().contains("DF-001") && message().getText().contains("OK")));
            capture("m09-06-consulta-frente");
            esperarFoco(stage.focusedProperty(), () -> { stage.toFront(); stage.requestFocus(); });
            register("QA-090");
            check("M09 cuatro KPI simultáneos", fx(() -> label("kpi-cantidad").getText().equals("3") && label("kpi-libres").getText().equals("5")
                    && label("kpi-atendidos").getText().equals("0") && label("kpi-capacidad").getText().equals("8")));
            check("M09 éxito limpia entrada, errores y consulta y enfoca placa", fx(() -> inputs().equals("||||") && field("PLACA").isFocused()
                    && label("consulta-frente").getText().isEmpty() && nodes().stream().filter(n -> n instanceof Label && n.getStyleClass().contains("field-error"))
                    .allMatch(n -> ((Label)n).getText().isEmpty())));
            check("M09 todas las imágenes cargadas y proporcionadas", fx(() -> nodes().stream().filter(javafx.scene.image.ImageView.class::isInstance)
                    .map(javafx.scene.image.ImageView.class::cast).allMatch(i -> i.isPreserveRatio() && i.getImage()!=null && !i.getImage().isError() && i.getImage().getWidth()>0)));
            check("M09 caché comparte imagen del almacén", fx(() -> {
                var images=nodes().stream().filter(javafx.scene.image.ImageView.class::isInstance).map(javafx.scene.image.ImageView.class::cast)
                    .filter(i -> i.getImage().getUrl().contains("sidebar-warehouse-truck")).map(javafx.scene.image.ImageView::getImage).toList();
                return images.size()==2 && images.get(0)==images.get(1);
            }));
            fx(() -> { stage.setWidth(1366); stage.setHeight(768); return null; });
            tab(0); capture("m09-02-registro-con-vehiculos");
            check("VP01 estado operativo y ocupación real tres de ocho", fx(() -> label("resumen-estado").getText().equals("Patio operativo")
                    && ((ProgressBar)nodes().stream().filter(n -> "resumen-ocupacion".equals(n.getId())).findFirst().orElseThrow()).getProgress()==3.0/8));
            check("VP01 primera fila útil visible sin desplazar a 1366", fx(() -> {
                Node fila=fifo().lookupAll(".table-row-cell").stream().filter(n -> n instanceof TableRow<?> r && r.getIndex()==0).findFirst().orElseThrow();
                return fila.localToScene(fila.getBoundsInLocal()).getMaxY() < message().localToScene(message().getBoundsInLocal()).getMinY()-10;
            }));
            check("VP01 frente distinguido de selección", fx(() -> {
                fifo().getSelectionModel().select(1);
                var filas=fifo().lookupAll(".table-row-cell").stream().filter(TableRow.class::isInstance).map(TableRow.class::cast).toList();
                return filas.stream().anyMatch(r -> r.getIndex()==0 && r.getPseudoClassStates().contains(javafx.css.PseudoClass.getPseudoClass("front")) && !r.isSelected())
                    && filas.stream().anyMatch(r -> r.getIndex()==1 && r.isSelected() && !r.getPseudoClassStates().contains(javafx.css.PseudoClass.getPseudoClass("front")));
            }));
            fx(() -> { ((ScrollPane)nodes().stream().filter(n -> "contenido-scroll".equals(n.getId())).findFirst().orElseThrow()).setVvalue(1); return null; });
            capture("vp01-frente-y-seleccion");
            tab(0);
            fx(() -> { fifo().getSelectionModel().clearSelection(); return null; });
            esperarFoco(stage.focusedProperty(), () -> { stage.toFront(); stage.requestFocus(); });
            register("QA-090"); capture("m09-04-placa-duplicada");
            reset(true); tab(0); press("Consultar frente");
            check("M09 consulta vacía contractual", fx(() -> message().getText().contains("COLA_VACIA") && label("consulta-frente").getText().contains("COLA_VACIA")));
            check("M09 resumen vacío y último menos uno", fx(() -> label("resumen-estado").getText().equals("Patio vacío")
                    && label("resumen-ultimo").getText().contains("−1") && fifo().getItems().isEmpty()));
            check("M09 placeholder FIFO claro", fx(() -> ((Label)fifo().getPlaceholder()).getText().contains("No hay vehículos en espera")));
            capture("m09-01-registro-inicial");
            check("VP01 barra vacía", fx(() -> ((ProgressBar)nodes().stream().filter(n -> "resumen-ocupacion".equals(n.getId())).findFirst().orElseThrow()).getProgress()==0));
            tab(2); press("Cargar demostración"); tab(0);
            check("M09 resumen lleno frente igual fin sin confusión", fx(() -> label("resumen-estado").getText().equals("Patio lleno")
                    && label("resumen-frente").getText().equals(label("resumen-fin").getText()) && label("kpi-cantidad").getText().equals("8")));
            register("QA-099"); capture("m09-05-cola-llena");
            check("VP01 barra llena", fx(() -> ((ProgressBar)nodes().stream().filter(n -> "resumen-ocupacion".equals(n.getId())).findFirst().orElseThrow()).getProgress()==1));
            search("DF-001");
            fx(() -> { stage.setWidth(1366); stage.setHeight(768); return null; });
            capture("m09-07-sidebar-navegacion");
            tab(0); press("Consultar frente"); capture("m09-08-estado-global");
            fx(() -> { field("PLACA").clear(); field("TRANSPORTISTA").clear(); field("MERCANCIA").clear(); field("HORA_LLEGADA").clear();
                field("MUELLE").clear(); button("Registrar vehículo").fire(); return null; });
            capture("m09-03-formulario-errores");
            for (int[] size : new int[][]{{900,620},{1120,720},{1366,768},{1920,1080}}) {
                fx(() -> { stage.setWidth(size[0]); stage.setHeight(size[1]); return null; });
                tab(0); capture("m09-ventana-"+size[0]);
                check("M09 rutas completadas legibles " + size[0], fx(() -> nodes().stream()
                    .filter(n -> "nav-configuracion".equals(n.getId()))
                    .allMatch(n -> n.lookup(".text") instanceof javafx.scene.text.Text t && t.getText().equals("Configuración"))));
                check("M09 sin desbordamiento horizontal " + size[0], fx(() -> {
                    ScrollPane scroll=(ScrollPane)nodes().stream().filter(n -> "contenido-scroll".equals(n.getId())).findFirst().orElseThrow();
                    return scroll.getContent().getBoundsInLocal().getWidth() <= scroll.getViewportBounds().getWidth()+1;
                }));
                check("M09 errores sin recorte vertical " + size[0], fx(() -> nodes().stream()
                    .filter(n -> n instanceof Label && n.getStyleClass().contains("field-error"))
                    .map(Label.class::cast).allMatch(l -> l.getHeight()+1>=l.prefHeight(l.getWidth()))));
            }
            check("M09 tipografía de sistema Segoe UI resuelta", fx(() -> label("titulo-vista").getFont().getFamily().equals("Segoe UI")));
            reset(true); register("QA-101"); register("QA-102"); register("QA-103");
            press("Consultar frente");
            fx(() -> { stage.setWidth(1448); stage.setHeight(1086); return null; });
            tab(0); capture("m09-comparacion-mockup-1448");
            fx(() -> { stage.setWidth(1920); stage.setHeight(1080); return null; });
            tab(0); capture("m09-registro-1920-con-vehiculos");
            fx(() -> { ((ScrollPane)nodes().stream().filter(n -> "contenido-scroll".equals(n.getId())).findFirst().orElseThrow()).setVvalue(1); return null; });
            capture("m09-tabla-fifo-detalle");
            check("M09 tabla y mensaje accesibles al desplazar", fx(() -> {
                Bounds b=fifo().localToScene(fifo().getBoundsInLocal());
                return b.getMaxY()<=stage.getScene().getHeight() && globalVisible();
            }));
            m10();
            m11();
            m12();
        } finally {
            if (stage != null) fx(() -> { stage.close(); return null; });
            Platform.exit();
            results.add("TOTAL PASS="+passed+" FAIL="+failed);
            Files.write(output.resolve("resultados.txt"),results);
            System.out.println(results.get(results.size()-1));
        }
        if (failed>0) System.exit(1);
    }
}
