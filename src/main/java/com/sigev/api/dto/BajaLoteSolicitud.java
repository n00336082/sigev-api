package com.sigev.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BajaLoteSolicitud {

    @NotNull(message = "Debe seleccionar un lote")
    private Long loteId;

    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private int cantidad;

    private String tipo;
    private String usuarioResponsable;

    @Size(max = 250, message = "La observación no puede superar 250 caracteres")
    private String observacion;

    public BajaLoteSolicitud() {
    }

    public Long getLoteId() {
        return loteId;
    }

    public void setLoteId(Long loteId) {
        this.loteId = loteId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getUsuarioResponsable() {
        return usuarioResponsable;
    }

    public void setUsuarioResponsable(String usuarioResponsable) {
        this.usuarioResponsable = usuarioResponsable;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
}
