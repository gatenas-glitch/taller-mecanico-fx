package cl.duoc.taller.dao;

import cl.duoc.taller.model.EstadoOrden;
import cl.duoc.taller.model.OrdenMantencion;
import cl.duoc.taller.model.OrdenReparacion;
import cl.duoc.taller.model.OrdenServicio;
import cl.duoc.taller.model.Vehiculo;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * CRUD de órdenes de servicio en MySQL.
 * <p>
 * La jerarquía OrdenServicio se guarda en una sola tabla: la columna "tipo" indica
 * la subclase y las columnas propias del otro tipo quedan en NULL.
 */
public class OrdenServicioDaoMySQL extends BaseDAO implements OrdenServicioDAO {

    private static final String TIPO_MANTENCION = "MANTENCION";
    private static final String TIPO_REPARACION = "REPARACION";

    /** La orden se lee junto con su vehículo para armar el objeto completo. */
    private static final String SELECT_BASE =
            "SELECT o.id, o.tipo, o.fecha_ingreso, o.fecha_entrega_estimada, o.descripcion, o.estado, "
            + "o.costo_repuestos, o.kilometraje, o.tarifa_fija, o.horas_trabajo, o.valor_hora, "
            + "v.patente, v.marca, v.modelo, v.anio, v.propietario, v.telefono "
            + "FROM orden_servicio o JOIN vehiculo v ON v.patente = o.patente ";

    @Override
    public List<OrdenServicio> listarTodas() throws PersistenciaException {
        String sql = SELECT_BASE + "ORDER BY o.fecha_ingreso DESC, o.id DESC";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return mapearLista(rs);
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron listar las órdenes: " + e.getMessage(), e);
        }
    }

    @Override
    public List<OrdenServicio> buscar(String texto, EstadoOrden estado) throws PersistenciaException {
        // Las condiciones se agregan solo si hay filtro, pero los valores siempre van como parámetros (?).
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1 = 1 ");
        List<Object> parametros = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append("AND (o.patente LIKE ? OR v.propietario LIKE ?) ");
            String patron = "%" + texto.trim() + "%";
            parametros.add(patron);
            parametros.add(patron);
        }
        if (estado != null) {
            sql.append("AND o.estado = ? ");
            parametros.add(estado.name());
        }
        sql.append("ORDER BY o.fecha_ingreso DESC, o.id DESC");

        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setString(i + 1, (String) parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return mapearLista(rs);
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron buscar las órdenes: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<EstadoOrden, Integer> contarPorEstado() throws PersistenciaException {
        Map<EstadoOrden, Integer> conteo = new EnumMap<>(EstadoOrden.class);
        for (EstadoOrden estado : EstadoOrden.values()) {
            conteo.put(estado, 0);
        }
        String sql = "SELECT estado, COUNT(*) AS cantidad FROM orden_servicio GROUP BY estado";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                conteo.put(EstadoOrden.valueOf(rs.getString("estado")), rs.getInt("cantidad"));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudo calcular el resumen: " + e.getMessage(), e);
        }
        return conteo;
    }

    @Override
    public void actualizarEstado(int id, EstadoOrden estado) throws PersistenciaException {
        String sql = "UPDATE orden_servicio SET estado = ? WHERE id = ?";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado.name());
            ps.setInt(2, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe una orden con id " + id + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo cambiar el estado: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(OrdenServicio orden) throws PersistenciaException {
        String sql = "INSERT INTO orden_servicio (patente, tipo, fecha_ingreso, fecha_entrega_estimada, "
                + "descripcion, estado, costo_repuestos, kilometraje, tarifa_fija, horas_trabajo, valor_hora) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignarParametros(ps, orden);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    orden.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la orden: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(OrdenServicio orden) throws PersistenciaException {
        String sql = "UPDATE orden_servicio SET patente = ?, tipo = ?, fecha_ingreso = ?, "
                + "fecha_entrega_estimada = ?, descripcion = ?, estado = ?, costo_repuestos = ?, "
                + "kilometraje = ?, tarifa_fija = ?, horas_trabajo = ?, valor_hora = ? WHERE id = ?";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            asignarParametros(ps, orden);
            ps.setInt(12, orden.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe una orden con id " + orden.getId() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la orden: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM orden_servicio WHERE id = ?";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe una orden con id " + id + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la orden: " + e.getMessage(), e);
        }
    }

    /** Parámetros 1 a 11, en el mismo orden para INSERT y UPDATE. */
    private void asignarParametros(PreparedStatement ps, OrdenServicio orden) throws SQLException {
        ps.setString(1, orden.getVehiculo().getPatente());
        ps.setDate(3, Date.valueOf(orden.getFechaIngreso()));
        if (orden.getFechaEntregaEstimada() != null) {
            ps.setDate(4, Date.valueOf(orden.getFechaEntregaEstimada()));
        } else {
            ps.setNull(4, Types.DATE);
        }
        ps.setString(5, orden.getDescripcion());
        ps.setString(6, orden.getEstado().name());
        ps.setDouble(7, orden.getCostoRepuestos());

        if (orden instanceof OrdenMantencion m) {
            ps.setString(2, TIPO_MANTENCION);
            ps.setInt(8, m.getKilometraje());
            ps.setDouble(9, m.getTarifaFija());
            ps.setNull(10, Types.DECIMAL);
            ps.setNull(11, Types.DECIMAL);
        } else if (orden instanceof OrdenReparacion r) {
            ps.setString(2, TIPO_REPARACION);
            ps.setNull(8, Types.INTEGER);
            ps.setNull(9, Types.DECIMAL);
            ps.setDouble(10, r.getHorasTrabajo());
            ps.setDouble(11, r.getValorHora());
        } else {
            throw new SQLException("Tipo de orden no soportado: " + orden.getTipo());
        }
    }

    private List<OrdenServicio> mapearLista(ResultSet rs) throws SQLException {
        List<OrdenServicio> lista = new ArrayList<>();
        while (rs.next()) {
            lista.add(mapearFila(rs));
        }
        return lista;
    }

    private OrdenServicio mapearFila(ResultSet rs) throws SQLException {
        Vehiculo vehiculo = new Vehiculo(
                rs.getString("patente"),
                rs.getString("marca"),
                rs.getString("modelo"),
                rs.getInt("anio"),
                rs.getString("propietario"),
                rs.getString("telefono"));

        LocalDate ingreso = rs.getDate("fecha_ingreso").toLocalDate();
        Date entregaSql = rs.getDate("fecha_entrega_estimada");
        LocalDate entrega = entregaSql == null ? null : entregaSql.toLocalDate();
        String descripcion = rs.getString("descripcion");
        EstadoOrden estado = EstadoOrden.valueOf(rs.getString("estado"));
        double repuestos = rs.getDouble("costo_repuestos");

        String tipo = rs.getString("tipo");
        OrdenServicio orden;
        if (TIPO_MANTENCION.equals(tipo)) {
            orden = new OrdenMantencion(vehiculo, ingreso, entrega, descripcion, estado, repuestos,
                    rs.getInt("kilometraje"), rs.getDouble("tarifa_fija"));
        } else if (TIPO_REPARACION.equals(tipo)) {
            orden = new OrdenReparacion(vehiculo, ingreso, entrega, descripcion, estado, repuestos,
                    rs.getDouble("horas_trabajo"), rs.getDouble("valor_hora"));
        } else {
            throw new SQLException("Tipo de orden desconocido: " + tipo);
        }
        orden.setId(rs.getInt("id"));
        return orden;
    }
}
