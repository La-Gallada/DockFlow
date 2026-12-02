

package cr.ulatina.dockflow.servicio;
import cr.ulatina.dockflow.modelo.Vehiculo;
import cr.ulatina.dockflow.estructura.ColaCircularVehiculos;


public class GestorPatioLogistico {

    private ColaCircularVehiculos colaEspera;
    private Vehiculo[] atendidos;
    private int totalAtendidos;

    public GestorPatioLogistico(int capacidadPatio) {
        this.colaEspera = new ColaCircularVehiculos(capacidadPatio);
        this.atendidos = new Vehiculo[16];
        this.totalAtendidos = 0;
    }

    public ResultadoOperacion registrarVehiculo(Vehiculo vehiculo) {
        if (colaEspera.estaLlena()) {
            return new ResultadoOperacion(false,
                    "Ingreso rechazado: la zona de espera está llena (capacidad " + colaEspera.getCapacidad() + ").");
        }
        if (colaEspera.contienePlaca(vehiculo.getPlaca())) {
            return new ResultadoOperacion(false,
                    "Ingreso rechazado: ya existe un vehículo en espera con la placa " + vehiculo.getPlaca() + ".");
        }
        boolean encolado = colaEspera.encolar(vehiculo);
        if (!encolado) {
            return new ResultadoOperacion(false, "No fue posible encolar el vehículo.");
        }
        return new ResultadoOperacion(true,
                "Vehículo " + vehiculo.getPlaca() + " encolado en posición lógica #" + colaEspera.getCantidad() + ".");
    }

    public Vehiculo llamarSiguienteVehiculo() {
        Vehiculo siguiente = colaEspera.desencolar();
        if (siguiente != null) {
            registrarAtendido(siguiente);
        }
        return siguiente;
    }

    public Vehiculo verProximoVehiculo() {
        return colaEspera.consultarFrente();
    }

    private void registrarAtendido(Vehiculo vehiculo) {
        if (totalAtendidos == atendidos.length) {
            Vehiculo[] nuevoArreglo = new Vehiculo[atendidos.length * 2];
            for (int i = 0; i < totalAtendidos; i++) {
                nuevoArreglo[i] = atendidos[i];
            }
            atendidos = nuevoArreglo;
        }
        atendidos[totalAtendidos++] = vehiculo;
    }

    public void reiniciarSimulacion(int nuevaCapacidad) {
        this.colaEspera = new ColaCircularVehiculos(nuevaCapacidad);
        this.atendidos = new Vehiculo[16];
        this.totalAtendidos = 0;
    }

    public String generarReporteAtendidos() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== REPORTE DE VEHÍCULOS ATENDIDOS ===\n");
        sb.append("Total atendidos: ").append(totalAtendidos).append("\n");
        if (totalAtendidos == 0) {
            sb.append("No se han despachado vehículos a muelle todavía.\n");
        } else {
            for (int i = 0; i < totalAtendidos; i++) {
                sb.append((i + 1)).append(". ").append(atendidos[i]).append("\n");
            }
        }
        return sb.toString();
    }

    public ColaCircularVehiculos getColaEspera() {
        return colaEspera;
    }

    public int getTotalAtendidos() {
        return totalAtendidos;
    }

    public record ResultadoOperacion(boolean exito, String mensaje) { }
}
