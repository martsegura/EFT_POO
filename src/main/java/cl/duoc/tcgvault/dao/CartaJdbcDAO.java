package cl.duoc.tcgvault.dao;

import cl.duoc.tcgvault.conexion.ConexionBD;
import cl.duoc.tcgvault.model.Carta;
import cl.duoc.tcgvault.model.CartaMagic;
import cl.duoc.tcgvault.model.CartaMitos;
import cl.duoc.tcgvault.model.CartaOnePiece;
import cl.duoc.tcgvault.model.CartaPokemon;
import cl.duoc.tcgvault.model.Coleccionista;
import cl.duoc.tcgvault.model.Condicion;
import cl.duoc.tcgvault.model.EnumUtil;
import cl.duoc.tcgvault.model.EstadoCarta;
import cl.duoc.tcgvault.model.Juego;
import cl.duoc.tcgvault.model.Rareza;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de CartaDAO sobre las tablas carta y coleccionista.
 * Los recursos JDBC se declaran en try-with-resources para cerrarlos siempre.
 */
public class CartaJdbcDAO implements CartaDAO {

    private static final String SQL_LEER =
            "SELECT c.id, c.codigo, c.nombre, c.juego, c.rareza, c.condicion, "
            + "c.precio_base, c.fecha_ingreso, c.estado, c.coleccionista_id, "
            + "c.tipo_pokemon, c.etapa_pokemon, c.color_magic, c.tipo_magic, "
            + "c.raza_mitos, c.tipo_mitos, c.color_one_piece, c.tipo_one_piece, "
            + "col.rut AS col_rut, col.nombre AS col_nombre, "
            + "col.telefono AS col_telefono, col.correo AS col_correo "
            + "FROM carta c INNER JOIN coleccionista col ON col.id = c.coleccionista_id "
            + "ORDER BY c.id";

    private static final String SQL_INSERTAR =
            "INSERT INTO carta (codigo, nombre, juego, rareza, condicion, precio_base, "
            + "fecha_ingreso, estado, coleccionista_id, tipo_pokemon, etapa_pokemon, "
            + "color_magic, tipo_magic, raza_mitos, tipo_mitos, color_one_piece, tipo_one_piece) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE carta SET codigo = ?, nombre = ?, juego = ?, rareza = ?, condicion = ?, "
            + "precio_base = ?, fecha_ingreso = ?, estado = ?, coleccionista_id = ?, "
            + "tipo_pokemon = ?, etapa_pokemon = ?, color_magic = ?, tipo_magic = ?, "
            + "raza_mitos = ?, tipo_mitos = ?, color_one_piece = ?, tipo_one_piece = ? "
            + "WHERE id = ?";

    private static final String SQL_ELIMINAR = "DELETE FROM carta WHERE id = ?";

    private static final String SQL_EXISTE_CODIGO =
            "SELECT 1 FROM carta WHERE codigo = ? AND id <> ? LIMIT 1";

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
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            asignarParametros(ps, carta);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    carta.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible registrar la carta " + carta.getCodigo() + ".", e);
        }
    }

    @Override
    public void actualizar(Carta carta) throws PersistenciaException {
        String error = "No fue posible actualizar la carta " + carta.getCodigo() + ".";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            asignarParametros(ps, carta);
            ps.setInt(18, carta.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(error);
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

    /**
     * Asigna los 17 parámetros del INSERT y del UPDATE, en el mismo orden.
     * Las columnas que no corresponden al tipo de carta quedan en NULL.
     */
    private void asignarParametros(PreparedStatement ps, Carta carta) throws SQLException {
        ps.setString(1, carta.getCodigo());
        ps.setString(2, carta.getNombre());
        ps.setString(3, carta.getJuego().getPrefijo());
        ps.setString(4, carta.getRareza().toString());
        ps.setString(5, carta.getCondicion().toString());
        ps.setInt(6, carta.getPrecioBase());
        ps.setDate(7, java.sql.Date.valueOf(carta.getFechaIngreso()));
        ps.setString(8, carta.getEstado().name());
        ps.setInt(9, carta.getColeccionista().getId());

        for (int i = 10; i <= 17; i++) {
            ps.setNull(i, Types.VARCHAR);
        }

        switch (carta) {
            case CartaPokemon pokemon -> {
                ps.setString(10, pokemon.getTipoPokemon().toString());
                ps.setString(11, pokemon.getEtapa().toString());
            }
            case CartaMagic magic -> {
                ps.setString(12, magic.getColorMagic().toString());
                ps.setString(13, magic.getTipoMagic().toString());
            }
            case CartaMitos mitos -> {
                ps.setString(14, mitos.getRazaMitos().toString());
                ps.setString(15, mitos.getTipoMitos().toString());
            }
            case CartaOnePiece onePiece -> {
                ps.setString(16, onePiece.getColorOnePiece().toString());
                ps.setString(17, onePiece.getTipoOnePiece().toString());
            }
            default -> {
            }
        }
    }

    /**
     * Reconstruye la carta del tipo que indica la columna juego.
     */
    private Carta mapear(ResultSet rs) throws SQLException {
        Juego juego = Juego.desdeCodigo(rs.getString("juego"));
        Coleccionista coleccionista = new Coleccionista(
                rs.getInt("coleccionista_id"),
                rs.getString("col_rut"),
                rs.getString("col_nombre"),
                rs.getString("col_telefono"),
                rs.getString("col_correo"));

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
            case ONE_PIECE -> new CartaOnePiece(codigo, nombre, rareza, condicion, precioBase,
                    fechaIngreso, estado, coleccionista,
                    EnumUtil.desdeTexto(CartaOnePiece.ColorOnePiece.class, rs.getString("color_one_piece")),
                    EnumUtil.desdeTexto(CartaOnePiece.TipoOnePiece.class, rs.getString("tipo_one_piece")));
        };
        carta.setId(rs.getInt("id"));
        return carta;
    }
}
