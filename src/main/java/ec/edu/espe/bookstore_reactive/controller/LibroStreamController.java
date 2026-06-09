package ec.edu.espe.bookstore_reactive.controller;

import ec.edu.espe.bookstore_reactive.model.Libro;
import ec.edu.espe.bookstore_reactive.service.LibroService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;

@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
public class LibroStreamController {

    private final LibroService libroService;

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<Libro>> streamLibros() {
        return Flux.merge(
                libroService.getStreamFlux()
                        .map(libro -> ServerSentEvent.builder(libro)
                                .event("nuevo-libro")
                                .build()),
                generarLibrosDemo()
                        .map(libro -> ServerSentEvent.builder(libro)
                                .event("demo")
                                .build())
        );
    }

    private Flux<Libro> generarLibrosDemo() {
        return Flux.interval(Duration.ofSeconds(2))
                .map(sequence -> new Libro(
                        null,
                        "Demo Stream " + sequence,
                        "Sistema",
                        9.99,
                        "DEMO"
                ));
    }
}
