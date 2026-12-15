package cl.duoc.tcgvault.model;

/**
 * Se lanza cuando una operación dejaría a un coleccionista por sobre el
 * límite de cartas permitido por la variante R2.
 * Es una excepción de negocio: no representa un fallo de conexión.
 */
public class LimiteColeccionistaException extends RuntimeException {

    public LimiteColeccionistaException(String mensaje) {
        super(mensaje);
    }
}
