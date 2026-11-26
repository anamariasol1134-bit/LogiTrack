package com.s2.LogiTrack.controller;

import com.s2.LogiTrack.dto.request.LoginRequest;
import com.s2.LogiTrack.dto.request.RegisterRequest;
import com.s2.LogiTrack.dto.response.AuthResponse;
import com.s2.LogiTrack.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Endpoints públicos para iniciar sesión y registrarse")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Valida las credenciales y devuelve un Token JWT válido por 30 minutos.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login exitoso, devuelve el token"),
            @ApiResponse(responseCode = "400", description = "Credenciales inválidas o cuenta inactiva"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar nuevo usuario", description = "Crea una solicitud de cuenta en estado PENDIENTE.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Registro exitoso, pendiente de aprobación"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o username duplicado")
    })
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.ok("Registro exitoso. Espere la aprobación de un administrador.");
    }
}