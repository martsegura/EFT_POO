package cl.duoc.tcgvault.dao;

import cl.duoc.tcgvault.conexion.ConexionBD;
import cl.duoc.tcgvault.model.Carta;
import cl.duoc.tcgvault.model.CartaMagic;
import cl.duoc.tcgvault.model.CartaMitos;
import cl.duoc.tcgvault.model.CartaPokemon;
import cl.duoc.tcgvault.model.Coleccionista;
import cl.duoc.tcgvault.model.Condicion;
import cl.duoc.tcgvault.model.EnumUtil;
import cl.duoc.tcgvault.model.EstadoCarta;
import cl.duoc.tcgvault.model.Juego;
import cl.duoc.tcgvault.model.Rareza;
import cl.duoc.tcgvault.model.ReglaLimiteColeccionista;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de CartaDAO sobre el esquema normalizado:
 * carta contiene los datos comunes y carta_pokemon, carta_magic y
 * carta_mitos contienen los datos propios de cada juego.
 * <p>
 * La carta y su detalle se escriben siempre dentro de una misma transacción.
 */
public class CartaJdbcDAO implements CartaDAO {

    private static final String SQL_LEER =
            "SELECT c.id, c.codigo, c.nombre, c.juego, c.rareza, c.condicion, "
            + "c.precio_base, c.fecha_ingreso, c.estado, c.coleccionista_id, "
            + "cp.tipo_pokemon, cp.etapa_pokemon, "
            + "cm.color_magic, cm.tipo_magic, "
            + "cml.raza_mitos, cml.tipo_mitos, "
            + "col.rut AS col_rut, col.nombre AS col_nombre, "
            + "col.telefono AS col_telefono, col.correo AS col_correo "
            + "FROM carta c "
            + "INNER JOIN coleccionista col ON col.id = c.coleccionista_id "
            + "LEFT JOIN carta_pokemon cp ON cp.carta_id = c.id "
            + "LEFT JOIN carta_magic cm ON cm.carta_id = c.id "
            + "LEFT JOIN carta_mitos cml ON cml.carta_id = c.id "
            + "ORDER BY c.id";

    private static final String SQL_INSERTAR_CARTA =
            "INSERT INTO carta (codigo, nombre, juego, rareza, condicion, precio_base, "
            + "fecha_ingreso, estado, coleccionista_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR_CARTA =
            "UPDATE carta SET codigo = ?, nombre = ?, juego = ?, rareza = ?, condicion = ?, "
            + "precio_base = ?, fecha_ingreso = ?, estado = ?, coleccionista_id = ? WHERE id = ?";

    private static final String SQL_INSERTAR_POKEMON =
            "INSERT INTO carta_pokemon (carta_id, tipo_pokemon, etapa_pokemon) VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR_POKEMON =
            "UPDATE carta_pokemon SET tipo_pokemon = ?, etapa_pokemon = ? WHERE carta_id = ?";

    private static final String SQL_INSERTAR_MAGIC =
            "INSERT INTO carta_magic (carta_id, color_magic, tipo_magic) VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR_MAGIC =
            "UPDATE carta_magic SET color_magic = ?, tipo_magic = ? WHERE carta_id = ?";

    private static final String SQL_INSERTAR_MITOS =
            "INSERT INTO carta_mitos (carta_id, raza_mitos, tipo_mitos) VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR_MITOS =
            "UPDATE carta_mitos SET raza_mitos = ?, tipo_mitos = ? WHERE carta_id = ?";

    private static final String SQL_ELIMINAR = "DELETE FROM carta WHERE id = ?";

    private static final String SQL_EXISTE_CODIGO =
            "SELECT 1 FROM carta WHERE codigo = ? AND id <> ? LIMIT 1";

    private static final String SQL_BLOQUEAR_COLECCIONISTA =
            "SELECT nombre FROM coleccionista WHERE id = ? FOR UPDATE";

    private static final String SQL_CONTAR_CARTAS =
            "SELECT COUNT(*) FROM carta WHERE coleccionista_id = ? AND id <> ?";

    @Override
    public List<Carta> obtenerTodas() throws PersistenciaException {
        List<Carta> cartas = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LEER);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cartas.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener las cartas.", e);
        }
        return cartas;
    }

    @Override
    public void insertar(Carta carta) throws PersistenciaException {
        String error = "No fue posible registrar la carta " + carta.getCodigo() + ".";
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try {
                validarLimiteColeccionista(con, carta.getColeccionista().getId(), 0);
                int id = insertarDatosComunes(con, carta);
                insertarDetalle(con, id, carta);
                con.commit();
                carta.setId(id);
            } catch (SQLException | RuntimeException e) {
                revertir(con);
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException(error, e);
        }
    }

    @Override
    public void actualizar(Carta carta) throws PersistenciaException {
        String error = "No fue posible actualizar la carta " + carta.getCodigo() + ".";
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try {
                validarLimiteColeccionista(con, carta.getColeccionista().getId(), carta.getId());
                if (actualizarDatosComunes(con, carta) == 0) {
                    throw new SQLException("La carta indicada no existe.");
                }
                actualizarDetalle(con, carta);
                con.commit();
            } catch (SQLException | RuntimeException e) {
                revertir(con);
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException(error, e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String error = "No fue posible eliminar la carta.";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(error);
            }
        } catch (SQLException e) {
            throw new PersistenciaException(error, e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo, int idExcluir) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTE_CODIGO)) {
            ps.setString(1, codigo);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible verificar el código de la carta.", e);
        }
    }

    // ------------------------------------------------------- escritura

    /**
     * Aplica R2 dentro de la transacción de escritura. Bloquea la fila del
     * coleccionista para que dos altas simultáneas no puedan superar el límite
     * y cuenta las cartas que ya tiene, excluyendo la carta editada.
     */
    private void validarLimiteColeccionista(Connection con, int coleccionistaId, int idExcluir)
            throws SQLException {
        String nombre;
        try (PreparedStatement ps = con.prepareStatement(SQL_BLOQUEAR_COLECCIONISTA)) {
            ps.setInt(1, coleccionistaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("El coleccionista seleccionado ya no existe.");
                }
                nombre = rs.getString("nombre");
            }
        }

        int cartasActuales;
        try (PreparedStatement ps = con.prepareStatement(SQL_CONTAR_CARTAS)) {
            ps.setInt(1, coleccionistaId);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                cartasActuales = rs.getInt(1);
            }
        }

        ReglaLimiteColeccionista.validar(cartasActuales, nombre);
    }

    private int insertarDatosComunes(Connection con, Carta carta) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_CARTA,
                Statement.RETURN_GENERATED_KEYS)) {
            asignarParametrosComunes(ps, carta);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getInt(1);
                }
            }
        }
        throw new SQLException("La base de datos no devolvió el identificador de la carta.");
    }

    private int actualizarDatosComunes(Connection con, Carta carta) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_CARTA)) {
            asignarParametrosComunes(ps, carta);
            ps.setInt(10, carta.getId());
            return ps.executeUpdate();
        }
    }

    private void asignarParametrosComunes(PreparedStatement ps, Carta carta) throws SQLException {
        ps.setString(1, carta.getCodigo());
        ps.setString(2, carta.getNombre());
        ps.setString(3, carta.getJuego().getPrefijo());
        ps.setString(4, carta.getRareza().toString());
        ps.setString(5, carta.getCondicion().toString());
        ps.setInt(6, carta.getPrecioBase());
        ps.setDate(7, Date.valueOf(carta.getFechaIngreso()));
        ps.setString(8, carta.getEstado().name());
        ps.setInt(9, carta.getColeccionista().getId());
    }

    private void insertarDetalle(Connection con, int cartaId, Carta carta) throws SQLException {
        switch (carta) {
            case CartaPokemon pokemon -> insertarDetallePokemon(con, cartaId, pokemon);
            case CartaMagic magic -> insertarDetalleMagic(con, cartaId, magic);
            case CartaMitos mitos -> insertarDetalleMitos(con, cartaId, mitos);
            default -> throw new SQLException("Tipo de carta no reconocido.");
        }
    }

    private void insertarDetallePokemon(Connection con, int cartaId, CartaPokemon pokemon)
            throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_POKEMON)) {
            ps.setInt(1, cartaId);
            ps.setString(2, pokemon.getTipoPokemon().toString());
            ps.setString(3, pokemon.getEtapa().toString());
            ps.executeUpdate();
        }
    }

    private void insertarDetalleMagic(Connection con, int cartaId, CartaMagic magic)
            throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_MAGIC)) {
            ps.setInt(1, cartaId);
            ps.setString(2, magic.getColorMagic().toString());
            ps.setString(3, magic.getTipoMagic().toString());
            ps.executeUpdate();
        }
    }

    private void insertarDetalleMitos(Connection con, int cartaId, CartaMitos mitos)
            throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_MITOS)) {
            ps.setInt(1, cartaId);
            ps.setString(2, mitos.getRazaMitos().toString());
            ps.setString(3, mitos.getTipoMitos().toString());
            ps.executeUpdate();
        }
    }

    private void actualizarDetalle(Connection con, Carta carta) throws SQLException {
        int filas = switch (carta) {
            case CartaPokemon pokemon -> actualizarDetallePokemon(con, pokemon);
            case CartaMagic magic -> actualizarDetalleMagic(con, magic);
            case CartaMitos mitos -> actualizarDetalleMitos(con, mitos);
            default -> throw new SQLException("Tipo de carta no reconocido.");
        };
        if (filas == 0) {
            throw new SQLException("La carta no tiene su fila de detalle por juego.");
        }
    }

    private int actualizarDetallePokemon(Connection con, CartaPokemon pokemon) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_POKEMON)) {
            ps.setString(1, pokemon.getTipoPokemon().toString());
            ps.setString(2, pokemon.getEtapa().toString());
            ps.setInt(3, pokemon.getId());
            return ps.executeUpdate();
        }
    }

    private int actualizarDetalleMagic(Connection con, CartaMagic magic) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_MAGIC)) {
            ps.setString(1, magic.getColorMagic().toString());
            ps.setString(2, magic.getTipoMagic().toString());
            ps.setInt(3, magic.getId());
            return ps.executeUpdate();
        }
    }

    private int actualizarDetalleMitos(Connection con, CartaMitos mitos) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_MITOS)) {
            ps.setString(1, mitos.getRazaMitos().toString());
            ps.setString(2, mitos.getTipoMitos().toString());
            ps.setInt(3, mitos.getId());
            return ps.executeUpdate();
        }
    }

    private static void revertir(Connection con) {
        try {
            con.rollback();
        } catch (SQLException ignorada) {
            // La conexión se cierra de inmediato; se conserva la excepción original.
        }
    }

    // ------------------------------------------------------- lectura

    /**
     * Reconstruye la carta del tipo que indica la columna juego usando
     * los datos de la tabla de detalle correspondiente.
     */
    private Carta mapear(ResultSet rs) throws SQLException {
        try {
            Juego juego = Juego.desdeCodigo(rs.getString("juego"));
            Coleccionista coleccionista = mapearColeccionista(rs);

            String codigo = rs.getString("codigo");
            String nombre = rs.getString("nombre");
            Rareza rareza = EnumUtil.desdeTexto(Rareza.class, rs.getString("rareza"));
            Condicion condicion = EnumUtil.desdeTexto(Condicion.class, rs.getString("condicion"));
            int precioBase = rs.getInt("precio_base");
            LocalDate fechaIngreso = rs.getDate("fecha_ingreso").toLocalDate();
            EstadoCarta estado = EnumUtil.desdeTexto(EstadoCarta.class, rs.getString("estado"));

            Carta carta = switch (juego) {
                case POKEMON -> new CartaPokemon(codigo, nombre, rareza, condicion, precioBase,
                        fechaIngreso, estado, coleccionista,
                        EnumUtil.desdeTexto(CartaPokemon.TipoPokemon.class, rs.getString("tipo_pokemon")),
                        EnumUtil.desdeTexto(CartaPokemon.EtapaPokemon.class, rs.getString("etapa_pokemon")));
                case MAGIC -> new CartaMagic(codigo, nombre, rareza, condicion, precioBase,
                        fechaIngreso, estado, coleccionista,
                        EnumUtil.desdeTexto(CartaMagic.ColorMagic.class, rs.getString("color_magic")),
                        EnumUtil.desdeTexto(CartaMagic.TipoMagic.class, rs.getString("tipo_magic")));
                case MITOS -> new CartaMitos(codigo, nombre, rareza, condicion, precioBase,
                        fechaIngreso, estado, coleccionista,
                        EnumUtil.desdeTexto(CartaMitos.RazaMitos.class, rs.getString("raza_mitos")),
                        EnumUtil.desdeTexto(CartaMitos.TipoMitos.class, rs.getString("tipo_mitos")));
            };
            carta.setId(rs.getInt("id"));
            return carta;
        } catch (IllegalArgumentException e) {
            throw new SQLException("Una carta tiene datos incompletos o inválidos en la base.", e);
        }
    }

    private static Coleccionista mapearColeccionista(ResultSet rs) throws SQLException {
        return new Coleccionista(
                rs.getInt("coleccionista_id"),
                rs.getString("col_rut"),
                rs.getString("col_nombre"),
                rs.getString("col_telefono"),
                rs.getString("col_correo"));
    }
}
