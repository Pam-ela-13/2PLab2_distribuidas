package ec.edu.espe.bookstore_blocking.controller;

import ec.edu.espe.bookstore_blocking.model.Libro;
import ec.edu.espe.bookstore_blocking.service.LibroService;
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

import java.util.List;

@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    @GetMapping
    public List<Libro> listarTodos() {
        return libroService.listarTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Libro> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(libroService.buscarPorId(id));
    }

    @GetMapping("/categoria/{categoria}")
    public List<Libro> buscarPorCategoria(@PathVariable String categoria) {
        return libroService.buscarPorCategoria(categoria);
    }

    @GetMapping("/promedio")
    public Double calcularPromedio() {
        return libroService.calcularPromedioPrecios();
    }

    @PostMapping
    public ResponseEntity<Libro> guardar(@RequestBody Libro libro) {
        return ResponseEntity.status(HttpStatus.CREATED).body(libroService.guardar(libro));
    }

    @PutMapping("/{id}/precio")
    public ResponseEntity<Libro> actualizarPrecio(@PathVariable Long id, @RequestBody Double nuevoPrecio) {
        return ResponseEntity.ok(libroService.actualizarPrecio(id, nuevoPrecio));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        libroService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
