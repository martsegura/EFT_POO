package cl.duoc.tcgvault.model;

import java.time.LocalDate;

/**
 * Carta del juego Magic.
 * Precio: base x 1,30; si el tipo de carta es Criatura se suman $3.000.
 */
public class CartaMagic extends Carta {

    public static final String TIPO = "Magic";

    /** Colores de una carta Magic. */
    public enum ColorMagic {
        BLANCO("Blanco"),
        AZUL("Azul"),
        NEGRO("Negro"),
        ROJO("Rojo"),
        VERDE("Verde"),
        INCOLORO("Incoloro");

        private final String texto;

        ColorMagic(String texto) {
            this.texto = texto;
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    /** Tipos de carta Magic. */
    public enum TipoMagic {
        CRIATURA("Criatura"),
        INSTANTANEO("Instantáneo"),
        CONJURO("Conjuro"),
        ENCANTAMIENTO("Encantamiento"),
        ARTEFACTO("Artefacto"),
        TIERRA("Tierra");

        private final String texto;

        TipoMagic(String texto) {
            this.texto = texto;
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    private ColorMagic colorMagic;
    private TipoMagic tipoMagic;

    public CartaMagic(String codigo, String nombre, Rareza rareza, Condicion condicion,
                      int precioBase, LocalDate fechaIngreso, EstadoCarta estado,
                      Coleccionista coleccionista, ColorMagic colorMagic, TipoMagic tipoMagic) {
        super(Juego.MAGIC, codigo, nombre, rareza, condicion, precioBase,
                fechaIngreso, estado, coleccionista);
        setColorMagic(colorMagic);
        setTipoMagic(tipoMagic);
    }

    public ColorMagic getColorMagic() {
        return colorMagic;
    }

    public void setColorMagic(ColorMagic colorMagic) {
        if (colorMagic == null) {
            throw new IllegalArgumentException("Selecciona el color de la carta Magic.");
        }
        this.colorMagic = colorMagic;
    }

    public TipoMagic getTipoMagic() {
        return tipoMagic;
    }

    public void setTipoMagic(TipoMagic tipoMagic) {
        if (tipoMagic == null) {
            throw new IllegalArgumentException("Selecciona el tipo de carta Magic.");
        }
        this.tipoMagic = tipoMagic;
    }

    @Override
    public long calcularPrecioVenta() {
        long total = Math.round(getPrecioBase() * 1.30);
        if (tipoMagic == TipoMagic.CRIATURA) {
            total += 3_000;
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
    public static String generarEtiqueta(ColorMagic colorMagic, TipoMagic tipoMagic) {
        return TIPO + " · " + (colorMagic == null ? "Color por definir" : colorMagic)
                + " · " + (tipoMagic == null ? "Tipo por definir" : tipoMagic);
    }

    @Override
    public String generarEtiqueta() {
        return generarEtiqueta(colorMagic, tipoMagic);
    }
}
