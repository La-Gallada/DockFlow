

package cr.ulatina.dockflow.consola;
import cr.ulatina.dockflow.modelo.Vehiculo;
import cr.ulatina.dockflow.servicio.GestorPatioLogistico;

import java.time.LocalTime;
import java.util.Scanner;

public class CentroDistribucionColaCircular {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        GestorPatioLogistico gestor = new GestorPatioLogistico(3);

        cargarDatosIniciales(gestor);

        int opcion;
        do {
            imprimirMenu(gestor);
            System.out.print("Seleccione una opción: ");
            while (!sc.hasNextInt()) {
                System.out.print("Ingrese un número válido: ");
                sc.next();
            }
            opcion = sc.nextInt();
            sc.nextLine(); // Limpiar salto de línea

            switch (opcion) {
                case 1 -> registrarDesdeConsola(sc, gestor);
                case 2 -> llamarSiguiente(gestor);
                case 3 -> verFrente(gestor);
                case 4 -> mostrarEstadoEstructura(gestor);
                case 5 -> System.out.println(gestor.generarReporteAtendidos());
                case 6 -> ejecutarCasosPruebaMinimos();
                case 7 -> reiniciarDesdeConsola(sc, gestor);
                case 0 -> System.out.println("Saliendo del simulador de patio...");
                default -> System.out.println("Opción no válida.");
            }
        } while (opcion != 0);

        sc.close();
    }

    private static void imprimirMenu(GestorPatioLogistico gestor) {
        var cola = gestor.getColaEspera();
        System.out.println("\n=== CONTROL DE MUELLES (LÓGICA COLA CIRCULAR) ===");
        System.out.printf("Ocupación: %d/%d | Libres: %d | frente=%d | fin=%d%n",
                cola.getCantidad(), cola.getCapacidad(), cola.getPosicionesLibres(),
                cola.getFrenteIndice(), cola.getFinIndice());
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
        gestor.registrarVehiculo(new Vehiculo("CR-101", "LogiCentral", "Abarrotes", LocalTime.of(7, 15), "M-01"));
        gestor.registrarVehiculo(new Vehiculo("CR-102", "TransPacífico", "Bebidas", LocalTime.of(7, 25), "M-02"));
    }

    private static void registrarDesdeConsola(Scanner sc, GestorPatioLogistico gestor) {
        try {
            System.out.print("Placa ficticia: ");
            String placa = sc.nextLine();
            System.out.print("Transportista: ");
            String transportista = sc.nextLine();
            System.out.print("Mercancía: ");
            String mercancia = sc.nextLine();
            System.out.print("Hora de llegada (HH:mm, ej. 08:30): ");
            LocalTime hora = LocalTime.parse(sc.nextLine().trim());
            System.out.print("Muelle solicitado (ej. M-01): ");
            String muelle = sc.nextLine();

            Vehiculo v = new Vehiculo(placa, transportista, mercancia, hora, muelle);
            GestorPatioLogistico.ResultadoOperacion res = gestor.registrarVehiculo(v);
            System.out.println(res.mensaje());
        } catch (Exception e) {
            System.out.println("Error al registrar vehículo: " + e.getMessage());
        }
    }

    private static void llamarSiguiente(GestorPatioLogistico gestor) {
        Vehiculo atendido = gestor.llamarSiguienteVehiculo();
        if (atendido == null) {
            System.out.println("No hay vehículos en espera (cola vacía).");
        } else {
            System.out.println("Vehículo llamado a muelle: " + atendido);
        }
    }

    private static void verFrente(GestorPatioLogistico gestor) {
        Vehiculo frente = gestor.verProximoVehiculo();
        if (frente == null) {
            System.out.println("La cola está vacía; no hay vehículo al frente.");
        } else {
            System.out.println("Próximo vehículo en turno (frente): " + frente);
        }
    }

    private static void mostrarEstadoEstructura(GestorPatioLogistico gestor) {
        var cola = gestor.getColaEspera();
        Vehiculo[] snap = cola.obtenerSnapshotArreglo();
        System.out.printf("Capacidad=%d | Cantidad=%d | Libres=%d | frente=%d | fin=%d | llena=%b | vacia=%b%n",
                cola.getCapacidad(), cola.getCantidad(), cola.getPosicionesLibres(),
                cola.getFrenteIndice(), cola.getFinIndice(), cola.estaLlena(), cola.estaVacia());
        for (int i = 0; i < snap.length; i++) {
            String marcaFrente = (i == cola.getFrenteIndice() && !cola.estaVacia()) ? " [FRENTE]" : "";
            String marcaFin = (i == cola.getFinIndice()) ? " [FIN]" : "";
            String contenido = (snap[i] == null) ? "<LIBRE>" : snap[i].toString();
            System.out.println("  [" + i + "] " + contenido + marcaFrente + marcaFin);
        }
    }

    private static void reiniciarDesdeConsola(Scanner sc, GestorPatioLogistico gestor) {
        System.out.print("Nueva capacidad de la cola circular: ");
        while (!sc.hasNextInt()) {
            System.out.print("Ingrese un entero mayor a 0: ");
            sc.next();
        }
        int nuevaCap = sc.nextInt();
        sc.nextLine();
        try {
            gestor.reiniciarSimulacion(nuevaCap);
            System.out.println("Simulación reiniciada con capacidad " + nuevaCap + ".");
        } catch (IllegalArgumentException e) {
            System.out.println("No se pudo reiniciar: " + e.getMessage());
        }
    }

    private static void ejecutarCasosPruebaMinimos() {
        GestorPatioLogistico g = new GestorPatioLogistico(3);
        Vehiculo a = new Vehiculo("A-01", "T1", "Carga A", LocalTime.of(8, 0), "M-01");
        Vehiculo b = new Vehiculo("B-02", "T2", "Carga B", LocalTime.of(8, 5), "M-02");
        Vehiculo c = new Vehiculo("C-03", "T3", "Carga C", LocalTime.of(8, 10), "M-03");
        Vehiculo d = new Vehiculo("D-04", "T4", "Carga D", LocalTime.of(8, 15), "M-01");

        System.out.println("\n--- CP-01 ---");
        System.out.println(g.registrarVehiculo(a).mensaje());
        System.out.println(g.registrarVehiculo(b).mensaje());
        System.out.println(g.registrarVehiculo(c).mensaje());
        System.out.println(g.registrarVehiculo(d).mensaje());

        System.out.println("--- CP-02 ---");
        System.out.println("Sale: " + g.llamarSiguienteVehiculo());
        System.out.println(g.registrarVehiculo(d).mensaje());

        System.out.println("--- CP-03 ---");
        System.out.println("Sale: " + g.llamarSiguienteVehiculo());
        System.out.println("Sale: " + g.llamarSiguienteVehiculo());
        System.out.println("Sale: " + g.llamarSiguienteVehiculo());
        System.out.println("En vacía: " + g.llamarSiguienteVehiculo());

        System.out.println("--- CP-04 ---");
        System.out.println(g.registrarVehiculo(new Vehiculo("E-05", "T5", "Carga E", LocalTime.of(9, 0), "M-02")).mensaje());
        System.out.println(g.registrarVehiculo(new Vehiculo("F-06", "T6", "Carga F", LocalTime.of(9, 5), "M-03")).mensaje());
        mostrarEstadoEstructura(g);
    }
}
