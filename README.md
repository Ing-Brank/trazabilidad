# Microservicio trazabilidad

Guarda en **MongoDB** cada cambio de estado de los pedidos y calcula los tiempos.
Arquitectura hexagonal. Lo alimenta el microservicio `plazoleta`.

## Requisitos
JDK 21, Maven, MongoDB corriendo en `localhost:27017` (variable `MONGO_URI` para cambiarlo).

## Ejecutar
`mvn spring-boot:run` (puerto 8084).

## Endpoints
| Método | Ruta | Rol |
|---|---|---|
| POST | /api/v1/traces | Autenticado (lo llama plazoleta) |
| GET | /api/v1/traces/orders | CLIENTE: historial de todos sus pedidos |
| GET | /api/v1/traces/orders/{orderId} | CLIENTE: historial de un pedido |
| GET | /api/v1/traces/restaurants/{restaurantId}/durations | PROPIETARIO: tiempos y pedidos más lentos que el promedio |
