package cr.ulatina.dockflow.servicio.dto;

import cr.ulatina.dockflow.modelo.Vehiculo;
import cr.ulatina.dockflow.servicio.PatioLogisticoService;

/**
 * Snapshot estructural I1-I11, con copias defensivas; no comprueba formatos ni
 * unicidad de placas (responsabilidad del servicio). Constructor O(c) con textos
 * acotados; en general añade el costo de comparar los campos de los vehículos.
 * @param capacidad capacidad contractual
 * @param cantidad cantidad en espera
 * @param libres capacidad menos cantidad
 * @param frente índice físico del frente
 * @param fin siguiente inserción, puede estar ocupada si llena
 * @param indiceUltimo -1 si vacía
 * @param llena equivale a cantidad == capacidad
 * @param vacia equivale a cantidad == 0
 * @param celdas arreglo físico ordenado por índice, sin elementos null
 * @param ordenFifo arreglo lógico sin nulls
 * @param totalAtendidos contador no negativo, no historial completo
 */
public record EstadoPatio(int capacidad, int cantidad, int libres, int frente, int fin,
                          int indiceUltimo, boolean llena, boolean vacia,
                          CeldaArreglo[] celdas, Vehiculo[] ordenFifo, int totalAtendidos) {
    /** Valida las invariantes estructurales y copia ambos arreglos en O(c) con textos acotados.
     * @throws IllegalArgumentException ante null, rango o invariante incoherente */
    public EstadoPatio {
        ValidacionDto.exigir(capacidad >= PatioLogisticoService.CAPACIDAD_MINIMA
                && capacidad <= PatioLogisticoService.CAPACIDAD_MAXIMA, "Capacidad inválida.");
        ValidacionDto.exigir(cantidad >= 0 && cantidad <= capacidad, "I1: cantidad inválida.");
        ValidacionDto.exigir(frente >= 0 && frente < capacidad && fin >= 0 && fin < capacidad,
                "I2: punteros fuera de rango.");
        ValidacionDto.exigir(fin == (frente + cantidad) % capacidad, "I2: fin incoherente.");
        ValidacionDto.exigir(indiceUltimo == (cantidad == 0 ? -1 : (fin - 1 + capacidad) % capacidad),
                "I5: último incoherente.");
        ValidacionDto.exigir(libres == capacidad - cantidad && llena == (cantidad == capacidad)
                && vacia == (cantidad == 0) && totalAtendidos >= 0, "I6: contadores/banderas inválidos.");
        ValidacionDto.exigir(celdas != null && ordenFifo != null, "Arreglos obligatorios.");
        ValidacionDto.exigir(celdas.length == capacidad && ordenFifo.length == cantidad,
                "I6: longitudes incoherentes.");
        celdas = celdas.clone();
        ordenFifo = ordenFifo.clone();
        for (int i = 0; i < capacidad; i++) {
            CeldaArreglo celda = celdas[i];
            ValidacionDto.exigir(celda != null && celda.indice() == i, "I6: celda o índice inválido.");
            int posicion = (i - frente + capacidad) % capacidad;
            boolean ocupada = posicion < cantidad;
            ValidacionDto.exigir(celda.ocupada() == ocupada, "I3: ocupación física incoherente.");
            ValidacionDto.exigir(celda.esFrente() == (i == frente) && celda.esFin() == (i == fin),
                    "I7: banderas de puntero incoherentes.");
            ValidacionDto.exigir(celda.esUltimo() == (cantidad > 0 && i == indiceUltimo),
                    "I8: bandera último incoherente.");
            ValidacionDto.exigir(celda.posicionLogica() == (ocupada ? posicion : -1),
                    "I9: posición lógica incoherente.");
            if (ocupada) {
                ValidacionDto.exigir(ValidacionDto.mismoVehiculo(celda.vehiculo(), ordenFifo[posicion]),
                        "I4/I11: FIFO no coincide por contenido completo.");
            }
        }
    }

    /** Obtiene las celdas físicas mediante una copia defensiva.
     * @return copia física nueva; tiempo y espacio O(c). Obtener una vez antes del bucle. */
    @Override public CeldaArreglo[] celdas() { return celdas.clone(); }

    /** Obtiene el orden de atención mediante una copia defensiva.
     * @return copia FIFO nueva; tiempo y espacio O(n). Obtener una vez antes del bucle. */
    @Override public Vehiculo[] ordenFifo() { return ordenFifo.clone(); }
}
