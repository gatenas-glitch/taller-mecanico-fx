package cl.duoc.taller.dao;

import cl.duoc.taller.model.Vehiculo;

import java.util.List;

/**
 * Operaciones de almacenamiento de vehículos.
 */
public interface VehiculoDAO {

    List<Vehiculo> listarTodos() throws PersistenciaException;

    Vehiculo buscarPorPatente(String patente) throws PersistenciaException;

    void insertar(Vehiculo vehiculo) throws PersistenciaException;

    void actualizar(Vehiculo vehiculo) throws PersistenciaException;

    void eliminar(String patente) throws PersistenciaException;
}
