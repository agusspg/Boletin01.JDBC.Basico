package org.example;

import java.util.List;
import java.util.Scanner;

public class AppTienda {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ProductoDAO dao = new ProductoDAOImpl();
        int opcion = -1;

        while (opcion != 0) {
            System.out.println("\n===== TIENDA =====");
            System.out.println("1. Listar productos");
            System.out.println("2. Buscar producto por ID");
            System.out.println("3. Crear producto");
            System.out.println("4. Actualizar producto");
            System.out.println("5. Eliminar producto");
            System.out.println("0. Salir");
            System.out.print("Elige una opción: ");

            try {
                opcion = Integer.parseInt(sc.nextLine());

                switch (opcion) {
                    case 1:
                        List<Producto> lista = dao.listarTodos();
                        if (lista.isEmpty()) {
                            System.out.println("No hay productos");
                        }
                        for (Producto p : lista) {
                            System.out.println(p);
                        }
                        break;

                    case 2:
                        System.out.print("ID: ");
                        int idBuscar = Integer.parseInt(sc.nextLine());
                        Producto encontrado = dao.obtenerPorId(idBuscar);
                        if (encontrado != null) {
                            System.out.println(encontrado);
                        } else {
                            System.out.println("No existe el producto con ID " + idBuscar);
                        }
                        break;

                    case 3:
                        System.out.print("Nombre: ");
                        String nombre = sc.nextLine();
                        System.out.print("Precio: ");
                        double precio = Double.parseDouble(sc.nextLine());
                        System.out.print("Stock: ");
                        int stock = Integer.parseInt(sc.nextLine());
                        System.out.print("ID de categoría: ");
                        int categoriaId = Integer.parseInt(sc.nextLine());

                        Producto nuevo = new Producto(nombre, precio, stock, categoriaId);
                        int idNuevo = dao.crear(nuevo);
                        if (idNuevo != -1) {
                            System.out.println("Producto creado con ID " + idNuevo);
                        } else {
                            System.out.println("No se pudo crear el producto");
                        }
                        break;

                    case 4:
                        System.out.print("ID del producto a actualizar: ");
                        int idActualizar = Integer.parseInt(sc.nextLine());
                        Producto p = dao.obtenerPorId(idActualizar);
                        if (p == null) {
                            System.out.println("No existe el producto con ID " + idActualizar);
                        } else {
                            System.out.println("Datos actuales: " + p);
                            System.out.print("Nuevo nombre: ");
                            p.setNombre(sc.nextLine());
                            System.out.print("Nuevo precio: ");
                            p.setPrecio(Double.parseDouble(sc.nextLine()));
                            System.out.print("Nuevo stock: ");
                            p.setStock(Integer.parseInt(sc.nextLine()));
                            System.out.print("Nueva categoría: ");
                            p.setCategoriaId(Integer.parseInt(sc.nextLine()));

                            if (dao.actualizar(p)) {
                                System.out.println("Producto actualizado");
                            } else {
                                System.out.println("No se pudo actualizar");
                            }
                        }
                        break;

                    case 5:
                        System.out.print("ID del producto a eliminar: ");
                        int idEliminar = Integer.parseInt(sc.nextLine());
                        if (dao.eliminar(idEliminar)) {
                            System.out.println("Producto eliminado");
                        } else {
                            System.out.println("No se encontró ningún producto con ID " + idEliminar);
                        }
                        break;

                    case 0:
                        System.out.println("Hasta luego");
                        break;

                    default:
                        System.out.println("Opción no válida");
                }

            } catch (NumberFormatException e) {
                System.out.println("Debes escribir un número válido (los decimales con punto)");
                opcion = -1;
            }
        }

        sc.close();
    }
}