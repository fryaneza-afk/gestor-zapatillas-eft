package cl.duoc.zapatillas.dao;

import cl.duoc.zapatillas.conexion.ConexionBD;
import cl.duoc.zapatillas.excepciones.PersistenciaException;
import cl.duoc.zapatillas.modelo.Proveedor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProveedorDAOImpl implements ProveedorDAO {

    @Override
    public List<Proveedor> listarTodos() throws PersistenciaException {
        List<Proveedor> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre, telefono FROM proveedor ORDER BY nombre";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Proveedor(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                ));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar proveedores: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Optional<Proveedor> buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre, telefono FROM proveedor WHERE rut = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Proveedor(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("telefono")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar proveedor por RUT: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public boolean guardar(Proveedor proveedor) throws PersistenciaException {
        String sql = "INSERT INTO proveedor (rut, nombre, telefono) VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, proveedor.getRut());
            ps.setString(2, proveedor.getNombre());
            ps.setString(3, proveedor.getTelefono());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar proveedor: " + e.getMessage(), e);
        }
    }
}