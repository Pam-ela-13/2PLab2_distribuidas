package ec.edu.espe.bookstore_reactive.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("LIBROS")
public record Libro(
    @Id 
    @Column("ID") 
    Long id,
    
    @Column("TITULO") 
    String titulo,
    
    @Column("AUTOR") 
    String autor,
    
    @Column("PRECIO") 
    Double precio,
    
    @Column("CATEGORIA") 
    String categoria
) {
    // Constructor para crear libros sin ID (para inserts)
    public Libro(String titulo, String autor, Double precio, String categoria) {
        this(null, titulo, autor, precio, categoria);
    }
}
