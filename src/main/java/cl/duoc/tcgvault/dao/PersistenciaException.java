package cl.duoc.tcgvault.dao;

/**
 * Error de almacenamiento. Su mensaje se muestra en el área de mensajes
 * de la ventana principal.
 */
public class PersistenciaException extends Exception {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
