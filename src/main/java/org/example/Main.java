package org.example;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;

public class Main {

    public static void main(String[] args) {
        // Ejercicio 1: verificar conexión
        try (Connection connection = ConexionDB.getConnection()) {
            DatabaseMetaData meta = connection.getMetaData();
            System.out.println("Conexión establecida correctamente");
            System.out.println("Motor: " + meta.getDatabaseProductName());
            System.out.println("Versión: " + meta.getDatabaseProductVersion());
        } catch (Exception e) {
            System.err.println("Error al conectar: " + e.getMessage());
        }

        System.out.println();

        // Ejercicio 2: listado con JOIN
        listarProductosConCategoria();
    }

    public static void listarProductosConCategoria() {
        String sql = "SELECT p.id, p.nombre AS producto, c.nombre AS categoria, p.precio, p.stock "
                + "FROM productos p "
                + "LEFT JOIN categorias c ON p.categoria_id = c.id "
                + "ORDER BY p.id";

        try (Connection con = ConexionDB.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("ID | Producto | Categoría | Precio | Stock");
            System.out.println("---------------------------------------------");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %.2f | %d%n",
                        rs.getInt("id"),
                        rs.getString("producto"),
                        rs.getString("categoria"),
                        rs.getDouble("precio"),
                        rs.getInt("stock"));
            }

            ResultSetMetaData md = rs.getMetaData();
            int numCols = md.getColumnCount();
            System.out.println("\nNúmero de columnas: " + numCols);
            for (int i = 1; i <= numCols; i++) {
                System.out.println("Columna " + i + ": " + md.getColumnLabel(i)
                        + " -> " + md.getColumnTypeName(i)
                        + " (java.sql.Types: " + md.getColumnType(i) + ")");
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}