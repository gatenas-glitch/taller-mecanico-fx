package cl.duoc.taller.dao;

import cl.duoc.taller.model.Vehiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD de vehículos en MySQL con PreparedStatement y try-with-resources.
 */
public class VehiculoDaoMySQL extends BaseDAO implements VehiculoDAO {

    private static final String COLUMNAS = "patente, marca, modelo, anio, propietario, telefono";

    @Override
    public List<Vehiculo> listarTodos() throws PersistenciaException {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT " + COLUMNAS + " FROM vehiculo ORDER BY patente";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearFila(rs));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron listar los vehículos: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Vehiculo buscarPorPatente(String patente) throws PersistenciaException {
        String sql = "SELECT " + COLUMNAS + " FROM vehiculo WHERE patente = ?";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, patente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearFila(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el vehículo: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Vehiculo v) throws PersistenciaException {
        String sql = "INSERT INTO vehiculo (" + COLUMNAS + ") VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getPatente());
            ps.setString(2, v.getMarca());
            ps.setString(3, v.getModelo());
            ps.setInt(4, v.getAnio());
            ps.setString(5, v.getPropietario());
            ps.setString(6, v.getTelefono());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("Ya existe un vehículo con la patente " + v.getPatente() + ".", e);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el vehículo: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Vehiculo v) throws PersistenciaException {
        String sql = "UPDATE vehiculo SET marca = ?, modelo = ?, anio = ?, propietario = ?, telefono = ? "
                + "WHERE patente = ?";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getMarca());
            ps.setString(2, v.getModelo());
            ps.setInt(3, v.getAnio());
            ps.setString(4, v.getPropietario());
            ps.setString(5, v.getTelefono());
            ps.setString(6, v.getPatente());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe un vehículo con patente " + v.getPatente() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el vehículo: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String patente) throws PersistenciaException {
        String sql = "DELETE FROM vehiculo WHERE patente = ?";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, patente);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe un vehículo con patente " + patente + ".");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("No se puede eliminar " + patente
                    + " porque tiene órdenes de servicio asociadas.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el vehículo: " + e.getMessage(), e);
        }
    }

    private Vehiculo mapearFila(ResultSet rs) throws SQLException {
        return new Vehiculo(
                rs.getString("patente"),
                rs.getString("marca"),
                rs.getString("modelo"),
                rs.getInt("anio"),
                rs.getString("propietario"),
                rs.getString("telefono"));
    }
}
