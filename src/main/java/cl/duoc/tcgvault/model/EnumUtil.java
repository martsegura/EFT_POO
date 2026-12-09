package cl.duoc.tcgvault.model;

/**
 * Convierte el texto almacenado en la base de datos al valor del enumerado
 * que lo representa. La comparación no distingue mayúsculas.
 */
public final class EnumUtil {

    private EnumUtil() {
    }

    public static <E extends Enum<E>> E desdeTexto(Class<E> clase, String texto) {
        if (texto != null) {
            String buscado = texto.trim();
            for (E valor : clase.getEnumConstants()) {
                if (valor.name().equalsIgnoreCase(buscado)
                        || valor.toString().equalsIgnoreCase(buscado)) {
                    return valor;
                }
            }
        }
        throw new IllegalArgumentException("Valor no reconocido: " + texto);
    }
}
