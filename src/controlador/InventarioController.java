/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import dao.MaterialDAO;
import dao.EntradaMaterialDAO;
import dao.SalidaMaterialDAO;
import dao.ProveedorDAO;
import modelo.Material;
import modelo.EntradaMaterial;
import modelo.SalidaMaterial;
import modelo.Proveedor;
import java.sql.Date;
import java.util.List;

/**
 * Controlador que maneja la lógica de negocio del inventario
 * Implementa el patrón MVC como capa intermedia entre Vista y Modelo
 */
public class InventarioController {
    
    private MaterialDAO materialDAO;
    private EntradaMaterialDAO entradaDAO;
    private SalidaMaterialDAO salidaDAO;
    private ProveedorDAO proveedorDAO;
    
    public InventarioController() {
        this.materialDAO = new MaterialDAO();
        this.entradaDAO = new EntradaMaterialDAO();
        this.salidaDAO = new SalidaMaterialDAO();
        this.proveedorDAO = new ProveedorDAO();
    }
    
    // ===================== GESTIÓN DE MATERIALES =====================
    
    /**
     * Registra un nuevo material en el sistema
     */
    public boolean registrarMaterial(String nombre, String tipo, int cantidad, 
                                    double precio, int stockMinimo) {
        if (validarDatosMaterial(nombre, cantidad, precio)) {
            Material material = new Material(nombre, tipo, cantidad, precio, stockMinimo);
            return materialDAO.insertar(material);
        }
        return false;
    }
    
    /**
     * Actualiza los datos de un material
     */
    public boolean actualizarMaterial(Material material) {
        if (material != null && material.getIdMaterial() > 0) {
            return materialDAO.actualizar(material);
        }
        return false;
    }
    
    /**
     * Elimina (desactiva) un material
     */
    public boolean eliminarMaterial(int idMaterial) {
        return materialDAO.eliminar(idMaterial);
    }
    
    /**
     * Obtiene un material por ID
     */
    public Material obtenerMaterial(int idMaterial) {
        return materialDAO.buscarPorId(idMaterial);
    }
    
    /**
     * Obtiene todos los materiales activos
     */
    public List<Material> listarMateriales() {
        return materialDAO.listarTodos();
    }
    
    /**
     * Busca materiales por nombre
     */
    public List<Material> buscarMateriales(String nombre) {
        return materialDAO.buscarPorNombre(nombre);
    }
    
    /**
     * Obtiene materiales con stock bajo
     */
    public List<Material> obtenerMaterialesStockBajo() {
        return materialDAO.listarStockBajo();
    }
    
    // ===================== GESTIÓN DE ENTRADAS =====================
    
    /**
     * Registra una entrada de material al inventario
     */
    public boolean registrarEntrada(int idMaterial, int idProveedor, int cantidad,
                                   double precioCompra, Date fechaEntrada, 
                                   String numeroFactura, String observaciones) {
        if (validarEntrada(idMaterial, cantidad, precioCompra)) {
            EntradaMaterial entrada = new EntradaMaterial(
                idMaterial, idProveedor, cantidad, precioCompra, fechaEntrada
            );
            entrada.setNumeroFactura(numeroFactura);
            entrada.setObservaciones(observaciones);
            
            boolean resultado = entradaDAO.insertar(entrada);
            
            if (resultado) {
                System.out.println("✓ Entrada registrada. Stock actualizado automáticamente.");
            }
            
            return resultado;
        }
        return false;
    }
    
    /**
     * Obtiene todas las entradas registradas
     */
    public List<EntradaMaterial> listarEntradas() {
        return entradaDAO.listarTodas();
    }
    
    /**
     * Busca entradas por rango de fechas
     */
    public List<EntradaMaterial> buscarEntradasPorFecha(Date inicio, Date fin) {
        return entradaDAO.buscarPorFecha(inicio, fin);
    }
    
    /**
     * Obtiene el historial de entradas de un material
     */
    public List<EntradaMaterial> obtenerHistorialEntradas(int idMaterial) {
        return entradaDAO.listarPorMaterial(idMaterial);
    }
    
    /**
     * Calcula la inversión total en un período
     */
    public double calcularInversion(Date inicio, Date fin) {
        return entradaDAO.calcularInversionPeriodo(inicio, fin);
    }
    
    // ===================== GESTIÓN DE SALIDAS =====================
    
    /**
     * Registra una salida de material del inventario
     */
    public boolean registrarSalida(int idMaterial, int cantidad, Date fechaSalida,
                                  String motivo, Integer idServicio, String observaciones) {
        // Validar stock disponible
        if (!salidaDAO.validarStock(idMaterial, cantidad)) {
            System.err.println("✗ Error: Stock insuficiente para realizar la salida");
            return false;
        }
        
        if (validarSalida(idMaterial, cantidad)) {
            SalidaMaterial salida = new SalidaMaterial(
                idMaterial, cantidad, fechaSalida, motivo
            );
            salida.setIdServicio(idServicio);
            salida.setObservaciones(observaciones);
            
            boolean resultado = salidaDAO.insertar(salida);
            
            if (resultado) {
                System.out.println("✓ Salida registrada. Stock actualizado automáticamente.");
                
                // Verificar si el material necesita reabastecimiento
                Material material = materialDAO.buscarPorId(idMaterial);
                if (material != null && material.necesitaReabastecimiento()) {
                    System.out.println("⚠ ALERTA: El material '" + material.getNombre() + 
                                     "' está por debajo del stock mínimo");
                }
            }
            
            return resultado;
        }
        return false;
    }
    
    /**
     * Obtiene todas las salidas registradas
     */
    public List<SalidaMaterial> listarSalidas() {
        return salidaDAO.listarTodas();
    }
    
    /**
     * Busca salidas por rango de fechas
     */
    public List<SalidaMaterial> buscarSalidasPorFecha(Date inicio, Date fin) {
        return salidaDAO.buscarPorFecha(inicio, fin);
    }
    
    /**
     * Obtiene el historial de salidas de un material
     */
    public List<SalidaMaterial> obtenerHistorialSalidas(int idMaterial) {
        return salidaDAO.listarPorMaterial(idMaterial);
    }
    
    /**
     * Busca salidas por motivo
     */
    public List<SalidaMaterial> buscarSalidasPorMotivo(String motivo) {
        return salidaDAO.listarPorMotivo(motivo);
    }
    
    // ===================== VALIDACIONES =====================
    
    /**
     * Valida los datos de un material
     */
    private boolean validarDatosMaterial(String nombre, int cantidad, double precio) {
        if (nombre == null || nombre.trim().isEmpty()) {
            System.err.println("✗ Error: El nombre del material es obligatorio");
            return false;
        }
        if (cantidad < 0) {
            System.err.println("✗ Error: La cantidad no puede ser negativa");
            return false;
        }
        if (precio < 0) {
            System.err.println("✗ Error: El precio no puede ser negativo");
            return false;
        }
        return true;
    }
    
    /**
     * Valida los datos de una entrada
     */
    private boolean validarEntrada(int idMaterial, int cantidad, double precioCompra) {
        if (idMaterial <= 0) {
            System.err.println("✗ Error: Debe seleccionar un material válido");
            return false;
        }
        if (cantidad <= 0) {
            System.err.println("✗ Error: La cantidad debe ser mayor a cero");
            return false;
        }
        if (precioCompra < 0) {
            System.err.println("✗ Error: El precio de compra no puede ser negativo");
            return false;
        }
        return true;
    }
    
    /**
     * Valida los datos de una salida
     */
    private boolean validarSalida(int idMaterial, int cantidad) {
        if (idMaterial <= 0) {
            System.err.println("✗ Error: Debe seleccionar un material válido");
            return false;
        }
        if (cantidad <= 0) {
            System.err.println("✗ Error: La cantidad debe ser mayor a cero");
            return false;
        }
        return true;
    }
    
    // ===================== REPORTES Y ESTADÍSTICAS =====================
    
    /**
     * Genera un resumen del inventario
     */
    public String generarResumenInventario() {
        List<Material> materiales = materialDAO.listarTodos();
        List<Material> stockBajo = materialDAO.listarStockBajo();
        
        double valorTotal = materiales.stream()
            .mapToDouble(Material::getValorTotal)
            .sum();
        
        StringBuilder resumen = new StringBuilder();
        resumen.append("========== RESUMEN DE INVENTARIO ==========\n");
        resumen.append("Total de materiales: ").append(materiales.size()).append("\n");
        resumen.append("Materiales con stock bajo: ").append(stockBajo.size()).append("\n");
        resumen.append("Valor total del inventario: S/ ").append(String.format("%.2f", valorTotal)).append("\n");
        resumen.append("==========================================\n");
        
        return resumen.toString();
    }
    
    // ===================== GESTIÓN DE PROVEEDORES =====================
    
    /**
     * Registra un nuevo proveedor
     */
    public boolean registrarProveedor(String nombre, String ruc, String telefono, 
                                     String email, String direccion) {
        if (validarDatosProveedor(nombre, ruc)) {
            Proveedor proveedor = new Proveedor(nombre, ruc, telefono, email, direccion);
            return proveedorDAO.insertar(proveedor);
        }
        return false;
    }
    
    /**
     * Actualiza los datos de un proveedor
     */
    public boolean actualizarProveedor(Proveedor proveedor) {
        if (proveedor != null && proveedor.getIdProveedor() > 0) {
            return proveedorDAO.actualizar(proveedor);
        }
        return false;
    }
    
    /**
     * Elimina un proveedor
     */
    public boolean eliminarProveedor(int idProveedor) {
        return proveedorDAO.eliminar(idProveedor);
    }
    
    /**
     * Obtiene un proveedor por ID
     */
    public Proveedor obtenerProveedor(int idProveedor) {
        return proveedorDAO.buscarPorId(idProveedor);
    }
    
    /**
     * Obtiene todos los proveedores
     */
    public List<Proveedor> listarProveedores() {
        return proveedorDAO.listarTodos();
    }
    
    /**
     * Busca proveedores por nombre
     */
    public List<Proveedor> buscarProveedores(String nombre) {
        return proveedorDAO.buscarPorNombre(nombre);
    }
    
    /**
     * Busca un proveedor por RUC
     */
    public Proveedor buscarProveedorPorRuc(String ruc) {
        return proveedorDAO.buscarPorRuc(ruc);
    }
    
    /**
     * Obtiene el total de compras a un proveedor
     */
    public double obtenerTotalComprasProveedor(int idProveedor) {
        return proveedorDAO.obtenerTotalCompras(idProveedor);
    }
    
    /**
     * Obtiene los proveedores más frecuentes
     */
    public List<Proveedor> obtenerProveedoresFrecuentes(int limite) {
        return proveedorDAO.obtenerProveedoresFrecuentes(limite);
    }
    
    /**
     * Valida los datos de un proveedor
     */
    private boolean validarDatosProveedor(String nombre, String ruc) {
        if (nombre == null || nombre.trim().isEmpty()) {
            System.err.println("✗ Error: El nombre del proveedor es obligatorio");
            return false;
        }
        if (ruc != null && !ruc.isEmpty()) {
            if (ruc.length() != 11 || !ruc.matches("\\d+")) {
                System.err.println("✗ Error: El RUC debe tener 11 dígitos");
                return false;
            }
            // Verificar si el RUC ya existe
            Proveedor existente = proveedorDAO.buscarPorRuc(ruc);
            if (existente != null) {
                System.err.println("✗ Error: Ya existe un proveedor con este RUC");
                return false;
            }
        }
        return true;
    }
}