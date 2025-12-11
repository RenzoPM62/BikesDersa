/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

import controlador.InventarioController;
import modelo.Material;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Vista para gestionar materiales usando Swing
 * Implementa el patrón MVC
 */
public class VistaMateriales extends JFrame {
    
    private InventarioController controller;
    
    // Componentes de la interfaz
    private JTable tablaMateriales;
    private DefaultTableModel modeloTabla;
    private JTextField txtNombre, txtTipo, txtCantidad, txtPrecio, txtStockMin, txtBuscar;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnNuevo, btnBuscar;
    private JLabel lblValorTotal;
    
    public VistaMateriales() {
        controller = new InventarioController();
        inicializarComponentes();
        cargarDatos();
    }
    
    private void inicializarComponentes() {
        setTitle("BIKES DERSA - Gestión de Materiales");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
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
        
        panel.add(new JLabel("Buscar material:"));
        txtBuscar = new JTextField(20);
        panel.add(txtBuscar);
        
        btnBuscar = new JButton("🔍 Buscar");
        btnBuscar.addActionListener(e -> buscarMateriales());
        panel.add(btnBuscar);
        
        JButton btnMostrarTodos = new JButton("Mostrar Todos");
        btnMostrarTodos.addActionListener(e -> cargarDatos());
        panel.add(btnMostrarTodos);
        
        JButton btnStockBajo = new JButton("⚠ Stock Bajo");
        btnStockBajo.setForeground(Color.RED);
        btnStockBajo.addActionListener(e -> mostrarStockBajo());
        panel.add(btnStockBajo);
        
        return panel;
    }
    
    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Lista de Materiales"));
        
        String[] columnas = {"ID", "Nombre", "Tipo", "Stock", "Precio", "Stock Mín", "Valor Total"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaMateriales = new JTable(modeloTabla);
        tablaMateriales.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaMateriales.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarMaterialSeleccionado();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(tablaMateriales);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Datos del Material"));
        panel.setPreferredSize(new Dimension(300, 0));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Nombre
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1;
        txtNombre = new JTextField(15);
        panel.add(txtNombre, gbc);
        
        // Tipo
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Tipo:"), gbc);
        gbc.gridx = 1;
        txtTipo = new JTextField(15);
        panel.add(txtTipo, gbc);
        
        // Cantidad
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Cantidad:"), gbc);
        gbc.gridx = 1;
        txtCantidad = new JTextField(15);
        panel.add(txtCantidad, gbc);
        
        // Precio
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Precio:"), gbc);
        gbc.gridx = 1;
        txtPrecio = new JTextField(15);
        panel.add(txtPrecio, gbc);
        
        // Stock Mínimo
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Stock Mínimo:"), gbc);
        gbc.gridx = 1;
        txtStockMin = new JTextField(15);
        panel.add(txtStockMin, gbc);
        
        // Botones
        JPanel panelBotones = new JPanel(new GridLayout(2, 2, 5, 5));
        
        btnNuevo = new JButton("Nuevo");
        btnNuevo.addActionListener(e -> limpiarFormulario());
        panelBotones.add(btnNuevo);
        
        btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(e -> guardarMaterial());
        panelBotones.add(btnGuardar);
        
        btnActualizar = new JButton("Actualizar");
        btnActualizar.addActionListener(e -> actualizarMaterial());
        btnActualizar.setEnabled(false);
        panelBotones.add(btnActualizar);
        
        btnEliminar = new JButton("Eliminar");
        btnEliminar.addActionListener(e -> eliminarMaterial());
        btnEliminar.setEnabled(false);
        btnEliminar.setForeground(Color.RED);
        panelBotones.add(btnEliminar);
        
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        panel.add(panelBotones, gbc);
        
        return panel;
    }
    
    private JPanel crearPanelInfo() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Información"));
        
        lblValorTotal = new JLabel("Valor Total del Inventario: S/ 0.00");
        lblValorTotal.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(lblValorTotal);
        
        return panel;
    }
    
    private void cargarDatos() {
        modeloTabla.setRowCount(0);
        List<Material> materiales = controller.listarMateriales();
        double valorTotal = 0;
        
        for (Material m : materiales) {
            Object[] fila = {
                m.getIdMaterial(),
                m.getNombre(),
                m.getTipo(),
                m.getCantidadActual(),
                String.format("S/ %.2f", m.getPrecioUnitario()),
                m.getStockMinimo(),
                String.format("S/ %.2f", m.getValorTotal())
            };
            modeloTabla.addRow(fila);
            valorTotal += m.getValorTotal();
        }
        
        lblValorTotal.setText("Valor Total del Inventario: S/ " + String.format("%.2f", valorTotal));
    }
    
    private void buscarMateriales() {
        String texto = txtBuscar.getText().trim();
        if (texto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese un texto para buscar");
            return;
        }
        
        modeloTabla.setRowCount(0);
        List<Material> materiales = controller.buscarMateriales(texto);
        
        if (materiales.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No se encontraron resultados");
        } else {
            for (Material m : materiales) {
                Object[] fila = {
                    m.getIdMaterial(),
                    m.getNombre(),
                    m.getTipo(),
                    m.getCantidadActual(),
                    String.format("S/ %.2f", m.getPrecioUnitario()),
                    m.getStockMinimo(),
                    String.format("S/ %.2f", m.getValorTotal())
                };
                modeloTabla.addRow(fila);
            }
        }
    }
    
    private void mostrarStockBajo() {
        modeloTabla.setRowCount(0);
        List<Material> materiales = controller.obtenerMaterialesStockBajo();
        
        if (materiales.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "✓ Todos los materiales tienen stock adecuado",
                "Stock OK",
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            for (Material m : materiales) {
                Object[] fila = {
                    m.getIdMaterial(),
                    m.getNombre(),
                    m.getTipo(),
                    m.getCantidadActual(),
                    String.format("S/ %.2f", m.getPrecioUnitario()),
                    m.getStockMinimo(),
                    String.format("S/ %.2f", m.getValorTotal())
                };
                modeloTabla.addRow(fila);
            }
            JOptionPane.showMessageDialog(this,
                "⚠ Se encontraron " + materiales.size() + " material(es) con stock bajo",
                "Alerta de Stock",
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void guardarMaterial() {
        try {
            String nombre = txtNombre.getText().trim();
            String tipo = txtTipo.getText().trim();
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            int stockMin = Integer.parseInt(txtStockMin.getText().trim());
            
            if (controller.registrarMaterial(nombre, tipo, cantidad, precio, stockMin)) {
                JOptionPane.showMessageDialog(this, "Material guardado exitosamente");
                limpiarFormulario();
                cargarDatos();
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar material");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Verifique los datos numéricos");
        }
    }
    
    private void actualizarMaterial() {
        int fila = tablaMateriales.getSelectedRow();
        if (fila == -1) return;
        
        try {
            int id = (int) modeloTabla.getValueAt(fila, 0);
            Material material = controller.obtenerMaterial(id);
            
            material.setNombre(txtNombre.getText().trim());
            material.setTipo(txtTipo.getText().trim());
            material.setCantidadActual(Integer.parseInt(txtCantidad.getText().trim()));
            material.setPrecioUnitario(Double.parseDouble(txtPrecio.getText().trim()));
            material.setStockMinimo(Integer.parseInt(txtStockMin.getText().trim()));
            
            if (controller.actualizarMaterial(material)) {
                JOptionPane.showMessageDialog(this, "Material actualizado exitosamente");
                limpiarFormulario();
                cargarDatos();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Verifique los datos numéricos");
        }
    }
    
    private void eliminarMaterial() {
        int fila = tablaMateriales.getSelectedRow();
        if (fila == -1) return;
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de eliminar este material?",
            "Confirmar Eliminación",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) modeloTabla.getValueAt(fila, 0);
            if (controller.eliminarMaterial(id)) {
                JOptionPane.showMessageDialog(this, "Material eliminado exitosamente");
                limpiarFormulario();
                cargarDatos();
            }
        }
    }
    
    private void cargarMaterialSeleccionado() {
        int fila = tablaMateriales.getSelectedRow();
        if (fila != -1) {
            int id = (int) modeloTabla.getValueAt(fila, 0);
            Material material = controller.obtenerMaterial(id);
            
            if (material != null) {
                txtNombre.setText(material.getNombre());
                txtTipo.setText(material.getTipo());
                txtCantidad.setText(String.valueOf(material.getCantidadActual()));
                txtPrecio.setText(String.valueOf(material.getPrecioUnitario()));
                txtStockMin.setText(String.valueOf(material.getStockMinimo()));
                
                btnGuardar.setEnabled(false);
                btnActualizar.setEnabled(true);
                btnEliminar.setEnabled(true);
            }
        }
    }
    
    private void limpiarFormulario() {
        txtNombre.setText("");
        txtTipo.setText("");
        txtCantidad.setText("");
        txtPrecio.setText("");
        txtStockMin.setText("");
        
        btnGuardar.setEnabled(true);
        btnActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);
        
        tablaMateriales.clearSelection();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VistaMateriales vista = new VistaMateriales();
            vista.setVisible(true);
        });
    }
}