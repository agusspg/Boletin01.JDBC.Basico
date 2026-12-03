package org.example;

import org.mariadb.jdbc.export.Prepare;

import java.sql.*;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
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

        // Ejercicio 3: pruebacilla
        int id = insertarProducto("Auriculares Bluetooth", 59.99, 30, 2);
        System.out.println("ID devuelto: " + id);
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

    //EJERCICIO 3
    public static int insertarProducto(String nombre, double precio, int stock, int categoriaId) {
        String sql = "INSERT INTO productos (nombre, precio, stock, categoria_id) VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre);
            ps.setDouble(2, precio);
            ps.setInt(3, stock);
            ps.setInt(4, categoriaId);

            int filas = ps.executeUpdate();
            System.out.println("Filas insertadas: " + filas);

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getInt(1);
                }
            }
        } catch (Exception e) {
            System.out.println("Error al insertar: " + e.getMessage());
        }
        return -1;
    }
}


