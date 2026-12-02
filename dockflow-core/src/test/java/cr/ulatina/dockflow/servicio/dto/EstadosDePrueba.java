package cr.ulatina.dockflow.servicio.dto;

import cr.ulatina.dockflow.modelo.Vehiculo;
import java.time.LocalTime;

/** Fixtures de snapshots, sin servicio ni simulador ficticios. */
final class EstadosDePrueba {
    private EstadosDePrueba() { }
    static Vehiculo vehiculo(char letra) {
        return new Vehiculo(letra + "-01", "Carga ficticia", "Granos", LocalTime.of(8, 0), "M-01");
    }
    static EstadoPatio estado(String fisico, String fifo, int frente, int fin, int ultimo) {
        CeldaArreglo[] celdas = new CeldaArreglo[fisico.length()];
        Vehiculo[] orden = new Vehiculo[fifo.length()];
        for (int k = 0; k < orden.length; k++) orden[k] = vehiculo(fifo.charAt(k));
        for (int i = 0; i < celdas.length; i++) {
            char letra = fisico.charAt(i);
            boolean ocupada = letra != '-';
            celdas[i] = new CeldaArreglo(i, ocupada ? vehiculo(letra) : null, ocupada,
                    i == frente, i == fin, i == ultimo, ocupada ? fifo.indexOf(letra) : -1);
        }
        return new EstadoPatio(fisico.length(), fifo.length(), fisico.length() - fifo.length(),
                frente, fin, ultimo, fifo.length() == fisico.length(), fifo.isEmpty(), celdas, orden, 0);
    }
    static EstadoPatio vacio() { return estado("---", "", 0, 0, -1); }

    static final class Borrador {
        int c = 3, n = 2, libres = 1, frente = 0, fin = 2, ultimo = 1, total = 0;
        boolean llena = false, vacia = false;
        CeldaArreglo[] celdas = estado("AB-", "AB", 0, 2, 1).celdas();
        Vehiculo[] fifo = {vehiculo('A'), vehiculo('B')};
        EstadoPatio construir() {
            return new EstadoPatio(c, n, libres, frente, fin, ultimo, llena, vacia, celdas, fifo, total);
        }
    }
}
