package com.examen.ordenesservice.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.List;

@Document(collection = "ordenes")
public class Orden {

    @Id
    private String id;

    // ── Usuario ────────────────────────────────────────
    private Long userId;
    private String username;
    private String email;
    private String phone;

    // ── Productos (uno o muchos) ───────────────────────
    private List<LineaProducto> productos;

    private String status;

    public Orden() {}

    // ── Inner class ────────────────────────────────────
    public static class LineaProducto {
        private String productoId;
        private Integer cantidad;

        public LineaProducto() {}
        public LineaProducto(String productoId, Integer cantidad) {
            this.productoId = productoId;
            this.cantidad = cantidad;
        }

        public String getProductoId() { return productoId; }
        public void setProductoId(String productoId) { this.productoId = productoId; }
        public Integer getCantidad() { return cantidad; }
        public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    }

    // ── Getters & Setters ──────────────────────────────

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public List<LineaProducto> getProductos() { return productos; }
    public void setProductos(List<LineaProducto> productos) { this.productos = productos; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
