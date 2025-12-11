/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

import config.Conexion;
import controlador.InventarioController;
import javax.swing.*;
import java.awt.*;

/**
 * Menú principal del sistema BIKES DERSA
 * Integra todas las funcionalidades del sistema
 */
public class MenuPrincipal extends JFrame {
    
    private InventarioController controller;
    private JLabel lblBienvenida, lblEstado;
    
    public MenuPrincipal() {
        controller = new InventarioController();
        verificarConexion();
        inicializarComponentes();
    }
    
    private void verificarConexion() {
        if (!Conexion.probarConexion()) {
            JOptionPane.showMessageDialog(null,
                "No se pudo conectar a la base de datos.\n" +
                "Verifique que MySQL esté corriendo y las credenciales sean correctas.",
                "Error de Conexión",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
    
    private void inicializarComponentes() {
        setTitle("BIKES DERSA - Sistema de Gestión de Inventario");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        
        // Panel superior - Encabezado
        JPanel panelEncabezado = crearPanelEncabezado();
        add(panelEncabezado, BorderLayout.NORTH);
        
        // Panel central - Menú de opciones
        JPanel panelMenu = crearPanelMenu();
        add(panelMenu, BorderLayout.CENTER);
        
        // Panel inferior - Estado
        JPanel panelEstado = crearPanelEstado();
        add(panelEstado, BorderLayout.SOUTH);
        
        // Cargar información inicial
        actualizarEstado();
    }
    
    private JPanel crearPanelEncabezado() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(41, 128, 185));
        panel.setPreferredSize(new Dimension(0, 120));
        panel.setLayout(new BorderLayout());
        
        // Logo/Nombre
        JLabel lblEmpresa = new JLabel("BIKES DERSA", SwingConstants.CENTER);
        lblEmpresa.setFont(new Font("Arial", Font.BOLD, 32));
        lblEmpresa.setForeground(Color.WHITE);
        panel.add(lblEmpresa, BorderLayout.CENTER);
        
        // Subtítulo
        JLabel lblSubtitulo = new JLabel("Sistema de Gestión de Inventario", SwingConstants.CENTER);
        lblSubtitulo.setFont(new Font("Arial", Font.PLAIN, 16));
        lblSubtitulo.setForeground(Color.WHITE);
        panel.add(lblSubtitulo, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel crearPanelMenu() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        
        // Fila 1
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(crearBotonMenu("MATERIALES", 
            "Gestionar inventario de materiales",
            new Color(52, 152, 219),
            e -> abrirVistaMateriales()), gbc);
        
        gbc.gridx = 1;
        panel.add(crearBotonMenu("ENTRADAS", 
            "Registrar compras y entradas",
            new Color(46, 204, 113),
            e -> abrirVistaEntradas()), gbc);
        
        gbc.gridx = 2;
        panel.add(crearBotonMenu("SALIDAS", 
            "Registrar salidas de materiales",
            new Color(231, 76, 60),
            e -> abrirVistaSalidas()), gbc);
        
        // Fila 2
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(crearBotonMenu("PROVEEDORES", 
            "Gestionar proveedores",
            new Color(155, 89, 182),
            e -> abrirVistaProveedores()), gbc);
        
        gbc.gridx = 1;
        panel.add(crearBotonMenu("REPORTES", 
            "Generar reportes PDF",
            new Color(241, 196, 15),
            e -> abrirVistaReportes()), gbc);
        
        gbc.gridx = 2;
        panel.add(crearBotonMenu("RESUMEN", 
            "Ver resumen general",
            new Color(52, 73, 94),
            e -> mostrarResumen()), gbc);
        
        return panel;
    }
    
    private JButton crearBotonMenu(String titulo, String descripcion, 
                                   Color color, java.awt.event.ActionListener accion) {
        JButton btn = new JButton();
        btn.setLayout(new BorderLayout(5, 5));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Efecto hover
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(color);
            }
        });
        
        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setForeground(new Color(40, 40, 40)); // Texto más oscuro
        
        JLabel lblDesc = new JLabel(descripcion, SwingConstants.CENTER);
        lblDesc.setFont(new Font("Arial", Font.PLAIN, 11));
        lblDesc.setForeground(new Color(60, 60, 60)); // Descripción más oscura
        
        btn.add(lblTitulo, BorderLayout.CENTER);
        btn.add(lblDesc, BorderLayout.SOUTH);
        
        btn.addActionListener(accion);
        
        return btn;
    }
    
    private JPanel crearPanelEstado() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createEtchedBorder());
        
        lblEstado = new JLabel("Estado del sistema: Cargando...");
        lblEstado.setFont(new Font("Arial", Font.PLAIN, 11));
        panel.add(lblEstado);
        
        JButton btnActualizar = new JButton("🔄 Actualizar");
        btnActualizar.addActionListener(e -> actualizarEstado());
        panel.add(btnActualizar);
        
        return panel;
    }
    
    private void actualizarEstado() {
        try {
            int totalMateriales = controller.listarMateriales().size();
            int stockBajo = controller.obtenerMaterialesStockBajo().size();
            int totalProveedores = controller.listarProveedores().size();
            
            String estado = String.format(
                "✓ Conectado | Materiales: %d | Stock Bajo: %d | Proveedores: %d",
                totalMateriales, stockBajo, totalProveedores
            );
            
            lblEstado.setText(estado);
            lblEstado.setForeground(stockBajo > 0 ? Color.RED : new Color(0, 128, 0));
            
            if (stockBajo > 0) {
                mostrarAlertaStockBajo(stockBajo);
            }
        } catch (Exception e) {
            lblEstado.setText("✗ Error al actualizar estado");
            lblEstado.setForeground(Color.RED);
        }
    }
    
    private void mostrarAlertaStockBajo(int cantidad) {
        Timer timer = new Timer(2000, e -> {
            int opcion = JOptionPane.showConfirmDialog(this,
                "⚠ ATENCIÓN: Hay " + cantidad + " material(es) con stock bajo.\n" +
                "¿Desea ver el detalle?",
                "Alerta de Stock",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (opcion == JOptionPane.YES_OPTION) {
                abrirVistaMateriales();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }
    
    private void abrirVistaMateriales() {
        VistaMateriales vista = new VistaMateriales();
        vista.setVisible(true);
    }
    
    private void abrirVistaEntradas() {
        VistaEntradas vista = new VistaEntradas();
        vista.setVisible(true);
    }
    
    private void abrirVistaSalidas() {
        VistaSalidas vista = new VistaSalidas();
        vista.setVisible(true);
    }
    
    private void abrirVistaProveedores() {
        VistaProveedores vista = new VistaProveedores();
        vista.setVisible(true);
    }
    
    private void abrirVistaReportes() {
        VistaReportes vista = new VistaReportes();
        vista.setVisible(true);
    }
    
    private void mostrarResumen() {
        String resumen = controller.generarResumenInventario();
        
        JTextArea txtResumen = new JTextArea(resumen);
        txtResumen.setFont(new Font("Courier New", Font.PLAIN, 12));
        txtResumen.setEditable(false);
        
        JScrollPane scroll = new JScrollPane(txtResumen);
        scroll.setPreferredSize(new Dimension(400, 200));
        
        JOptionPane.showMessageDialog(this, scroll, 
            "Resumen del Sistema", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    public static void main(String[] args) {
        // Configurar Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            MenuPrincipal menu = new MenuPrincipal();
            menu.setVisible(true);
        });
    }
}