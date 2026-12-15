package cl.duoc.tcgvault.model;

/**
 * Regla R2: un coleccionista puede tener como máximo tres cartas registradas.
 * <p>
 * La regla se expresa como una función pura para poder probarla sin base de
 * datos. El DAO es quien obtiene la cantidad real dentro de una transacción
 * y luego invoca esta validación.
 */
public final class ReglaLimiteColeccionista {

    public static final int LIMITE = 3;

    private ReglaLimiteColeccionista() {
    }

    /**
     * Valida que se pueda agregar una carta al coleccionista indicado.
     *
     * @param cartasActuales cantidad de cartas que ya quedarían en el
     *                       coleccionista sin contar la carta que se guarda
     * @param nombre         nombre del coleccionista para el mensaje
     * @throws LimiteColeccionistaException si agregar la carta supera el límite
     */
    public static void validar(int cartasActuales, String nombre) {
        if (cartasActuales < 0) {
            throw new IllegalArgumentException("La cantidad de cartas no puede ser negativa.");
        }
        if (cartasActuales >= LIMITE) {
            String quien = nombre == null || nombre.isBlank() ? "El coleccionista" : nombre;
            throw new LimiteColeccionistaException(
                    "No se puede guardar la carta: " + quien + " ya tiene " + LIMITE
                            + " cartas registradas y el límite es de " + LIMITE
                            + " cartas por coleccionista (R2).");
        }
    }
}
