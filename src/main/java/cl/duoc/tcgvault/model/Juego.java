package cl.duoc.tcgvault.model;

/**
 * Juegos que atiende la tienda. El prefijo se usa en el código de la carta
 * y el nombre se muestra en la interfaz.
 */
public enum Juego {

    POKEMON("PKM", "Pokémon"),
    MAGIC("MTG", "Magic"),
    MITOS("MYL", "Mitos y Leyendas"),
    ONE_PIECE("OPC", "One Piece");

    private final String prefijo;
    private final String nombre;

    Juego(String prefijo, String nombre) {
        this.prefijo = prefijo;
        this.nombre = nombre;
    }

    public String getPrefijo() {
        return prefijo;
    }

    public String getNombre() {
        return nombre;
    }

    public static Juego desdeCodigo(String codigo) {
        if (codigo != null) {
            for (Juego juego : values()) {
                if (juego.prefijo.equalsIgnoreCase(codigo.trim())) {
                    return juego;
                }
            }
        }
        throw new IllegalArgumentException("Juego no reconocido: " + codigo);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
