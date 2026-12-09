package cl.duoc.tcgvault.dao;

import cl.duoc.tcgvault.model.Carta;

import java.util.List;

/**
 * Operaciones de almacenamiento de cartas que utiliza la ventana.
 */
public interface CartaDAO {

    /**
     * @return todas las cartas con sus datos y el coleccionista asociado.
     */
    List<Carta> obtenerTodas() throws PersistenciaException;

    /**
     * Guarda una carta nueva. El identificador lo genera la base de datos.
     */
    void insertar(Carta carta) throws PersistenciaException;

    /**
     * Modifica los datos de la carta que tiene el mismo identificador.
     */
    void actualizar(Carta carta) throws PersistenciaException;

    /**
     * Elimina la carta con el identificador indicado.
     */
    void eliminar(int id) throws PersistenciaException;

    /**
     * Comprueba si un código ya está ocupado por otra carta.
     *
     * @param codigo    código que se desea verificar
     * @param idExcluir identificador que no debe considerarse (0 al crear)
     * @return true si el código ya existe
     */
    boolean existeCodigo(String codigo, int idExcluir) throws PersistenciaException;
}
