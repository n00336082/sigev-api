package com.sigev.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.sigev.api.dto.ItemVentaSolicitud;
import com.sigev.api.dto.ProductoResumen;
import com.sigev.api.dto.ProductoSolicitud;
import com.sigev.api.dto.VentaSolicitud;
import com.sigev.api.modelos.Lote;
import com.sigev.api.modelos.Producto;
import com.sigev.api.modelos.Ubicacion;
import com.sigev.api.modelos.Venta;
import com.sigev.api.repositorio.LoteRepositorio;
import com.sigev.api.repositorio.ProductoRepositorio;
import com.sigev.api.repositorio.UbicacionRepositorio;
import com.sigev.api.servicios.ProductoServicio;
import com.sigev.api.servicios.VentaServicio;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:sigev_test;DB_CLOSE_DELAY=-1")
@Transactional
class SigevApiApplicationTests {

    @Autowired
    private UbicacionRepositorio ubicacionRepositorio;

    @Autowired
    private ProductoRepositorio productoRepositorio;

    @Autowired
    private LoteRepositorio loteRepositorio;

    @Autowired
    private ProductoServicio productoServicio;

    @Autowired
    private VentaServicio ventaServicio;

    @Test
    void productoNuevoIniciaConStockCeroYRechazaDuplicado() {
        Ubicacion ubicacion = ubicacionRepositorio.findAll().get(0);

        ProductoSolicitud solicitud = new ProductoSolicitud();
        solicitud.setCodigo("PR-TEST-01");
        solicitud.setNombre("Galleta integral 200 g");
        solicitud.setCategoria("Abarrotes");
        solicitud.setUnidadMedida("Unidad (u.)");
        solicitud.setPrecioVenta(3.50);
        solicitud.setCostoUnitario(2.10);
        solicitud.setStockMinimo(10);
        solicitud.setUbicacionId(ubicacion.getId());

        ProductoResumen creado = productoServicio.crear(solicitud);
        assertEquals(0, creado.getStockVigente());
        assertTrue(creado.isBajoMinimo());

        assertThrows(ResponseStatusException.class, () -> productoServicio.crear(solicitud));
    }

    @Test
    void ventaAplicaFefoYBloqueaLotesVencidos() {
        Ubicacion ubicacion = ubicacionRepositorio.findAll().get(0);

        ProductoSolicitud ps = new ProductoSolicitud();
        ps.setCodigo("PR-FEFO-01");
        ps.setNombre("Yogurt natural 1 L");
        ps.setCategoria("Lácteos");
        ps.setUnidadMedida("Unidad (u.)");
        ps.setPrecioVenta(8.00);
        ps.setCostoUnitario(5.00);
        ps.setStockMinimo(5);
        ps.setUbicacionId(ubicacion.getId());
        ProductoResumen producto = productoServicio.crear(ps);
        Producto entidadProducto = productoRepositorio.findById(producto.getId()).orElseThrow();
        LocalDate hoy = LocalDate.now();

        loteRepositorio.save(new Lote(null, "L-VENC-01", entidadProducto, hoy.minusDays(20), hoy.minusDays(3), 10, 10, 5.00, "ACTIVO"));
        loteRepositorio.save(new Lote(null, "L-FEFO-01", entidadProducto, hoy.minusDays(5), hoy.plusDays(5), 4, 4, 5.00, "ACTIVO"));
        loteRepositorio.save(new Lote(null, "L-FEFO-02", entidadProducto, hoy.minusDays(2), hoy.plusDays(20), 6, 6, 5.00, "ACTIVO"));

        ProductoResumen antes = productoServicio.obtener(producto.getId());
        assertEquals(10, antes.getStockVigente());
        assertEquals(10, antes.getStockVencido());

        ItemVentaSolicitud item = new ItemVentaSolicitud();
        item.setProductoId(producto.getId());
        item.setCantidad(6);

        VentaSolicitud ventaSolicitud = new VentaSolicitud();
        ventaSolicitud.setCliente("Cliente prueba");
        ventaSolicitud.setMetodoPago("EFECTIVO");
        ventaSolicitud.setMontoRecibido(50.00);
        ventaSolicitud.setUsuarioResponsable("Lucía Ramos");
        ventaSolicitud.setItems(List.of(item));

        Venta venta = ventaServicio.registrarVenta(ventaSolicitud);
        assertEquals(48.00, venta.getTotal());
        assertEquals(2.00, venta.getVuelto());

        ProductoResumen despues = productoServicio.obtener(producto.getId());
        assertEquals(4, despues.getStockVigente());
        assertEquals(2, ventaServicio.listarDetalles(venta.getId()).size());
    }
}
