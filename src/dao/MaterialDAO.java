/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.Conexion;
import modelo.Material;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para gestionar operaciones CRUD de Material
 */
public class MaterialDAO {
    
    /**
     * Inserta un nuevo material en la base de datos
     */
    public boolean insertar(Material material) {
        String sql = "INSERT INTO materiales (nombre, tipo, cantidad_actual, precio_unitario, stock_minimo) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setString(1, material.getNombre());
            ps.setString(2, material.getTipo());
            ps.setInt(3, material.getCantidadActual());
            ps.setDouble(4, material.getPrecioUnitario());
            ps.setInt(5, material.getStockMinimo());
            
            int filasAfectadas = ps.executeUpdate();
            
            if (filasAfectadas > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    material.setIdMaterial(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar material: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Actualiza un material existente
     */
    public boolean actualizar(Material material) {
        String sql = "UPDATE materiales SET nombre=?, tipo=?, cantidad_actual=?, " +
                     "precio_unitario=?, stock_minimo=?, estado=? WHERE id_material=?";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, material.getNombre());
            ps.setString(2, material.getTipo());
            ps.setInt(3, material.getCantidadActual());
            ps.setDouble(4, material.getPrecioUnitario());
            ps.setInt(5, material.getStockMinimo());
            ps.setString(6, material.getEstado());
            ps.setInt(7, material.getIdMaterial());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar material: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Elimina (desactiva) un material
     */
    public boolean eliminar(int idMaterial) {
        String sql = "UPDATE materiales SET estado='INACTIVO' WHERE id_material=?";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idMaterial);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar material: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Busca un material por su ID
     */
    public Material buscarPorId(int idMaterial) {
        String sql = "SELECT * FROM materiales WHERE id_material=?";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idMaterial);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return mapearMaterial(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar material: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Obtiene todos los materiales activos
     */
    public List<Material> listarTodos() {
        List<Material> materiales = new ArrayList<>();
        String sql = "SELECT * FROM materiales WHERE estado='ACTIVO' ORDER BY nombre";
        
        try (Connection conn = Conexion.getConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                materiales.add(mapearMaterial(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar materiales: " + e.getMessage());
        }
        return materiales;
    }
    
    /**
     * Obtiene materiales con stock bajo
     */
    public List<Material> listarStockBajo() {
        List<Material> materiales = new ArrayList<>();
        String sql = "SELECT * FROM materiales WHERE cantidad_actual <= stock_minimo AND estado='ACTIVO'";
        
        try (Connection conn = Conexion.getConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                materiales.add(mapearMaterial(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar stock bajo: " + e.getMessage());
        }
        return materiales;
    }
    
    /**
     * Busca materiales por nombre
     */
    public List<Material> buscarPorNombre(String nombre) {
        List<Material> materiales = new ArrayList<>();
        String sql = "SELECT * FROM materiales WHERE nombre LIKE ? AND estado='ACTIVO'";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, "%" + nombre + "%");
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                materiales.add(mapearMaterial(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar materiales: " + e.getMessage());
        }
        return materiales;
    }
    
    /**
     * Mapea un ResultSet a un objeto Material
     */
    private Material mapearMaterial(ResultSet rs) throws SQLException {
        return new Material(
            rs.getInt("id_material"),
            rs.getString("nombre"),
            rs.getString("tipo"),
            rs.getInt("cantidad_actual"),
            rs.getDouble("precio_unitario"),
            rs.getInt("stock_minimo"),
            rs.getTimestamp("fecha_registro"),
            rs.getString("estado")
        );
    }
}