package cr.ulatina.dockflow.ui;

import cr.ulatina.dockflow.servicio.dto.CeldaArreglo;
import cr.ulatina.dockflow.servicio.dto.EstadoPatio;

/** Diferencia inmutable de presentación; no ejecuta ni valida operaciones de negocio. */
record CircularChange(int inserted, int removed, boolean frontWrapped, boolean endWrapped) {
    static CircularChange between(EstadoPatio before, EstadoPatio after, boolean success) {
        if (!success || before == null || before.capacidad() != after.capacidad())
            return new CircularChange(-1, -1, false, false);
        CeldaArreglo[] oldCells = before.celdas();
        CeldaArreglo[] newCells = after.celdas();
        return between(before, after, oldCells, newCells);
    }
    static CircularChange between(EstadoPatio before, EstadoPatio after,
            CeldaArreglo[] oldCells, CeldaArreglo[] newCells) {
        int inserted = -1, removed = -1;
        int arrivals = 0, departures = 0;
        for (int i = 0; i < oldCells.length; i++) {
            if (!oldCells[i].ocupada() && newCells[i].ocupada()) { inserted = i; arrivals++; }
            if (oldCells[i].ocupada() && !newCells[i].ocupada()) { removed = i; departures++; }
        }
        boolean arrival = arrivals == 1 && departures == 0 && after.cantidad() == before.cantidad() + 1;
        boolean departure = departures == 1 && arrivals == 0 && after.cantidad() == before.cantidad() - 1;
        return new CircularChange(arrival ? inserted : -1, departure ? removed : -1,
                departure && after.frente() == 0 && before.frente() == before.capacidad() - 1,
                arrival && after.fin() == 0 && before.fin() == before.capacidad() - 1);
    }
}
