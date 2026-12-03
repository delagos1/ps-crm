package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Sesion {

    private int idSesion;
    private int idCita;
    private int numeroSesion;
    private String observaciones;
    private String recomendaciones;
    private LocalDate fechaProximaSugerida;
    private LocalDateTime fechaRegistro;

    public Sesion() {
    }

    public Sesion(int idCita, int numeroSesion, String observaciones, String recomendaciones, LocalDate fechaProximaSugerida) {
        this.idCita = idCita;
        this.numeroSesion = numeroSesion;
        this.observaciones = observaciones;
        this.recomendaciones = recomendaciones;
        this.fechaProximaSugerida = fechaProximaSugerida;
    }

    public int getIdSesion() {
        return idSesion;
    }

    public void setIdSesion(int idSesion) {
        this.idSesion = idSesion;
    }

    public int getIdCita() {
        return idCita;
    }

    public void setIdCita(int idCita) {
        this.idCita = idCita;
    }

    public int getNumeroSesion() {
        return numeroSesion;
    }

    public void setNumeroSesion(int numeroSesion) {
        this.numeroSesion = numeroSesion;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getRecomendaciones() {
        return recomendaciones;
    }

    public void setRecomendaciones(String recomendaciones) {
        this.recomendaciones = recomendaciones;
    }

    public LocalDate getFechaProximaSugerida() {
        return fechaProximaSugerida;
    }

    public void setFechaProximaSugerida(LocalDate fechaProximaSugerida) {
        this.fechaProximaSugerida = fechaProximaSugerida;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public String toString() {
        return "Sesion{"
                + "idSesion=" + idSesion
                + ", idCita=" + idCita
                + ", numeroSesion=" + numeroSesion
                + ", fechaProximaSugerida=" + fechaProximaSugerida
                + ", fechaRegistro=" + fechaRegistro
                + '}';
    }
}
