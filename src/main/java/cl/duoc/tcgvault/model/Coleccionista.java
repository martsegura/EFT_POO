package cl.duoc.tcgvault.model;

import java.util.regex.Pattern;

/**
 * Persona que entrega cartas en consignación.
 * El identificador vale 0 mientras el coleccionista no ha sido almacenado.
 */
public class Coleccionista {

    private static final Pattern FORMATO_RUT = Pattern.compile("\\d{1,2}\\.\\d{3}\\.\\d{3}-[\\dKk]");
    private static final Pattern FORMATO_TELEFONO = Pattern.compile("\\d{9}");
    private static final Pattern FORMATO_CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final int NOMBRE_MIN = 3;
    private static final int NOMBRE_MAX = 60;

    private int id;
    private String rut;
    private String nombre;
    private String telefono;
    private String correo;

    public Coleccionista(String rut, String nombre, String telefono, String correo) {
        this(0, rut, nombre, telefono, correo);
    }

    public Coleccionista(int id, String rut, String nombre, String telefono, String correo) {
        setId(id);
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
        setCorreo(correo);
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

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        String limpio = rut == null ? "" : rut.trim().toUpperCase();
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException("El RUT del coleccionista es obligatorio.");
        }
        if (!FORMATO_RUT.matcher(limpio).matches()) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12.345.678-9.");
        }
        this.rut = limpio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        String limpio = nombre == null ? "" : nombre.trim();
        if (limpio.length() < NOMBRE_MIN || limpio.length() > NOMBRE_MAX) {
            throw new IllegalArgumentException("El nombre del coleccionista debe tener entre 3 y 60 caracteres.");
        }
        this.nombre = limpio;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        String limpio = telefono == null ? "" : telefono.trim();
        if (!FORMATO_TELEFONO.matcher(limpio).matches()) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        }
        this.telefono = limpio;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        String limpio = correo == null ? "" : correo.trim();
        if (!limpio.isEmpty() && !FORMATO_CORREO.matcher(limpio).matches()) {
            throw new IllegalArgumentException("El correo no tiene un formato válido.");
        }
        this.correo = limpio;
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
