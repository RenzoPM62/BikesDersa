/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

import controlador.InventarioController;
import modelo.SalidaMaterial;
import modelo.Material;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import com.toedter.calendar.JDateChooser;

/**
 * Vista para gestionar salidas de materiales usando Swing
 */
public class VistaSalidas extends JFrame {
    
    private InventarioController controller;
    
    // Componentes de la interfaz
    private JTable tablaSalidas;
    private DefaultTableModel modeloTabla;
    private JComboBox<String> cmbMaterial, cmbMotivo;
    private JTextField txtCantidad, txtObservaciones, txtBuscar;
    private JDateChooser dateFecha, dateFechaInicio, dateFechaFin;
    private JButton btnGuardar, btnNuevo, btnBuscar, btnFiltrarFecha;
    private JLabel lblTotalSalidas, lblStockActual;
    
    private final String[] MOTIVOS = {
        "Servicio de mantenimiento",
        "Reparación",
        "Pintura",
        "Venta directa",
        "Uso interno",
        "Merma",
        "Otro"
    };
    
    public VistaSalidas() {
        controller = new InventarioController();
        inicializarComponentes();
        cargarComboMateriales();
        cargarDatos();
    }
    
    private void inicializarComponentes() {
        setTitle("BIKES DERSA - Gestión de Salidas de Materiales");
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
        btnBuscar.addActionListener(e -> buscarSalidas());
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
        panel.setBorder(BorderFactory.createTitledBorder("Historial de Salidas"));
        
        String[] columnas = {"ID", "Material", "Cantidad", "Motivo", "Observaciones", "Fecha"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaSalidas = new JTable(modeloTabla);
        tablaSalidas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Ajustar anchos de columna
        tablaSalidas.getColumnModel().getColumn(0).setPreferredWidth(40);
        tablaSalidas.getColumnModel().getColumn(1).setPreferredWidth(250);
        tablaSalidas.getColumnModel().getColumn(2).setPreferredWidth(80);
        tablaSalidas.getColumnModel().getColumn(3).setPreferredWidth(180);
        tablaSalidas.getColumnModel().getColumn(4).setPreferredWidth(200);
        tablaSalidas.getColumnModel().getColumn(5).setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(tablaSalidas);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Registrar Nueva Salida"));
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
        cmbMaterial.addActionListener(e -> mostrarStockActual());
        panel.add(cmbMaterial, gbc);
        
        // Stock actual
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        lblStockActual = new JLabel("Stock disponible: -");
        lblStockActual.setFont(new Font("Arial", Font.BOLD, 12));
        lblStockActual.setForeground(new Color(52, 152, 219));
        panel.add(lblStockActual, gbc);
        gbc.gridwidth = 1;
        
        // Cantidad
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("* Cantidad:"), gbc);
        gbc.gridx = 1;
        txtCantidad = new JTextField(15);
        txtCantidad.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                verificarStockDisponible();
            }
        });
        panel.add(txtCantidad, gbc);
        
        // Motivo
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("* Motivo:"), gbc);
        gbc.gridx = 1;
        cmbMotivo = new JComboBox<>(MOTIVOS);
        panel.add(cmbMotivo, gbc);
        
        // Fecha
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("* Fecha:"), gbc);
        gbc.gridx = 1;
        dateFecha = new JDateChooser();
        dateFecha.setDate(Date.valueOf(LocalDate.now()));
        panel.add(dateFecha, gbc);
        
        // Observaciones
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Observaciones:"), gbc);
        gbc.gridx = 1;
        txtObservaciones = new JTextField(15);
        panel.add(txtObservaciones, gbc);
        
        // Nota
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        JLabel lblNota = new JLabel("* Campos obligatorios");
        lblNota.setFont(new Font("Arial", Font.ITALIC, 10));
        lblNota.setForeground(Color.GRAY);
        panel.add(lblNota, gbc);
        
        // Alerta
        gbc.gridy = 7;
        JLabel lblAlerta = new JLabel("⚠ La salida reduce el stock automáticamente");
        lblAlerta.setFont(new Font("Arial", Font.ITALIC, 10));
        lblAlerta.setForeground(new Color(231, 76, 60));
        panel.add(lblAlerta, gbc);
        
        // Botones
        JPanel panelBotones = new JPanel(new GridLayout(1, 2, 5, 5));
        
        btnNuevo = new JButton("Nuevo");
        btnNuevo.addActionListener(e -> limpiarFormulario());
        panelBotones.add(btnNuevo);
        
        btnGuardar = new JButton("💾 Guardar");
        btnGuardar.addActionListener(e -> guardarSalida());
        btnGuardar.setBackground(new Color(231, 76, 60));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);
        panelBotones.add(btnGuardar);
        
        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2;
        panel.add(panelBotones, gbc);
        
        // Botón actualizar
        JButton btnActualizarMateriales = new JButton("🔄 Actualizar Materiales");
        btnActualizarMateriales.addActionListener(e -> cargarComboMateriales());
        gbc.gridy = 9;
        panel.add(btnActualizarMateriales, gbc);
        
        // Botón ver stock
        JButton btnVerStock = new JButton("📦 Ver Inventario Completo");
        btnVerStock.addActionListener(e -> abrirVistaMateriales());
        gbc.gridy = 10;
        panel.add(btnVerStock, gbc);
        
        return panel;
    }
    
    private JPanel crearPanelInfo() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Información"));
        
        lblTotalSalidas = new JLabel("Total de salidas: 0");
        lblTotalSalidas.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(lblTotalSalidas);
        
        panel.add(new JLabel("  |  "));
        
        JLabel lblInfo = new JLabel("Las salidas se registran con fecha y motivo para control");
        lblInfo.setFont(new Font("Arial", Font.PLAIN, 11));
        lblInfo.setForeground(Color.GRAY);
        panel.add(lblInfo);
        
        return panel;
    }
    
    private void cargarComboMateriales() {
        cmbMaterial.removeAllItems();
        List<Material> materiales = controller.listarMateriales();
        
        for (Material m : materiales) {
            String item = m.getIdMaterial() + " - " + m.getNombre() + 
                         " (Stock: " + m.getCantidadActual() + ")";
            cmbMaterial.addItem(item);
        }
        
        if (cmbMaterial.getItemCount() > 0) {
            mostrarStockActual();
        }
    }
    
    private void cargarDatos() {
        modeloTabla.setRowCount(0);
        List<SalidaMaterial> salidas = controller.listarSalidas();
        
        for (SalidaMaterial s : salidas) {
            Object[] fila = {
                s.getIdSalida(),
                s.getNombreMaterial(),
                s.getCantidad(),
                s.getMotivo(),
                s.getObservaciones() != null ? s.getObservaciones() : "-",
                s.getFechaSalida()
            };
            modeloTabla.addRow(fila);
        }
        
        lblTotalSalidas.setText("Total de salidas: " + salidas.size());
    }
    
    private void guardarSalida() {
        try {
            // Validar campos
            if (cmbMaterial.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Seleccione un material");
                return;
            }
            
            // Extraer ID del material
            String materialSeleccionado = cmbMaterial.getSelectedItem().toString();
            int idMaterial = Integer.parseInt(materialSeleccionado.split(" - ")[0]);
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            String motivo = cmbMotivo.getSelectedItem().toString();
            Date fecha = new Date(dateFecha.getDate().getTime());
            String observaciones = txtObservaciones.getText().trim();
            
            // Verificar stock
            Material material = controller.obtenerMaterial(idMaterial);
            if (material.getCantidadActual() < cantidad) {
                int opcion = JOptionPane.showConfirmDialog(this,
                    "⚠ ADVERTENCIA: Stock insuficiente\n" +
                    "Stock actual: " + material.getCantidadActual() + "\n" +
                    "Cantidad solicitada: " + cantidad + "\n\n" +
                    "¿Desea continuar de todos modos?",
                    "Stock Insuficiente",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                
                if (opcion != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            
            if (controller.registrarSalida(idMaterial, cantidad, fecha, motivo, null, observaciones)) {
                JOptionPane.showMessageDialog(this,
                    "✓ Salida registrada exitosamente\n" +
                    "El stock del material se actualizó automáticamente\n\n" +
                    "Stock anterior: " + (material.getCantidadActual() + cantidad) + "\n" +
                    "Stock actual: " + controller.obtenerMaterial(idMaterial).getCantidadActual(),
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatos();
                cargarComboMateriales();
            } else {
                JOptionPane.showMessageDialog(this, "✗ Error al registrar salida");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un valor numérico válido");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void mostrarStockActual() {
        if (cmbMaterial.getSelectedItem() == null) return;
        
        try {
            String materialSeleccionado = cmbMaterial.getSelectedItem().toString();
            int idMaterial = Integer.parseInt(materialSeleccionado.split(" - ")[0]);
            Material material = controller.obtenerMaterial(idMaterial);
            
            if (material != null) {
                lblStockActual.setText("Stock disponible: " + material.getCantidadActual() + " unidades");
                
                if (material.necesitaReabastecimiento()) {
                    lblStockActual.setForeground(new Color(231, 76, 60));
                    lblStockActual.setText(lblStockActual.getText() + " ⚠ STOCK BAJO");
                } else {
                    lblStockActual.setForeground(new Color(46, 204, 113));
                }
            }
        } catch (Exception e) {
            lblStockActual.setText("Stock disponible: -");
        }
    }
    
    private void verificarStockDisponible() {
        if (cmbMaterial.getSelectedItem() == null || txtCantidad.getText().isEmpty()) {
            return;
        }
        
        try {
            String materialSeleccionado = cmbMaterial.getSelectedItem().toString();
            int idMaterial = Integer.parseInt(materialSeleccionado.split(" - ")[0]);
            int cantidadSolicitada = Integer.parseInt(txtCantidad.getText().trim());
            Material material = controller.obtenerMaterial(idMaterial);
            
            if (cantidadSolicitada > material.getCantidadActual()) {
                lblStockActual.setText("⚠ Stock insuficiente! Disponible: " + material.getCantidadActual());
                lblStockActual.setForeground(new Color(231, 76, 60));
            } else {
                lblStockActual.setText("✓ Stock suficiente. Disponible: " + material.getCantidadActual());
                lblStockActual.setForeground(new Color(46, 204, 113));
            }
        } catch (NumberFormatException e) {
            // Ignorar si no es un número válido
        }
    }
    
    private void buscarSalidas() {
        String texto = txtBuscar.getText().trim().toLowerCase();
        if (texto.isEmpty()) {
            cargarDatos();
            return;
        }
        
        modeloTabla.setRowCount(0);
        List<SalidaMaterial> salidas = controller.listarSalidas();
        int contador = 0;
        
        for (SalidaMaterial s : salidas) {
            if (s.getNombreMaterial().toLowerCase().contains(texto) ||
                s.getMotivo().toLowerCase().contains(texto) ||
                (s.getObservaciones() != null && s.getObservaciones().toLowerCase().contains(texto))) {
                
                Object[] fila = {
                    s.getIdSalida(),
                    s.getNombreMaterial(),
                    s.getCantidad(),
                    s.getMotivo(),
                    s.getObservaciones() != null ? s.getObservaciones() : "-",
                    s.getFechaSalida()
                };
                modeloTabla.addRow(fila);
                contador++;
            }
        }
        
        lblTotalSalidas.setText("Resultados encontrados: " + contador);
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
            List<SalidaMaterial> salidas = controller.buscarSalidasPorFecha(fechaInicio, fechaFin);
            
            for (SalidaMaterial s : salidas) {
                Object[] fila = {
                    s.getIdSalida(),
                    s.getNombreMaterial(),
                    s.getCantidad(),
                    s.getMotivo(),
                    s.getObservaciones() != null ? s.getObservaciones() : "-",
                    s.getFechaSalida()
                };
                modeloTabla.addRow(fila);
            }
            
            lblTotalSalidas.setText("Salidas en el período: " + salidas.size());
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al filtrar por fecha: " + e.getMessage());
        }
    }
    
    private void limpiarFormulario() {
        txtCantidad.setText("");
        txtObservaciones.setText("");
        dateFecha.setDate(Date.valueOf(LocalDate.now()));
        
        if (cmbMaterial.getItemCount() > 0) {
            cmbMaterial.setSelectedIndex(0);
        }
        if (cmbMotivo.getItemCount() > 0) {
            cmbMotivo.setSelectedIndex(0);
        }
        
        cargarComboMateriales();
        mostrarStockActual();
    }
    
    private void abrirVistaMateriales() {
        VistaMateriales vista = new VistaMateriales();
        vista.setVisible(true);
        vista.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                cargarComboMateriales();
            }
        });
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VistaSalidas vista = new VistaSalidas();
            vista.setVisible(true);
        });
    }
}