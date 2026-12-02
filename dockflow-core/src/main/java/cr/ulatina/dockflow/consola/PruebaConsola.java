
package cr.ulatina.dockflow.consola;
import cr.ulatina.dockflow.demo.DatosDemostracion;
import cr.ulatina.dockflow.servicio.GestorPatioLogistico;

import cr.ulatina.dockflow.servicio.dto.SolicitudRegistro;

/**
 * Demostración textual de CP-01 a CP-04 mediante el servicio contractual.
 * El constructor no inicia una sesión; la ejecución usa main.
 */
public class PruebaConsola {

    /** Crea una instancia sin iniciar la demostración ni reservar un patio. */
    public PruebaConsola() { }

    /**
     * Ejecuta casos de capacidad tres y muestra el reporte de atendidos.
     * @param args argumentos no utilizados
     */
    public static void main(String[] args) {
        GestorPatioLogistico gestor = new GestorPatioLogistico(3);

        var datos = DatosDemostracion.crearSolicitudes();
        SolicitudRegistro a = datos[0], b = datos[1], c = datos[2], d = datos[3];

        System.out.println("--- CP-01: Capacidad 3; A, B, C entran; D es rechazado ---");
        System.out.println(gestor.registrarVehiculo(a).mensaje());
        System.out.println(gestor.registrarVehiculo(b).mensaje());
        System.out.println(gestor.registrarVehiculo(c).mensaje());
        System.out.println(gestor.registrarVehiculo(d).mensaje());
        imprimirEstado(gestor);

        System.out.println("--- CP-02: Sale A; entra D reutilizando espacio ---");
        System.out.println("Atendido: " + gestor.llamarSiguiente().valor());
        System.out.println(gestor.registrarVehiculo(d).mensaje());
        imprimirEstado(gestor);

        System.out.println("--- CP-03: Salen B, C, D en orden ---");
        System.out.println("Atendido: " + gestor.llamarSiguiente().valor());
        System.out.println("Atendido: " + gestor.llamarSiguiente().valor());
        System.out.println("Atendido: " + gestor.llamarSiguiente().valor());
        System.out.println("Desencolar en vacía: " + gestor.llamarSiguiente().valor());
        imprimirEstado(gestor);

        System.out.println("--- CP-04: Re-llenar tras vaciar ---");
        System.out.println(gestor.registrarVehiculo(datos[4]).mensaje());
        System.out.println(gestor.registrarVehiculo(datos[5]).mensaje());
        imprimirEstado(gestor);

        System.out.println(gestor.generarReporte().textoPlano());
    }

    private static void imprimirEstado(GestorPatioLogistico gestor) {
        var cola = gestor.obtenerEstado();
        System.out.printf("frente=%d | fin=%d | cantidad=%d/%d | libres=%d | llena=%b | vacia=%b%n",
                cola.frente(),
                cola.fin(),
                cola.cantidad(),
                cola.capacidad(),
                cola.libres(),
                cola.llena(),
                cola.vacia());
    }
}
