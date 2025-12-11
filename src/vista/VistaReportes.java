/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

import util.ReporteGenerator;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.sql.Date;
import java.time.LocalDate;
import com.toedter.calendar.JDateChooser;

/**
 * Vista para generar reportes del sistema
 */
public class VistaReportes extends JFrame {
    
    private ReporteGenerator reporteGenerator;
    private JDateChooser dateInicio, dateFin;
    private JButton btnInventario, btnEntradas, btnSalidas, btnProveedores, btnStockBajo;
    private JTextArea txtLog;
    
    public VistaReportes() {
        reporteGenerator = new ReporteGenerator();
        inicializarComponentes();
    }
    
    private void inicializarComponentes() {
        setTitle("BIKES DERSA - Generación de Reportes");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        
        // Panel superior - Filtros de fecha
        JPanel panelFiltros = crearPanelFiltros();
        add(panelFiltros, BorderLayout.NORTH);
        
        // Panel central - Botones de reportes
        JPanel panelReportes = crearPanelReportes();
        add(panelReportes, BorderLayout.CENTER);
        
        // Panel inferior - Log
        JPanel panelLog = crearPanelLog();
        add(panelLog, BorderLayout.SOUTH);
    }
    
    private JPanel crearPanelFiltros() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Filtros de Fecha (para reportes de movimientos)"));
        
        panel.add(new JLabel("Fecha Inicio:"));
        dateInicio = new JDateChooser();
        dateInicio.setPreferredSize(new Dimension(150, 25));
        dateInicio.setDate(java.sql.Date.valueOf(LocalDate.now().minusMonths(1)));
        panel.add(dateInicio);
        
        panel.add(new JLabel("Fecha Fin:"));
        dateFin = new JDateChooser();
        dateFin.setPreferredSize(new Dimension(150, 25));
        dateFin.setDate(java.sql.Date.valueOf(LocalDate.now()));
        panel.add(dateFin);
        
        JButton btnHoy = new JButton("Hoy");
        btnHoy.addActionListener(e -> {
            dateFin.setDate(java.sql.Date.valueOf(LocalDate.now()));
            dateInicio.setDate(java.sql.Date.valueOf(LocalDate.now()));
        });
        panel.add(btnHoy);
        
        JButton btnMesActual = new JButton("Este Mes");
        btnMesActual.addActionListener(e -> {
            LocalDate hoy = LocalDate.now();
            dateInicio.setDate(java.sql.Date.valueOf(hoy.withDayOfMonth(1)));
            dateFin.setDate(java.sql.Date.valueOf(hoy));
        });
        panel.add(btnMesActual);
        
        return panel;
    }
    
    private JPanel crearPanelReportes() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Tipos de Reportes Disponibles"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        
        // Reporte de Inventario
        JPanel panelInventario = crearPanelBoton(
            "📦 REPORTE DE INVENTARIO",
            "Genera un listado completo de todos los materiales con sus existencias y valores",
            e -> generarReporteInventario()
        );
        panel.add(panelInventario, gbc);
        
        // Reporte de Entradas
        gbc.gridy = 1;
        JPanel panelEntradas = crearPanelBoton(
            "📥 REPORTE DE ENTRADAS",
            "Muestra todas las compras realizadas en el período seleccionado",
            e -> generarReporteEntradas()
        );
        panel.add(panelEntradas, gbc);
        
        // Reporte de Salidas
        gbc.gridy = 2;
        JPanel panelSalidas = crearPanelBoton(
            "📤 REPORTE DE SALIDAS",
            "Muestra todas las salidas de materiales en el período seleccionado",
            e -> generarReporteSalidas()
        );
        panel.add(panelSalidas, gbc);
        
        // Reporte de Proveedores
        gbc.gridy = 3;
        JPanel panelProveedores = crearPanelBoton(
            "👥 REPORTE DE PROVEEDORES",
            "Lista todos los proveedores con el total de compras realizadas",
            e -> generarReporteProveedores()
        );
        panel.add(panelProveedores, gbc);
        
        // Reporte de Stock Bajo
        gbc.gridy = 4;
        JPanel panelStockBajo = crearPanelBoton(
            "⚠️ ALERTA: STOCK BAJO",
            "Muestra los materiales que necesitan reabastecimiento urgente",
            e -> generarReporteStockBajo()
        );
        panelStockBajo.setBackground(new Color(255, 235, 235));
        panel.add(panelStockBajo, gbc);
        
        return panel;
    }
    
    private JPanel crearPanelBoton(String titulo, String descripcion, 
                                   java.awt.event.ActionListener accion) {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setBorder(BorderFactory.createEtchedBorder());
        panel.setBackground(Color.WHITE);
        
        JButton btn = new JButton(titulo);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(0, 40));
        btn.addActionListener(accion);
        panel.add(btn, BorderLayout.NORTH);
        
        JLabel lblDesc = new JLabel(descripcion);
        lblDesc.setFont(new Font("Arial", Font.PLAIN, 10));
        lblDesc.setForeground(Color.GRAY);
        lblDesc.setBorder(BorderFactory.createEmptyBorder(0, 10, 5, 10));
        panel.add(lblDesc, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel crearPanelLog() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Registro de Actividad"));
        panel.setPreferredSize(new Dimension(0, 120));
        
        txtLog = new JTextArea(5, 50);
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Courier New", Font.PLAIN, 11));
        JScrollPane scroll = new JScrollPane(txtLog);
        panel.add(scroll, BorderLayout.CENTER);
        
        agregarLog("Sistema de reportes iniciado. Seleccione el tipo de reporte a generar.");
        
        return panel;
    }
    
    private void generarReporteInventario() {
        try {
            String rutaArchivo = seleccionarRutaArchivo("Reporte_Inventario");
            if (rutaArchivo == null) return;
            
            agregarLog("Generando reporte de inventario...");
            
            if (reporteGenerator.generarReporteInventario(rutaArchivo)) {
                agregarLog("✓ Reporte generado exitosamente: " + rutaArchivo);
                mostrarMensajeExito(rutaArchivo);
            } else {
                agregarLog("✗ Error al generar el reporte");
                JOptionPane.showMessageDialog(this, "Error al generar el reporte", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            agregarLog("✗ Error: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void generarReporteEntradas() {
        try {
            if (!validarFechas()) return;
            
            String rutaArchivo = seleccionarRutaArchivo("Reporte_Entradas");
            if (rutaArchivo == null) return;
            
            Date fechaInicio = new Date(dateInicio.getDate().getTime());
            Date fechaFin = new Date(dateFin.getDate().getTime());
            
            agregarLog("Generando reporte de entradas...");
            
            if (reporteGenerator.generarReporteEntradas(rutaArchivo, fechaInicio, fechaFin)) {
                agregarLog("✓ Reporte generado exitosamente: " + rutaArchivo);
                mostrarMensajeExito(rutaArchivo);
            } else {
                agregarLog("✗ Error al generar el reporte");
                JOptionPane.showMessageDialog(this, "Error al generar el reporte", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            agregarLog("✗ Error: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void generarReporteSalidas() {
        try {
            if (!validarFechas()) return;
            
            String rutaArchivo = seleccionarRutaArchivo("Reporte_Salidas");
            if (rutaArchivo == null) return;
            
            Date fechaInicio = new Date(dateInicio.getDate().getTime());
            Date fechaFin = new Date(dateFin.getDate().getTime());
            
            agregarLog("Generando reporte de salidas...");
            
            if (reporteGenerator.generarReporteSalidas(rutaArchivo, fechaInicio, fechaFin)) {
                agregarLog("✓ Reporte generado exitosamente: " + rutaArchivo);
                mostrarMensajeExito(rutaArchivo);
            } else {
                agregarLog("✗ Error al generar el reporte");
                JOptionPane.showMessageDialog(this, "Error al generar el reporte", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            agregarLog("✗ Error: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void generarReporteProveedores() {
        try {
            String rutaArchivo = seleccionarRutaArchivo("Reporte_Proveedores");
            if (rutaArchivo == null) return;
            
            agregarLog("Generando reporte de proveedores...");
            
            if (reporteGenerator.generarReporteProveedores(rutaArchivo)) {
                agregarLog("✓ Reporte generado exitosamente: " + rutaArchivo);
                mostrarMensajeExito(rutaArchivo);
            } else {
                agregarLog("✗ Error al generar el reporte");
                JOptionPane.showMessageDialog(this, "Error al generar el reporte", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            agregarLog("✗ Error: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void generarReporteStockBajo() {
        try {
            String rutaArchivo = seleccionarRutaArchivo("Alerta_Stock_Bajo");
            if (rutaArchivo == null) return;
            
            agregarLog("Generando alerta de stock bajo...");
            
            if (reporteGenerator.generarReporteStockBajo(rutaArchivo)) {
                agregarLog("✓ Reporte generado exitosamente: " + rutaArchivo);
                mostrarMensajeExito(rutaArchivo);
            } else {
                agregarLog("✗ Error al generar el reporte");
                JOptionPane.showMessageDialog(this, "Error al generar el reporte", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            agregarLog("✗ Error: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validarFechas() {
        if (dateInicio.getDate() == null || dateFin.getDate() == null) {
            JOptionPane.showMessageDialog(this, 
                "Por favor seleccione ambas fechas", 
                "Fechas requeridas", 
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        if (dateInicio.getDate().after(dateFin.getDate())) {
            JOptionPane.showMessageDialog(this, 
                "La fecha de inicio debe ser anterior a la fecha fin", 
                "Fechas inválidas", 
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        return true;
    }
    
    private String seleccionarRutaArchivo(String nombreBase) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar Reporte");
        fileChooser.setSelectedFile(new File(nombreBase + "_" + 
            LocalDate.now().toString() + ".pdf"));
        
        int seleccion = fileChooser.showSaveDialog(this);
        
        if (seleccion == JFileChooser.APPROVE_OPTION) {
            String ruta = fileChooser.getSelectedFile().getAbsolutePath();
            if (!ruta.toLowerCase().endsWith(".pdf")) {
                ruta += ".pdf";
            }
            return ruta;
        }
        
        return null;
    }
    
    private void mostrarMensajeExito(String rutaArchivo) {
        int opcion = JOptionPane.showConfirmDialog(this,
            "Reporte generado exitosamente.\n" +
            "Ubicación: " + rutaArchivo + "\n\n" +
            "¿Desea abrir el archivo ahora?",
            "Éxito",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.INFORMATION_MESSAGE);
        
        if (opcion == JOptionPane.YES_OPTION) {
            abrirArchivo(rutaArchivo);
        }
    }
    
    private void abrirArchivo(String rutaArchivo) {
        try {
            Desktop desktop = Desktop.getDesktop();
            File archivo = new File(rutaArchivo);
            desktop.open(archivo);
            agregarLog("Abriendo archivo: " + rutaArchivo);
        } catch (Exception e) {
            agregarLog("No se pudo abrir el archivo automáticamente");
            JOptionPane.showMessageDialog(this, 
                "El archivo se guardó correctamente pero no se pudo abrir automáticamente.\n" +
                "Por favor ábralo manualmente desde: " + rutaArchivo,
                "Información",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void agregarLog(String mensaje) {
        String timestamp = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
        txtLog.append("[" + timestamp + "] " + mensaje + "\n");
        txtLog.setCaretPosition(txtLog.getDocument().getLength());
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VistaReportes vista = new VistaReportes();
            vista.setVisible(true);
        });
    }
}