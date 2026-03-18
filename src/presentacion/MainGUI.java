package presentacion;

import entidades.Producto;
import negocio.ProductoService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Interfaz gráfica moderna del Sistema de Gestión de Productos.
 * Capa: Presentación — solo llama a ProductoService.
 * Sin librerías externas, solo Java Swing (incluido en el JDK).
 */
public class MainGUI extends JFrame {

    // -------------------------------------------------------
    // Paleta de colores del tema
    // -------------------------------------------------------
    private static final Color AZUL_OSCURO   = new Color(26,  43,  77);
    private static final Color AZUL_MEDIO    = new Color(41,  98, 162);
    private static final Color AZUL_CLARO    = new Color(59, 130, 246);
    private static final Color VERDE         = new Color(34, 197, 94);
    private static final Color ROJO          = new Color(239, 68, 68);
    private static final Color AMARILLO      = new Color(234, 179,  8);
    private static final Color GRIS_OSCURO   = new Color(100, 116, 139);
    private static final Color GRIS_FONDO    = new Color(241, 245, 249);
    private static final Color BLANCO        = Color.WHITE;
    private static final Color FILA_PAR      = new Color(248, 250, 252);
    private static final Color FILA_IMPAR    = Color.WHITE;
    private static final Color SELECCION     = new Color(219, 234, 254);

    // Servicio de negocio
    private ProductoService servicio;

    // Componentes de la tabla
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    // Barra de estado inferior
    private JLabel etiquetaEstado;

    // -------------------------------------------------------
    // Constructor
    // -------------------------------------------------------
    public MainGUI() {
        servicio = new ProductoService();
        configurarVentana();
        agregarComponentes();
        cargarTabla();
    }

    // -------------------------------------------------------
    // Configuración de la ventana principal
    // -------------------------------------------------------
    private void configurarVentana() {
        setTitle("Sistema de Gestión de Productos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 600);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);
        getContentPane().setBackground(GRIS_FONDO);
        setLayout(new BorderLayout());
    }

    // -------------------------------------------------------
    // Construye y ensambla todos los paneles
    // -------------------------------------------------------
    private void agregarComponentes() {
        add(crearPanelEncabezado(), BorderLayout.NORTH);
        add(crearPanelCentral(),   BorderLayout.CENTER);
        add(crearBarraEstado(),    BorderLayout.SOUTH);
    }

    // -------------------------------------------------------
    // Panel de encabezado con gradiente azul
    // -------------------------------------------------------
    private JPanel crearPanelEncabezado() {
        // Panel con gradiente pintado manualmente
        JPanel encabezado = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gradiente = new GradientPaint(
                    0, 0, AZUL_OSCURO,
                    getWidth(), 0, AZUL_MEDIO
                );
                g2.setPaint(gradiente);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        encabezado.setPreferredSize(new Dimension(0, 90));
        encabezado.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));

        // Icono decorativo (símbolo Unicode)
        JLabel icono = new JLabel("\uD83D\uDCE6");
        icono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        icono.setForeground(BLANCO);
        icono.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15));

        // Bloque de texto: título + subtítulo
        JPanel bloqueTexto = new JPanel(new GridLayout(2, 1));
        bloqueTexto.setOpaque(false);

        JLabel titulo = new JLabel("Sistema de Gestión de Productos");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(BLANCO);

        JLabel subtitulo = new JLabel("Administra tu inventario de forma sencilla");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setForeground(new Color(180, 210, 255));

        bloqueTexto.add(titulo);
        bloqueTexto.add(subtitulo);

        encabezado.add(icono, BorderLayout.WEST);
        encabezado.add(bloqueTexto, BorderLayout.CENTER);

        return encabezado;
    }

    // -------------------------------------------------------
    // Panel central: barra de acciones + tabla
    // -------------------------------------------------------
    private JPanel crearPanelCentral() {
        JPanel central = new JPanel(new BorderLayout(0, 0));
        central.setBackground(GRIS_FONDO);
        central.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));

        central.add(crearBarraAcciones(), BorderLayout.NORTH);
        central.add(crearPanelTabla(),   BorderLayout.CENTER);

        return central;
    }

    // -------------------------------------------------------
    // Barra de acciones con botones estilizados
    // -------------------------------------------------------
    private JPanel crearBarraAcciones() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        barra.setBackground(GRIS_FONDO);
        barra.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));

        JButton btnAgregar   = crearBoton("+ Agregar",   VERDE,       BLANCO);
        JButton btnModificar = crearBoton("✎ Modificar", AZUL_CLARO,  BLANCO);
        JButton btnEliminar  = crearBoton("✕ Eliminar",  ROJO,        BLANCO);
        JButton btnBuscar    = crearBoton("⌕ Buscar",    AMARILLO,    AZUL_OSCURO);
        JButton btnRefrescar = crearBoton("↺ Refrescar", GRIS_OSCURO, BLANCO);

        barra.add(btnAgregar);
        barra.add(btnModificar);
        barra.add(btnEliminar);
        barra.add(btnBuscar);
        barra.add(Box.createHorizontalStrut(10));
        barra.add(btnRefrescar);

        btnAgregar.addActionListener(e   -> mostrarDialogoAgregar());
        btnModificar.addActionListener(e -> mostrarDialogoModificar());
        btnEliminar.addActionListener(e  -> mostrarDialogoEliminar());
        btnBuscar.addActionListener(e    -> mostrarDialogoBuscar());
        btnRefrescar.addActionListener(e -> { cargarTabla(); actualizarEstado("Tabla actualizada."); });

        return barra;
    }

    // -------------------------------------------------------
    // Panel de la tabla con bordes redondeados simulados
    // -------------------------------------------------------
    private JPanel crearPanelTabla() {
        // Columnas
        String[] columnas = {"  ID", "  Nombre", "  Precio ($)", "  Cantidad"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tabla = new JTable(modeloTabla);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabla.setRowHeight(38);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setSelectionBackground(SELECCION);
        tabla.setSelectionForeground(AZUL_OSCURO);
        tabla.setBackground(BLANCO);
        tabla.setFillsViewportHeight(true);

        // Encabezado de la tabla
        JTableHeader header = tabla.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(AZUL_OSCURO);
        header.setForeground(BLANCO);
        header.setPreferredSize(new Dimension(0, 42));
        header.setBorder(BorderFactory.createEmptyBorder());
        header.setReorderingAllowed(false);

        // Anchos de columnas
        tabla.getColumnModel().getColumn(0).setPreferredWidth(60);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(380);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(150);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(120);

        // Renderer con filas alternadas y alineación
        aplicarRendererTabla();

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225), 1));
        scroll.getViewport().setBackground(BLANCO);

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(GRIS_FONDO);
        contenedor.add(scroll, BorderLayout.CENTER);
        return contenedor;
    }

    // -------------------------------------------------------
    // Renderer: filas alternadas + columna precio alineada
    // -------------------------------------------------------
    private void aplicarRendererTabla() {
        DefaultTableCellRenderer rendererGeneral = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                if (!selected) {
                    setBackground(row % 2 == 0 ? FILA_PAR : FILA_IMPAR);
                    setForeground(AZUL_OSCURO);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setFont(new Font("Segoe UI", Font.PLAIN, 14));
                return this;
            }
        };

        // Renderer especial para precio: negrita y alineado a la derecha
        DefaultTableCellRenderer rendererPrecio = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                if (!selected) {
                    setBackground(row % 2 == 0 ? FILA_PAR : FILA_IMPAR);
                    setForeground(new Color(22, 101, 52)); // verde oscuro
                }
                setHorizontalAlignment(SwingConstants.RIGHT);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 20));
                setFont(new Font("Segoe UI", Font.BOLD, 14));
                return this;
            }
        };

        // Renderer especial para cantidad: centrado
        DefaultTableCellRenderer rendererCantidad = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                if (!selected) {
                    setBackground(row % 2 == 0 ? FILA_PAR : FILA_IMPAR);
                    setForeground(AZUL_OSCURO);
                }
                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(BorderFactory.createEmptyBorder());
                setFont(new Font("Segoe UI", Font.PLAIN, 14));
                return this;
            }
        };

        tabla.getColumnModel().getColumn(0).setCellRenderer(rendererGeneral);
        tabla.getColumnModel().getColumn(1).setCellRenderer(rendererGeneral);
        tabla.getColumnModel().getColumn(2).setCellRenderer(rendererPrecio);
        tabla.getColumnModel().getColumn(3).setCellRenderer(rendererCantidad);
    }

    // -------------------------------------------------------
    // Barra de estado inferior
    // -------------------------------------------------------
    private JPanel crearBarraEstado() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(AZUL_OSCURO);
        barra.setPreferredSize(new Dimension(0, 30));
        barra.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

        etiquetaEstado = new JLabel("Listo  —  Selecciona un producto de la tabla para modificarlo o eliminarlo.");
        etiquetaEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaEstado.setForeground(new Color(180, 210, 255));

        barra.add(etiquetaEstado, BorderLayout.WEST);
        return barra;
    }

    // -------------------------------------------------------
    // Método auxiliar para crear botones con hover
    // -------------------------------------------------------
    private JButton crearBoton(String texto, Color fondo, Color textoColor) {
        JButton boton = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boton.setBackground(fondo);
        boton.setForeground(textoColor);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(false);
        boton.setOpaque(false);
        boton.setPreferredSize(new Dimension(125, 38));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Efecto hover: oscurecer un poco al pasar el mouse
        Color fondoHover = fondo.darker();
        boton.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { boton.setBackground(fondoHover); }
            @Override public void mouseExited(MouseEvent e)  { boton.setBackground(fondo); }
        });

        return boton;
    }

    // -------------------------------------------------------
    // Crea un formulario estilizado para los diálogos
    // -------------------------------------------------------
    private JPanel crearPanelFormulario(String[] etiquetas, JTextField[] campos) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BLANCO);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        for (int i = 0; i < etiquetas.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.3;
            JLabel lbl = new JLabel(etiquetas[i]);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lbl.setForeground(AZUL_OSCURO);
            panel.add(lbl, gbc);

            gbc.gridx = 1; gbc.weightx = 0.7;
            estilizarCampo(campos[i]);
            panel.add(campos[i], gbc);
        }
        return panel;
    }

    // Aplica estilo uniforme a los campos de texto
    private void estilizarCampo(JTextField campo) {
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campo.setPreferredSize(new Dimension(220, 34));
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
    }

    // Muestra un diálogo con el formulario y devuelve OK o CANCEL
    private int mostrarDialogoFormulario(String titulo, JPanel panel) {
        return JOptionPane.showConfirmDialog(
            this, panel, titulo,
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );
    }

    // -------------------------------------------------------
    // Carga los productos en la tabla
    // -------------------------------------------------------
    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        List<Producto> productos = servicio.listarProductos();

        if (productos.isEmpty()) {
            modeloTabla.addRow(new Object[]{"", "No hay productos registrados", "", ""});
            actualizarEstado("No hay productos en el inventario.");
            return;
        }

        for (Producto p : productos) {
            modeloTabla.addRow(new Object[]{
                p.getId(),
                "  " + p.getNombre(),
                String.format("%.2f", p.getPrecio()),
                p.getCantidad()
            });
        }
        actualizarEstado(productos.size() + " producto(s) cargado(s).");
    }

    // -------------------------------------------------------
    // Diálogo: Agregar producto
    // -------------------------------------------------------
    private void mostrarDialogoAgregar() {
        JTextField campoId       = new JTextField();
        JTextField campoNombre   = new JTextField();
        JTextField campoPrecio   = new JTextField();
        JTextField campoCantidad = new JTextField();

        JPanel panel = crearPanelFormulario(
            new String[]{"ID:", "Nombre:", "Precio ($):", "Cantidad:"},
            new JTextField[]{campoId, campoNombre, campoPrecio, campoCantidad}
        );

        if (mostrarDialogoFormulario("Agregar nuevo producto", panel) == JOptionPane.OK_OPTION) {
            try {
                int    id       = Integer.parseInt(campoId.getText().trim());
                String nombre   = campoNombre.getText();
                double precio   = Double.parseDouble(campoPrecio.getText().trim());
                int    cantidad = Integer.parseInt(campoCantidad.getText().trim());

                String resultado = servicio.agregarProducto(id, nombre, precio, cantidad);
                mostrarMensaje(resultado);
                cargarTabla();

            } catch (NumberFormatException ex) {
                mostrarError("ID, Precio y Cantidad deben ser números válidos.");
            }
        }
    }

    // -------------------------------------------------------
    // Diálogo: Modificar producto (fila seleccionada)
    // -------------------------------------------------------
    private void mostrarDialogoModificar() {
        int fila = tabla.getSelectedRow();
        if (fila == -1 || modeloTabla.getValueAt(fila, 0).toString().isEmpty()) {
            mostrarError("Selecciona un producto de la tabla para modificarlo.");
            return;
        }

        String idActual       = modeloTabla.getValueAt(fila, 0).toString();
        String nombreActual   = modeloTabla.getValueAt(fila, 1).toString().trim();
        String precioActual   = modeloTabla.getValueAt(fila, 2).toString();
        String cantidadActual = modeloTabla.getValueAt(fila, 3).toString();

        JTextField campoId       = new JTextField(idActual);
        JTextField campoNombre   = new JTextField(nombreActual);
        JTextField campoPrecio   = new JTextField(precioActual);
        JTextField campoCantidad = new JTextField(cantidadActual);

        campoId.setEditable(false);
        campoId.setBackground(new Color(241, 245, 249));
        campoId.setForeground(GRIS_OSCURO);

        JPanel panel = crearPanelFormulario(
            new String[]{"ID (fijo):", "Nuevo nombre:", "Nuevo precio ($):", "Nueva cantidad:"},
            new JTextField[]{campoId, campoNombre, campoPrecio, campoCantidad}
        );

        if (mostrarDialogoFormulario("Modificar producto", panel) == JOptionPane.OK_OPTION) {
            try {
                int    id       = Integer.parseInt(idActual);
                String nombre   = campoNombre.getText();
                double precio   = Double.parseDouble(campoPrecio.getText().trim());
                int    cantidad = Integer.parseInt(campoCantidad.getText().trim());

                String resultado = servicio.modificarProducto(id, nombre, precio, cantidad);
                mostrarMensaje(resultado);
                cargarTabla();

            } catch (NumberFormatException ex) {
                mostrarError("Precio y Cantidad deben ser números válidos.");
            }
        }
    }

    // -------------------------------------------------------
    // Diálogo: Eliminar producto (fila seleccionada)
    // -------------------------------------------------------
    private void mostrarDialogoEliminar() {
        int fila = tabla.getSelectedRow();
        if (fila == -1 || modeloTabla.getValueAt(fila, 0).toString().isEmpty()) {
            mostrarError("Selecciona un producto de la tabla para eliminarlo.");
            return;
        }

        String idTexto = modeloTabla.getValueAt(fila, 0).toString();
        String nombre  = modeloTabla.getValueAt(fila, 1).toString().trim();

        // Panel de confirmación con advertencia visual
        JPanel panelConfirm = new JPanel(new BorderLayout(10, 10));
        panelConfirm.setBackground(BLANCO);
        panelConfirm.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel advertencia = new JLabel("Esta acción no se puede deshacer.");
        advertencia.setFont(new Font("Segoe UI", Font.BOLD, 13));
        advertencia.setForeground(ROJO);

        JLabel mensaje = new JLabel("<html>¿Deseas eliminar el producto <b>" + nombre + "</b> (ID: " + idTexto + ")?</html>");
        mensaje.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        panelConfirm.add(mensaje,     BorderLayout.CENTER);
        panelConfirm.add(advertencia, BorderLayout.SOUTH);

        int confirm = JOptionPane.showConfirmDialog(
            this, panelConfirm, "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String resultado = servicio.eliminarProducto(Integer.parseInt(idTexto));
                mostrarMensaje(resultado);
                cargarTabla();
            } catch (NumberFormatException ex) {
                mostrarError("Error al leer el ID del producto.");
            }
        }
    }

    // -------------------------------------------------------
    // Diálogo: Buscar producto por ID
    // -------------------------------------------------------
    private void mostrarDialogoBuscar() {
        JTextField campoId = new JTextField();
        JPanel panel = crearPanelFormulario(
            new String[]{"ID a buscar:"},
            new JTextField[]{campoId}
        );

        if (mostrarDialogoFormulario("Buscar producto por ID", panel) == JOptionPane.OK_OPTION) {
            String entrada = campoId.getText().trim();
            if (entrada.isEmpty()) return;

            try {
                int id = Integer.parseInt(entrada);
                Producto encontrado = servicio.buscarPorId(id);

                if (encontrado != null) {
                    // Resaltar la fila en la tabla si el producto existe
                    resaltarFilaEnTabla(id);
                    actualizarEstado("Producto encontrado: " + encontrado.getNombre());

                    JPanel resultado = new JPanel(new GridLayout(4, 2, 10, 10));
                    resultado.setBackground(BLANCO);
                    resultado.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

                    agregarFilaInfo(resultado, "ID:",       String.valueOf(encontrado.getId()));
                    agregarFilaInfo(resultado, "Nombre:",   encontrado.getNombre());
                    agregarFilaInfo(resultado, "Precio:",   "$ " + String.format("%.2f", encontrado.getPrecio()));
                    agregarFilaInfo(resultado, "Cantidad:", String.valueOf(encontrado.getCantidad()));

                    JOptionPane.showMessageDialog(this, resultado,
                        "Producto encontrado", JOptionPane.PLAIN_MESSAGE);
                } else {
                    mostrarError("No se encontró ningún producto con ID " + id + ".");
                    actualizarEstado("Búsqueda sin resultados para ID " + id + ".");
                }

            } catch (NumberFormatException ex) {
                mostrarError("El ID debe ser un número entero.");
            }
        }
    }

    // Agrega un par etiqueta-valor al panel de resultado de búsqueda
    private void agregarFilaInfo(JPanel panel, String etiqueta, String valor) {
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(AZUL_OSCURO);

        JLabel val = new JLabel(valor);
        val.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        val.setForeground(GRIS_OSCURO);

        panel.add(lbl);
        panel.add(val);
    }

    // Selecciona y hace scroll hasta la fila con el ID indicado
    private void resaltarFilaEnTabla(int id) {
        for (int i = 0; i < modeloTabla.getRowCount(); i++) {
            Object valor = modeloTabla.getValueAt(i, 0);
            if (!valor.toString().isEmpty() && Integer.parseInt(valor.toString()) == id) {
                tabla.setRowSelectionInterval(i, i);
                tabla.scrollRectToVisible(tabla.getCellRect(i, 0, true));
                return;
            }
        }
    }

    // -------------------------------------------------------
    // Actualiza el texto de la barra de estado
    // -------------------------------------------------------
    private void actualizarEstado(String mensaje) {
        etiquetaEstado.setText(mensaje);
    }

    // -------------------------------------------------------
    // Muestra mensajes de éxito o error como diálogos
    // -------------------------------------------------------
    private void mostrarMensaje(String mensaje) {
        boolean esError = mensaje.toLowerCase().startsWith("error");
        if (esError) {
            JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
            actualizarEstado("Error: " + mensaje);
        } else {
            JOptionPane.showMessageDialog(this, mensaje, "Listo", JOptionPane.INFORMATION_MESSAGE);
            actualizarEstado(mensaje);
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
        actualizarEstado("Error: " + mensaje);
    }

    // -------------------------------------------------------
    // Punto de entrada
    // -------------------------------------------------------
    public static void main(String[] args) {
        // Desactivar look and feel del sistema para usar el diseño personalizado
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // No es crítico si falla
        }

        SwingUtilities.invokeLater(() -> {
            MainGUI ventana = new MainGUI();
            ventana.setVisible(true);
        });
    }
}
