package ec.edu.espe.bookstore_reactive.service;

import ec.edu.espe.bookstore_reactive.exception.LibroNoEncontradoException;
import ec.edu.espe.bookstore_reactive.model.Libro;
import ec.edu.espe.bookstore_reactive.repository.LibroRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

@Slf4j
@Service
@RequiredArgsConstructor
public class LibroService {

    private final LibroRepository libroRepository;

    private final Sinks.Many<Libro> sink = Sinks.many()
            .multicast()
            .onBackpressureBuffer();

    public Flux<Libro> getStreamFlux() {
        return sink.asFlux();
    }

    public Flux<Libro> listarTodos() {
        return libroRepository.findAll();
    }

    public Mono<Libro> buscarPorId(Long id) {
        return libroRepository.findById(id)
                .switchIfEmpty(Mono.error(new LibroNoEncontradoException("Libro no encontrado con ID: " + id)));
    }

    public Flux<Libro> buscarPorCategoria(String categoria) {
        return libroRepository.findByCategoria(categoria)
                .filter(libro -> libro.precio() != null && libro.precio() > 0);
    }

    public Mono<Double> calcularPromedioPrecios() {
        return libroRepository.findAll()
                .map(Libro::precio)
                .reduce(new Promedio(0.0, 0L), (promedio, precio) ->
                        new Promedio(promedio.suma() + precio, promedio.cantidad() + 1))
                .map(promedio -> promedio.cantidad() == 0 ? 0.0 : promedio.suma() / promedio.cantidad())
                .onErrorReturn(0.0);
    }

    public Mono<Libro> guardar(Libro libro) {
        return libroRepository.save(libro)
                .doOnNext(libroGuardado -> {
                    log.info("Libro guardado: {}", libroGuardado.titulo());
                    Sinks.EmitResult result = sink.tryEmitNext(libroGuardado);
                    if (result.isFailure()) {
                        log.warn("No se pudo publicar el libro en el stream SSE: {}", result);
                    }
                })
                .doOnError(error -> log.error("Error de base de datos al guardar libro", error))
                .onErrorResume(error -> Mono.empty());
    }

    public Mono<Libro> actualizarPrecio(Long id, Double nuevoPrecio) {
        return libroRepository.findById(id)
                .switchIfEmpty(Mono.error(new LibroNoEncontradoException("Libro no encontrado con ID: " + id)))
                .flatMap(libro -> {
                    Libro libroActualizado = new Libro(
                            libro.id(),
                            libro.titulo(),
                            libro.autor(),
                            nuevoPrecio,
                            libro.categoria()
                    );
                    return libroRepository.save(libroActualizado);
                })
                .doOnError(error -> log.error("Error al actualizar precio", error))
                .onErrorResume(error -> {
                    if (error instanceof LibroNoEncontradoException) {
                        return Mono.error(error);
                    }
                    return Mono.empty();
                });
    }

    public Mono<Void> eliminar(Long id) {
        return libroRepository.deleteById(id)
                .doOnSuccess(v -> log.info("Libro eliminado con ID: {}", id))
                .onErrorResume(error -> {
                    log.error("Error al eliminar", error);
                    return Mono.empty();
                });
    }

    private record Promedio(Double suma, Long cantidad) {
    }
}
