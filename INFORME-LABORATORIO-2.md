# Laboratorio 2 - Programacion Reactiva

## Proyecto reactivo: bookstore-reactive

El microservicio reactivo usa Spring WebFlux, Project Reactor y R2DBC con H2. Todos los endpoints devuelven `Mono` o `Flux` y las consultas se ejecutan mediante `ReactiveCrudRepository`.

Endpoints:

| Metodo | Ruta | Retorno |
| --- | --- | --- |
| GET | `/api/libros` | `Flux<Libro>` |
| GET | `/api/libros/{id}` | `Mono<ResponseEntity<Libro>>` |
| GET | `/api/libros/categoria/{categoria}` | `Flux<Libro>` |
| GET | `/api/libros/promedio` | `Mono<Double>` |
| POST | `/api/libros` | `Mono<ResponseEntity<Libro>>` |
| PUT | `/api/libros/{id}/precio` | `Mono<ResponseEntity<Libro>>` |
| DELETE | `/api/libros/{id}` | `Mono<ResponseEntity<Void>>` |
| GET | `/api/libros/stream` | `Flux<Libro>` con SSE |

Operadores usados:

| Metodo | Operadores |
| --- | --- |
| `listarTodos()` | `findAll()` |
| `buscarPorId()` | `findById`, `switchIfEmpty` |
| `buscarPorCategoria()` | `findByCategoria`, `filter` |
| `calcularPromedioPrecios()` | `findAll`, `map`, `reduce`, `onErrorReturn` |
| `guardar()` | `save`, `doOnNext`, `doOnError`, `onErrorResume` |
| `actualizarPrecio()` | `findById`, `switchIfEmpty`, `flatMap`, `save`, `doOnError`, `onErrorResume` |
| `eliminar()` | `deleteById`, `doOnSuccess`, `onErrorResume` |
| `streamLibros()` | `merge`, `interval`, `map` |

## Server-Sent Events

Ejecutar el proyecto reactivo:

```bash
./mvnw spring-boot:run
```

Abrir en navegador:

```text
http://localhost:8080/api/libros/stream
```

Enviar un libro desde Postman o curl:

```bash
curl -X POST http://localhost:8080/api/libros \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Reactive Spring","autor":"Josh Long","precio":40.0,"categoria":"PROGRAMACION"}'
```

El libro guardado se publica inmediatamente en el stream por medio de `Sinks.Many<Libro>`. Ademas, el endpoint emite libros demo cada 2 segundos con `Flux.interval`.

## Proyecto bloqueante: bookstore-blocking

El proyecto `bookstore-blocking` implementa los mismos endpoints con Spring MVC, Spring Data JPA y H2. Se ejecuta en el puerto `8081`.

Ejecutar:

```bash
cd bookstore-blocking
../mvnw spring-boot:run
```

## Comparacion de rendimiento

Con ambos servicios levantados:

```bash
ab -n 1000 -c 50 http://localhost:8080/api/libros
ab -n 1000 -c 50 http://localhost:8081/api/libros
```

Registrar en el informe:

| Proyecto | Requests/sec | Tiempo promedio | P95 | Uso de hilos |
| --- | ---: | ---: | ---: | --- |
| Reactivo WebFlux/R2DBC | Pendiente de ejecutar | Pendiente de ejecutar | Pendiente de ejecutar | Revisar logs/VisualVM/JConsole |
| Bloqueante MVC/JPA | Pendiente de ejecutar | Pendiente de ejecutar | Pendiente de ejecutar | Revisar logs/VisualVM/JConsole |

Conclusion esperada: bajo alta concurrencia, el servicio reactivo deberia sostener mejor el uso de hilos porque no asigna un hilo bloqueado por cada operacion de base de datos. La diferencia real depende del hardware, JVM, carga y latencia de la base de datos.
