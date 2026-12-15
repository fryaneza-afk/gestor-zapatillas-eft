package cl.duoc.zapatillas.dao;

import cl.duoc.zapatillas.conexion.ConexionBD;
import cl.duoc.zapatillas.excepciones.PersistenciaException;
import cl.duoc.zapatillas.modelo.Proveedor;
import cl.duoc.zapatillas.modelo.Zapatilla;
import cl.duoc.zapatillas.modelo.ZapatillaDeportiva;
import cl.duoc.zapatillas.modelo.ZapatillaUrbana;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ZapatillaDAOImpl implements ZapatillaDAO {

    private static final String SELECT_BASE =
            "SELECT z.codigo, z.tipo, z.marca, z.modelo, z.talla, z.precio_base, z.estado, " +
                    "z.disciplina, z.amortiguacion, z.material, z.edicion_limitada, " +
                    "p.rut, p.nombre, p.telefono " +
                    "FROM zapatilla z INNER JOIN proveedor p ON z.rut_proveedor = p.rut ";

    @Override
    public List<Zapatilla> listarTodas() throws PersistenciaException {
        List<Zapatilla> lista = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY z.codigo";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearZapatilla(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar zapatillas: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Optional<Zapatilla> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = SELECT_BASE + "WHERE z.codigo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearZapatilla(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar zapatilla: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public boolean guardar(Zapatilla z) throws PersistenciaException {
        String sql = "INSERT INTO zapatilla (codigo, tipo, marca, modelo, talla, precio_base, estado, " +
                "disciplina, amortiguacion, material, edicion_limitada, rut_proveedor) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, z.getCodigo());
            ps.setString(2, z.getTipo());
            ps.setString(3, z.getMarca());
            ps.setString(4, z.getModelo());
            ps.setInt(5, z.getTalla());
            ps.setDouble(6, z.getPrecioBase());
            ps.setString(7, z.getEstado());
            asignarCamposEspecificos(ps, z, 8);
            ps.setString(12, z.getProveedor().getRut());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar zapatilla: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean actualizar(Zapatilla z) throws PersistenciaException {
        String sql = "UPDATE zapatilla SET tipo = ?, marca = ?, modelo = ?, talla = ?, precio_base = ?, " +
                "estado = ?, disciplina = ?, amortiguacion = ?, material = ?, edicion_limitada = ?, " +
                "rut_proveedor = ? WHERE codigo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, z.getTipo());
            ps.setString(2, z.getMarca());
            ps.setString(3, z.getModelo());
            ps.setInt(4, z.getTalla());
            ps.setDouble(5, z.getPrecioBase());
            ps.setString(6, z.getEstado());
            asignarCamposEspecificos(ps, z, 7);
            ps.setString(11, z.getProveedor().getRut());
            ps.setString(12, z.getCodigo());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar zapatilla: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM zapatilla WHERE codigo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar zapatilla: " + e.getMessage(), e);
        }
    }

    private void asignarCamposEspecificos(PreparedStatement ps, Zapatilla z, int inicio) throws SQLException {
        if (z instanceof ZapatillaDeportiva dep) {
            ps.setString(inicio, dep.getDisciplina());
            ps.setString(inicio + 1, dep.getAmortiguacion());
            ps.setNull(inicio + 2, Types.VARCHAR);
            ps.setNull(inicio + 3, Types.BOOLEAN);
        } else if (z instanceof ZapatillaUrbana urb) {
            ps.setNull(inicio, Types.VARCHAR);
            ps.setNull(inicio + 1, Types.VARCHAR);
            ps.setString(inicio + 2, urb.getMaterial());
            ps.setBoolean(inicio + 3, urb.isEdicionLimitada());
        }
    }

    private Zapatilla mapearZapatilla(ResultSet rs) throws SQLException {
        Proveedor proveedor = new Proveedor(
                rs.getString("rut"),
                rs.getString("nombre"),
                rs.getString("telefono")
        );

        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int talla = rs.getInt("talla");
        double precioBase = rs.getDouble("precio_base");
        String estado = rs.getString("estado");

        if ("DEPORTIVA".equalsIgnoreCase(tipo)) {
            return new ZapatillaDeportiva(
                    codigo, marca, modelo, talla, precioBase, estado, proveedor,
                    rs.getString("disciplina"),
                    rs.getString("amortiguacion")
            );
        } else {
            return new ZapatillaUrbana(
                    codigo, marca, modelo, talla, precioBase, estado, proveedor,
                    rs.getString("material"),
                    rs.getBoolean("edicion_limitada")
            );
        }
    }
}