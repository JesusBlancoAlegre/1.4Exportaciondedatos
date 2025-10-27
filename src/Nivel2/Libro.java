package Nivel2;

// Libro.java
public class Libro {
    private String isbn;
    private String titulo;
    private String autor;
    private String categoria;
    private int anioPublicacion;
    private int numPaginas;
    private boolean disponible;
    private int prestamos;

    public Libro(String isbn, String titulo, String autor, String categoria,
                 int anioPublicacion, int numPaginas, boolean disponible, int prestamos) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.categoria = categoria;
        this.anioPublicacion = anioPublicacion;
        this.numPaginas = numPaginas;
        this.disponible = disponible;
        this.prestamos = prestamos;
    }

    // Getters
    public String getIsbn() { return isbn; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getCategoria() { return categoria; }
    public int getAnioPublicacion() { return anioPublicacion; }
    public int getNumPaginas() { return numPaginas; }
    public boolean isDisponible() { return disponible; }
    public int getPrestamos() { return prestamos; }
}
