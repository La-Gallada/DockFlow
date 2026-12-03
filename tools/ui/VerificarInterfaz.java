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

    private static TabPane tabs() {
        return nodes().stream().filter(TabPane.class::isInstance).map(TabPane.class::cast).findFirst().orElseThrow();
    }

    private static void tab(int index) throws Exception {
        fx(() -> { tabs().getSelectionModel().select(index); return null; });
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
            button("Reiniciar patio").fire(); return null;
        });
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("Indique directorio externo de evidencias");
        output = Path.of(args[0]); Files.createDirectories(output);
        CountDownLatch started = new CountDownLatch(1);
        Platform.startup(() -> { Platform.setImplicitExit(false); started.countDown(); });
        started.await();
        try {
            fx(() -> { stage = new Stage(); new DockFlowApplication().start(stage); return null; });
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
                    check("estado global visible "+size[0]+"x"+size[1]+" pestaña "+index,fx(VerificarInterfaz::globalVisible));
                }
            }
            tab(0); fx(() -> { button("Registrar vehículo").requestFocus(); return null; });
            capture("08-foco");
            check("botón con borde de foco explícito",fx(() -> button("Registrar vehículo").isFocused()
                    && button("Registrar vehículo").getBorder()!=null && !button("Registrar vehículo").getBorder().getStrokes().isEmpty()));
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
