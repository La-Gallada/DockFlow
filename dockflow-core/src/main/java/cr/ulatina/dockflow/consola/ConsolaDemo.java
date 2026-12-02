package cr.ulatina.dockflow.consola;

import cr.ulatina.dockflow.servicio.GestorPatioLogistico;
import cr.ulatina.dockflow.servicio.PatioLogisticoService;
import cr.ulatina.dockflow.servicio.SimuladorPatio;
import cr.ulatina.dockflow.servicio.SimuladorPatioDeterminista;
import cr.ulatina.dockflow.servicio.dto.EventoSimulacion;

/** Demostración finita y reproducible sin entrada interactiva; no sustituye la UI. */
public final class ConsolaDemo {
    private ConsolaDemo() { }

    /**
     * Ejecuta escenarios circulares, carga compartida, aleatoriedad y agotamiento.
     * @param args no utilizados; semilla fija 42 para repetir la demostración
     */
    public static void main(String[] args) {
        PatioLogisticoService patio = new GestorPatioLogistico(3);
        SimuladorPatio simulador = new SimuladorPatioDeterminista(patio, 42L);
        System.out.println("DockFlow — simulación académica; no controla equipos físicos.");
        System.out.println("CP-01..04: lleno, rechazo, reutilización y FIFO (capacidad 3)");
        for (int i = 0; i < 4; i++) mostrar(simulador.pasoLlegada());
        mostrar(simulador.pasoSalida());
        mostrar(simulador.pasoLlegada()); // DF-004 rechazado ya fue consumido: llega DF-005.
        for (int i = 0; i < 3; i++) mostrar(simulador.pasoSalida());
        for (int i = 0; i < 3; i++) mostrar(simulador.pasoLlegada());
        System.out.println(patio.generarReporte().textoPlano());

        System.out.println("AUD-07: carga previa de 8 y 8 candidatos duplicados");
        patio.reiniciar(8);
        simulador.reiniciarSemilla(42L);
        System.out.println(patio.cargarDatosDemostracion().mensaje());
        for (int i = 0; i < 8; i++) mostrar(simulador.pasoLlegada());

        System.out.println("20 pasos pseudoaleatorios con semilla 42");
        patio.reiniciar(3);
        simulador.reiniciarSemilla(42L);
        for (int i = 0; i < 20; i++) mostrar(simulador.pasoAleatorio());

        System.out.println("Dataset completo, agotamiento y vaciado posterior");
        patio.reiniciar(20);
        simulador.reiniciarSemilla(42L);
        for (int i = 0; i < 16; i++) mostrar(simulador.pasoLlegada());
        while (!patio.obtenerEstado().vacia()) mostrar(simulador.pasoSalida());
        mostrar(simulador.pasoSalida());
        System.out.print(patio.generarReporte().textoPlano());
    }

    private static void mostrar(EventoSimulacion evento) {
        var estado = evento.resultado().estado();
        String candidato = evento.candidato() == null ? "—" : evento.candidato().placa();
        System.out.println(evento.tipo() + " candidato=" + candidato + " " + evento.resultado().codigo()
                + " cantidad=" + estado.cantidad() + " frente=" + estado.frente() + " fin=" + estado.fin()
                + " — " + evento.resultado().mensaje());
    }
}
