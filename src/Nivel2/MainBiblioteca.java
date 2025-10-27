package Nivel2;

// MainBiblioteca.java
import java.util.ArrayList;

public class MainBiblioteca {
    public static void main(String[] args) {
        ArrayList<Libro> lista = new ArrayList<>();

        // Ejemplos de libros
        lista.add(new Libro("978-84-123", "El Quijote", "Miguel de Cervantes", "Ficción", 1605, 863, true, 150));
        lista.add(new Libro("978-84-456", "Cien años de soledad", "Gabriel García Márquez", "Ficción", 1967, 471, false, 98));
        lista.add(new Libro("978-84-789", "Breve historia del tiempo", "Stephen Hawking", "Ciencia", 1988, 256, true, 72));
        lista.add(new Libro("978-84-999", "El origen de las especies", "Charles Darwin", "Ciencia", 1859, 502, false, 63));
        lista.add(new Libro("978-84-321", "El arte de la guerra", "Sun Tzu", "Historia", -500, 200, true, 81));
        lista.add(new Libro("978-84-222", "La odisea", "Homero", "Ficción", -800, 500, true, 40));
        lista.add(new Libro("978-84-333", "Cosmos", "Carl Sagan", "Ciencia", 1980, 384, true, 120));

        // Llamar a los exportadores
        ExportadorBiblioteca.exportarCSV(lista, "biblioteca.csv");
        ExportadorBiblioteca.exportarXML(lista, "biblioteca.xml");
        ExportadorBiblioteca.exportarJSON(lista, "biblioteca.json");
    }
}
