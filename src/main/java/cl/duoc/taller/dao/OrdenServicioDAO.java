package cl.duoc.taller.dao;

import cl.duoc.taller.model.EstadoOrden;
import cl.duoc.taller.model.OrdenServicio;

import java.util.List;
import java.util.Map;

/**
 * Operaciones de almacenamiento de órdenes de servicio.
 * Cada orden se devuelve como objeto de su tipo (OrdenMantencion u OrdenReparacion).
 */
public interface OrdenServicioDAO {

    List<OrdenServicio> listarTodas() throws PersistenciaException;
    List<OrdenServicio> buscar(String texto, EstadoOrden estado) throws PersistenciaException;

    /** @return cantidad de órdenes por cada estado (los estados sin órdenes valen 0). */
    Map<EstadoOrden, Integer> contarPorEstado() throws PersistenciaException;

    /** Cambia solo el estado de una orden. */
    void actualizarEstado(int id, EstadoOrden estado) throws PersistenciaException;

    /** Guarda una orden nueva; el id lo genera la base de datos y se asigna al objeto. */
    void insertar(OrdenServicio orden) throws PersistenciaException;

    void actualizar(OrdenServicio orden) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
