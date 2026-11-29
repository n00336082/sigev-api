package com.sigev.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public class PedidoSolicitud {

    @NotBlank(message = "El proveedor es obligatorio")
    @Size(max = 120, message = "El proveedor no puede superar 120 caracteres")
    private String proveedor;

    @NotNull(message = "Debe seleccionar un producto")
    private Long productoId;

    @Min(value = 1, message = "La cantidad solicitada debe ser al menos 1")
    private int cantidadSolicitada;

    @PositiveOrZero(message = "El precio del proveedor no puede ser negativo")
    private double precioProveedor;

    private String tipoCredito;

    @Size(max = 250, message = "La observación no puede superar 250 caracteres")
    private String observacion;

    private String usuarioResponsable;

    public PedidoSolicitud() {
    }

    public String getProveedor() {
        return proveedor;
    }

    public void setProveedor(String proveedor) {
        this.proveedor = proveedor;
    }

    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public int getCantidadSolicitada() {
        return cantidadSolicitada;
    }

    public void setCantidadSolicitada(int cantidadSolicitada) {
        this.cantidadSolicitada = cantidadSolicitada;
    }

    public double getPrecioProveedor() {
        return precioProveedor;
    }

    public void setPrecioProveedor(double precioProveedor) {
        this.precioProveedor = precioProveedor;
    }

    public String getTipoCredito() {
        return tipoCredito;
    }

    public void setTipoCredito(String tipoCredito) {
        this.tipoCredito = tipoCredito;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public String getUsuarioResponsable() {
        return usuarioResponsable;
    }

    public void setUsuarioResponsable(String usuarioResponsable) {
        this.usuarioResponsable = usuarioResponsable;
    }
}
