package org.example;

import org.mariadb.jdbc.export.Prepare;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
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

        // Ejercicio 4
        buscarPorNombre("port");                // encuentra "Portátil Pro 15"
        buscarPorNombre("TECLADO");            // mayúsculas: también lo encuentra
        buscarPorNombre("' OR '1'='1");       // inyección: no devuelve todo
        eliminarProducto(5);                   // existe (el que insertaste)
        eliminarProducto(999);                // no existe

        // Ejercicio 5
        registrarVenta(1, 2);      // correcta
        registrarVenta(1, 100);    // no hay stock
        registrarVenta(999, 1);    // no existe

        // Ejercicio 6
        List<Producto> lista = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            lista.add(new Producto("Producto masivo " + i, 10 + i, 20, (i % 3) + 1));
        }
        importarProductosMasivos(lista);

        // Ejercicio 7
        listarProductosConCategoria();
        aplicarDescuentoCategoria(2, 10);   // 10 % a Periféricos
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

    //EJERCICIO 4.1
    public static void buscarPorNombre(String texto) {
        String sql = "SELECT id, nombre, precio, stock FROM productos "
                + "WHERE LOWER(nombre) LIKE LOWER(?)";

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + texto + "%");

            try (ResultSet rs = ps.executeQuery()) {
                boolean hayResultados = false;
                while (rs.next()) {
                    hayResultados = true;
                    System.out.printf("%d | %s | %.2f | %d%n",
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getDouble("precio"),
                            rs.getInt("stock"));
                }
                if (!hayResultados) {
                    System.out.println("No se encontraron productos con: " + texto);
                }
            }

        } catch (Exception e) {
            System.err.println("Error en la búsqueda: " + e.getMessage());
        }
    }

    //EJERCICIO 4.2
    public static void eliminarProducto(int id) {
        String sql = "DELETE FROM productos WHERE id = ?";

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            int filas = ps.executeUpdate();

            if (filas > 0) {
                System.out.println("Producto con ID " + id + " eliminado correctamente");
            } else {
                System.out.println("No se encontró ningún producto con ID " + id);
            }

        } catch (Exception e) {
            System.err.println("Error al eliminar: " + e.getMessage());
        }
    }

    // EJERCICIO 5
    public static void registrarVenta(int productoId, int cantidad) {
        Connection con = null;

        try {
            con = ConexionDB.getConnection();
            con.setAutoCommit(false);

            // 1. Comprobar precio y stock
            PreparedStatement ps1 = con.prepareStatement(
                    "SELECT precio, stock FROM productos WHERE id = ?");
            ps1.setInt(1, productoId);
            ResultSet rs = ps1.executeQuery();

            if (!rs.next()) {
                throw new StockInsuficienteException("El producto no existe");
            }

            double precio = rs.getDouble("precio");
            int stock = rs.getInt("stock");

            if (stock < cantidad) {
                throw new StockInsuficienteException("No hay stock suficiente");
            }

            // 2. Descontar el stock
            PreparedStatement ps2 = con.prepareStatement(
                    "UPDATE productos SET stock = stock - ? WHERE id = ?");
            ps2.setInt(1, cantidad);
            ps2.setInt(2, productoId);
            ps2.executeUpdate();

            // 3. Insertar la venta
            PreparedStatement ps3 = con.prepareStatement(
                    "INSERT INTO ventas (producto_id, cantidad, total) VALUES (?, ?, ?)");
            ps3.setInt(1, productoId);
            ps3.setInt(2, cantidad);
            ps3.setDouble(3, precio * cantidad);
            ps3.executeUpdate();

            // Si todo ha ido bien, se confirma
            con.commit();
            System.out.println("Venta registrada correctamente");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            try {
                if (con != null) {
                    con.rollback();
                    System.out.println("Se ha hecho rollback");
                }
            } catch (SQLException ex) {
                System.out.println("Error en el rollback: " + ex.getMessage());
            }
        } finally {
            try {
                if (con != null) {
                    con.close();
                }
            } catch (SQLException ex) {
                System.out.println("Error al cerrar: " + ex.getMessage());
            }
        }
    }

    // EJERCICIO 6
    public static void importarProductosMasivos(List<Producto> listaProductos) {
        Connection con = null;

        try {
            con = ConexionDB.getConnection();
            con.setAutoCommit(false);

            String sql = "INSERT INTO productos (nombre, precio, stock, categoria_id) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);

            long inicio = System.nanoTime();

            for (Producto p : listaProductos) {
                ps.setString(1, p.getNombre());
                ps.setDouble(2, p.getPrecio());
                ps.setInt(3, p.getStock());
                ps.setInt(4, p.getCategoriaId());
                ps.addBatch();
            }

            ps.executeBatch();
            con.commit();

            long fin = System.nanoTime();
            long milisegundos = (fin - inicio) / 1_000_000;

            System.out.println("Productos insertados: " + listaProductos.size());
            System.out.println("Tiempo total: " + milisegundos + " ms");

            con.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            try {
                con.rollback();
            } catch (Exception ex) {
                System.out.println("Error en el rollback: " + ex.getMessage());
            }
        }
    }
    // EJERCICIO 7
    public static void aplicarDescuentoCategoria(int categoriaId, double porcentaje) {
        try {
            Connection con = ConexionDB.getConnection();

            CallableStatement cs = con.prepareCall("{call aplicar_descuento_categoria(?, ?, ?)}");

            cs.setInt(1, categoriaId);
            cs.setDouble(2, porcentaje);
            cs.registerOutParameter(3, Types.INTEGER);

            cs.execute();

            int actualizados = cs.getInt(3);
            System.out.println("Productos rebajados: " + actualizados);

            con.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}


