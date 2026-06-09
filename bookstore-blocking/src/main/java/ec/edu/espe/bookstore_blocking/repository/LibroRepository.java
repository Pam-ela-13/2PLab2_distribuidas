package ec.edu.espe.bookstore_blocking.repository;

import ec.edu.espe.bookstore_blocking.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long> {
    List<Libro> findByCategoria(String categoria);

    List<Libro> findByPrecioLessThan(Double precio);
}
