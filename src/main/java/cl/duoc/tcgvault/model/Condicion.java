package cl.duoc.tcgvault.model;

/**
 * Estados de conservación que se aceptan para una carta.
 */
public enum Condicion {

    MINT("Mint"),
    NEAR_MINT("Near Mint"),
    EXCELENTE("Excelente"),
    BUENA("Buena"),
    JUGADA("Jugada");

    private final String texto;

    Condicion(String texto) {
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
