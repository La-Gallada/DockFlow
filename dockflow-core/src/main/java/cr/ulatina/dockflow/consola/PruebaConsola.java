
package cr.ulatina.dockflow.consola;
import cr.ulatina.dockflow.modelo.Vehiculo;
import cr.ulatina.dockflow.servicio.GestorPatioLogistico;

import java.time.LocalTime;

public class PruebaConsola {

    public static void main(String[] args) {
        GestorPatioLogistico gestor = new GestorPatioLogistico(3);

        Vehiculo a = new Vehiculo("PLT-001", "TransAndes", "Granos", LocalTime.of(8, 0), "M-01");
        Vehiculo b = new Vehiculo("PLT-002", "LogiSur", "Bebidas", LocalTime.of(8, 10), "M-02");
        Vehiculo c = new Vehiculo("PLT-003", "CargaRapida", "Electrónica", LocalTime.of(8, 20), "M-03");
        Vehiculo d = new Vehiculo("PLT-004", "FletesCR", "Textiles", LocalTime.of(8, 30), "M-01");

        System.out.println("--- CP-01: Capacidad 3; A, B, C entran; D es rechazado ---");
        System.out.println(gestor.registrarVehiculo(a).mensaje());
        System.out.println(gestor.registrarVehiculo(b).mensaje());
        System.out.println(gestor.registrarVehiculo(c).mensaje());
        System.out.println(gestor.registrarVehiculo(d).mensaje());
        imprimirEstado(gestor);

        System.out.println("--- CP-02: Sale A; entra D reutilizando espacio ---");
        System.out.println("Atendido: " + gestor.llamarSiguienteVehiculo());
        System.out.println(gestor.registrarVehiculo(d).mensaje());
        imprimirEstado(gestor);

        System.out.println("--- CP-03: Salen B, C, D en orden ---");
        System.out.println("Atendido: " + gestor.llamarSiguienteVehiculo());
        System.out.println("Atendido: " + gestor.llamarSiguienteVehiculo());
        System.out.println("Atendido: " + gestor.llamarSiguienteVehiculo());
        System.out.println("Desencolar en vacía: " + gestor.llamarSiguienteVehiculo());
        imprimirEstado(gestor);

        System.out.println("--- CP-04: Re-llenar tras vaciar ---");
        System.out.println(gestor.registrarVehiculo(new Vehiculo("PLT-005", "RutaClara", "Alimentos", LocalTime.of(9, 0), "M-02")).mensaje());
        System.out.println(gestor.registrarVehiculo(new Vehiculo("PLT-006", "NorteCargo", "Ferretería", LocalTime.of(9, 5), "M-04")).mensaje());
        imprimirEstado(gestor);

        System.out.println(gestor.generarReporteAtendidos());
    }

    private static void imprimirEstado(GestorPatioLogistico gestor) {
        var cola = gestor.getColaEspera();
        System.out.printf("frente=%d | fin=%d | cantidad=%d/%d | libres=%d | llena=%b | vacia=%b%n",
                cola.getFrenteIndice(),
                cola.getFinIndice(),
                cola.getCantidad(),
                cola.getCapacidad(),
                cola.getPosicionesLibres(),
                cola.estaLlena(),
                cola.estaVacia());
    }
}
