package org.example;

public class Producto {

    private String nombre;
    private double precio;
    private int stock;
    private int categoriaId;

    public Producto(String nombre, double precio, int stock, int categoriaId) {
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
        this.categoriaId = categoriaId;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public int getStock() {
        return stock;
    }

    public int getCategoriaId() {
        return categoriaId;
    }
}
