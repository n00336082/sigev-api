package com.sigev.api.consola;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.sigev.api.modelos.Lote;
import com.sigev.api.modelos.MovimientoKardex;
import com.sigev.api.modelos.Pedido;
import com.sigev.api.modelos.Producto;
import com.sigev.api.modelos.Proveedor;
import com.sigev.api.modelos.Ubicacion;
import com.sigev.api.modelos.Usuario;
import com.sigev.api.repositorio.LoteRepositorio;
import com.sigev.api.repositorio.MovimientoKardexRepositorio;
import com.sigev.api.repositorio.PedidoRepositorio;
import com.sigev.api.repositorio.ProductoRepositorio;
import com.sigev.api.repositorio.ProveedorRepositorio;
import com.sigev.api.repositorio.UbicacionRepositorio;
import com.sigev.api.repositorio.UsuarioRepositorio;

@Component
public class DatosIniciales implements CommandLineRunner {

    private final UsuarioRepositorio usuarioRepositorio;
    private final UbicacionRepositorio ubicacionRepositorio;
    private final ProductoRepositorio productoRepositorio;
    private final ProveedorRepositorio proveedorRepositorio;
    private final PedidoRepositorio pedidoRepositorio;
    private final LoteRepositorio loteRepositorio;
    private final MovimientoKardexRepositorio kardexRepositorio;
    private final PasswordEncoder passwordEncoder;

    public DatosIniciales(
            UsuarioRepositorio usuarioRepositorio,
            UbicacionRepositorio ubicacionRepositorio,
            ProductoRepositorio productoRepositorio,
            ProveedorRepositorio proveedorRepositorio,
            PedidoRepositorio pedidoRepositorio,
            LoteRepositorio loteRepositorio,
            MovimientoKardexRepositorio kardexRepositorio,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.ubicacionRepositorio = ubicacionRepositorio;
        this.productoRepositorio = productoRepositorio;
        this.proveedorRepositorio = proveedorRepositorio;
        this.pedidoRepositorio = pedidoRepositorio;
        this.loteRepositorio = loteRepositorio;
        this.kardexRepositorio = kardexRepositorio;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepositorio.count() == 0) {
            usuarioRepositorio.save(new Usuario(null, "Alejandro Mora", "gerencia@sigev.pe", "DUENO", passwordEncoder.encode("1234"), true));
            usuarioRepositorio.save(new Usuario(null, "Christopher Pérez", "admin@sigev.pe", "ADMINISTRADOR", passwordEncoder.encode("1234"), true));
            usuarioRepositorio.save(new Usuario(null, "Edgar Quispe", "almacen@sigev.pe", "ALMACENERO", passwordEncoder.encode("1234"), true));
            usuarioRepositorio.save(new Usuario(null, "Lucía Ramos", "caja@sigev.pe", "CAJERO", passwordEncoder.encode("1234"), true));
        } else {
            for (Usuario u : usuarioRepositorio.findAll()) {
                if (u.getPassword() == null || u.getPassword().isBlank()) {
                    u.setPassword(passwordEncoder.encode("1234"));
                    usuarioRepositorio.save(u);
                }
            }
        }

        if (proveedorRepositorio.count() == 0) {
            proveedorRepositorio.save(new Proveedor(null, "20512345678", "Distribuidora Central SAC", true));
            proveedorRepositorio.save(new Proveedor(null, "20609876543", "Alimentos del Norte SRL", true));
        }

        if (ubicacionRepositorio.count() == 0) {
            Ubicacion g01 = ubicacionRepositorio.save(new Ubicacion(null, "G-01", "Abarrotes - Pasillo 1", "Góndola tienda", true));
            Ubicacion g02 = ubicacionRepositorio.save(new Ubicacion(null, "G-02", "Panadería y Pastelería - Pasillo 1", "Góndola tienda", true));
            ubicacionRepositorio.save(new Ubicacion(null, "G-03", "Frutas y Verduras - Exhibidor Entrada", "Góndola tienda", true));
            ubicacionRepositorio.save(new Ubicacion(null, "G-04", "Bebidas sin alcohol - Pasillo 2", "Góndola tienda", true));
            ubicacionRepositorio.save(new Ubicacion(null, "G-05", "Licores y Cervezas - Pasillo 2", "Góndola tienda", true));
            Ubicacion g06 = ubicacionRepositorio.save(new Ubicacion(null, "G-06", "Snacks, Galletas y Golosinas - Pasillo 3", "Góndola tienda", true));
            Ubicacion g07 = ubicacionRepositorio.save(new Ubicacion(null, "G-07", "Limpieza del Hogar - Pasillo 4", "Góndola tienda", true));
            ubicacionRepositorio.save(new Ubicacion(null, "G-08", "Cuidado Personal e Higiene - Pasillo 4", "Góndola tienda", true));
            ubicacionRepositorio.save(new Ubicacion(null, "G-09", "Mascotas - Pasillo 5", "Góndola tienda", true));
            ubicacionRepositorio.save(new Ubicacion(null, "G-10", "Bazar y Misceláneos y Botiquín - Mostrador Caja", "Góndola tienda", true));

            Ubicacion f01 = ubicacionRepositorio.save(new Ubicacion(null, "F-01", "Lácteos y Derivados - Cámara Fría", "Zona fría", true));
            Ubicacion f02 = ubicacionRepositorio.save(new Ubicacion(null, "F-02", "Embutidos y Fiambrería - Exhibidor Frío", "Zona fría", true));
            Ubicacion f03 = ubicacionRepositorio.save(new Ubicacion(null, "F-03", "Bebidas sin alcohol - Visicooler 1", "Zona fría", true));
            ubicacionRepositorio.save(new Ubicacion(null, "F-04", "Licores y Cervezas - Visicooler 2", "Zona fría", true));
            ubicacionRepositorio.save(new Ubicacion(null, "F-05", "Congelados y Helados - Congeladora", "Zona fría", true));

            Ubicacion a01 = ubicacionRepositorio.save(new Ubicacion(null, "A-01", "Abarrotes - Estante A", "Almacén principal", true));
            ubicacionRepositorio.save(new Ubicacion(null, "A-02", "Panadería y Pastelería - Estante A", "Almacén principal", true));
            ubicacionRepositorio.save(new Ubicacion(null, "A-03", "Bebidas sin alcohol - Estante B", "Almacén principal", true));
            ubicacionRepositorio.save(new Ubicacion(null, "A-04", "Licores y Cervezas - Estante B", "Almacén principal", true));
            ubicacionRepositorio.save(new Ubicacion(null, "A-05", "Snacks, Galletas y Golosinas - Estante C", "Almacén principal", true));
            ubicacionRepositorio.save(new Ubicacion(null, "A-06", "Limpieza del Hogar - Estante D", "Almacén principal", true));
            ubicacionRepositorio.save(new Ubicacion(null, "A-07", "Cuidado Personal e Higiene - Estante E", "Almacén principal", true));
            ubicacionRepositorio.save(new Ubicacion(null, "A-08", "Mascotas - Estante F", "Almacén principal", true));

            ubicacionRepositorio.save(new Ubicacion(null, "R-01", "Abarrotes - Rack Reserva 1", "Reserva", true));
            ubicacionRepositorio.save(new Ubicacion(null, "R-02", "Bebidas sin alcohol y Licores - Rack Reserva 2", "Reserva", true));
            ubicacionRepositorio.save(new Ubicacion(null, "R-03", "Limpieza y Cuidado Personal - Rack Reserva 3", "Reserva", true));
            ubicacionRepositorio.save(new Ubicacion(null, "R-04", "Bazar y Misceláneos y Botiquín - Gabinete Cerrado", "Reserva", true));

            if (productoRepositorio.count() == 0) {
                productoRepositorio.save(new Producto(
                        null, "PR-001", "Arroz extra 1 kg", "Abarrotes", "Kilogramo (kg)",
                        4.80, 4.07, 25, "Arroz superior seleccionado bolsa de 1 kg.", true, g01));
                productoRepositorio.save(new Producto(
                        null, "PR-002", "Aceite vegetal 1 L", "Abarrotes", "Litro (L)",
                        9.90, 8.39, 20, "Aceite vegetal comestible botella de 1 litro.", true, g01));
                productoRepositorio.save(new Producto(
                        null, "PR-003", "Azúcar rubia 1 kg", "Abarrotes", "Kilogramo (kg)",
                        4.20, 3.56, 25, "Azúcar rubia doméstica bolsa de 1 kg.", true, g01));
                productoRepositorio.save(new Producto(
                        null, "PR-004", "Café molido 500 g", "Abarrotes", "Unidad (u.)",
                        24.50, 20.76, 15, "Café molido en bolsa sellada de 500 g.", true, a01));
                productoRepositorio.save(new Producto(
                        null, "PR-005", "Leche entera 1 L", "Lácteos y Derivados", "Litro (L)",
                        5.50, 4.66, 30, "Leche entera pasteurizada en caja de 1 litro.", true, f01));
                productoRepositorio.save(new Producto(
                        null, "PR-006", "Jamón inglés 200 g", "Embutidos y Fiambrería", "Paquete",
                        11.50, 9.75, 12, "Jamón inglés rebanado en empaque refrigerado.", true, f02));
                productoRepositorio.save(new Producto(
                        null, "PR-007", "Pan de molde blanco", "Panadería y Pastelería", "Paquete",
                        7.80, 6.61, 15, "Pan de molde blanco familiar en bolsa.", true, g02));
                productoRepositorio.save(new Producto(
                        null, "PR-008", "Agua mineral 1 L", "Bebidas sin alcohol", "Litro (L)",
                        2.50, 2.12, 35, "Agua mineral sin gas botella de 1 litro.", true, f03));
                productoRepositorio.save(new Producto(
                        null, "PR-009", "Galletas de soda pack x6", "Snacks, Galletas y Golosinas", "Paquete",
                        5.20, 4.41, 20, "Paquete de 6 unidades de galletas de soda.", true, g06));
                productoRepositorio.save(new Producto(
                        null, "PR-010", "Detergente líquido 1 L", "Limpieza del Hogar", "Litro (L)",
                        14.90, 12.63, 15, "Detergente líquido concentrado para ropa.", true, g07));
            }
        }

        if (pedidoRepositorio.count() == 0 && loteRepositorio.count() == 0) {
            LocalDate fechaRecepcionGalletas = LocalDate.of(2026, 6, 3);
            LocalDate fechaRecepcionPan = LocalDate.now().minusMonths(6);

            productoRepositorio.findByCodigoIgnoreCase("PR-009").ifPresent(pr009 -> {
                Pedido pedido1 = pedidoRepositorio.save(new Pedido(
                        null,
                        "Distribuidora Central SAC",
                        pr009,
                        30,
                        30,
                        3.53,
                        "CONTADO",
                        fechaRecepcionGalletas,
                        "COMPLETADO",
                        "Recepción total inicial - Lote DC-0001",
                        "Christopher Pérez"
                ));

                Lote lote1 = new Lote(
                        null,
                        "DC-0001",
                        pr009,
                        fechaRecepcionGalletas,
                        LocalDate.of(2026, 12, 3),
                        30,
                        30,
                        3.53,
                        "ACTIVO"
                );
                lote1.setObservacion("Recepción total de pedido #" + pedido1.getId() + " - Distribuidora Central SAC");
                Lote lote1Guardado = loteRepositorio.save(lote1);

                kardexRepositorio.save(new MovimientoKardex(
                        null,
                        fechaRecepcionGalletas.atTime(9, 0),
                        "ENTRADA",
                        pr009,
                        lote1Guardado,
                        30,
                        30,
                        30 * 3.53,
                        "Christopher Pérez",
                        "Recepción total de pedido #" + pedido1.getId() + " - Lote DC-0001"
                ));
            });

            productoRepositorio.findByCodigoIgnoreCase("PR-007").ifPresent(pr007 -> {
                Pedido pedido2 = pedidoRepositorio.save(new Pedido(
                        null,
                        "Alimentos del Norte SRL",
                        pr007,
                        25,
                        25,
                        5.29,
                        "CONTADO",
                        fechaRecepcionPan,
                        "COMPLETADO",
                        "Recepción total inicial - Lote AL-0001",
                        "Christopher Pérez"
                ));

                Lote lote2 = new Lote(
                        null,
                        "AL-0001",
                        pr007,
                        fechaRecepcionPan,
                        LocalDate.of(2026, 12, 15),
                        25,
                        25,
                        5.29,
                        "ACTIVO"
                );
                lote2.setObservacion("Recepción total de pedido #" + pedido2.getId() + " - Alimentos del Norte SRL");
                Lote lote2Guardado = loteRepositorio.save(lote2);

                kardexRepositorio.save(new MovimientoKardex(
                        null,
                        fechaRecepcionPan.atTime(9, 30),
                        "ENTRADA",
                        pr007,
                        lote2Guardado,
                        25,
                        25,
                        25 * 5.29,
                        "Christopher Pérez",
                        "Recepción total de pedido #" + pedido2.getId() + " - Lote AL-0001"
                ));
            });
        }
    }
}
