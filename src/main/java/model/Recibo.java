package model;

import java.time.LocalDateTime;

public class Recibo {

    private int idRecibo;
    private int idPago;
    private String numeroRecibo;
    private LocalDateTime fechaEmision;

    public Recibo() {
    }

    public Recibo(int idPago, String numeroRecibo) {
        this.idPago = idPago;
        this.numeroRecibo = numeroRecibo;
    }

    public int getIdRecibo() {
        return idRecibo;
    }

    public void setIdRecibo(int idRecibo) {
        this.idRecibo = idRecibo;
    }

    public int getIdPago() {
        return idPago;
    }

    public void setIdPago(int idPago) {
        this.idPago = idPago;
    }

    public String getNumeroRecibo() {
        return numeroRecibo;
    }

    public void setNumeroRecibo(String numeroRecibo) {
        this.numeroRecibo = numeroRecibo;
    }

    public LocalDateTime getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDateTime fechaEmision) {
        this.fechaEmision = fechaEmision;
    }
}
