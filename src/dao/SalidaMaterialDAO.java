/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.Conexion;
import modelo.SalidaMaterial;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para gestionar operaciones CRUD de SalidaMaterial
 */
public class SalidaMaterialDAO {
    
    /**
     * Registra una nueva salida de material
     * El trigger de la BD actualizará automáticamente el stock
     */
    public boolean insertar(SalidaMaterial salida) {
        String sql = "INSERT INTO salida_materiales (id_material, cantidad, fecha_salida, " +
                     "motivo, id_servicio, observaciones) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setInt(1, salida.getIdMaterial());
            ps.setInt(2, salida.getCantidad());
            ps.setDate(3, salida.getFechaSalida());
            ps.setString(4, salida.getMotivo());
            
            if (salida.getIdServicio() != null) {
                ps.setInt(5, salida.getIdServicio());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            
            ps.setString(6, salida.getObservaciones());
            
            int filasAfectadas = ps.executeUpdate();
            
            if (filasAfectadas > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    salida.setIdSalida(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error al registrar salida: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Valida que haya stock suficiente antes de registrar una salida
     */
    public boolean validarStock(int idMaterial, int cantidadSalida) {
        String sql = "SELECT cantidad_actual FROM materiales WHERE id_material = ?";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idMaterial);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                int stockActual = rs.getInt("cantidad_actual");
                return stockActual >= cantidadSalida;
            }
        } catch (SQLException e) {
            System.err.println("Error al validar stock: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Busca una salida por su ID
     */
    public SalidaMaterial buscarPorId(int idSalida) {
        String sql = "SELECT s.*, m.nombre as nombre_material " +
                     "FROM salida_materiales s " +
                     "INNER JOIN materiales m ON s.id_material = m.id_material " +
                     "WHERE s.id_salida = ?";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idSalida);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return mapearSalida(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar salida: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Obtiene todas las salidas registradas
     */
    public List<SalidaMaterial> listarTodas() {
        List<SalidaMaterial> salidas = new ArrayList<>();
        String sql = "SELECT s.*, m.nombre as nombre_material " +
                     "FROM salida_materiales s " +
                     "INNER JOIN materiales m ON s.id_material = m.id_material " +
                     "ORDER BY s.fecha_salida DESC";
        
        try (Connection conn = Conexion.getConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                salidas.add(mapearSalida(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar salidas: " + e.getMessage());
        }
        return salidas;
    }
    
    /**
     * Busca salidas por rango de fechas
     */
    public List<SalidaMaterial> buscarPorFecha(Date fechaInicio, Date fechaFin) {
        List<SalidaMaterial> salidas = new ArrayList<>();
        String sql = "SELECT s.*, m.nombre as nombre_material " +
                     "FROM salida_materiales s " +
                     "INNER JOIN materiales m ON s.id_material = m.id_material " +
                     "WHERE s.fecha_salida BETWEEN ? AND ? " +
                     "ORDER BY s.fecha_salida DESC";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setDate(1, fechaInicio);
            ps.setDate(2, fechaFin);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                salidas.add(mapearSalida(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar salidas por fecha: " + e.getMessage());
        }
        return salidas;
    }
    
    /**
     * Obtiene salidas por material
     */
    public List<SalidaMaterial> listarPorMaterial(int idMaterial) {
        List<SalidaMaterial> salidas = new ArrayList<>();
        String sql = "SELECT s.*, m.nombre as nombre_material " +
                     "FROM salida_materiales s " +
                     "INNER JOIN materiales m ON s.id_material = m.id_material " +
                     "WHERE s.id_material = ? " +
                     "ORDER BY s.fecha_salida DESC";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idMaterial);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                salidas.add(mapearSalida(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar salidas por material: " + e.getMessage());
        }
        return salidas;
    }
    
    /**
     * Obtiene salidas por motivo
     */
    public List<SalidaMaterial> listarPorMotivo(String motivo) {
        List<SalidaMaterial> salidas = new ArrayList<>();
        String sql = "SELECT s.*, m.nombre as nombre_material " +
                     "FROM salida_materiales s " +
                     "INNER JOIN materiales m ON s.id_material = m.id_material " +
                     "WHERE s.motivo LIKE ? " +
                     "ORDER BY s.fecha_salida DESC";
        
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, "%" + motivo + "%");
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                salidas.add(mapearSalida(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar salidas por motivo: " + e.getMessage());
        }
        return salidas;
    }
    
    /**
     * Mapea un ResultSet a un objeto SalidaMaterial
     */
    private SalidaMaterial mapearSalida(ResultSet rs) throws SQLException {
        SalidaMaterial salida = new SalidaMaterial(
            rs.getInt("id_salida"),
            rs.getInt("id_material"),
            rs.getInt("cantidad"),
            rs.getDate("fecha_salida"),
            rs.getString("motivo"),
            (Integer) rs.getObject("id_servicio"),
            rs.getString("observaciones")
        );
        salida.setNombreMaterial(rs.getString("nombre_material"));
        return salida;
    }
}