package cr.ulatina.dockflow.servicio;

import cr.ulatina.dockflow.modelo.Vehiculo;
import cr.ulatina.dockflow.servicio.dto.RegistroAtencion;
import cr.ulatina.dockflow.servicio.dto.ReporteAtendidos;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Arreglo auxiliar manual para RF-06, independiente del motor FIFO.
 * Conserva crecimiento original por duplicación desde 16. Agregado O(1) amortizado,
 * expansión individual O(h), memoria O(h). Aceptación docente R-12 pendiente.
 */
final class HistorialAtenciones {
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT);
    private RegistroAtencion[] atendidos = new RegistroAtencion[16];
    private int totalAtendidos;

    int total() { return totalAtendidos; }

    void registrarAtendido(Vehiculo vehiculo, int indiceFisico) {
        if (totalAtendidos == atendidos.length) {
            RegistroAtencion[] nuevoArreglo = new RegistroAtencion[atendidos.length * 2];
            for (int i = 0; i < totalAtendidos; i++) {
                nuevoArreglo[i] = atendidos[i];
            }
            atendidos = nuevoArreglo;
        }
        atendidos[totalAtendidos] = new RegistroAtencion(totalAtendidos + 1, vehiculo, indiceFisico);
        totalAtendidos++;
    }

    /** Snapshot y texto determinista O(h), con campos acotados; LF y escapes contractuales. */
    ReporteAtendidos generarReporte() {
        RegistroAtencion[] copia = new RegistroAtencion[totalAtendidos];
        StringBuilder sb = new StringBuilder("REPORTE DE ATENDIDOS\nTotal: ").append(totalAtendidos).append('\n');
        if (totalAtendidos == 0) sb.append("Sin atenciones.\n");
        for (int i = 0; i < totalAtendidos; i++) {
            RegistroAtencion r = atendidos[i];
            copia[i] = r;
            Vehiculo v = r.vehiculo();
            sb.append(r.orden()).append(" | ").append(escapar(v.getPlaca()))
                .append(" | ").append(escapar(v.getTransportista()))
                .append(" | ").append(escapar(v.getMercancia()))
                .append(" | ").append(v.getHoraLlegada().format(HORA))
                .append(" | ").append(escapar(v.getMuelleSolicitado()))
                .append(" | ").append(r.indiceFisicoLiberado()).append('\n');
        }
        return new ReporteAtendidos(totalAtendidos, copia, sb.toString());
    }

    private static String escapar(String texto) {
        return texto.replace("\\", "\\\\").replace("|", "\\|");
    }
}
