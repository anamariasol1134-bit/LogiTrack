package com.s2.LogiTrack.controller;

import com.s2.LogiTrack.model.BodegaTravel;
import com.s2.LogiTrack.model.ProductoTravel;
import com.s2.LogiTrack.repository.BodegaTravelRepository;
import com.s2.LogiTrack.repository.ProductoTravelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TravelNowController {

    private final BodegaTravelRepository bodegaRepository;
    private final ProductoTravelRepository productoRepository;

    // 1. GET /api/bodegas
    @GetMapping("/bodegas")
    public ResponseEntity<List<BodegaTravel>> listarBodegas() {
        return ResponseEntity.ok(bodegaRepository.findAll());
    }

    // 2. POST /api/bodegas
    @PostMapping("/bodegas")
    public ResponseEntity<BodegaTravel> crearBodega(@RequestBody BodegaTravel bodega) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bodegaRepository.save(bodega));
    }

    // 3. GET /api/productos
    @GetMapping("/productos")
    public ResponseEntity<List<ProductoTravel>> listarProductos() {
        return ResponseEntity.ok(productoRepository.findAll());
    }

    // 4. POST /api/productos
    @PostMapping("/productos")
    public ResponseEntity<?> crearProducto(@RequestBody Map<String, Object> request) {
        String nombre = (String) request.get("nombre");
        Integer acciones = (Integer) request.get("acciones");
        Long bodegaId = Long.valueOf(request.get("bodegaId").toString());

        Optional<BodegaTravel> bodegaOpt = bodegaRepository.findById(bodegaId);
        if (bodegaOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("La bodega especificada no existe.");
        }

        ProductoTravel producto = new ProductoTravel();
        producto.setNombre(nombre);
        producto.setAcciones(acciones);
        producto.setBodega(bodegaOpt.get());

        return ResponseEntity.status(HttpStatus.CREATED).body(productoRepository.save(producto));
    }
}