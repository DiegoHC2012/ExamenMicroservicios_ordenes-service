package com.examen.ordenesservice.controller;

import com.examen.ordenesservice.client.ProductosClient;
import com.examen.ordenesservice.model.Orden;
import com.examen.ordenesservice.repository.OrdenRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/ordenes")
public class OrdenController {

    private final OrdenRepository ordenRepository;
    private final ProductosClient productosClient;

    public OrdenController(OrdenRepository ordenRepository, ProductosClient productosClient) {
        this.ordenRepository = ordenRepository;
        this.productosClient = productosClient;
    }

    // ── Health / ping ────────────────────────────────────────────────────────

    @GetMapping("/ping")
    public ResponseEntity<Map<String, Object>> ping() {
        return ResponseEntity.ok(Map.of(
                "service", "ordenes-service",
                "ok", true
        ));
    }

    // ── CRUD ─────────────────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Orden request) {
        // Validate at least one product
        if (request.getProductos() == null || request.getProductos().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "La orden debe incluir al menos un producto"));
        }

        // Validate every product exists in productos-service
        for (Orden.LineaProducto linea : request.getProductos()) {
            if (linea.getProductoId() == null || linea.getProductoId().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "productoId no puede estar vacío"));
            }
            Map<String, Object> producto = productosClient.findById(linea.getProductoId());
            if (producto == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "Producto no encontrado", "productoId", linea.getProductoId()));
            }
        }

        // Auto-generate userId if not provided
        if (request.getUserId() == null) {
            request.setUserId(ThreadLocalRandom.current().nextLong(100_000L, 999_999L));
        }

        request.setStatus("CREADA");
        Orden saved = ordenRepository.save(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<Orden>> listar() {
        return ResponseEntity.ok(ordenRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Orden> obtener(@PathVariable String id) {
        Optional<Orden> orden = ordenRepository.findById(id);
        return orden
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuarios/{userId}")
    public ResponseEntity<List<Orden>> porUsuario(@PathVariable Long userId) {
        return ResponseEntity.ok(ordenRepository.findByUserId(userId));
    }
}
