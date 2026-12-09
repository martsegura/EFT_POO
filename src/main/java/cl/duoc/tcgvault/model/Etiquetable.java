package cl.duoc.tcgvault.model;

/**
 * Contrato común para obtener un resumen breve de una carta.
 */
public interface Etiquetable {

    /**
     * @return texto corto que combina el juego con los datos propios del tipo.
     */
    String generarEtiqueta();
}
