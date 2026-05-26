package ecorutas.persistence;

/**
 * Configuración JDBC por variables de entorno (Fase 1).
 * ECORUTAS_DB_URL, ECORUTAS_DB_USER, ECORUTAS_DB_PASSWORD
 */
public final class DatabaseConfig {

    private final String jdbcUrl;
    private final String user;
    private final String password;

    public DatabaseConfig(String jdbcUrl, String user, String password) {
        this.jdbcUrl = jdbcUrl;
        this.user = user;
        this.password = password;
    }

    public static DatabaseConfig desdeEntorno() {
        String url = System.getenv("ECORUTAS_DB_URL");
        if (url == null || url.isBlank()) {
            url = "jdbc:postgresql://localhost:5432/ecorutas";
        }
        String user = System.getenv("ECORUTAS_DB_USER");
        if (user == null || user.isBlank()) {
            user = "ecorutas";
        }
        String pass = System.getenv("ECORUTAS_DB_PASSWORD");
        if (pass == null) {
            pass = "";
        }
        return new DatabaseConfig(url, user, pass);
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }
}
