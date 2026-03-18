package datos;

import entidades.Producto;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase de acceso a datos para Producto.
 * Capa: Datos (DAO - Data Access Object)
 * Responsabilidad: Leer y escribir en el archivo productos.txt.
 *                  No contiene lógica de negocio ni interacción con el usuario.
 */
public class ProductoDAO {

    // Ruta del archivo donde se guardan los productos
    private static final String RUTA_ARCHIVO = "productos.txt";

    // Delimitador usado para separar los campos en cada línea
    private static final String DELIMITADOR = "|";

    /**
     * Guarda un nuevo producto al final del archivo.
     * Si el archivo no existe, lo crea automáticamente.
     *
     * @param producto El producto a guardar.
     * @throws IOException Si ocurre un error al escribir el archivo.
     */
    public void guardar(Producto producto) throws IOException {
        // true = modo append (agrega al final sin borrar lo existente)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(RUTA_ARCHIVO, true))) {
            writer.write(convertirALinea(producto));
            writer.newLine();
        }
    }

    /**
     * Lee todos los productos desde el archivo.
     *
     * @return Lista con todos los productos encontrados.
     * @throws IOException Si ocurre un error al leer el archivo.
     */
    public List<Producto> listar() throws IOException {
        List<Producto> productos = new ArrayList<>();
        File archivo = new File(RUTA_ARCHIVO);

        // Si el archivo no existe, retornamos lista vacía sin error
        if (!archivo.exists()) {
            return productos;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(RUTA_ARCHIVO))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                // Ignoramos líneas vacías
                if (!linea.trim().isEmpty()) {
                    Producto producto = convertirAProducto(linea);
                    if (producto != null) {
                        productos.add(producto);
                    }
                }
            }
        }

        return productos;
    }

    /**
     * Busca un producto por su ID.
     *
     * @param id El ID del producto a buscar.
     * @return El producto encontrado, o null si no existe.
     * @throws IOException Si ocurre un error al leer el archivo.
     */
    public Producto buscarPorId(int id) throws IOException {
        List<Producto> productos = listar();

        for (Producto producto : productos) {
            if (producto.getId() == id) {
                return producto;
            }
        }

        return null; // No se encontró
    }

    /**
     * Actualiza un producto existente.
     * Lee todos los productos, reemplaza el que coincide con el ID,
     * y reescribe el archivo completo.
     *
     * @param productoActualizado El producto con los datos nuevos.
     * @throws IOException Si ocurre un error al leer o escribir el archivo.
     */
    public void actualizar(Producto productoActualizado) throws IOException {
        List<Producto> productos = listar();
        boolean encontrado = false;

        // Reemplazamos el producto que tiene el mismo ID
        for (int i = 0; i < productos.size(); i++) {
            if (productos.get(i).getId() == productoActualizado.getId()) {
                productos.set(i, productoActualizado);
                encontrado = true;
                break;
            }
        }

        // Solo reescribimos si encontramos el producto
        if (encontrado) {
            reescribirArchivo(productos);
        }
    }

    /**
     * Elimina físicamente un producto del archivo por su ID.
     * Lee todos los productos, elimina el que coincide con el ID,
     * y reescribe el archivo sin ese producto.
     *
     * @param id El ID del producto a eliminar.
     * @throws IOException Si ocurre un error al leer o escribir el archivo.
     */
    public void eliminar(int id) throws IOException {
        List<Producto> productos = listar();
        List<Producto> productosActualizados = new ArrayList<>();

        // Agregamos todos los productos MENOS el que queremos eliminar
        for (Producto producto : productos) {
            if (producto.getId() != id) {
                productosActualizados.add(producto);
            }
        }

        reescribirArchivo(productosActualizados);
    }

    /**
     * Reescribe el archivo completo con la lista de productos proporcionada.
     * Método privado de apoyo para actualizar y eliminar.
     *
     * @param productos La lista de productos a guardar.
     * @throws IOException Si ocurre un error al escribir el archivo.
     */
    private void reescribirArchivo(List<Producto> productos) throws IOException {
        // false = no append, sobreescribe el archivo desde cero
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(RUTA_ARCHIVO, false))) {
            for (Producto producto : productos) {
                writer.write(convertirALinea(producto));
                writer.newLine();
            }
        }
    }

    /**
     * Convierte un objeto Producto en una línea de texto con formato delimitado.
     * Ejemplo de resultado: "1|Laptop|550000.0|3"
     *
     * @param producto El producto a convertir.
     * @return Línea de texto con los datos del producto.
     */
    private String convertirALinea(Producto producto) {
        return producto.getId() + DELIMITADOR +
               producto.getNombre() + DELIMITADOR +
               producto.getPrecio() + DELIMITADOR +
               producto.getCantidad();
    }

    /**
     * Convierte una línea de texto del archivo en un objeto Producto.
     * Ejemplo de entrada: "1|Laptop|550000.0|3"
     *
     * @param linea La línea de texto a convertir.
     * @return Un objeto Producto con los datos leídos, o null si la línea es inválida.
     */
    private Producto convertirAProducto(String linea) {
        try {
            // Dividimos la línea usando el delimitador "|"
            // El \\ es necesario porque "|" es un carácter especial en expresiones regulares
            String[] partes = linea.split("\\|");

            if (partes.length != 4) {
                return null; // La línea no tiene el formato correcto
            }

            int id = Integer.parseInt(partes[0].trim());
            String nombre = partes[1].trim();
            double precio = Double.parseDouble(partes[2].trim());
            int cantidad = Integer.parseInt(partes[3].trim());

            return new Producto(id, nombre, precio, cantidad);

        } catch (NumberFormatException e) {
            // Si algún número no se puede parsear, ignoramos esa línea
            System.out.println("Advertencia: se encontró una línea con formato incorrecto en el archivo.");
            return null;
        }
    }
}
