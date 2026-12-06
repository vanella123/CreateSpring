package db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConfig {

    private final String driver;
    private final String url;
    private final String user;
    private final String password;

    public DatabaseConfig(String resourceName) throws IOException, ClassNotFoundException {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(resourceName)) {
            if (input == null) {
                throw new IOException("Fichier introuvable dans le classpath : " + resourceName);
            }
            props.load(input);
        }

        this.driver = props.getProperty("db.driver");
        this.url = props.getProperty("db.url");
        this.user = props.getProperty("db.username", props.getProperty("db.user"));
        this.password = props.getProperty("db.password");

        if (this.driver != null && !this.driver.isBlank()) {
            Class.forName(this.driver);
        }
    }

    public Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
    public String getUrl() {
        return url;
    }
}
