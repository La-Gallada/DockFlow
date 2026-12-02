package cr.ulatina.dockflow.demo;

import cr.ulatina.dockflow.servicio.dto.SolicitudRegistro;

/** Dataset ficticio único del contrato v1.0, compartido por carga y simulador. */
public final class DatosDemostracion {
    private DatosDemostracion() { }

    /** Construye el dataset ficticio contractual; tiempo y espacio O(d) para d registros fijos.
     * @return arreglo nuevo de quince solicitudes inmutables, en orden determinista */
    public static SolicitudRegistro[] crearSolicitudes() {
        return new SolicitudRegistro[] {
            new SolicitudRegistro("DF-001", "Carga Norte", "Granos", "08:00", "M-01"),
            new SolicitudRegistro("DF-002", "Carga Sur", "Frutas", "08:05", "M-02"),
            new SolicitudRegistro("DF-003", "Ruta Este", "Papel", "08:10", "M-03"),
            new SolicitudRegistro("DF-004", "Ruta Oeste", "Madera", "08:15", "M-04"),
            new SolicitudRegistro("DF-005", "Puerto Azul", "Envases", "08:20", "M-01"),
            new SolicitudRegistro("DF-006", "Valle Verde", "Verduras", "08:25", "M-02"),
            new SolicitudRegistro("DF-007", "Sierra Clara", "Textiles", "08:30", "M-03"),
            new SolicitudRegistro("DF-008", "Costa Dorada", "Herramientas", "08:35", "M-04"),
            new SolicitudRegistro("DF-009", "Camino Central", "Libros", "08:40", "M-01"),
            new SolicitudRegistro("DF-010", "Transporte Roble", "Cerámica", "08:45", "M-02"),
            new SolicitudRegistro("DF-011", "Transporte Cedro", "Café", "08:50", "M-03"),
            new SolicitudRegistro("DF-012", "Transporte Pino", "Cacao", "08:55", "M-04"),
            new SolicitudRegistro("DF-013", "Ruta del Sol", "Empaques", "09:00", "M-01"),
            new SolicitudRegistro("DF-014", "Ruta de Luna", "Semillas", "09:05", "M-02"),
            new SolicitudRegistro("DF-015", "Patio Horizonte", "Repuestos", "09:10", "M-03")
        };
    }
}
