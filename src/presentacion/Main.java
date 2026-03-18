package presentacion;

import entidades.Producto;
import negocio.ProductoService;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

/**
 * Clase principal del sistema de gestión de productos.
 * Capa: Presentación
 * Responsabilidad: Mostrar el menú, capturar datos del usuario
 *                  y mostrar resultados. No contiene lógica de negocio
 *                  ni manejo de archivos directamente.
 */
public class Main {

    // Instancia del servicio de negocio
    private static ProductoService productoService = new ProductoService();

    // Scanner para leer la entrada del usuario
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("   SISTEMA DE GESTIÓN DE PRODUCTOS");
        System.out.println("===========================================");

        int opcion = -1;

        // Repetimos el menú hasta que el usuario elija salir (opción 6)
        do {
            mostrarMenu();
            opcion = leerEnteroSeguro("Seleccione una opción: ");

            switch (opcion) {
                case 1:
                    agregarProducto();
                    break;
                case 2:
                    listarProductos();
                    break;
                case 3:
                    buscarProducto();
                    break;
                case 4:
                    modificarProducto();
                    break;
                case 5:
                    eliminarProducto();
                    break;
                case 6:
                    System.out.println("\nCerrando el sistema. ¡Hasta luego!");
                    break;
                default:
                    System.out.println("\nOpción no válida. Por favor elija entre 1 y 6.");
            }

        } while (opcion != 6);

        scanner.close();
    }

    /**
     * Muestra el menú principal del sistema.
     */
    private static void mostrarMenu() {
        System.out.println("\n-------------------------------------------");
        System.out.println("  MENÚ PRINCIPAL");
        System.out.println("-------------------------------------------");
        System.out.println("  1. Agregar producto");
        System.out.println("  2. Listar todos los productos");
        System.out.println("  3. Buscar producto por ID");
        System.out.println("  4. Modificar producto");
        System.out.println("  5. Eliminar producto");
        System.out.println("  6. Salir");
        System.out.println("-------------------------------------------");
    }

    /**
     * Solicita los datos para agregar un nuevo producto.
     */
    private static void agregarProducto() {
        System.out.println("\n--- AGREGAR PRODUCTO ---");

        int id = leerEnteroSeguro("Ingrese el ID del producto: ");
        System.out.print("Ingrese el nombre del producto: ");
        String nombre = scanner.nextLine();
        double precio = leerDecimalSeguro("Ingrese el precio del producto: ");
        int cantidad = leerEnteroSeguro("Ingrese la cantidad disponible: ");

        String resultado = productoService.agregarProducto(id, nombre, precio, cantidad);
        System.out.println("\n" + resultado);
    }

    /**
     * Obtiene y muestra todos los productos registrados.
     */
    private static void listarProductos() {
        System.out.println("\n--- LISTA DE PRODUCTOS ---");

        List<Producto> productos = productoService.listarProductos();

        if (productos.isEmpty()) {
            System.out.println("No hay productos registrados en el sistema.");
        } else {
            System.out.println("Se encontraron " + productos.size() + " producto(s):\n");
            for (Producto producto : productos) {
                System.out.println("  " + producto);
            }
        }
    }

    /**
     * Solicita un ID y muestra el producto correspondiente.
     */
    private static void buscarProducto() {
        System.out.println("\n--- BUSCAR PRODUCTO ---");

        int id = leerEnteroSeguro("Ingrese el ID del producto a buscar: ");

        Producto producto = productoService.buscarPorId(id);

        if (producto != null) {
            System.out.println("\nProducto encontrado:");
            System.out.println("  " + producto);
        } else {
            System.out.println("\nNo se encontró ningún producto con el ID " + id + ".");
        }
    }

    /**
     * Solicita el ID y los nuevos datos para modificar un producto.
     */
    private static void modificarProducto() {
        System.out.println("\n--- MODIFICAR PRODUCTO ---");

        int id = leerEnteroSeguro("Ingrese el ID del producto a modificar: ");

        // Verificamos primero si el producto existe para mostrar sus datos actuales
        Producto actual = productoService.buscarPorId(id);
        if (actual == null) {
            System.out.println("\nNo existe un producto con el ID " + id + ".");
            return;
        }

        System.out.println("Producto actual: " + actual);
        System.out.println("Ingrese los nuevos datos (deje el campo igual si no desea cambiarlo):\n");

        System.out.print("Nuevo nombre [actual: " + actual.getNombre() + "]: ");
        String nombre = scanner.nextLine();
        // Si el usuario no ingresa nada, conservamos el nombre actual
        if (nombre.trim().isEmpty()) {
            nombre = actual.getNombre();
        }

        double precio = leerDecimalSeguro("Nuevo precio [actual: " + actual.getPrecio() + "]: ");
        // Si el usuario ingresa 0 o negativo al intentar conservar, pedimos el actual
        if (precio <= 0) {
            System.out.println("Valor inválido para precio, se conservará el precio actual.");
            precio = actual.getPrecio();
        }

        int cantidad = leerEnteroSeguro("Nueva cantidad [actual: " + actual.getCantidad() + "]: ");
        // Si el usuario ingresa negativo, conservamos la cantidad actual
        if (cantidad < 0) {
            System.out.println("Cantidad negativa, se conservará la cantidad actual.");
            cantidad = actual.getCantidad();
        }

        String resultado = productoService.modificarProducto(id, nombre, precio, cantidad);
        System.out.println("\n" + resultado);
    }

    /**
     * Solicita el ID del producto a eliminar y confirma la acción.
     */
    private static void eliminarProducto() {
        System.out.println("\n--- ELIMINAR PRODUCTO ---");

        int id = leerEnteroSeguro("Ingrese el ID del producto a eliminar: ");

        // Mostramos el producto antes de eliminarlo para confirmación
        Producto producto = productoService.buscarPorId(id);
        if (producto == null) {
            System.out.println("\nNo existe un producto con el ID " + id + ".");
            return;
        }

        System.out.println("Producto a eliminar: " + producto);
        System.out.print("¿Está seguro de que desea eliminar este producto? (s/n): ");
        String confirmacion = scanner.nextLine().trim().toLowerCase();

        if (confirmacion.equals("s")) {
            String resultado = productoService.eliminarProducto(id);
            System.out.println("\n" + resultado);
        } else {
            System.out.println("\nOperación cancelada.");
        }
    }

    /**
     * Lee un número entero desde la consola de forma segura.
     * Si el usuario ingresa un valor que no es número, muestra un error
     * y vuelve a pedir el dato.
     *
     * @param mensaje El mensaje a mostrar antes de pedir el dato.
     * @return El número entero ingresado por el usuario.
     */
    private static int leerEnteroSeguro(String mensaje) {
        int valor = 0;
        boolean entradaValida = false;

        while (!entradaValida) {
            System.out.print(mensaje);
            try {
                valor = scanner.nextInt();
                scanner.nextLine(); // Limpiamos el salto de línea que queda en el buffer
                entradaValida = true;
            } catch (InputMismatchException e) {
                System.out.println("Entrada inválida. Por favor ingrese un número entero.");
                scanner.nextLine(); // Limpiamos la entrada incorrecta del buffer
            }
        }

        return valor;
    }

    /**
     * Lee un número decimal desde la consola de forma segura.
     * Si el usuario ingresa un valor que no es número, muestra un error
     * y vuelve a pedir el dato.
     *
     * @param mensaje El mensaje a mostrar antes de pedir el dato.
     * @return El número decimal ingresado por el usuario.
     */
    private static double leerDecimalSeguro(String mensaje) {
        double valor = 0.0;
        boolean entradaValida = false;

        while (!entradaValida) {
            System.out.print(mensaje);
            try {
                valor = scanner.nextDouble();
                scanner.nextLine(); // Limpiamos el salto de línea que queda en el buffer
                entradaValida = true;
            } catch (InputMismatchException e) {
                System.out.println("Entrada inválida. Por favor ingrese un número válido (ejemplo: 1500.50).");
                scanner.nextLine(); // Limpiamos la entrada incorrecta del buffer
            }
        }

        return valor;
    }
}
