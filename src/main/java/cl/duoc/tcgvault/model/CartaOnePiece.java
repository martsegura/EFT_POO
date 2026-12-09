package cl.duoc.tcgvault.model;

import java.time.LocalDate;

/**
 * Carta del juego One Piece.
 * Precio: base x 1,40; si el tipo de carta es Líder se suman $4.000.
 */
public class CartaOnePiece extends Carta {

    public static final String TIPO = "One Piece";

    /** Colores de una carta One Piece. */
    public enum ColorOnePiece {
        ROJO("Rojo"),
        AZUL("Azul"),
        VERDE("Verde"),
        MORADO("Morado"),
        NEGRO("Negro"),
        AMARILLO("Amarillo");

        private final String texto;

        ColorOnePiece(String texto) {
            this.texto = texto;
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    /** Tipos de carta One Piece. */
    public enum TipoOnePiece {
        LIDER("Líder"),
        PERSONAJE("Personaje"),
        EVENTO("Evento"),
        ESCENARIO("Escenario");

        private final String texto;

        TipoOnePiece(String texto) {
            this.texto = texto;
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    private ColorOnePiece colorOnePiece;
    private TipoOnePiece tipoOnePiece;

    public CartaOnePiece(String codigo, String nombre, Rareza rareza, Condicion condicion,
                         int precioBase, LocalDate fechaIngreso, EstadoCarta estado,
                         Coleccionista coleccionista, ColorOnePiece colorOnePiece,
                         TipoOnePiece tipoOnePiece) {
        super(Juego.ONE_PIECE, codigo, nombre, rareza, condicion, precioBase,
                fechaIngreso, estado, coleccionista);
        setColorOnePiece(colorOnePiece);
        setTipoOnePiece(tipoOnePiece);
    }

    public ColorOnePiece getColorOnePiece() {
        return colorOnePiece;
    }

    public void setColorOnePiece(ColorOnePiece colorOnePiece) {
        if (colorOnePiece == null) {
            throw new IllegalArgumentException("Selecciona el color de la carta One Piece.");
        }
        this.colorOnePiece = colorOnePiece;
    }

    public TipoOnePiece getTipoOnePiece() {
        return tipoOnePiece;
    }

    public void setTipoOnePiece(TipoOnePiece tipoOnePiece) {
        if (tipoOnePiece == null) {
            throw new IllegalArgumentException("Selecciona el tipo de carta One Piece.");
        }
        this.tipoOnePiece = tipoOnePiece;
    }

    @Override
    public long calcularPrecioVenta() {
        long total = Math.round(getPrecioBase() * 1.40);
        if (tipoOnePiece == TipoOnePiece.LIDER) {
            total += 4_000;
        }
        return total;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    /**
     * Variante para la vista previa del formulario, donde los campos todavía
     * pueden estar vacíos.
     */
    public static String generarEtiqueta(ColorOnePiece colorOnePiece, TipoOnePiece tipoOnePiece) {
        return TIPO + " · " + (colorOnePiece == null ? "Color por definir" : colorOnePiece)
                + " · " + (tipoOnePiece == null ? "Tipo por definir" : tipoOnePiece);
    }

    @Override
    public String generarEtiqueta() {
        return generarEtiqueta(colorOnePiece, tipoOnePiece);
    }
}
