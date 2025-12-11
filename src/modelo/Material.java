/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.sql.Timestamp;

/**
 * Clase que representa un Material en el inventario de BIKES DERSA
 */
public class Material {
    private int idMaterial;
    private String nombre;
    private String tipo;
    private int cantidadActual;
    private double precioUnitario;
    private int stockMinimo;
    private Timestamp fechaRegistro;
    private String estado;

    // Constructor vacío
    public Material() {
        this.estado = "ACTIVO";
    }

    // Constructor con parámetros principales
    public Material(String nombre, String tipo, int cantidadActual, double precioUnitario, int stockMinimo) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.cantidadActual = cantidadActual;
        this.precioUnitario = precioUnitario;
        this.stockMinimo = stockMinimo;
        this.estado = "ACTIVO";
    }

    // Constructor completo
    public Material(int idMaterial, String nombre, String tipo, int cantidadActual, 
                   double precioUnitario, int stockMinimo, Timestamp fechaRegistro, String estado) {
        this.idMaterial = idMaterial;
        this.nombre = nombre;
        this.tipo = tipo;
        this.cantidadActual = cantidadActual;
        this.precioUnitario = precioUnitario;
        this.stockMinimo = stockMinimo;
        this.fechaRegistro = fechaRegistro;
        this.estado = estado;
    }

    // Getters y Setters
    public int getIdMaterial() {
        return idMaterial;
    }

    public void setIdMaterial(int idMaterial) {
        this.idMaterial = idMaterial;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public int getCantidadActual() {
        return cantidadActual;
    }

    public void setCantidadActual(int cantidadActual) {
        this.cantidadActual = cantidadActual;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(int stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public Timestamp getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Timestamp fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    // Métodos de negocio
    public boolean necesitaReabastecimiento() {
        return cantidadActual <= stockMinimo;
    }

    public double getValorTotal() {
        return cantidadActual * precioUnitario;
    }

    @Override
    public String toString() {
        return "Material{" +
                "id=" + idMaterial +
                ", nombre='" + nombre + '\'' +
                ", tipo='" + tipo + '\'' +
                ", cantidad=" + cantidadActual +
                ", precio=" + precioUnitario +
                ", stockMin=" + stockMinimo +
                '}';
    }
}