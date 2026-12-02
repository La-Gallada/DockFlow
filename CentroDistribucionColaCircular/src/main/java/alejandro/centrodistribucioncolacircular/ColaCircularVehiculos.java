
package alejandro.centrodistribucioncolacircular;


public class ColaCircularVehiculos {

    private final Vehiculo[] arreglo;
    private final int capacidad;
    private int frente;
    private int fin;
    private int cantidad;

    public ColaCircularVehiculos(int capacidad) {
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad de la cola debe ser mayor que cero.");
        }
        this.capacidad = capacidad;
        this.arreglo = new Vehiculo[capacidad];
        this.frente = 0;
        this.fin = 0;
        this.cantidad = 0;
    }

    public boolean estaVacia() {
        return cantidad == 0;
    }

    public boolean estaLlena() {
        return cantidad == capacidad;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public int getCantidad() {
        return cantidad;
    }

    public int getPosicionesLibres() {
        return capacidad - cantidad;
    }

    public int getFrenteIndice() {
        return frente;
    }

    public int getFinIndice() {
        return fin;
    }

    /**
     * Inserta un vehículo al final lógico de la cola circular.
     * Complejidad temporal: O(1).
     */
    public boolean encolar(Vehiculo vehiculo) {
        if (vehiculo == null) {
            throw new IllegalArgumentException("No se puede encolar un vehículo nulo.");
        }
        if (estaLlena()) {
            return false;
        }
        arreglo[fin] = vehiculo;
        fin = (fin + 1) % capacidad;
        cantidad++;
        return true;
    }

    /**
     * Extrae y retorna el vehículo al frente de la cola (orden FIFO).
     * Complejidad temporal: O(1).
     */
    public Vehiculo desencolar() {
        if (estaVacia()) {
            return null;
        }
        Vehiculo extraido = arreglo[frente];
        arreglo[frente] = null;
        frente = (frente + 1) % capacidad;
        cantidad--;
        return extraido;
    }

    /**
     * Consulta el vehículo al frente sin retirarlo.
     * Complejidad temporal: O(1).
     */
    public Vehiculo consultarFrente() {
        if (estaVacia()) {
            return null;
        }
        return arreglo[frente];
    }

    /**
     * Limpia el arreglo y restablece punteros y contador.
     * Complejidad temporal: O(n).
     */
    public void limpiar() {
        for (int i = 0; i < capacidad; i++) {
            arreglo[i] = null;
        }
        frente = 0;
        fin = 0;
        cantidad = 0;
    }

    /**
     * Verifica si existe un vehículo con la placa indicada dentro de la cola actual.
     * Complejidad temporal: O(n).
     */
    public boolean contienePlaca(String placa) {
        if (placa == null || estaVacia()) {
            return false;
        }
        String buscada = placa.trim().toUpperCase();
        int idx = frente;
        for (int i = 0; i < cantidad; i++) {
            if (arreglo[idx] != null && arreglo[idx].getPlaca().equalsIgnoreCase(buscada)) {
                return true;
            }
            idx = (idx + 1) % capacidad;
        }
        return false;
    }

    /**
     * Retorna una copia del arreglo interno para inspección/visualización.
     */
    public Vehiculo[] obtenerSnapshotArreglo() {
        Vehiculo[] copia = new Vehiculo[capacidad];
        for (int i = 0; i < capacidad; i++) {
            copia[i] = arreglo[i];
        }
        return copia;
    }

    /**
     * Retorna los vehículos en orden lógico FIFO.
     */
    public Vehiculo[] obtenerEnOrdenFIFO() {
        Vehiculo[] ordenados = new Vehiculo[cantidad];
        int idx = frente;
        for (int i = 0; i < cantidad; i++) {
            ordenados[i] = arreglo[idx];
            idx = (idx + 1) % capacidad;
        }
        return ordenados;
    }
}
