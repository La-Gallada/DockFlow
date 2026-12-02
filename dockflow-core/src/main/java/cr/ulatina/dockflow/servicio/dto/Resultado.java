package cr.ulatina.dockflow.servicio.dto;

/**
 * Resultado genérico con snapshot posterior y errores copiados.
 * El constructor no infiere T ni operación; OK/null es válido en el constructor.
 * Use ok para éxitos con valor y okSinValor para Void. La coherencia valor/estado
 * de cada operación la garantiza el servicio y sus pruebas. Un T arbitrario no es necesariamente inmutable.
 * @param <T> tipo del valor
 * @param exito equivale a codigo == OK
 * @param codigo código no nulo
 * @param mensaje texto no nulo ni blank
 * @param valor null en fallos; OK/null permitido por borrado de tipos
 * @param errores sin nulls, ordenados por campo y sin duplicados
 * @param estado snapshot posterior no nulo
 */
public record Resultado<T>(boolean exito, CodigoResultado codigo, String mensaje, T valor,
                           ErrorCampo[] errores, EstadoPatio estado) {
    /**
     * Copia y valida errores en O(e).
     * @throws IllegalArgumentException si se viola una invariante genérica
     */
    public Resultado {
        ValidacionDto.exigir(codigo != null, "El código es obligatorio.");
        ValidacionDto.mensaje(mensaje);
        ValidacionDto.exigir(estado != null, "El estado es obligatorio.");
        ValidacionDto.exigir(exito == (codigo == CodigoResultado.OK), "Éxito y código incoherentes.");
        ValidacionDto.exigir(exito || valor == null, "Un rechazo no puede tener valor.");
        ValidacionDto.exigir(errores != null, "El arreglo de errores es obligatorio.");
        errores = errores.clone();
        ValidacionDto.exigir(codigo == CodigoResultado.DATOS_INVALIDOS || errores.length == 0,
                "Sólo DATOS_INVALIDOS permite errores de campo.");
        int anterior = -1;
        for (ErrorCampo error : errores) {
            ValidacionDto.exigir(error != null, "Error de campo nulo.");
            int actual = error.campo().ordinal();
            ValidacionDto.exigir(actual > anterior, "Errores desordenados o duplicados.");
            anterior = actual;
        }
    }

    /** Obtiene los errores mediante una copia defensiva.
     * @return copia defensiva nueva; tiempo y espacio O(e). Guardarla antes de iterar. */
    @Override public ErrorCampo[] errores() { return errores.clone(); }

    /**
     * Construye éxito con valor obligatorio.
     * @param valor valor no nulo
     * @param mensaje mensaje no blank
     * @param estado snapshot no nulo
     * @param <T> tipo del valor
     * @return resultado OK
     * @throws IllegalArgumentException ante valor null u otra invariante inválida
     */
    public static <T> Resultado<T> ok(T valor, String mensaje, EstadoPatio estado) {
        ValidacionDto.exigir(valor != null, "El valor de OK es obligatorio.");
        return new Resultado<>(true, CodigoResultado.OK, mensaje, valor, new ErrorCampo[0], estado);
    }

    /**
     * Construye éxito sin valor para operaciones Void.
     * @throws IllegalArgumentException si mensaje o estado son inválidos
     * @param mensaje texto no blank
     * @param estado snapshot no nulo
     * @return éxito Void cuyo valor es null
     */
    public static Resultado<Void> okSinValor(String mensaje, EstadoPatio estado) {
        return new Resultado<>(true, CodigoResultado.OK, mensaje, null, new ErrorCampo[0], estado);
    }

    /**
     * Construye rechazo sin valor ni errores de campo.
     * @throws IllegalArgumentException si código, mensaje o estado son inválidos
     * @param codigo código de rechazo, nunca OK ni null
     * @param mensaje texto no blank
     * @param estado snapshot no nulo
     * @param <T> tipo esperado por la operación
     * @return rechazo con valor null y errores vacíos; admite DATOS_INVALIDOS
     */
    public static <T> Resultado<T> rechazo(CodigoResultado codigo, String mensaje, EstadoPatio estado) {
        ValidacionDto.exigir(codigo != CodigoResultado.OK, "rechazo no acepta OK.");
        return new Resultado<>(false, codigo, mensaje, null, new ErrorCampo[0], estado);
    }

    /**
     * Construye un rechazo de validación y copia los errores en O(e).
     * @throws IllegalArgumentException ante errores, mensaje o estado inválidos
     * @param errores errores ordenados, no nulos; vacío para solicitud null
     * @param mensaje texto no blank
     * @param estado snapshot no nulo
     * @param <T> tipo esperado por la operación
     * @return DATOS_INVALIDOS con copia de errores
     */
    public static <T> Resultado<T> datosInvalidos(ErrorCampo[] errores, String mensaje, EstadoPatio estado) {
        return new Resultado<>(false, CodigoResultado.DATOS_INVALIDOS, mensaje, null, errores, estado);
    }
}
