package cl.duoc.taller.dao;

import cl.duoc.taller.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Base común de los DAO: todos obtienen la conexión desde DatabaseConnection.
 */
public abstract class BaseDAO {

    protected Connection obtenerConexion() throws SQLException {
        return DatabaseConnection.getConnection();
    }
}
