package com.s2.LogiTrack.controller;

import com.s2.LogiTrack.dto.request.MunicipioRequest;
import com.s2.LogiTrack.dto.response.MunicipioResponse;
import com.s2.LogiTrack.service.MunicipioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/municipios")
@RequiredArgsConstructor
@Tag(name = "Municipios", description = "Endpoints para municipios")
public class MunicipioController {

    private final MunicipioService municipioService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    @Operation(summary = "Listar municipios")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Consulta exitosa"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    public ResponseEntity<List<MunicipioResponse>> listar() {
        return ResponseEntity.ok(municipioService.listar());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear un municipio")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Municipio creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "403", description = "No autorizado (no es ADMIN)"),
            @ApiResponse(responseCode = "409", description = "El municipio ya existe")
    })
    public ResponseEntity<MunicipioResponse> crear(@Valid @RequestBody MunicipioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(municipioService.crear(request));
    }
}