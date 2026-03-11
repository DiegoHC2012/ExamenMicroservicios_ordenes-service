# ExamenMicroservicios — ordenes-service

Microservicio de órdenes que se registra en Eureka, persiste en MongoDB y valida la existencia del producto llamando a `productos-service` mediante **Spring Cloud LoadBalancer**.

| Detalle | Valor |
|---|---|
| Java | 21 |
| Spring Boot | 3.3.5 |
| Spring Cloud | 2024.0.0 |
| Puerto | 8082 |
| Base de datos | MongoDB (`ordenesdb`) |
| Eureka | `http://eureka-server:8761/eureka` |
| Llama a | `http://productos-service/productos/{id}` |

---

## Estructura del proyecto

```
src/
└── main/
    ├── java/com/examen/ordenesservice/
    │   ├── OrdenesServiceApplication.java
    │   ├── client/
    │   │   ├── RestClientConfig.java     ← @LoadBalanced RestClient.Builder
    │   │   └── ProductosClient.java      ← llamada a productos-service
    │   ├── controller/OrdenController.java
    │   ├── model/Orden.java
    │   └── repository/OrdenRepository.java
    └── resources/
        └── application.yml
Dockerfile
pom.xml
```

---

## Requisitos previos

- Java 21+, Maven 3.9+
- MongoDB en ejecución
- `productos-service` registrado en Eureka (para validar productos)

---

## Ejecución local

```bash
mvn clean package
mvn spring-boot:run
```

---

## Docker

```bash
docker build -t ordenes-service:latest .

docker run -d \
  --name ordenes-service \
  -p 8082:8082 \
  -e SPRING_DATA_MONGODB_URI=mongodb://localhost:27017/ordenesdb \
  -e EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://localhost:8761/eureka \
  ordenes-service:latest
```

---

## Flujo de prueba completo

### 1. Crear un producto (en productos-service)

```bash
curl -X POST http://localhost:8081/productos \
  -H "Content-Type: application/json" \
  -d '{"nombre": "Laptop", "precio": 999.99}'
```

Guardar el `id` del producto devuelto, por ejemplo: `"64abc123def456"`.

---

### 2. Crear una orden (valida el producto)

**Directo:**
```bash
curl -X POST http://localhost:8082/ordenes \
  -H "Content-Type: application/json" \
  -d '{"productoId": "64abc123def456", "cantidad": 2}'
```

**Vía API Gateway:**
```bash
curl -X POST http://localhost:8080/ordenes \
  -H "Content-Type: application/json" \
  -d '{"productoId": "64abc123def456", "cantidad": 2}'
```

Respuesta esperada (`201 Created`):
```json
{
  "id": "...",
  "productoId": "64abc123def456",
  "cantidad": 2,
  "status": "CREADA"
}
```

Si el producto no existe → `400 Bad Request`:
```json
{ "error": "Producto no encontrado", "productoId": "..." }
```

---

### 3. Listar órdenes

```bash
# Directo
curl http://localhost:8082/ordenes

# Vía Gateway
curl http://localhost:8080/ordenes
```

---

### 4. Obtener orden por ID

```bash
# Directo
curl http://localhost:8082/ordenes/{id}

# Vía Gateway
curl http://localhost:8080/ordenes/{id}
```

---

### 5. Ping

```bash
curl http://localhost:8082/ordenes/ping
curl http://localhost:8080/ordenes/ping
```

---

## Actuator

| Endpoint | URL |
|---|---|
| Health | http://localhost:8082/actuator/health |
| Info | http://localhost:8082/actuator/info |
