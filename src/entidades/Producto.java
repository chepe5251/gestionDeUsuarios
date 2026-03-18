package entidades;

/**
 * Clase que representa un Producto en el sistema.
 * Capa: Entidades
 * Responsabilidad: Solo contener los datos del producto.
 */
public class Producto {

    // Atributos privados del producto
    private int id;
    private String nombre;
    private double precio;
    private int cantidad;

    // Constructor vacío (necesario para crear objetos sin datos iniciales)
    public Producto() {
    }

    // Constructor con todos los parámetros
    public Producto(int id, String nombre, double precio, int cantidad) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    /**
     * Representación legible del producto para mostrar en consola.
     */
    @Override
    public String toString() {
        return "ID: " + id +
               " | Nombre: " + nombre +
               " | Precio: $" + String.format("%.2f", precio) +
               " | Cantidad: " + cantidad;
    }
}
