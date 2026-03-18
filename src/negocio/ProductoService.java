package negocio;

import datos.ProductoDAO;
import entidades.Producto;

import java.io.IOException;
import java.util.List;

/**
 * Clase de lógica de negocio para Producto.
 * Capa: Negocio (Service)
 * Responsabilidad: Validar datos, aplicar reglas del sistema y coordinar
 *                  las operaciones con el DAO. No lee archivos directamente
 *                  ni interactúa con el usuario.
 */
public class ProductoService {

    // Instancia del DAO para acceder a los datos
    private ProductoDAO productoDAO;

    // Constructor: inicializamos el DAO
    public ProductoService() {
        this.productoDAO = new ProductoDAO();
    }

    /**
     * Agrega un nuevo producto después de validar todos sus datos.
     *
     * @param id       ID del producto.
     * @param nombre   Nombre del producto.
     * @param precio   Precio del producto.
     * @param cantidad Cantidad del producto.
     * @return Mensaje indicando el resultado de la operación.
     */
    public String agregarProducto(int id, String nombre, double precio, int cantidad) {
        // Validamos los datos antes de guardar
        String mensajeValidacion = validarDatos(id, nombre, precio, cantidad);
        if (mensajeValidacion != null) {
            return "Error: " + mensajeValidacion;
        }

        // Verificamos que no exista otro producto con el mismo ID
        try {
            Producto existente = productoDAO.buscarPorId(id);
            if (existente != null) {
                return "Error: Ya existe un producto con el ID " + id + ".";
            }

            // Creamos el objeto y lo guardamos
            Producto nuevo = new Producto(id, nombre.trim(), precio, cantidad);
            productoDAO.guardar(nuevo);
            return "Producto agregado correctamente.";

        } catch (IOException e) {
            return "Error al acceder al archivo: " + e.getMessage();
        }
    }

    /**
     * Retorna la lista de todos los productos registrados.
     *
     * @return Lista de productos, puede estar vacía si no hay ninguno.
     */
    public List<Producto> listarProductos() {
        try {
            return productoDAO.listar();
        } catch (IOException e) {
            System.out.println("Error al leer el archivo: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }

    /**
     * Busca un producto por su ID.
     *
     * @param id El ID del producto a buscar.
     * @return El producto encontrado, o null si no existe.
     */
    public Producto buscarPorId(int id) {
        if (id <= 0) {
            System.out.println("Error: El ID debe ser mayor que 0.");
            return null;
        }

        try {
            return productoDAO.buscarPorId(id);
        } catch (IOException e) {
            System.out.println("Error al leer el archivo: " + e.getMessage());
            return null;
        }
    }

    /**
     * Modifica los datos de un producto existente.
     *
     * @param id       ID del producto a modificar (debe existir).
     * @param nombre   Nuevo nombre.
     * @param precio   Nuevo precio.
     * @param cantidad Nueva cantidad.
     * @return Mensaje indicando el resultado de la operación.
     */
    public String modificarProducto(int id, String nombre, double precio, int cantidad) {
        // Validamos los datos nuevos
        String mensajeValidacion = validarDatos(id, nombre, precio, cantidad);
        if (mensajeValidacion != null) {
            return "Error: " + mensajeValidacion;
        }

        try {
            // Verificamos que el producto que se quiere modificar exista
            Producto existente = productoDAO.buscarPorId(id);
            if (existente == null) {
                return "Error: No existe un producto con el ID " + id + ".";
            }

            // Actualizamos con los nuevos datos
            Producto actualizado = new Producto(id, nombre.trim(), precio, cantidad);
            productoDAO.actualizar(actualizado);
            return "Producto modificado correctamente.";

        } catch (IOException e) {
            return "Error al acceder al archivo: " + e.getMessage();
        }
    }

    /**
     * Elimina un producto del sistema por su ID.
     *
     * @param id El ID del producto a eliminar.
     * @return Mensaje indicando el resultado de la operación.
     */
    public String eliminarProducto(int id) {
        if (id <= 0) {
            return "Error: El ID debe ser mayor que 0.";
        }

        try {
            // Verificamos que el producto exista antes de intentar eliminar
            Producto existente = productoDAO.buscarPorId(id);
            if (existente == null) {
                return "Error: No existe un producto con el ID " + id + ".";
            }

            productoDAO.eliminar(id);
            return "Producto eliminado correctamente.";

        } catch (IOException e) {
            return "Error al acceder al archivo: " + e.getMessage();
        }
    }

    /**
     * Valida que los datos de un producto sean correctos según las reglas del sistema.
     *
     * @return null si todo está bien, o un mensaje de error si hay algún problema.
     */
    private String validarDatos(int id, String nombre, double precio, int cantidad) {
        if (id <= 0) {
            return "El ID debe ser un número mayor que 0.";
        }

        if (nombre == null || nombre.trim().isEmpty()) {
            return "El nombre del producto no puede estar vacío.";
        }

        if (precio <= 0) {
            return "El precio debe ser un valor mayor que 0.";
        }

        if (cantidad < 0) {
            return "La cantidad no puede ser un valor negativo.";
        }

        return null; // Todos los datos son válidos
    }
}
