/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

import controlador.InventarioController;
import modelo.Proveedor;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Vista para gestionar proveedores usando Swing
 */
public class VistaProveedores extends JFrame {
    
    private InventarioController controller;
    
    // Componentes de la interfaz
    private JTable tablaProveedores;
    private DefaultTableModel modeloTabla;
    private JTextField txtNombre, txtRuc, txtTelefono, txtEmail, txtDireccion, txtBuscar;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnNuevo, btnBuscar;
    private JLabel lblTotalProveedores, lblTotalCompras;
    
    public VistaProveedores() {
        controller = new InventarioController();
        inicializarComponentes();
        cargarDatos();
    }
    
    private void inicializarComponentes() {
        setTitle("BIKES DERSA - Gestión de Proveedores");
        setSize(1100, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        
        // Panel superior - Búsqueda
        JPanel panelBusqueda = crearPanelBusqueda();
        add(panelBusqueda, BorderLayout.NORTH);
        
        // Panel central - Tabla
        JPanel panelTabla = crearPanelTabla();
        add(panelTabla, BorderLayout.CENTER);
        
        // Panel derecho - Formulario
        JPanel panelFormulario = crearPanelFormulario();
        add(panelFormulario, BorderLayout.EAST);
        
        // Panel inferior - Información
        JPanel panelInfo = crearPanelInfo();
        add(panelInfo, BorderLayout.SOUTH);
    }
    
    private JPanel crearPanelBusqueda() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Búsqueda"));
        
        panel.add(new JLabel("Buscar proveedor:"));
        txtBuscar = new JTextField(25);
        panel.add(txtBuscar);
        
        btnBuscar = new JButton("🔍 Buscar");
        btnBuscar.addActionListener(e -> buscarProveedores());
        panel.add(btnBuscar);
        
        JButton btnMostrarTodos = new JButton("Mostrar Todos");
        btnMostrarTodos.addActionListener(e -> cargarDatos());
        panel.add(btnMostrarTodos);
        
        JButton btnProveedoresFrecuentes = new JButton("⭐ Top Proveedores");
        btnProveedoresFrecuentes.addActionListener(e -> mostrarProveedoresFrecuentes());
        panel.add(btnProveedoresFrecuentes);
        
        return panel;
    }
    
    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Lista de Proveedores"));
        
        String[] columnas = {"ID", "Nombre", "RUC", "Teléfono", "Email", "Dirección"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaProveedores = new JTable(modeloTabla);
        tablaProveedores.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaProveedores.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarProveedorSeleccionado();
            }
        });
        
        // Ajustar anchos de columna
        tablaProveedores.getColumnModel().getColumn(0).setPreferredWidth(40);
        tablaProveedores.getColumnModel().getColumn(1).setPreferredWidth(200);
        tablaProveedores.getColumnModel().getColumn(2).setPreferredWidth(100);
        tablaProveedores.getColumnModel().getColumn(3).setPreferredWidth(100);
        tablaProveedores.getColumnModel().getColumn(4).setPreferredWidth(150);
        tablaProveedores.getColumnModel().getColumn(5).setPreferredWidth(200);
        
        JScrollPane scrollPane = new JScrollPane(tablaProveedores);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Datos del Proveedor"));
        panel.setPreferredSize(new Dimension(350, 0));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Nombre
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("* Nombre:"), gbc);
        gbc.gridx = 1;
        txtNombre = new JTextField(20);
        panel.add(txtNombre, gbc);
        
        // RUC
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("* RUC (11 dígitos):"), gbc);
        gbc.gridx = 1;
        txtRuc = new JTextField(20);
        panel.add(txtRuc, gbc);
        
        // Teléfono
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Teléfono:"), gbc);
        gbc.gridx = 1;
        txtTelefono = new JTextField(20);
        panel.add(txtTelefono, gbc);
        
        // Email
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        txtEmail = new JTextField(20);
        panel.add(txtEmail, gbc);
        
        // Dirección
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Dirección:"), gbc);
        gbc.gridx = 1;
        txtDireccion = new JTextField(20);
        panel.add(txtDireccion, gbc);
        
        // Nota
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        JLabel lblNota = new JLabel("* Campos obligatorios");
        lblNota.setFont(new Font("Arial", Font.ITALIC, 10));
        lblNota.setForeground(Color.GRAY);
        panel.add(lblNota, gbc);
        
        // Botones
        JPanel panelBotones = new JPanel(new GridLayout(2, 2, 5, 5));
        
        btnNuevo = new JButton("Nuevo");
        btnNuevo.addActionListener(e -> limpiarFormulario());
        panelBotones.add(btnNuevo);
        
        btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(e -> guardarProveedor());
        panelBotones.add(btnGuardar);
        
        btnActualizar = new JButton("Actualizar");
        btnActualizar.addActionListener(e -> actualizarProveedor());
        btnActualizar.setEnabled(false);
        panelBotones.add(btnActualizar);
        
        btnEliminar = new JButton("Eliminar");
        btnEliminar.addActionListener(e -> eliminarProveedor());
        btnEliminar.setEnabled(false);
        btnEliminar.setForeground(Color.RED);
        panelBotones.add(btnEliminar);
        
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        panel.add(panelBotones, gbc);
        
        // Botón para ver historial
        JButton btnVerHistorial = new JButton("📊 Ver Historial de Compras");
        btnVerHistorial.addActionListener(e -> verHistorialCompras());
        gbc.gridy = 7;
        panel.add(btnVerHistorial, gbc);
        
        return panel;
    }
    
    private JPanel crearPanelInfo() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Información"));
        
        lblTotalProveedores = new JLabel("Total de proveedores: 0");
        lblTotalProveedores.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(lblTotalProveedores);
        
        panel.add(new JLabel("  |  "));
        
        lblTotalCompras = new JLabel("Total invertido: S/ 0.00");
        lblTotalCompras.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(lblTotalCompras);
        
        return panel;
    }
    
    private void cargarDatos() {
        modeloTabla.setRowCount(0);
        List<Proveedor> proveedores = controller.listarProveedores();
        double totalInvertido = 0;
        
        for (Proveedor p : proveedores) {
            Object[] fila = {
                p.getIdProveedor(),
                p.getNombre(),
                p.getRuc(),
                p.getTelefono(),
                p.getEmail(),
                p.getDireccion()
            };
            modeloTabla.addRow(fila);
            totalInvertido += controller.obtenerTotalComprasProveedor(p.getIdProveedor());
        }
        
        lblTotalProveedores.setText("Total de proveedores: " + proveedores.size());
        lblTotalCompras.setText("Total invertido: S/ " + String.format("%.2f", totalInvertido));
    }
    
    private void buscarProveedores() {
        String texto = txtBuscar.getText().trim();
        if (texto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese un texto para buscar");
            return;
        }
        
        modeloTabla.setRowCount(0);
        List<Proveedor> proveedores = controller.buscarProveedores(texto);
        
        if (proveedores.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No se encontraron resultados");
        } else {
            for (Proveedor p : proveedores) {
                Object[] fila = {
                    p.getIdProveedor(),
                    p.getNombre(),
                    p.getRuc(),
                    p.getTelefono(),
                    p.getEmail(),
                    p.getDireccion()
                };
                modeloTabla.addRow(fila);
            }
        }
    }
    
    private void mostrarProveedoresFrecuentes() {
        modeloTabla.setRowCount(0);
        List<Proveedor> proveedores = controller.obtenerProveedoresFrecuentes(10);
        
        for (Proveedor p : proveedores) {
            Object[] fila = {
                p.getIdProveedor(),
                p.getNombre() + " ⭐",
                p.getRuc(),
                p.getTelefono(),
                p.getEmail(),
                p.getDireccion()
            };
            modeloTabla.addRow(fila);
        }
        
        JOptionPane.showMessageDialog(this,
            "Mostrando los " + proveedores.size() + " proveedores más frecuentes",
            "Top Proveedores",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void guardarProveedor() {
        try {
            String nombre = txtNombre.getText().trim();
            String ruc = txtRuc.getText().trim();
            String telefono = txtTelefono.getText().trim();
            String email = txtEmail.getText().trim();
            String direccion = txtDireccion.getText().trim();
            
            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El nombre es obligatorio");
                return;
            }
            
            if (controller.registrarProveedor(nombre, ruc, telefono, email, direccion)) {
                JOptionPane.showMessageDialog(this, "✓ Proveedor guardado exitosamente");
                limpiarFormulario();
                cargarDatos();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "✗ Error al guardar proveedor. Verifique que el RUC no esté duplicado",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void actualizarProveedor() {
        int fila = tablaProveedores.getSelectedRow();
        if (fila == -1) return;
        
        try {
            int id = (int) modeloTabla.getValueAt(fila, 0);
            Proveedor proveedor = controller.obtenerProveedor(id);
            
            proveedor.setNombre(txtNombre.getText().trim());
            proveedor.setRuc(txtRuc.getText().trim());
            proveedor.setTelefono(txtTelefono.getText().trim());
            proveedor.setEmail(txtEmail.getText().trim());
            proveedor.setDireccion(txtDireccion.getText().trim());
            
            if (controller.actualizarProveedor(proveedor)) {
                JOptionPane.showMessageDialog(this, "✓ Proveedor actualizado exitosamente");
                limpiarFormulario();
                cargarDatos();
            } else {
                JOptionPane.showMessageDialog(this, "✗ Error al actualizar proveedor");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void eliminarProveedor() {
        int fila = tablaProveedores.getSelectedRow();
        if (fila == -1) return;
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de eliminar este proveedor?\n" +
            "ADVERTENCIA: No se puede eliminar si existen compras asociadas",
            "Confirmar Eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) modeloTabla.getValueAt(fila, 0);
            if (controller.eliminarProveedor(id)) {
                JOptionPane.showMessageDialog(this, "✓ Proveedor eliminado exitosamente");
                limpiarFormulario();
                cargarDatos();
            } else {
                JOptionPane.showMessageDialog(this,
                    "✗ No se puede eliminar el proveedor.\n" +
                    "Puede que existan compras asociadas a este proveedor.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void cargarProveedorSeleccionado() {
        int fila = tablaProveedores.getSelectedRow();
        if (fila != -1) {
            txtNombre.setText((String) modeloTabla.getValueAt(fila, 1));
            txtRuc.setText((String) modeloTabla.getValueAt(fila, 2));
            txtTelefono.setText((String) modeloTabla.getValueAt(fila, 3));
            txtEmail.setText((String) modeloTabla.getValueAt(fila, 4));
            txtDireccion.setText((String) modeloTabla.getValueAt(fila, 5));
            
            btnGuardar.setEnabled(false);
            btnActualizar.setEnabled(true);
            btnEliminar.setEnabled(true);
        }
    }
    
    private void verHistorialCompras() {
        int fila = tablaProveedores.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un proveedor primero");
            return;
        }
        
        int idProveedor = (int) modeloTabla.getValueAt(fila, 0);
        String nombreProveedor = (String) modeloTabla.getValueAt(fila, 1);
        double totalCompras = controller.obtenerTotalComprasProveedor(idProveedor);
        
        String mensaje = String.format(
            "Proveedor: %s\n" +
            "RUC: %s\n\n" +
            "Total invertido en compras: S/ %.2f\n\n" +
            "Para ver el detalle completo, consulte el reporte de compras.",
            nombreProveedor,
            modeloTabla.getValueAt(fila, 2),
            totalCompras
        );
        
        JOptionPane.showMessageDialog(this, mensaje, 
            "Historial de Compras", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void limpiarFormulario() {
        txtNombre.setText("");
        txtRuc.setText("");
        txtTelefono.setText("");
        txtEmail.setText("");
        txtDireccion.setText("");
        
        btnGuardar.setEnabled(true);
        btnActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);
        
        tablaProveedores.clearSelection();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VistaProveedores vista = new VistaProveedores();
            vista.setVisible(true);
        });
    }
}