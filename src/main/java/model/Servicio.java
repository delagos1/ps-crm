/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 *
 * @author david
 */
public class Servicio {
    private int idServicio;
    private int idOrganizacion;
    private String nombre;
    private String descripcion;
    private int duracionMinutos;
    private BigDecimal precio;
    private String estado;
    private LocalDateTime fechaCreacion;
    
    public Servicio() {}
    
    public Servicio(int idOrganizacion, String nombre, String descripcion, int duracionMinutos, BigDecimal precio) {
        this.idOrganizacion = idOrganizacion;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.duracionMinutos = duracionMinutos;
        this.precio = precio;
        this.estado = "ACTIVO";
    }
    
    public int getIdServicio() {
        return idServicio;
    }
    
    public void setIdServicio(int idServicio) {
        this.idServicio = idServicio;
    }
    
    public int getIdOrganizacion() {
        return idOrganizacion;
    }
    
    public void setIdOrganizacion(int idOrganizacion){
        this.idOrganizacion = idOrganizacion;
    } 
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public int getDuracionMinutos() {
        return duracionMinutos;
    }
    
    public void setDuracionMinutos(int duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }
    
    public BigDecimal getPrecio() {
        return precio;
    }
    
    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
    
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
    
    @Override
    public String toString() {
        return "Servicio{" +
                "idServicio=" + idServicio +
                ", nombre=" + nombre + '\'' +
                ", duracionMinutos=" + duracionMinutos +
                ", precio=" + precio +
                ", estado='" + estado + '\'' +
                '}';
    }
}
