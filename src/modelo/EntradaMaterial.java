/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.sql.Date;

/**
 * Clase que representa una entrada de material al inventario de BIKES DERSA
 */
public class EntradaMaterial {
    private int idEntrada;
    private int idMaterial;
    private int idProveedor;
    private int cantidad;
    private double precioCompra;
    private Date fechaEntrada;
    private String numeroFactura;
    private String observaciones;
    
    // Campos adicionales para vistas
    private String nombreMaterial;
    private String nombreProveedor;

    // Constructor vacío
    public EntradaMaterial() {
    }

    // Constructor principal
    public EntradaMaterial(int idMaterial, int idProveedor, int cantidad, 
                          double precioCompra, Date fechaEntrada) {
        this.idMaterial = idMaterial;
        this.idProveedor = idProveedor;
        this.cantidad = cantidad;
        this.precioCompra = precioCompra;
        this.fechaEntrada = fechaEntrada;
    }

    // Constructor completo
    public EntradaMaterial(int idEntrada, int idMaterial, int idProveedor, int cantidad,
                          double precioCompra, Date fechaEntrada, String numeroFactura, 
                          String observaciones) {
        this.idEntrada = idEntrada;
        this.idMaterial = idMaterial;
        this.idProveedor = idProveedor;
        this.cantidad = cantidad;
        this.precioCompra = precioCompra;
        this.fechaEntrada = fechaEntrada;
        this.numeroFactura = numeroFactura;
        this.observaciones = observaciones;
    }

    // Getters y Setters
    public int getIdEntrada() {
        return idEntrada;
    }

    public void setIdEntrada(int idEntrada) {
        this.idEntrada = idEntrada;
    }

    public int getIdMaterial() {
        return idMaterial;
    }

    public void setIdMaterial(int idMaterial) {
        this.idMaterial = idMaterial;
    }

    public int getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(int idProveedor) {
        this.idProveedor = idProveedor;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public double getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(double precioCompra) {
        this.precioCompra = precioCompra;
    }

    public Date getFechaEntrada() {
        return fechaEntrada;
    }

    public void setFechaEntrada(Date fechaEntrada) {
        this.fechaEntrada = fechaEntrada;
    }

    public String getNumeroFactura() {
        return numeroFactura;
    }

    public void setNumeroFactura(String numeroFactura) {
        this.numeroFactura = numeroFactura;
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

    public String getNombreProveedor() {
        return nombreProveedor;
    }

    public void setNombreProveedor(String nombreProveedor) {
        this.nombreProveedor = nombreProveedor;
    }

    // Métodos de negocio
    public double getMontoTotal() {
        return cantidad * precioCompra;
    }

    @Override
    public String toString() {
        return "EntradaMaterial{" +
                "id=" + idEntrada +
                ", material=" + nombreMaterial +
                ", proveedor=" + nombreProveedor +
                ", cantidad=" + cantidad +
                ", fecha=" + fechaEntrada +
                ", factura='" + numeroFactura + '\'' +
                '}';
    }
}