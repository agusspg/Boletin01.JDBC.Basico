package org.example;

import java.util.List;

public interface ProductoDAO {

    int crear(Producto producto);

    Producto obtenerPorId(int id);

    List<Producto> listarTodos();

    boolean actualizar(Producto producto);

    boolean eliminar(int id);
}