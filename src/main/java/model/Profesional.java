/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDateTime;

/**
 *
 * @author david
 */
public class Profesional {

    private int idProfesional;
    private int idOrganizacion;
    private Integer idUsuario;
    private String nombres;
    private String apellidos;
    private String numeroColegiacion;
    private String especialidad;
    private String telefono;
    private String email;
    private String estado;
    private LocalDateTime fechaCreacion;

    public Profesional() {
    }

    public Profesional(int idOrganizacion, Integer idUsuario, String nombres, String apellidos,
            String numeroColegiacion, String especialidad, String telefono, String email) {
        this.idOrganizacion = idOrganizacion;
        this.idUsuario = idUsuario;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.numeroColegiacion = numeroColegiacion;
        this.especialidad = especialidad;
        this.telefono = telefono;
        this.email = email;
        this.estado = "ACTIVO";
    }

    public int getIdProfesional() {
        return idProfesional;
    }

    public void setIdProfesional(int idProfesional) {
        this.idProfesional = idProfesional;
    }

    public int getIdOrganizacion() {
        return idOrganizacion;
    }

    public void setIdOrganizacion(int idOrganizacion) {
        this.idOrganizacion = idOrganizacion;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getNumeroColegiacion() {
        return numeroColegiacion;
    }

    public void setNumeroColegiacion(String numeroColegiacion) {
        this.numeroColegiacion = numeroColegiacion;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return email;
    }

    public void setCorreo(String email) {
        this.email = email;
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
        return "Profesional{"
                + "idProfesional=" + idProfesional
                + ", nombres='" + nombres + '\''
                + ", apellidos='" + apellidos + '\''
                + ", especialidad='" + especialidad + '\''
                + ", estado='" + estado + '\''
                + '}';
    }
}
