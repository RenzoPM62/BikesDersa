/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.Conexion;
import modelo.EntradaMaterial;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para gestionar operaciones CRUD de EntradaMaterial
 */
public class EntradaMaterialDAO {
    
    /**
     * Registra una nueva entrada de material
     * El trigger de la BD actualizará automáticamente el stock
     */
    public boolean insertar(EntradaMaterial entrada) {
        String sql = "INSERT INTO entrada_materiales (id_material, id_proveedor, cantidad, " +
                     "precio_compra, fecha_entrada, numero_factura, observaciones) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setInt(1, entrada.getIdMaterial());
            ps.setInt(2, entrada.getIdProveedor());
            ps.setInt(3, entrada.getCantidad());
            ps.setDouble(4, entrada.getPrecioCompra());
            ps.setDate(5, entrada.getFechaEntrada());
            ps.setString(6, entrada.getNumeroFactura());
            ps.setString(7, entrada.getObservaciones());
            
            int filasAfectadas = ps.executeUpdate();
            
            if (filasAfectadas > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    entrada.setIdEntrada(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error al registrar entrada: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Busca una entrada por su ID
     */
    public EntradaMaterial buscarPorId(int idEntrada) {
        String sql = "SELECT e.*, m.nombre as nombre_material, p.nombre as nombre_proveedor " +
                     "FROM entrada_materiales e " +
                     "INNER JOIN materiales m ON e.id_material = m.id_material " +
                     "INNER JOIN proveedores p ON e.id_proveedor = p.id_proveedor " +
                     "WHERE e.id_entrada = ?";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idEntrada);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return mapearEntrada(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar entrada: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Obtiene todas las entradas registradas
     */
    public List<EntradaMaterial> listarTodas() {
        List<EntradaMaterial> entradas = new ArrayList<>();
        String sql = "SELECT e.*, m.nombre as nombre_material, p.nombre as nombre_proveedor " +
                     "FROM entrada_materiales e " +
                     "INNER JOIN materiales m ON e.id_material = m.id_material " +
                     "INNER JOIN proveedores p ON e.id_proveedor = p.id_proveedor " +
                     "ORDER BY e.fecha_entrada DESC";
        
        try (Connection conn = Conexion.getConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                entradas.add(mapearEntrada(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar entradas: " + e.getMessage());
        }
        return entradas;
    }
    
    /**
     * Busca entradas por rango de fechas
     */
    public List<EntradaMaterial> buscarPorFecha(Date fechaInicio, Date fechaFin) {
        List<EntradaMaterial> entradas = new ArrayList<>();
        String sql = "SELECT e.*, m.nombre as nombre_material, p.nombre as nombre_proveedor " +
                     "FROM entrada_materiales e " +
                     "INNER JOIN materiales m ON e.id_material = m.id_material " +
                     "INNER JOIN proveedores p ON e.id_proveedor = p.id_proveedor " +
                     "WHERE e.fecha_entrada BETWEEN ? AND ? " +
                     "ORDER BY e.fecha_entrada DESC";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setDate(1, fechaInicio);
            ps.setDate(2, fechaFin);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                entradas.add(mapearEntrada(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar entradas por fecha: " + e.getMessage());
        }
        return entradas;
    }
    
    /**
     * Obtiene entradas por material
     */
    public List<EntradaMaterial> listarPorMaterial(int idMaterial) {
        List<EntradaMaterial> entradas = new ArrayList<>();
        String sql = "SELECT e.*, m.nombre as nombre_material, p.nombre as nombre_proveedor " +
                     "FROM entrada_materiales e " +
                     "INNER JOIN materiales m ON e.id_material = m.id_material " +
                     "INNER JOIN proveedores p ON e.id_proveedor = p.id_proveedor " +
                     "WHERE e.id_material = ? " +
                     "ORDER BY e.fecha_entrada DESC";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idMaterial);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                entradas.add(mapearEntrada(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar entradas por material: " + e.getMessage());
        }
        return entradas;
    }
    
    /**
     * Calcula el total de inversión en un período
     */
    public double calcularInversionPeriodo(Date fechaInicio, Date fechaFin) {
        String sql = "SELECT SUM(cantidad * precio_compra) as total " +
                     "FROM entrada_materiales " +
                     "WHERE fecha_entrada BETWEEN ? AND ?";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setDate(1, fechaInicio);
            ps.setDate(2, fechaFin);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("Error al calcular inversión: " + e.getMessage());
        }
        return 0.0;
    }
    
    /**
     * Mapea un ResultSet a un objeto EntradaMaterial
     */
    private EntradaMaterial mapearEntrada(ResultSet rs) throws SQLException {
        EntradaMaterial entrada = new EntradaMaterial(
            rs.getInt("id_entrada"),
            rs.getInt("id_material"),
            rs.getInt("id_proveedor"),
            rs.getInt("cantidad"),
            rs.getDouble("precio_compra"),
            rs.getDate("fecha_entrada"),
            rs.getString("numero_factura"),
            rs.getString("observaciones")
        );
        entrada.setNombreMaterial(rs.getString("nombre_material"));
        entrada.setNombreProveedor(rs.getString("nombre_proveedor"));
        return entrada;
    }
}