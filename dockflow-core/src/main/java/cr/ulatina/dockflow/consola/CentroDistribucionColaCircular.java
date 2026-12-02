

package cr.ulatina.dockflow.consola;
import cr.ulatina.dockflow.modelo.Vehiculo;
import cr.ulatina.dockflow.demo.DatosDemostracion;
import cr.ulatina.dockflow.servicio.GestorPatioLogistico;

import cr.ulatina.dockflow.servicio.dto.SolicitudRegistro;
import java.util.Scanner;

/**
 * Prototipo interactivo que delega operaciones y validaciones al servicio.
 * El constructor no inicia el menú; la ejecución usa main.
 */
public class CentroDistribucionColaCircular {

    /** Crea una instancia sin iniciar el menú ni reservar un patio. */
    public CentroDistribucionColaCircular() { }

    /**
     * Ejecuta el menú secuencial hasta salir o alcanzar fin de entrada.
     * @param args argumentos no utilizados
     */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        GestorPatioLogistico gestor = new GestorPatioLogistico(3);

        cargarDatosIniciales(gestor);

        int opcion = -1;
        do {
            imprimirMenu(gestor);
            System.out.print("Seleccione una opción: ");
            if (!sc.hasNextLine()) break;
            try { opcion = Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Ingrese un número válido."); continue; }
            switch (opcion) {
                case 1 -> registrarDesdeConsola(sc, gestor);
                case 2 -> llamarSiguiente(gestor);
                case 3 -> verFrente(gestor);
                case 4 -> mostrarEstadoEstructura(gestor);
                case 5 -> System.out.println(gestor.generarReporte().textoPlano());
                case 6 -> ejecutarCasosPruebaMinimos();
                case 7 -> reiniciarDesdeConsola(sc, gestor);
                case 0 -> System.out.println("Saliendo del simulador de patio...");
                default -> System.out.println("Opción no válida.");
            }
        } while (opcion != 0);

        sc.close();
    }

    private static void imprimirMenu(GestorPatioLogistico gestor) {
        var cola = gestor.obtenerEstado();
        System.out.println("\n=== CONTROL DE MUELLES (LÓGICA COLA CIRCULAR) ===");
        System.out.printf("Ocupación: %d/%d | Libres: %d | frente=%d | fin=%d%n",
                cola.cantidad(), cola.capacidad(), cola.libres(),
                cola.frente(), cola.fin());
        System.out.println("1. Encolar vehículo");
        System.out.println("2. Llamar siguiente vehículo (desencolar)");
        System.out.println("3. Consultar vehículo al frente");
        System.out.println("4. Ver estado detallado del arreglo circular");
        System.out.println("5. Generar reporte de vehículos atendidos");
        System.out.println("6. Ejecutar pruebas mínimas (CP-01 a CP-04)");
        System.out.println("7. Reiniciar simulación con nueva capacidad");
        System.out.println("0. Salir");
    }

    private static void cargarDatosIniciales(GestorPatioLogistico gestor) {
        var datos = DatosDemostracion.crearSolicitudes();
        gestor.registrarVehiculo(datos[0]);
        gestor.registrarVehiculo(datos[1]);
    }

    private static void registrarDesdeConsola(Scanner sc, GestorPatioLogistico gestor) {
        String[] etiquetas = {"Placa ficticia: ", "Transportista: ", "Mercancía: ",
                "Hora de llegada (HH:mm): ", "Muelle solicitado: "};
        String[] campos = new String[5];
        for (int i = 0; i < campos.length; i++) {
            System.out.print(etiquetas[i]);
            if (!sc.hasNextLine()) { System.out.println("Fin de entrada; registro cancelado."); return; }
            campos[i] = sc.nextLine();
        }
        var resultado = gestor.registrarVehiculo(new SolicitudRegistro(campos[0], campos[1], campos[2], campos[3], campos[4]));
        System.out.println(resultado.mensaje());
        for (var error : resultado.errores()) System.out.println(error.campo() + ": " + error.mensaje());
    }
    private static void llamarSiguiente(GestorPatioLogistico gestor) {
        Vehiculo atendido = gestor.llamarSiguiente().valor();
        if (atendido == null) {
            System.out.println("No hay vehículos en espera (cola vacía).");
        } else {
            System.out.println("Vehículo llamado a muelle: " + atendido);
        }
    }

    private static void verFrente(GestorPatioLogistico gestor) {
        Vehiculo frente = gestor.consultarFrente().valor();
        if (frente == null) {
            System.out.println("La cola está vacía; no hay vehículo al frente.");
        } else {
            System.out.println("Próximo vehículo en turno (frente): " + frente);
        }
    }

    private static void mostrarEstadoEstructura(GestorPatioLogistico gestor) {
        var cola = gestor.obtenerEstado();
        var celdas = cola.celdas();
        System.out.printf("Capacidad=%d | Cantidad=%d | Libres=%d | frente=%d | fin=%d | llena=%b | vacia=%b%n",
                cola.capacidad(), cola.cantidad(), cola.libres(), cola.frente(), cola.fin(), cola.llena(), cola.vacia());
        for (var celda : celdas) {
            String marcas = (celda.esFrente() ? " [FRENTE]" : "") + (celda.esFin() ? " [FIN: siguiente inserción]" : "")
                    + (celda.esUltimo() ? " [ÚLTIMO]" : "");
            System.out.println("  [" + celda.indice() + "] " + (celda.ocupada() ? celda.vehiculo() : "<LIBRE>") + marcas);
        }
    }
    private static void reiniciarDesdeConsola(Scanner sc, GestorPatioLogistico gestor) {
        System.out.print("Nueva capacidad de la cola circular: ");
        if (!sc.hasNextLine()) return;
        try { System.out.println(gestor.reiniciar(Integer.parseInt(sc.nextLine().trim())).mensaje()); }
        catch (NumberFormatException e) { System.out.println("Ingrese una capacidad entera."); }
    }
    private static void ejecutarCasosPruebaMinimos() {
        GestorPatioLogistico g = new GestorPatioLogistico(3);
        var datos = DatosDemostracion.crearSolicitudes();
        SolicitudRegistro a = datos[0], b = datos[1], c = datos[2], d = datos[3];

        System.out.println("\n--- CP-01 ---");
        System.out.println(g.registrarVehiculo(a).mensaje());
        System.out.println(g.registrarVehiculo(b).mensaje());
        System.out.println(g.registrarVehiculo(c).mensaje());
        System.out.println(g.registrarVehiculo(d).mensaje());

        System.out.println("--- CP-02 ---");
        System.out.println("Sale: " + g.llamarSiguiente().valor());
        System.out.println(g.registrarVehiculo(d).mensaje());

        System.out.println("--- CP-03 ---");
        System.out.println("Sale: " + g.llamarSiguiente().valor());
        System.out.println("Sale: " + g.llamarSiguiente().valor());
        System.out.println("Sale: " + g.llamarSiguiente().valor());
        System.out.println("En vacía: " + g.llamarSiguiente().valor());

        System.out.println("--- CP-04 ---");
        System.out.println(g.registrarVehiculo(datos[4]).mensaje());
        System.out.println(g.registrarVehiculo(datos[5]).mensaje());
        mostrarEstadoEstructura(g);
    }
}
