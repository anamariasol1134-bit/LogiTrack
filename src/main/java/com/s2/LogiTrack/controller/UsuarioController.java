package com.s2.LogiTrack.controller;

import com.s2.LogiTrack.dto.response.UsuarioResponse;
import com.s2.LogiTrack.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Gestión de cuentas de usuario y solicitudes")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping("/pendientes")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar cuentas pendientes")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista obtenida exitosamente"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "No autorizado (no es ADMIN)")
    })
    public ResponseEntity<List<UsuarioResponse>> listarPendientes() {
        return ResponseEntity.ok(usuarioService.listarPendientes());
    }

    @PutMapping("/{id}/aprobar")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Aprobar cuenta")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Cuenta aprobada exitosamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "403", description = "No autorizado")
    })
    public ResponseEntity<Void> aprobar(@Parameter(description = "ID del usuario") @PathVariable Long id) {
        String adminUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        usuarioService.aprobarUsuario(id, adminUsername);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/rechazar")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Rechazar cuenta")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Cuenta rechazada exitosamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "403", description = "No autorizado")
    })
    public ResponseEntity<Void> rechazar(
            @Parameter(description = "ID del usuario") @PathVariable Long id,
            @Parameter(description = "Motivo del rechazo") @RequestParam String motivo) {
        String adminUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        usuarioService.rechazarUsuario(id, motivo, adminUsername);
        return ResponseEntity.noContent().build();
    }
}