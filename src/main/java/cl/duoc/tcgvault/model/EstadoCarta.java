package cl.duoc.tcgvault.model;

/**
 * Estados por los que pasa una carta, en orden.
 * Una carta nueva siempre se registra en el primer estado.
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

    @Override
    public String toString() {
        return texto;
    }
}
