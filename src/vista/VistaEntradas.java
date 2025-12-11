/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

import controlador.InventarioController;
import modelo.EntradaMaterial;
import modelo.Material;
import modelo.Proveedor;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import com.toedter.calendar.JDateChooser;

/**
 * Vista para gestionar entradas de materiales usando Swing
 */
public class VistaEntradas extends JFrame {
    
    private InventarioController controller;
    
    // Componentes de la interfaz
    private JTable tablaEntradas;
    private DefaultTableModel modeloTabla;
    private JComboBox<String> cmbMaterial, cmbProveedor;
    private JTextField txtCantidad, txtPrecio, txtFactura, txtObservaciones, txtBuscar;
    private JDateChooser dateFecha, dateFechaInicio, dateFechaFin;
    private JButton btnGuardar, btnNuevo, btnBuscar, btnFiltrarFecha;
    private JLabel lblTotalEntradas, lblInversionTotal;
    
    public VistaEntradas() {
        controller = new InventarioController();
        inicializarComponentes();
        cargarComboMateriales();
        cargarComboProveedores();
        cargarDatos();
    }
    
    private void inicializarComponentes() {
        setTitle("BIKES DERSA - Gestión de Entradas de Materiales");
        setSize(1200, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        
        // Panel superior - Filtros
        JPanel panelFiltros = crearPanelFiltros();
        add(panelFiltros, BorderLayout.NORTH);
        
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
    
    private JPanel crearPanelFiltros() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Filtros de Búsqueda"));
        
        // Búsqueda general
        panel.add(new JLabel("Buscar:"));
        txtBuscar = new JTextField(15);
        panel.add(txtBuscar);
        
        btnBuscar = new JButton("🔍 Buscar");
        btnBuscar.addActionListener(e -> buscarEntradas());
        panel.add(btnBuscar);
        
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        
        // Filtro por fecha
        panel.add(new JLabel("Desde:"));
        dateFechaInicio = new JDateChooser();
        dateFechaInicio.setPreferredSize(new Dimension(120, 25));
        dateFechaInicio.setDate(Date.valueOf(LocalDate.now().minusMonths(1)));
        panel.add(dateFechaInicio);
        
        panel.add(new JLabel("Hasta:"));
        dateFechaFin = new JDateChooser();
        dateFechaFin.setPreferredSize(new Dimension(120, 25));
        dateFechaFin.setDate(Date.valueOf(LocalDate.now()));
        panel.add(dateFechaFin);
        
        btnFiltrarFecha = new JButton("Filtrar por Fecha");
        btnFiltrarFecha.addActionListener(e -> filtrarPorFecha());
        panel.add(btnFiltrarFecha);
        
        JButton btnMostrarTodos = new JButton("Mostrar Todas");
        btnMostrarTodos.addActionListener(e -> cargarDatos());
        panel.add(btnMostrarTodos);
        
        return panel;
    }
    
    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Historial de Entradas"));
        
        String[] columnas = {"ID", "Material", "Proveedor", "Cantidad", "Precio Unit.", "Total", "Factura", "Fecha"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaEntradas = new JTable(modeloTabla);
        tablaEntradas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Ajustar anchos de columna
        tablaEntradas.getColumnModel().getColumn(0).setPreferredWidth(40);
        tablaEntradas.getColumnModel().getColumn(1).setPreferredWidth(200);
        tablaEntradas.getColumnModel().getColumn(2).setPreferredWidth(150);
        tablaEntradas.getColumnModel().getColumn(3).setPreferredWidth(80);
        tablaEntradas.getColumnModel().getColumn(4).setPreferredWidth(100);
        tablaEntradas.getColumnModel().getColumn(5).setPreferredWidth(100);
        tablaEntradas.getColumnModel().getColumn(6).setPreferredWidth(100);
        tablaEntradas.getColumnModel().getColumn(7).setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(tablaEntradas);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Registrar Nueva Entrada"));
        panel.setPreferredSize(new Dimension(350, 0));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Material
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("* Material:"), gbc);
        gbc.gridx = 1;
        cmbMaterial = new JComboBox<>();
        cmbMaterial.setPreferredSize(new Dimension(200, 25));
        panel.add(cmbMaterial, gbc);
        
        // Proveedor
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("* Proveedor:"), gbc);
        gbc.gridx = 1;
        cmbProveedor = new JComboBox<>();
        cmbProveedor.setPreferredSize(new Dimension(200, 25));
        panel.add(cmbProveedor, gbc);
        
        // Cantidad
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("* Cantidad:"), gbc);
        gbc.gridx = 1;
        txtCantidad = new JTextField(15);
        panel.add(txtCantidad, gbc);
        
        // Precio de compra
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("* Precio Compra:"), gbc);
        gbc.gridx = 1;
        txtPrecio = new JTextField(15);
        panel.add(txtPrecio, gbc);
        
        // Fecha
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("* Fecha:"), gbc);
        gbc.gridx = 1;
        dateFecha = new JDateChooser();
        dateFecha.setDate(Date.valueOf(LocalDate.now()));
        panel.add(dateFecha, gbc);
        
        // Número de factura
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("N° Factura:"), gbc);
        gbc.gridx = 1;
        txtFactura = new JTextField(15);
        panel.add(txtFactura, gbc);
        
        // Observaciones
        gbc.gridx = 0; gbc.gridy = 6;
        panel.add(new JLabel("Observaciones:"), gbc);
        gbc.gridx = 1;
        txtObservaciones = new JTextField(15);
        panel.add(txtObservaciones, gbc);
        
        // Nota
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        JLabel lblNota = new JLabel("* Campos obligatorios");
        lblNota.setFont(new Font("Arial", Font.ITALIC, 10));
        lblNota.setForeground(Color.GRAY);
        panel.add(lblNota, gbc);
        
        // Botones
        JPanel panelBotones = new JPanel(new GridLayout(1, 2, 5, 5));
        
        btnNuevo = new JButton("Nuevo");
        btnNuevo.addActionListener(e -> limpiarFormulario());
        panelBotones.add(btnNuevo);
        
        btnGuardar = new JButton("💾 Guardar");
        btnGuardar.addActionListener(e -> guardarEntrada());
        btnGuardar.setBackground(new Color(46, 204, 113));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);
        panelBotones.add(btnGuardar);
        
        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2;
        panel.add(panelBotones, gbc);
        
        // Botones adicionales
        JButton btnActualizarMateriales = new JButton("🔄 Actualizar Materiales");
        btnActualizarMateriales.addActionListener(e -> cargarComboMateriales());
        gbc.gridy = 9;
        panel.add(btnActualizarMateriales, gbc);
        
        JButton btnNuevoProveedor = new JButton("➕ Nuevo Proveedor");
        btnNuevoProveedor.addActionListener(e -> abrirVistaProveedores());
        gbc.gridy = 10;
        panel.add(btnNuevoProveedor, gbc);
        
        return panel;
    }
    
    private JPanel crearPanelInfo() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Información"));
        
        lblTotalEntradas = new JLabel("Total de entradas: 0");
        lblTotalEntradas.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(lblTotalEntradas);
        
        panel.add(new JLabel("  |  "));
        
        lblInversionTotal = new JLabel("Inversión total: S/ 0.00");
        lblInversionTotal.setFont(new Font("Arial", Font.BOLD, 12));
        lblInversionTotal.setForeground(new Color(46, 204, 113));
        panel.add(lblInversionTotal);
        
        return panel;
    }
    
    private void cargarComboMateriales() {
        cmbMaterial.removeAllItems();
        List<Material> materiales = controller.listarMateriales();
        
        for (Material m : materiales) {
            cmbMaterial.addItem(m.getIdMaterial() + " - " + m.getNombre());
        }
    }
    
    private void cargarComboProveedores() {
        cmbProveedor.removeAllItems();
        List<Proveedor> proveedores = controller.listarProveedores();
        
        for (Proveedor p : proveedores) {
            cmbProveedor.addItem(p.getIdProveedor() + " - " + p.getNombre());
        }
    }
    
    private void cargarDatos() {
        modeloTabla.setRowCount(0);
        List<EntradaMaterial> entradas = controller.listarEntradas();
        double inversionTotal = 0;
        
        for (EntradaMaterial e : entradas) {
            Object[] fila = {
                e.getIdEntrada(),
                e.getNombreMaterial(),
                e.getNombreProveedor(),
                e.getCantidad(),
                "S/ " + String.format("%.2f", e.getPrecioCompra()),
                "S/ " + String.format("%.2f", e.getMontoTotal()),
                e.getNumeroFactura() != null ? e.getNumeroFactura() : "-",
                e.getFechaEntrada()
            };
            modeloTabla.addRow(fila);
            inversionTotal += e.getMontoTotal();
        }
        
        lblTotalEntradas.setText("Total de entradas: " + entradas.size());
        lblInversionTotal.setText("Inversión total: S/ " + String.format("%.2f", inversionTotal));
    }
    
    private void guardarEntrada() {
        try {
            // Validar campos
            if (cmbMaterial.getSelectedItem() == null || cmbProveedor.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Seleccione material y proveedor");
                return;
            }
            
            // Extraer IDs de los combobox
            String materialSeleccionado = cmbMaterial.getSelectedItem().toString();
            String proveedorSeleccionado = cmbProveedor.getSelectedItem().toString();
            
            int idMaterial = Integer.parseInt(materialSeleccionado.split(" - ")[0]);
            int idProveedor = Integer.parseInt(proveedorSeleccionado.split(" - ")[0]);
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            Date fecha = new Date(dateFecha.getDate().getTime());
            String factura = txtFactura.getText().trim();
            String observaciones = txtObservaciones.getText().trim();
            
            if (controller.registrarEntrada(idMaterial, idProveedor, cantidad, precio, 
                                           fecha, factura, observaciones)) {
                JOptionPane.showMessageDialog(this, 
                    "✓ Entrada registrada exitosamente\n" +
                    "El stock del material se actualizó automáticamente",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatos();
            } else {
                JOptionPane.showMessageDialog(this, "✗ Error al registrar entrada");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Verifique que cantidad y precio sean valores numéricos");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void buscarEntradas() {
        String texto = txtBuscar.getText().trim().toLowerCase();
        if (texto.isEmpty()) {
            cargarDatos();
            return;
        }
        
        modeloTabla.setRowCount(0);
        List<EntradaMaterial> entradas = controller.listarEntradas();
        int contador = 0;
        double inversionTotal = 0;
        
        for (EntradaMaterial e : entradas) {
            if (e.getNombreMaterial().toLowerCase().contains(texto) ||
                e.getNombreProveedor().toLowerCase().contains(texto) ||
                (e.getNumeroFactura() != null && e.getNumeroFactura().toLowerCase().contains(texto))) {
                
                Object[] fila = {
                    e.getIdEntrada(),
                    e.getNombreMaterial(),
                    e.getNombreProveedor(),
                    e.getCantidad(),
                    "S/ " + String.format("%.2f", e.getPrecioCompra()),
                    "S/ " + String.format("%.2f", e.getMontoTotal()),
                    e.getNumeroFactura() != null ? e.getNumeroFactura() : "-",
                    e.getFechaEntrada()
                };
                modeloTabla.addRow(fila);
                contador++;
                inversionTotal += e.getMontoTotal();
            }
        }
        
        lblTotalEntradas.setText("Resultados encontrados: " + contador);
        lblInversionTotal.setText("Inversión total: S/ " + String.format("%.2f", inversionTotal));
    }
    
    private void filtrarPorFecha() {
        try {
            if (dateFechaInicio.getDate() == null || dateFechaFin.getDate() == null) {
                JOptionPane.showMessageDialog(this, "Seleccione ambas fechas");
                return;
            }
            
            Date fechaInicio = new Date(dateFechaInicio.getDate().getTime());
            Date fechaFin = new Date(dateFechaFin.getDate().getTime());
            
            modeloTabla.setRowCount(0);
            List<EntradaMaterial> entradas = controller.buscarEntradasPorFecha(fechaInicio, fechaFin);
            double inversionTotal = 0;
            
            for (EntradaMaterial e : entradas) {
                Object[] fila = {
                    e.getIdEntrada(),
                    e.getNombreMaterial(),
                    e.getNombreProveedor(),
                    e.getCantidad(),
                    "S/ " + String.format("%.2f", e.getPrecioCompra()),
                    "S/ " + String.format("%.2f", e.getMontoTotal()),
                    e.getNumeroFactura() != null ? e.getNumeroFactura() : "-",
                    e.getFechaEntrada()
                };
                modeloTabla.addRow(fila);
                inversionTotal += e.getMontoTotal();
            }
            
            lblTotalEntradas.setText("Entradas en el período: " + entradas.size());
            lblInversionTotal.setText("Inversión total: S/ " + String.format("%.2f", inversionTotal));
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al filtrar por fecha: " + e.getMessage());
        }
    }
    
    private void limpiarFormulario() {
        txtCantidad.setText("");
        txtPrecio.setText("");
        txtFactura.setText("");
        txtObservaciones.setText("");
        dateFecha.setDate(Date.valueOf(LocalDate.now()));
        
        if (cmbMaterial.getItemCount() > 0) {
            cmbMaterial.setSelectedIndex(0);
        }
        if (cmbProveedor.getItemCount() > 0) {
            cmbProveedor.setSelectedIndex(0);
        }
    }
    
    private void abrirVistaProveedores() {
        VistaProveedores vista = new VistaProveedores();
        vista.setVisible(true);
        vista.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                cargarComboProveedores();
            }
        });
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VistaEntradas vista = new VistaEntradas();
            vista.setVisible(true);
        });
    }
}