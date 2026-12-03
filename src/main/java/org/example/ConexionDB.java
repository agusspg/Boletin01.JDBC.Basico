package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionDB {

    private static final String FICHERO = "db.properties";

    private ConexionDB() {
        // Clase de utilidad: no se instancia
    }

    public static Connection getConnection() throws SQLException, IOException {
        Properties props = new Properties();

        try (InputStream in = ConexionDB.class
                .getClassLoader()
                .getResourceAsStream(FICHERO)) {

            if (in == null) {
                throw new IOException("No se encuentra " + FICHERO + " en el classpath");
            }
            props.load(in);
        }

        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        return DriverManager.getConnection(url, user, password);
    }
}
