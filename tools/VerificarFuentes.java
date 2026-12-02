import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.ImportTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreeScanner;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.ToolProvider;

/** Control AST de fuentes productivas; no es parte del motor ni prueba absoluta de cumplimiento. */
public class VerificarFuentes {
    private static final String PROHIBIDOS =
        " Collection Collections List Set Map SortedSet SortedMap NavigableSet NavigableMap "
        + "SequencedCollection SequencedSet SequencedMap Queue Deque Stack Vector Hashtable "
        + "ArrayList LinkedList ArrayDeque PriorityQueue HashMap HashSet LinkedHashMap LinkedHashSet "
        + "TreeMap TreeSet EnumMap EnumSet WeakHashMap IdentityHashMap "
        + "ConcurrentHashMap ConcurrentLinkedQueue ConcurrentLinkedDeque ConcurrentSkipListMap "
        + "ConcurrentSkipListSet CopyOnWriteArrayList CopyOnWriteArraySet BlockingQueue BlockingDeque "
        + "ArrayBlockingQueue LinkedBlockingQueue LinkedBlockingDeque LinkedTransferQueue "
        + "PriorityBlockingQueue DelayQueue SynchronousQueue TransferQueue ";

    public static void main(String[] args) throws Exception {
        if (args.length == 1 && args[0].equals("--self-test")) {
            autoprueba();
            return;
        }
        Path raiz = Path.of(args.length == 0 ? "dockflow-core/src/main/java" : args[0]);
        int archivos = 0, hallazgos = 0;
        try (var rutas = Files.walk(raiz)) {
            for (Path ruta : rutas.filter(p -> p.toString().endsWith(".java")).sorted().toList()) {
                archivos++;
                hallazgos += inspeccionar(ruta, true);
            }
        }
        if (archivos == 0) throw new IllegalStateException("No se encontraron fuentes productivas");
        if (hallazgos != 0) throw new IllegalStateException("Control AST: " + hallazgos + " hallazgos");
        System.out.println("PASS control AST: " + archivos + " fuentes productivas, sin hallazgos");
    }

    private static int inspeccionar(Path archivo, boolean mostrar) throws Exception {
        var compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) throw new IllegalStateException("Se requiere JDK 21");
        var diagnostics = new DiagnosticCollector<JavaFileObject>();
        try (var manager = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
            var task = (JavacTask) compiler.getTask(null, manager, diagnostics,
                    java.util.List.of("-proc:none", "--release", "21"), null,
                    manager.getJavaFileObjects(archivo.toFile()));
            int[] encontrados = {0};
            var scanner = new TreeScanner<Void, Void>() {
                private void revisar(String nombre) {
                    if (PROHIBIDOS.contains(" " + nombre + " ") || nombre.startsWith("javafx.")) {
                        encontrados[0]++;
                        if (mostrar) System.err.println(archivo + ": referencia restringida " + nombre);
                    }
                }
                @Override public Void visitIdentifier(IdentifierTree tree, Void p) {
                    revisar(tree.getName().toString());
                    return super.visitIdentifier(tree, p);
                }
                @Override public Void visitMemberSelect(MemberSelectTree tree, Void p) {
                    revisar(tree.getIdentifier().toString());
                    revisar(tree.toString());
                    return super.visitMemberSelect(tree, p);
                }
                @Override public Void visitImport(ImportTree tree, Void p) {
                    String nombre = tree.getQualifiedIdentifier().toString();
                    if (nombre.startsWith("java.util.") && nombre.endsWith(".*")) {
                        encontrados[0]++;
                        if (mostrar) System.err.println(archivo + ": import comodín requiere revisión explícita");
                    }
                    return super.visitImport(tree, p);
                }
            };
            for (var unidad : task.parse()) scanner.scan(unidad, null);
            for (var d : diagnostics.getDiagnostics()) {
                if (d.getKind() == Diagnostic.Kind.ERROR) {
                    encontrados[0]++;
                    if (mostrar) System.err.println("Error de análisis: " + archivo + ":" + d.getLineNumber());
                }
            }
            return encontrados[0];
        }
    }

    private static void autoprueba() throws Exception {
        // Fuentes negativas sólo temporales, nunca bajo src/main ni en el historial como clases.
        String[] casos = {
            "import java.util.ArrayList; class Muestra { ArrayList<String> x; }",
            "import java.util.*; class Muestra { Queue<String> x; }",
            "class Muestra { java.util.LinkedList<String> x; }",
            "class Muestra { java.util.concurrent.ConcurrentLinkedQueue<String> x; }",
            "class Muestra { javafx.scene.Node x; }",
            "class Muestra { java.util." + "\\u0041" + "rrayList<String> x; }",
            "class Muestra { /* ArrayList java.util.* javafx.scene.Node */ String x = \"Queue javafx.scene.Node\"; }",
            "class Muestra { java.util.Random x; }"
        };
        Path temporal = Files.createTempDirectory("dockflow-ast-");
        Path fuente = temporal.resolve("Muestra.java");
        try {
            for (int i = 0; i < casos.length; i++) {
                Files.writeString(fuente, casos[i], StandardCharsets.UTF_8);
                boolean detectado = inspeccionar(fuente, false) > 0;
                if (detectado != (i < 6)) throw new AssertionError("Caso AST " + i);
            }
            System.out.println("PASS autoprueba AST: 6 negativos detectados y 2 positivos aceptados");
        } finally {
            Files.deleteIfExists(fuente);
            Files.delete(temporal);
        }
    }
}
