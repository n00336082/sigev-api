package com.sigev.api.servicios;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.sigev.api.dto.EntradaLoteSolicitud;
import com.sigev.api.dto.PedidoSolicitud;
import com.sigev.api.dto.RecepcionPedidoSolicitud;
import com.sigev.api.modelos.Pedido;
import com.sigev.api.modelos.Producto;
import com.sigev.api.repositorio.PedidoRepositorio;
import com.sigev.api.repositorio.ProductoRepositorio;

@Service
public class PedidoServicio {

    private final PedidoRepositorio pedidoRepositorio;
    private final ProductoRepositorio productoRepositorio;
    private final InventarioServicio inventarioServicio;

    public PedidoServicio(
            PedidoRepositorio pedidoRepositorio,
            ProductoRepositorio productoRepositorio,
            InventarioServicio inventarioServicio) {
        this.pedidoRepositorio = pedidoRepositorio;
        this.productoRepositorio = productoRepositorio;
        this.inventarioServicio = inventarioServicio;
    }

    public List<Pedido> listar() {
        return pedidoRepositorio.findAllByOrderByFechaEmisionDescIdDesc();
    }

    public Pedido crear(PedidoSolicitud solicitud) {
        if (solicitud.getProveedor() == null || solicitud.getProveedor().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El proveedor es obligatorio");
        }
        if (solicitud.getProductoId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe seleccionar un producto");
        }
        if (solicitud.getCantidadSolicitada() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad solicitada debe ser mayor a cero");
        }
        Producto producto = productoRepositorio.findById(solicitud.getProductoId()).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "El producto no existe")
        );
        String tipoCredito = "PLAZOS".equalsIgnoreCase(solicitud.getTipoCredito()) ? "PLAZOS" : "CONTADO";
        String usuario = solicitud.getUsuarioResponsable() == null || solicitud.getUsuarioResponsable().isBlank()
                ? "Christopher Pérez" : solicitud.getUsuarioResponsable().trim();
        String observacion = solicitud.getObservacion() == null ? "" : solicitud.getObservacion().trim();

        Pedido nuevo = new Pedido(
                null,
                solicitud.getProveedor().trim(),
                producto,
                solicitud.getCantidadSolicitada(),
                0,
                solicitud.getPrecioProveedor(),
                tipoCredito,
                LocalDate.now(),
                "PENDIENTE",
                observacion,
                usuario
        );
        return pedidoRepositorio.save(nuevo);
    }

    @Transactional
    public Pedido registrarRecepcion(Long id, RecepcionPedidoSolicitud solicitud) {
        Pedido pedido = pedidoRepositorio.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "El pedido no existe")
        );
        if (!"PENDIENTE".equals(pedido.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se pueden recibir pedidos en estado PENDIENTE");
        }
        int cantidad = solicitud.getCantidad();
        if (cantidad <= 0 || cantidad > pedido.getCantidadSolicitada()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La cantidad recibida debe estar entre 1 y " + pedido.getCantidadSolicitada()
            );
        }

        String usuario = solicitud.getUsuarioResponsable() == null || solicitud.getUsuarioResponsable().isBlank()
                ? pedido.getUsuarioResponsable() : solicitud.getUsuarioResponsable().trim();

        EntradaLoteSolicitud entrada = new EntradaLoteSolicitud();
        entrada.setProductoId(pedido.getProducto().getId());
        entrada.setCodigoLote(solicitud.getCodigoLote());
        entrada.setFechaVencimiento(solicitud.getFechaVencimiento());
        entrada.setCantidad(cantidad);
        entrada.setCostoUnitario(pedido.getPrecioProveedor() > 0 ? pedido.getPrecioProveedor() : pedido.getProducto().getCostoUnitario());
        entrada.setUsuarioResponsable(usuario);
        entrada.setObservacion("Recepción de pedido #" + pedido.getId() + " - " + pedido.getProveedor());
        inventarioServicio.registrarEntrada(entrada);

        int diferencia = pedido.getCantidadSolicitada() - cantidad;
        pedido.setCantidadRecibida(cantidad);
        if (diferencia == 0) {
            pedido.setEstado("COMPLETADO");
        } else {
            pedido.setEstado("PARCIAL");
            String obsSaldo = pedido.getObservacion() == null || pedido.getObservacion().isBlank()
                    ? "Saldo pendiente del pedido #" + pedido.getId()
                    : pedido.getObservacion() + " (Saldo del pedido #" + pedido.getId() + ")";
            if (obsSaldo.length() > 250) {
                obsSaldo = obsSaldo.substring(0, 250);
            }
            Pedido saldo = new Pedido(
                    null,
                    pedido.getProveedor(),
                    pedido.getProducto(),
                    diferencia,
                    0,
                    pedido.getPrecioProveedor(),
                    pedido.getTipoCredito(),
                    LocalDate.now(),
                    "PENDIENTE",
                    obsSaldo,
                    usuario
            );
            pedidoRepositorio.save(saldo);
        }

        return pedidoRepositorio.save(pedido);
    }

    @Transactional
    public Pedido actualizar(Long id, PedidoSolicitud solicitud) {
        Pedido pedido = pedidoRepositorio.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "El pedido no existe")
        );
        if (!"PENDIENTE".equals(pedido.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Solo se pueden editar pedidos en estado PENDIENTE"
            );
        }
        Producto producto = productoRepositorio.findById(solicitud.getProductoId()).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "El producto no existe")
        );
        pedido.setProveedor(solicitud.getProveedor().trim());
        pedido.setProducto(producto);
        pedido.setCantidadSolicitada(solicitud.getCantidadSolicitada());
        pedido.setPrecioProveedor(solicitud.getPrecioProveedor());
        pedido.setTipoCredito("PLAZOS".equalsIgnoreCase(solicitud.getTipoCredito()) ? "PLAZOS" : "CONTADO");
        pedido.setObservacion(solicitud.getObservacion() == null ? "" : solicitud.getObservacion().trim());
        return pedidoRepositorio.save(pedido);
    }

    public void eliminar(Long id) {
        Pedido pedido = pedidoRepositorio.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "El pedido no existe")
        );
        if (!"PENDIENTE".equals(pedido.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Solo se pueden eliminar pedidos en estado PENDIENTE"
            );
        }
        pedidoRepositorio.delete(pedido);
    }
}
