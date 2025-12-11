/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.Conexion;
import modelo.Proveedor;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para gestionar operaciones CRUD de Proveedor
 */
public class ProveedorDAO {
    
    /**
     * Inserta un nuevo proveedor en la base de datos
     */
    public boolean insertar(Proveedor proveedor) {
        String sql = "INSERT INTO proveedores (nombre, ruc, telefono, email, direccion) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setString(1, proveedor.getNombre());
            ps.setString(2, proveedor.getRuc());
            ps.setString(3, proveedor.getTelefono());
            ps.setString(4, proveedor.getEmail());
            ps.setString(5, proveedor.getDireccion());
            
            int filasAfectadas = ps.executeUpdate();
            
            if (filasAfectadas > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    proveedor.setIdProveedor(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar proveedor: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Actualiza un proveedor existente
     */
    public boolean actualizar(Proveedor proveedor) {
        String sql = "UPDATE proveedores SET nombre=?, ruc=?, telefono=?, email=?, direccion=? " +
                     "WHERE id_proveedor=?";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, proveedor.getNombre());
            ps.setString(2, proveedor.getRuc());
            ps.setString(3, proveedor.getTelefono());
            ps.setString(4, proveedor.getEmail());
            ps.setString(5, proveedor.getDireccion());
            ps.setInt(6, proveedor.getIdProveedor());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar proveedor: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Elimina un proveedor
     */
    public boolean eliminar(int idProveedor) {
        String sql = "DELETE FROM proveedores WHERE id_proveedor=?";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idProveedor);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar proveedor: " + e.getMessage());
            System.err.println("Nota: Puede que existan compras asociadas a este proveedor");
        }
        return false;
    }
    
    /**
     * Busca un proveedor por su ID
     */
    public Proveedor buscarPorId(int idProveedor) {
        String sql = "SELECT * FROM proveedores WHERE id_proveedor=?";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idProveedor);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return mapearProveedor(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar proveedor: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Busca un proveedor por RUC
     */
    public Proveedor buscarPorRuc(String ruc) {
        String sql = "SELECT * FROM proveedores WHERE ruc=?";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, ruc);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return mapearProveedor(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar proveedor por RUC: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Obtiene todos los proveedores
     */
    public List<Proveedor> listarTodos() {
        List<Proveedor> proveedores = new ArrayList<>();
        String sql = "SELECT * FROM proveedores ORDER BY nombre";
        
        try (Connection conn = Conexion.getConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                proveedores.add(mapearProveedor(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar proveedores: " + e.getMessage());
        }
        return proveedores;
    }
    
    /**
     * Busca proveedores por nombre
     */
    public List<Proveedor> buscarPorNombre(String nombre) {
        List<Proveedor> proveedores = new ArrayList<>();
        String sql = "SELECT * FROM proveedores WHERE nombre LIKE ?";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, "%" + nombre + "%");
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                proveedores.add(mapearProveedor(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar proveedores: " + e.getMessage());
        }
        return proveedores;
    }
    
    /**
     * Obtiene el total de compras realizadas a un proveedor
     */
    public double obtenerTotalCompras(int idProveedor) {
        String sql = "SELECT SUM(cantidad * precio_compra) as total " +
                     "FROM entrada_materiales WHERE id_proveedor = ?";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idProveedor);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("Error al calcular total de compras: " + e.getMessage());
        }
        return 0.0;
    }
    
    /**
     * Obtiene el número de compras realizadas a un proveedor
     */
    public int contarCompras(int idProveedor) {
        String sql = "SELECT COUNT(*) as total FROM entrada_materiales WHERE id_proveedor = ?";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idProveedor);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            System.err.println("Error al contar compras: " + e.getMessage());
        }
        return 0;
    }
    
    /**
     * Obtiene los proveedores más frecuentes
     */
    public List<Proveedor> obtenerProveedoresFrecuentes(int limite) {
        List<Proveedor> proveedores = new ArrayList<>();
        String sql = "SELECT p.*, COUNT(e.id_entrada) as total_compras " +
                     "FROM proveedores p " +
                     "LEFT JOIN entrada_materiales e ON p.id_proveedor = e.id_proveedor " +
                     "GROUP BY p.id_proveedor " +
                     "ORDER BY total_compras DESC " +
                     "LIMIT ?";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, limite);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                proveedores.add(mapearProveedor(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener proveedores frecuentes: " + e.getMessage());
        }
        return proveedores;
    }
    
    /**
     * Mapea un ResultSet a un objeto Proveedor
     */
    private Proveedor mapearProveedor(ResultSet rs) throws SQLException {
        return new Proveedor(
            rs.getInt("id_proveedor"),
            rs.getString("nombre"),
            rs.getString("ruc"),
            rs.getString("telefono"),
            rs.getString("email"),
            rs.getString("direccion"),
            rs.getTimestamp("fecha_registro")
        );
    }
}