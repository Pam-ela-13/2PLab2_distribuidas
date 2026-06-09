package ec.edu.espe.bookstore_blocking.service;

import ec.edu.espe.bookstore_blocking.exception.LibroNoEncontradoException;
import ec.edu.espe.bookstore_blocking.model.Libro;
import ec.edu.espe.bookstore_blocking.repository.LibroRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public List<Libro> listarTodos() {
        return libroRepository.findAll();
    }

    public Libro buscarPorId(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new LibroNoEncontradoException("Libro no encontrado con ID: " + id));
    }

    public List<Libro> buscarPorCategoria(String categoria) {
        return libroRepository.findByCategoria(categoria).stream()
                .filter(libro -> libro.getPrecio() != null && libro.getPrecio() > 0)
                .toList();
    }

    public Double calcularPromedioPrecios() {
        return libroRepository.findAll().stream()
                .mapToDouble(Libro::getPrecio)
                .average()
                .orElse(0.0);
    }

    public Libro guardar(Libro libro) {
        return libroRepository.save(libro);
    }

    public Libro actualizarPrecio(Long id, Double nuevoPrecio) {
        Libro libro = buscarPorId(id);
        libro.setPrecio(nuevoPrecio);
        return libroRepository.save(libro);
    }

    public void eliminar(Long id) {
        libroRepository.deleteById(id);
    }
}
