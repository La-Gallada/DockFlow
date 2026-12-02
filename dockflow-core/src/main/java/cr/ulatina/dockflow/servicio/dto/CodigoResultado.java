package cr.ulatina.dockflow.servicio.dto;

/** Códigos cerrados de negocio; no representan excepciones de programación. */
public enum CodigoResultado {
    /** ok. */
    OK,
    /** cola llena. */
    COLA_LLENA,
    /** cola vacia. */
    COLA_VACIA,
    /** placa duplicada. */
    PLACA_DUPLICADA,
    /** datos invalidos. */
    DATOS_INVALIDOS,
    /** no encontrado. */
    NO_ENCONTRADO,
    /** capacidad invalida. */
    CAPACIDAD_INVALIDA
}
