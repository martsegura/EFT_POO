package cl.duoc.tcgvault.model;

import java.time.LocalDate;

/**
 * Carta del juego Mitos y Leyendas.
 * Precio: base x 1,25; si la raza es Dragón se suman $2.000.
 */
public class CartaMitos extends Carta {

    public static final String TIPO = "Mitos y Leyendas";

    /** Razas de una carta de Mitos y Leyendas. */
    public enum RazaMitos {
        HUMANO("Humano"),
        ELFO("Elfo"),
        ORCO("Orco"),
        DRAGON("Dragón"),
        BESTIA("Bestia"),
        OTRO("Otro");

        private final String texto;

        RazaMitos(String texto) {
            this.texto = texto;
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    /** Tipos de carta de Mitos y Leyendas. */
    public enum TipoMitos {
        ALIADO("Aliado"),
        TOTEM("Tótem"),
        TALISMAN("Talismán"),
        ARMA("Arma");

        private final String texto;

        TipoMitos(String texto) {
            this.texto = texto;
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    private RazaMitos razaMitos;
    private TipoMitos tipoMitos;

    public CartaMitos(String codigo, String nombre, Rareza rareza, Condicion condicion,
                      int precioBase, LocalDate fechaIngreso, EstadoCarta estado,
                      Coleccionista coleccionista, RazaMitos razaMitos, TipoMitos tipoMitos) {
        super(Juego.MITOS, codigo, nombre, rareza, condicion, precioBase,
                fechaIngreso, estado, coleccionista);
        setRazaMitos(razaMitos);
        setTipoMitos(tipoMitos);
    }

    public RazaMitos getRazaMitos() {
        return razaMitos;
    }

    public void setRazaMitos(RazaMitos razaMitos) {
        if (razaMitos == null) {
            throw new IllegalArgumentException("Selecciona la raza de la carta de Mitos y Leyendas.");
        }
        this.razaMitos = razaMitos;
    }

    public TipoMitos getTipoMitos() {
        return tipoMitos;
    }

    public void setTipoMitos(TipoMitos tipoMitos) {
        if (tipoMitos == null) {
            throw new IllegalArgumentException("Selecciona el tipo de carta de Mitos y Leyendas.");
        }
        this.tipoMitos = tipoMitos;
    }

    @Override
    public long calcularPrecioVenta() {
        long total = Math.round(getPrecioBase() * 1.25);
        if (razaMitos == RazaMitos.DRAGON) {
            total += 2_000;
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
    public static String generarEtiqueta(RazaMitos razaMitos, TipoMitos tipoMitos) {
        return TIPO + " · " + (razaMitos == null ? "Raza por definir" : razaMitos)
                + " · " + (tipoMitos == null ? "Tipo por definir" : tipoMitos);
    }

    @Override
    public String generarEtiqueta() {
        return generarEtiqueta(razaMitos, tipoMitos);
    }
}
