package com.sigev.api.servicios;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.sigev.api.modelos.Proveedor;
import com.sigev.api.repositorio.ProveedorRepositorio;

@Service
public class ProveedorServicio {

    private final ProveedorRepositorio proveedorRepositorio;

    public ProveedorServicio(ProveedorRepositorio proveedorRepositorio) {
        this.proveedorRepositorio = proveedorRepositorio;
    }

    public List<Proveedor> listar(Boolean soloActivos) {
        if (Boolean.TRUE.equals(soloActivos)) {
            return proveedorRepositorio.findByActivoTrueOrderByRazonSocialAsc();
        }
        return proveedorRepositorio.findAllByOrderByRazonSocialAsc();
    }

    public Proveedor crear(Proveedor proveedor) {
        String rucLimpio = proveedor.getRuc().trim();
        if (proveedorRepositorio.existsByRuc(rucLimpio)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un proveedor con el RUC " + rucLimpio);
        }
        proveedor.setId(null);
        proveedor.setRuc(rucLimpio);
        proveedor.setRazonSocial(proveedor.getRazonSocial().trim());
        proveedor.setActivo(true);
        return proveedorRepositorio.save(proveedor);
    }

    public Proveedor actualizar(Long id, Proveedor datos) {
        Proveedor actual = proveedorRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Proveedor no encontrado"));

        String rucLimpio = datos.getRuc().trim();
        if (!actual.getRuc().equals(rucLimpio) && proveedorRepositorio.existsByRuc(rucLimpio)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un proveedor con el RUC " + rucLimpio);
        }

        actual.setRuc(rucLimpio);
        actual.setRazonSocial(datos.getRazonSocial().trim());
        actual.setActivo(esProveedorProtegido(actual) || datos.isActivo());
        return proveedorRepositorio.save(actual);
    }

    public Proveedor cambiarEstado(Long id, boolean activo) {
        Proveedor actual = proveedorRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Proveedor no encontrado"));
        if (!activo) {
            if (esProveedorProtegido(actual)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El proveedor principal Distribuidora Central SAC no puede desactivarse");
            }
            if (actual.isActivo() && proveedorRepositorio.findByActivoTrueOrderByRazonSocialAsc().size() <= 1) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Debe permanecer al menos un proveedor activo en el sistema");
            }
        }
        actual.setActivo(activo);
        return proveedorRepositorio.save(actual);
    }

    public void eliminar(Long id) {
        Proveedor actual = proveedorRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Proveedor no encontrado"));
        if (esProveedorProtegido(actual)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El proveedor principal Distribuidora Central SAC no puede eliminarse");
        }
        if (proveedorRepositorio.count() <= 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar el último proveedor registrado");
        }
        proveedorRepositorio.delete(actual);
    }

    private boolean esProveedorProtegido(Proveedor proveedor) {
        return "20512345678".equals(proveedor.getRuc())
                || "Distribuidora Central SAC".equalsIgnoreCase(proveedor.getRazonSocial());
    }
}
