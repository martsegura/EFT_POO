package cl.duoc.tcgvault.model;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Representa una carta coleccionable de la tienda.
 * Reúne los datos comunes y delega en cada juego el cálculo del precio
 * de venta sugerido y la etiqueta descriptiva.
 * <p>
 * El código y el juego no cambian después de crear la carta. Los demás datos
 * se validan en sus métodos set y rechazan valores inválidos con
 * IllegalArgumentException.
 */
public abstract class Carta implements Etiquetable {

    private static final int NOMBRE_MIN = 2;
    private static final int NOMBRE_MAX = 80;
    private static final int PRECIO_BASE_MIN = 1_000;
    private static final int PRECIO_BASE_MAX = 10_000_000;
    private static final String SUFIJO_CODIGO_REGEX = "-\\d{4}";

    private int id;
    private final String codigo;
    private final Juego juego;
    private String nombre;
    private Rareza rareza;
    private Condicion condicion;
    private int precioBase;
    private LocalDate fechaIngreso;
    private EstadoCarta estado;
    private Coleccionista coleccionista;

    protected Carta(Juego juego, String codigo, String nombre, Rareza rareza, Condicion condicion,
                    int precioBase, LocalDate fechaIngreso, EstadoCarta estado,
                    Coleccionista coleccionista) {
        if (juego == null) {
            throw new IllegalArgumentException("Selecciona un juego válido.");
        }
        this.juego = juego;
        this.codigo = validarCodigo(codigo, juego);
        setNombre(nombre);
        setRareza(rareza);
        setCondicion(condicion);
        setPrecioBase(precioBase);
        setFechaIngreso(fechaIngreso);
        setEstado(estado);
        setColeccionista(coleccionista);
    }

    private static String validarCodigo(String codigo, Juego juego) {
        String limpio = codigo == null ? "" : codigo.trim().toUpperCase(Locale.ROOT);
        if (!limpio.matches(juego.getPrefijo() + SUFIJO_CODIGO_REGEX)) {
            throw new IllegalArgumentException(
                    "El código debe tener el formato " + juego.getPrefijo() + "-0001.");
        }
        return limpio;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public Juego getJuego() {
        return juego;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        String limpio = nombre == null ? "" : nombre.trim();
        if (limpio.length() < NOMBRE_MIN || limpio.length() > NOMBRE_MAX) {
            throw new IllegalArgumentException("El nombre debe tener entre 2 y 80 caracteres.");
        }
        this.nombre = limpio;
    }

    public Rareza getRareza() {
        return rareza;
    }

    public void setRareza(Rareza rareza) {
        if (rareza == null) {
            throw new IllegalArgumentException("Selecciona una rareza válida.");
        }
        this.rareza = rareza;
    }

    public Condicion getCondicion() {
        return condicion;
    }

    public void setCondicion(Condicion condicion) {
        if (condicion == null) {
            throw new IllegalArgumentException("Selecciona una condición válida.");
        }
        this.condicion = condicion;
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(int precioBase) {
        if (precioBase < PRECIO_BASE_MIN || precioBase > PRECIO_BASE_MAX) {
            throw new IllegalArgumentException("El precio base debe estar entre $1.000 y $10.000.000.");
        }
        this.precioBase = precioBase;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        if (fechaIngreso == null) {
            throw new IllegalArgumentException("La fecha de ingreso es obligatoria.");
        }
        if (fechaIngreso.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de ingreso no puede ser posterior a hoy.");
        }
        this.fechaIngreso = fechaIngreso;
    }

    public EstadoCarta getEstado() {
        return estado;
    }

    public void setEstado(EstadoCarta estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Selecciona un estado válido.");
        }
        this.estado = estado;
    }

    public Coleccionista getColeccionista() {
        return coleccionista;
    }

    public void setColeccionista(Coleccionista coleccionista) {
        if (coleccionista == null) {
            throw new IllegalArgumentException("Selecciona o registra un coleccionista.");
        }
        this.coleccionista = coleccionista;
    }

    /**
     * Calcula el precio de venta sugerido según la regla del juego.
     *
     * @return precio en pesos, redondeado al peso entero
     */
    public abstract long calcularPrecioVenta();

    /**
     * @return nombre legible del juego de la carta
     */
    public abstract String getTipo();

    @Override
    public abstract String generarEtiqueta();

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
