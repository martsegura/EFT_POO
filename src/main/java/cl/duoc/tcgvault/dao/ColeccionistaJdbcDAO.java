package cl.duoc.tcgvault.dao;

import cl.duoc.tcgvault.conexion.ConexionBD;
import cl.duoc.tcgvault.model.Coleccionista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de ColeccionistaDAO sobre la tabla coleccionista.
 */
public class ColeccionistaJdbcDAO implements ColeccionistaDAO {

    private static final String SQL_LEER =
            "SELECT id, rut, nombre, telefono, correo FROM coleccionista ORDER BY nombre";

    private static final String SQL_INSERTAR =
            "INSERT INTO coleccionista (rut, nombre, telefono, correo) VALUES (?, ?, ?, ?)";

    private static final String SQL_EXISTE_RUT =
            "SELECT 1 FROM coleccionista WHERE rut = ? LIMIT 1";

    @Override
    public List<Coleccionista> obtenerTodos() throws PersistenciaException {
        List<Coleccionista> coleccionistas = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LEER);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                coleccionistas.add(new Coleccionista(
                        rs.getInt("id"),
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("correo")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener los coleccionistas.", e);
        }
        return coleccionistas;
    }

    @Override
    public void insertar(Coleccionista coleccionista) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, coleccionista.getRut());
            ps.setString(2, coleccionista.getNombre());
            ps.setString(3, coleccionista.getTelefono());
            ps.setString(4, coleccionista.getCorreo());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    coleccionista.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible registrar al coleccionista " + coleccionista.getNombre() + ".", e);
        }
    }

    @Override
    public boolean existeRut(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTE_RUT)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible verificar el RUT del coleccionista.", e);
        }
    }
}
