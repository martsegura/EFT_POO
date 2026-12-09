package cl.duoc.tcgvault.model;

import java.time.LocalDate;

/**
 * Carta del juego Pokémon.
 * Precio: base x 1,35; si la rareza es Ultra rara o Secreta se suma un 10 % del base.
 */
public class CartaPokemon extends Carta {

    public static final String TIPO = "Pokémon";

    /** Tipos de energía que puede tener una carta Pokémon. */
    public enum TipoPokemon {
        FUEGO("Fuego"),
        AGUA("Agua"),
        PLANTA("Planta"),
        ELECTRICO("Eléctrico"),
        PSIQUICO("Psíquico"),
        LUCHA("Lucha"),
        OSCURO("Oscuro"),
        METAL("Metal"),
        DRAGON("Dragón"),
        INCOLORO("Incoloro");

        private final String texto;

        TipoPokemon(String texto) {
            this.texto = texto;
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    /** Etapa de evolución de la carta. */
    public enum EtapaPokemon {
        BASICA("Básica"),
        EVOLUCION("Evolución");

        private final String texto;

        EtapaPokemon(String texto) {
            this.texto = texto;
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    private TipoPokemon tipoPokemon;
    private EtapaPokemon etapa;

    public CartaPokemon(String codigo, String nombre, Rareza rareza, Condicion condicion,
                        int precioBase, LocalDate fechaIngreso, EstadoCarta estado,
                        Coleccionista coleccionista, TipoPokemon tipoPokemon, EtapaPokemon etapa) {
        super(Juego.POKEMON, codigo, nombre, rareza, condicion, precioBase,
                fechaIngreso, estado, coleccionista);
        setTipoPokemon(tipoPokemon);
        setEtapa(etapa);
    }

    public TipoPokemon getTipoPokemon() {
        return tipoPokemon;
    }

    public void setTipoPokemon(TipoPokemon tipoPokemon) {
        if (tipoPokemon == null) {
            throw new IllegalArgumentException("Selecciona el tipo de Pokémon.");
        }
        this.tipoPokemon = tipoPokemon;
    }

    public EtapaPokemon getEtapa() {
        return etapa;
    }

    public void setEtapa(EtapaPokemon etapa) {
        if (etapa == null) {
            throw new IllegalArgumentException("Selecciona la etapa de la carta Pokémon.");
        }
        this.etapa = etapa;
    }

    @Override
    public long calcularPrecioVenta() {
        long total = Math.round(getPrecioBase() * 1.35);
        if (getRareza() == Rareza.ULTRA_RARA || getRareza() == Rareza.SECRETA) {
            total += Math.round(getPrecioBase() * 0.10);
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
    public static String generarEtiqueta(TipoPokemon tipoPokemon, EtapaPokemon etapa) {
        return TIPO + " · " + (tipoPokemon == null ? "Tipo por definir" : tipoPokemon)
                + " · " + (etapa == null ? "Etapa por definir" : etapa);
    }

    @Override
    public String generarEtiqueta() {
        return generarEtiqueta(tipoPokemon, etapa);
    }
}
