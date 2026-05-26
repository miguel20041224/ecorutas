package ecorutas.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fábrica de conexiones JDBC. La lógica de negocio sigue en {@link ecorutas.AgenciaEcorutas};
 * los DAOs (fases siguientes) usarán esta clase sin alterar colas, pilas ni listas enlazadas.
 */
public class DatabaseConnectionFactory {

    private final DatabaseConfig config;

    public DatabaseConnectionFactory(DatabaseConfig config) {
        this.config = config;
    }

    public static DatabaseConnectionFactory desdeEntorno() {
        return new DatabaseConnectionFactory(DatabaseConfig.desdeEntorno());
    }

    public Connection abrirConexion() throws SQLException {
        return DriverManager.getConnection(
                config.getJdbcUrl(),
                config.getUser(),
                config.getPassword());
    }

    public boolean probarConexion() {
        try (Connection c = abrirConexion()) {
            return c != null && !c.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
