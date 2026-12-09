package cl.duoc.tcgvault.model;

/**
 * Rarezas admitidas para una carta.
 */
public enum Rareza {

    COMUN("Común"),
    POCO_COMUN("Poco común"),
    RARA("Rara"),
    ULTRA_RARA("Ultra rara"),
    SECRETA("Secreta");

    private final String texto;

    Rareza(String texto) {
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
