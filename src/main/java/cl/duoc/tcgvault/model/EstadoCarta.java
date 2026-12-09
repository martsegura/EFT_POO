package cl.duoc.tcgvault.model;

/**
 * Estados por los que pasa una carta, en orden.
 * La regla R1 solo permite avanzar al estado siguiente.
 */
public enum EstadoCarta {

    RECIBIDA("Recibida"),
    EN_VITRINA("En vitrina"),
    VENDIDA("Vendida");

    private final String texto;

    EstadoCarta(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }

    /**
     * @return el estado que sigue en la secuencia, o null si ya es el último.
     */
    public EstadoCarta siguiente() {
        return switch (this) {
            case RECIBIDA -> EN_VITRINA;
            case EN_VITRINA -> VENDIDA;
            case VENDIDA -> null;
        };
    }

    @Override
    public String toString() {
        return texto;
    }
}
