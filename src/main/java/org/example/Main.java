package org.example;

import java.sql.Connection;
import java.sql.DatabaseMetaData;

public class Main {

    public static void main(String[] args) {
        try (Connection connection = ConexionDB.getConnection()) {

            DatabaseMetaData meta = connection.getMetaData();
            System.out.println("Conexión establecida correctamente");
            System.out.println("Motor: " + meta.getDatabaseProductName());
            System.out.println("Versión: " + meta.getDatabaseProductVersion());

        } catch (Exception e) {
            System.err.println("Error al conectar: " + e.getMessage());
        }
    }
}