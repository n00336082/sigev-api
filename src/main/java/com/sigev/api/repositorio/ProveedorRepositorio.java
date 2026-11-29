package com.sigev.api.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sigev.api.modelos.Proveedor;

public interface ProveedorRepositorio extends JpaRepository<Proveedor, Long> {

    List<Proveedor> findAllByOrderByRazonSocialAsc();

    List<Proveedor> findByActivoTrueOrderByRazonSocialAsc();

    boolean existsByRuc(String ruc);
}
