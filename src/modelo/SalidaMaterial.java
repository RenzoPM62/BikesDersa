/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.sql.Date;

/**
 * Clase que representa una salida de material del inventario de BIKES DERSA
 */
public class SalidaMaterial {
    private int idSalida;
    private int idMaterial;
    private int cantidad;
    private Date fechaSalida;
    private String motivo;
    private Integer idServicio;
    private String observaciones;
    
    // Campos adicionales para vistas
    private String nombreMaterial;

    // Constructor vacío
    public SalidaMaterial() {
    }

    // Constructor principal
    public SalidaMaterial(int idMaterial, int cantidad, Date fechaSalida, String motivo) {
        this.idMaterial = idMaterial;
        this.cantidad = cantidad;
        this.fechaSalida = fechaSalida;
        this.motivo = motivo;
    }

    // Constructor completo
    public SalidaMaterial(int idSalida, int idMaterial, int cantidad, Date fechaSalida,
                         String motivo, Integer idServicio, String observaciones) {
        this.idSalida = idSalida;
        this.idMaterial = idMaterial;
        this.cantidad = cantidad;
        this.fechaSalida = fechaSalida;
        this.motivo = motivo;
        this.idServicio = idServicio;
        this.observaciones = observaciones;
    }

    // Getters y Setters
    public int getIdSalida() {
        return idSalida;
    }

    public void setIdSalida(int idSalida) {
        this.idSalida = idSalida;
    }

    public int getIdMaterial() {
        return idMaterial;
    }

    public void setIdMaterial(int idMaterial) {
        this.idMaterial = idMaterial;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public Date getFechaSalida() {
        return fechaSalida;
    }

    public void setFechaSalida(Date fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public Integer getIdServicio() {
        return idServicio;
    }

    public void setIdServicio(Integer idServicio) {
        this.idServicio = idServicio;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getNombreMaterial() {
        return nombreMaterial;
    }

    public void setNombreMaterial(String nombreMaterial) {
        this.nombreMaterial = nombreMaterial;
    }

    @Override
    public String toString() {
        return "SalidaMaterial{" +
                "id=" + idSalida +
                ", material=" + nombreMaterial +
                ", cantidad=" + cantidad +
                ", fecha=" + fechaSalida +
                ", motivo='" + motivo + '\'' +
                '}';
    }
}
