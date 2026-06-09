package ec.edu.espe.bookstore_reactive.repository;

import ec.edu.espe.bookstore_reactive.model.Libro;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface LibroRepository extends ReactiveCrudRepository<Libro, Long> {
    Flux<Libro> findByCategoria(String categoria);
    Flux<Libro> findByPrecioLessThan(Double precio);
}