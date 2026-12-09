package cl.duoc.tcgvault.dao;

import cl.duoc.tcgvault.model.Coleccionista;

import java.util.List;

/**
 * Operaciones de almacenamiento de coleccionistas.
 */
public interface ColeccionistaDAO {

    /**
     * @return todos los coleccionistas ordenados por nombre.
     */
    List<Coleccionista> obtenerTodos() throws PersistenciaException;

    /**
     * Guarda un coleccionista nuevo. El identificador lo genera la base de datos.
     */
    void insertar(Coleccionista coleccionista) throws PersistenciaException;

    /**
     * Comprueba si un RUT ya está registrado.
     */
    boolean existeRut(String rut) throws PersistenciaException;
}
