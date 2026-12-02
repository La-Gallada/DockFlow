
package cr.ulatina.dockflow.estructura;
import cr.ulatina.dockflow.modelo.Vehiculo;


/**
 * Cola FIFO manual de capacidad fija positiva c y espacio O(c), sin desplazamientos.
 * Con n elementos: {@code 0 <= n <= c}; frente y fin pertenecen a [0,c), y
 * fin = (frente + n) mod c. FIN es la siguiente inserción, incluso si está ocupado
 * cuando la cola está llena. Frente y fin pueden coincidir tanto llena como vacía.
 * La posición FIFO k ocupa (frente+k) mod c; las demás celdas contienen null.
 * Extraer libera sólo el frente; limpiar recorre todo el arreglo y restablece índices.
 * El motor admite capacidades superiores a 20; límites y duplicados son del servicio.
 * Las banderas de presentación I7-I11 se validan en los DTO, no en este motor.
 */
public class ColaCircularVehiculos {

    private final Vehiculo[] arreglo;
    private final int capacidad;
    private int frente;
    private int fin;
    private int cantidad;

    /**
     * Crea un arreglo vacío de capacidad fija; tiempo y espacio O(c).
     * @param capacidad número positivo de celdas; sin límite visual de veinte
     * @throws IllegalArgumentException si la capacidad no es positiva
     */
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

    /** Consulta ocupación en tiempo y espacio O(1).
     * @return true si cantidad es cero
     */
    public boolean estaVacia() {
        return cantidad == 0;
    }

    /** Consulta saturación en tiempo y espacio O(1).
     * @return true si cantidad coincide con capacidad
     */
    public boolean estaLlena() {
        return cantidad == capacidad;
    }

    /** Consulta la capacidad fija en O(1).
     * @return número positivo de celdas
     */
    public int getCapacidad() {
        return capacidad;
    }

    /** Consulta la ocupación en O(1).
     * @return número de vehículos en espera
     */
    public int getCantidad() {
        return cantidad;
    }

    /** Consulta espacio disponible en O(1).
     * @return capacidad menos cantidad
     */
    public int getPosicionesLibres() {
        return capacidad - cantidad;
    }

    /** Consulta el puntero de extracción en O(1).
     * @return índice físico válido, incluso en cola vacía
     */
    public int getFrenteIndice() {
        return frente;
    }

    /** Consulta el puntero de inserción en O(1).
     * @return siguiente índice de inserción; puede estar ocupado si llena
     */
    public int getFinIndice() {
        return fin;
    }

    /**
     * Inserta un vehículo al final lógico de la cola circular.
     * Complejidad temporal: O(1).
     * @param vehiculo vehículo no nulo; no se validan duplicados
     * @return true si se insertó; false si llena, sin mutación
     * @throws IllegalArgumentException si vehiculo es nulo, incluso estando llena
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
     * @return vehículo retirado, o null si vacía, sin mutación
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
     * @return vehículo al frente o null si vacía
     */
    public Vehiculo consultarFrente() {
        if (estaVacia()) {
            return null;
        }
        return arreglo[frente];
    }

    /**
     * Limpia el arreglo y restablece punteros y contador.
     * Complejidad temporal: O(c), recorre la capacidad completa, incluso vacía.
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
     * Esta cota supone textos acotados; con longitud máxima L cuesta O(L+n*L).
     * @param placa texto recortado y convertido a mayúsculas con la región predeterminada
     * @return true si coincide ignorando mayúsculas; false para null o ausencia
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
     * Busca la primera placa exacta en orden FIFO, únicamente entre celdas ocupadas.
     * No normaliza ni valida formatos: recibe la placa ya normalizada.
     * O(n) comparaciones, O(1) espacio; con longitud no acotada L, O(n*L).
     * @param placa clave exacta; null o vacía no encuentra coincidencia
     * @return índice físico de la primera coincidencia o -1
     */
    public int buscarPorPlaca(String placa) {
        if (placa == null || placa.isEmpty()) {
            return -1;
        }
        int indice = frente;
        for (int posicion = 0; posicion < cantidad; posicion++) {
            if (arreglo[indice].getPlaca().equals(placa)) {
                return indice;
            }
            indice = (indice + 1) % capacidad;
        }
        return -1;
    }

    /** Consulta el último índice ocupado sin recorrer el arreglo.
     * @return último índice ocupado o -1 si vacía; tiempo y espacio O(1). */
    public int getIndiceUltimo() {
        return estaVacia() ? -1 : (fin == 0 ? capacidad - 1 : fin - 1);
    }

    /**
     * Traduce un índice físico a posición FIFO base cero sin modificar la cola.
     * @param indiceFisico índice del arreglo
     * @return posición lógica o -1 si está fuera de rango o libre; O(1)
     */
    public int obtenerPosicionLogica(int indiceFisico) {
        if (indiceFisico < 0 || indiceFisico >= capacidad || arreglo[indiceFisico] == null) {
            return -1;
        }
        int distancia = indiceFisico - frente;
        return distancia < 0 ? distancia + capacidad : distancia;
    }

    /**
     * Comprueba invariantes estructurales sin mutar; O(c) tiempo y O(1) espacio.
     * Uso diagnóstico de paquete: no se invoca desde encolar/desencolar O(1).
     * Las pruebas contrastan además snapshots FIFO con un oráculo independiente.
     */
    boolean invariantesValidas() {
        if (capacidad <= 0 || arreglo.length != capacidad || cantidad < 0 || cantidad > capacidad
                || frente < 0 || frente >= capacidad || fin < 0 || fin >= capacidad
                || fin != ((long) frente + cantidad) % capacidad) {
            return false;
        }
        for (int i = 0; i < capacidad; i++) {
            int distancia = i - frente;
            if (distancia < 0) distancia += capacidad;
            if ((arreglo[i] != null) != (distancia < cantidad)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Retorna una copia del arreglo interno para inspección/visualización.
     * Tiempo y espacio adicional O(c); sus elementos Vehiculo son inmutables.
     * @return copia física de capacidad c, con null en posiciones libres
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
     * Tiempo y espacio adicional O(n); el arreglo devuelto es independiente.
     * @return copia lógica de n vehículos en orden de atención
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
