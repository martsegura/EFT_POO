package cl.duoc.tcgvault.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Datos de conexión a la base de datos de TCG Vault.
 * Ninguna otra clase debe repetir estas credenciales.
 */
public class ConexionBD {

    // Cambia el usuario y la clave según tu instalación local de MySQL.
    private static final String URL =
            "jdbc:mysql://localhost:3306/tcgvault"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
    private static final String USUARIO = "root";
    private static final String CLAVE = "toor";

    private ConexionBD() {
    }

    /**
     * @return una conexión abierta. Quien la utiliza debe cerrarla.
     * @throws SQLException si no es posible conectarse.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
