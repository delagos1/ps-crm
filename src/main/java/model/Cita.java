/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 *
 * @author david
 */
public class Cita {

    private int idCita;
    private int idOrganizacion;
    private int idPaciente;
    private int idProfesional;
    private int idServicio;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private int duracionPactada;
    private BigDecimal precioPactado;
    private String estado;
    private String motivoCancelacion;
    private int idUsuarioCreacion;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaModificacion;

    public Cita() {
    }

    public Cita(int idOrganizacion, int idPaciente, int idProfesional, int idServicio,
            LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, int duracionPactada,
            BigDecimal precioPactado, int idUsuarioCreacion) {
        this.idOrganizacion = idOrganizacion;
        this.idPaciente = idPaciente;
        this.idProfesional = idProfesional;
        this.idServicio = idServicio;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.duracionPactada = duracionPactada;
        this.precioPactado = precioPactado;
        this.estado = "CONFIRMADA";
        this.idUsuarioCreacion = idUsuarioCreacion;
    }

    public int getIdCita() {
        return idCita;
    }

    public void setIdCita(int idCita) {
        this.idCita = idCita;
    }

    public int getIdOrganizacion() {
        return idOrganizacion;
    }

    public void setIdOrganizacion(int idOrganizacion) {
        this.idOrganizacion = idOrganizacion;
    }

    public int getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(int idPaciente) {
        this.idPaciente = idPaciente;
    }

    public int getIdProfesional() {
        return idProfesional;
    }

    public void setIdProfesional(int idProfesional) {
        this.idProfesional = idProfesional;
    }

    public int getIdServicio() {
        return idServicio;
    }

    public void setIdServicio(int idServicio) {
        this.idServicio = idServicio;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(LocalTime horaFin) {
        this.horaFin = horaFin;
    }

    public int getDuracionPactada() {
        return duracionPactada;
    }

    public void setDuracionPactada(int duracionPactada) {
        this.duracionPactada = duracionPactada;
    }

    public BigDecimal getPrecioPactado() {
        return precioPactado;
    }

    public void setPrecioPactado(BigDecimal precioPactado) {
        this.precioPactado = precioPactado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getMotivoCancelacion() {
        return motivoCancelacion;
    }

    public void setMotivoCancelacion(String motivoCancelacion) {
        this.motivoCancelacion = motivoCancelacion;
    }

    public int getIdUsuarioCreacion() {
        return idUsuarioCreacion;
    }

    public void setIdUsuarioCreacion(int idUsuarioCreacion) {
        this.idUsuarioCreacion = idUsuarioCreacion;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(LocalDateTime fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    @Override
    public String toString() {
        return "Cita{"
                + "idCita=" + idCita
                + ", idPaciente=" + idPaciente
                + ", idProfesional=" + idProfesional
                + ", idServicio=" + idServicio
                + ", fecha=" + fecha
                + ", horaInicio=" + horaInicio
                + ", horaFin=" + horaFin
                + ", estado='" + estado + '\''
                + '}';
    }
}
