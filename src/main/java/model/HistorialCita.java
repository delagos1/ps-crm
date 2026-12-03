package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class HistorialCita {

    private int idHistorial;
    private int idCita;
    private String estadoAnterior;
    private String estadoNuevo;
    private LocalDate fechaAnterior;
    private LocalTime horaAnterior;
    private LocalDate fechaNueva;
    private LocalTime horaNueva;
    private String motivo;
    private int idUsuario;
    private LocalDateTime fechaCambio;

    public HistorialCita() {
    }

    public HistorialCita(int idCita, String estadoAnterior, String estadoNuevo,
            LocalDate fechaAnterior, LocalTime horaAnterior, LocalDate fechaNueva,
            LocalTime horaNueva, String motivo, int idUsuario) {
        this.idCita = idCita;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.fechaAnterior = fechaAnterior;
        this.horaAnterior = horaAnterior;
        this.fechaNueva = fechaNueva;
        this.horaNueva = horaNueva;
        this.motivo = motivo;
        this.idUsuario = idUsuario;
    }

    public int getIdHistorial() {
        return idHistorial;
    }

    public void setIdHistorial(int idHistorial) {
        this.idHistorial = idHistorial;
    }

    public int getIdCita() {
        return idCita;
    }

    public void setIdCita(int idCita) {
        this.idCita = idCita;
    }

    public String getEstadoAnterior() {
        return estadoAnterior;
    }

    public void setEstadoAnterior(String estadoAnterior) {
        this.estadoAnterior = estadoAnterior;
    }

    public String getEstadoNuevo() {
        return estadoNuevo;
    }

    public void setEstadoNuevo(String estadoNuevo) {
        this.estadoNuevo = estadoNuevo;
    }

    public LocalDate getFechaAnterior() {
        return fechaAnterior;
    }

    public void setFechaAnterior(LocalDate fechaAnterior) {
        this.fechaAnterior = fechaAnterior;
    }

    public LocalTime getHoraAnterior() {
        return horaAnterior;
    }

    public void setHoraAnterior(LocalTime horaAnterior) {
        this.horaAnterior = horaAnterior;
    }

    public LocalDate getFechaNueva() {
        return fechaNueva;
    }

    public void setFechaNueva(LocalDate fechaNueva) {
        this.fechaNueva = fechaNueva;
    }

    public LocalTime getHoraNueva() {
        return horaNueva;
    }

    public void setHoraNueva(LocalTime horaNueva) {
        this.horaNueva = horaNueva;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public LocalDateTime getFechaCambio() {
        return fechaCambio;
    }

    public void setFechaCambio(LocalDateTime fechaCambio) {
        this.fechaCambio = fechaCambio;
    }

    @Override
    public String toString() {
        return "HistorialCita{"
                + "idHistorial=" + idHistorial
                + ", idCita=" + idCita
                + ", estadoAnterior='" + estadoAnterior + '\''
                + ", estadoNuevo='" + estadoNuevo + '\''
                + ", fechaAnterior=" + fechaAnterior
                + ", horaAnterior=" + horaAnterior
                + ", fechaNueva=" + fechaNueva
                + ", horaNueva=" + horaNueva
                + ", motivo='" + motivo + '\''
                + ", idUsuario=" + idUsuario
                + ", fechaCambio=" + fechaCambio
                + '}';
    }
}
