package com.sigev.api.controlador;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sigev.api.dto.LoginRespuesta;
import com.sigev.api.dto.LoginSolicitud;
import com.sigev.api.servicios.AuthServicio;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthControlador {

    private final AuthServicio authServicio;

    public AuthControlador(AuthServicio authServicio) {
        this.authServicio = authServicio;
    }

    @PostMapping("/login")
    public LoginRespuesta iniciarSesion(@Valid @RequestBody LoginSolicitud solicitud) {
        return authServicio.iniciarSesion(solicitud);
    }
}
