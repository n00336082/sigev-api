package com.sigev.api.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.PositiveOrZero;

public class VentaSolicitud {

    private String cliente;
    private String metodoPago;

    @PositiveOrZero(message = "El monto recibido no puede ser negativo")
    private double montoRecibido;

    private String usuarioResponsable;

    @NotEmpty(message = "Debe agregar al menos un producto a la venta")
    @Valid
    private List<ItemVentaSolicitud> items;

    public VentaSolicitud() {
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public double getMontoRecibido() {
        return montoRecibido;
    }

    public void setMontoRecibido(double montoRecibido) {
        this.montoRecibido = montoRecibido;
    }

    public String getUsuarioResponsable() {
        return usuarioResponsable;
    }

    public void setUsuarioResponsable(String usuarioResponsable) {
        this.usuarioResponsable = usuarioResponsable;
    }

    public List<ItemVentaSolicitud> getItems() {
        return items;
    }

    public void setItems(List<ItemVentaSolicitud> items) {
        this.items = items;
    }
}
