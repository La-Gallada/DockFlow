package cr.ulatina.dockflow.servicio.dto;

/**
 * Reporte copiado. El formato exacto de texto y su correspondencia se prueban en M06.
 * @param total número no negativo de registros
 * @param registros historial cronológico sin nulls y orden consecutivo desde uno
 * @param textoPlano texto no nulo, elaborado por el servicio
 */
public record ReporteAtendidos(int total, RegistroAtencion[] registros, String textoPlano) {
    /** Copia/validación O(h). @throws IllegalArgumentException ante estructura inválida */
    public ReporteAtendidos {
        ValidacionDto.exigir(total >= 0 && registros != null && textoPlano != null,
                "Datos de reporte obligatorios o total inválido.");
        ValidacionDto.exigir(registros.length == total, "Total y registros incoherentes.");
        registros = registros.clone();
        for (int i = 0; i < total; i++) {
            ValidacionDto.exigir(registros[i] != null && registros[i].orden() == i + 1,
                    "Orden cronológico incoherente.");
        }
    }

    /** Obtiene los registros cronológicos mediante una copia defensiva.
     * @return copia nueva; tiempo y espacio O(h). Guardar antes de iterar para evitar O(h²). */
    @Override public RegistroAtencion[] registros() { return registros.clone(); }
}
