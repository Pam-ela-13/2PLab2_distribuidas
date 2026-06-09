package ec.edu.espe.bookstore_reactive.controller;

import ec.edu.espe.bookstore_reactive.model.Libro;
import ec.edu.espe.bookstore_reactive.service.LibroService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
public class LibroController {

    private final LibroService libroService;

    @GetMapping
    public Flux<Libro> listarTodos() {
        return libroService.listarTodos();
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<Libro>> buscarPorId(@PathVariable Long id) {
        return libroService.buscarPorId(id)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/categoria/{categoria}")
    public Flux<Libro> buscarPorCategoria(@PathVariable String categoria) {
        return libroService.buscarPorCategoria(categoria);
    }

    @GetMapping("/promedio")
    public Mono<Double> calcularPromedio() {
        return libroService.calcularPromedioPrecios();
    }

    @PostMapping
    public Mono<ResponseEntity<Libro>> guardar(@RequestBody Libro libro) {
        return libroService.guardar(libro)
                .map(libroGuardado -> ResponseEntity.status(HttpStatus.CREATED).body(libroGuardado))
                .switchIfEmpty(Mono.just(ResponseEntity.internalServerError().build()));
    }

    @PutMapping("/{id}/precio")
    public Mono<ResponseEntity<Libro>> actualizarPrecio(
            @PathVariable Long id,
            @RequestBody Double nuevoPrecio) {
        return libroService.actualizarPrecio(id, nuevoPrecio)
                .map(ResponseEntity::ok)
                .switchIfEmpty(Mono.just(ResponseEntity.internalServerError().build()));
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> eliminar(@PathVariable Long id) {
        return libroService.eliminar(id)
                .thenReturn(ResponseEntity.noContent().build());
    }
}
