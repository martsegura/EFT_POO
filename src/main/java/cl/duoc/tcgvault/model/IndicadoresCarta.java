package cl.duoc.tcgvault.model;

import java.util.Collection;

/**
 * Cálculos de los indicadores permanentes de la vista principal (I4).
 * Se alimentan de todas las cartas registradas, no de la tabla filtrada.
 */
public final class IndicadoresCarta {

    private IndicadoresCarta() {
    }

    public static int contar(Collection<Carta> cartas) {
        return cartas == null ? 0 : cartas.size();
    }

    public static long sumarPrecioCalculado(Collection<Carta> cartas) {
        if (cartas == null) {
            return 0L;
        }
        long suma = 0L;
        for (Carta carta : cartas) {
            suma += carta.calcularPrecioVenta();
        }
        return suma;
    }
}
