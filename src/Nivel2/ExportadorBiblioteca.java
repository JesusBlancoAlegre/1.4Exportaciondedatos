package Nivel2;

// ExportadorBiblioteca.java
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class ExportadorBiblioteca {

    // --- Helpers: escape para CSV, XML y JSON ---

    private static String escaparCSV(String texto) {
        if (texto == null) return "";
        // Si contiene ; o " o salto de línea, lo encerramos en comillas y duplicamos las comillas internas
        if (texto.contains(";") || texto.contains("\"") || texto.contains("\n") || texto.contains("\r")) {
            return "\"" + texto.replace("\"", "\"\"") + "\"";
        }
        return texto;
    }

    private static String escaparXML(String texto) {
        if (texto == null) return "";
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private static String escaparJSON(String texto) {
        if (texto == null) return "";
        return texto.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // --- Exportar a CSV ---
    public static void exportarCSV(ArrayList<Libro> lista, String archivo) {
        // Agrupamos por categoría usando LinkedHashMap para preservar orden
        Map<String, ArrayList<Libro>> categorias = new LinkedHashMap<>();
        for (Libro l : lista) {
            categorias.computeIfAbsent(l.getCategoria(), k -> new ArrayList<>()).add(l);
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo))) {
            writer.write("# BIBLIOTECA MUNICIPAL - CATÁLOGO DE LIBROS");
            writer.newLine();
            writer.newLine();

            for (Map.Entry<String, ArrayList<Libro>> entrada : categorias.entrySet()) {
                String cat = entrada.getKey();
                ArrayList<Libro> libros = entrada.getValue();

                writer.write("# CATEGORÍA: " + cat);
                writer.newLine();
                writer.write("ISBN;Título;Autor;Año;Páginas;Disponible;Préstamos");
                writer.newLine();

                int totalPrestamos = 0;
                for (Libro l : libros) {
                    String linea =  escaparCSV(l.getIsbn()) + ";" +
                            escaparCSV(l.getTitulo()) + ";" +
                            escaparCSV(l.getAutor()) + ";" +
                            l.getAnioPublicacion() + ";" +
                            l.getNumPaginas() + ";" +
                            l.isDisponible() + ";" +
                            l.getPrestamos();
                    writer.write(linea);
                    writer.newLine();
                    totalPrestamos += l.getPrestamos();
                }

                writer.write("# Subtotal " + cat + ": " + libros.size() + " libros, " + totalPrestamos + " préstamos");
                writer.newLine();
                writer.newLine();
            }

            System.out.println(" CSV de biblioteca creado: " + archivo);
        } catch (IOException e) {
            System.out.println("Error al escribir CSV: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // --- Exportar a XML ---
    public static void exportarXML(ArrayList<Libro> lista, String archivo) {
        Map<String, ArrayList<Libro>> categorias = new LinkedHashMap<>();
        for (Libro l : lista) {
            categorias.computeIfAbsent(l.getCategoria(), k -> new ArrayList<>()).add(l);
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo))) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<biblioteca>\n");
            writer.write("  <informacion>\n");
            writer.write("    <nombre>Biblioteca Municipal</nombre>\n");
            writer.write("    <fecha>" + LocalDate.now() + "</fecha>\n");
            writer.write("    <totalLibros>" + lista.size() + "</totalLibros>\n");
            writer.write("  </informacion>\n");
            writer.write("  <categorias>\n");

            for (Map.Entry<String, ArrayList<Libro>> entrada : categorias.entrySet()) {
                String cat = entrada.getKey();
                ArrayList<Libro> libros = entrada.getValue();
                writer.write("    <categoria nombre=\"" + escaparXML(cat) + "\" totalLibros=\"" + libros.size() + "\">\n");

                int totalPrestamos = 0;
                for (Libro l : libros) {
                    writer.write("      <libro isbn=\"" + escaparXML(l.getIsbn()) + "\" disponible=\"" + l.isDisponible() + "\">\n");
                    writer.write("        <titulo>" + escaparXML(l.getTitulo()) + "</titulo>\n");
                    writer.write("        <autor>" + escaparXML(l.getAutor()) + "</autor>\n");
                    writer.write("        <anio>" + l.getAnioPublicacion() + "</anio>\n");
                    writer.write("        <paginas>" + l.getNumPaginas() + "</paginas>\n");
                    writer.write("        <prestamos>" + l.getPrestamos() + "</prestamos>\n");
                    writer.write("      </libro>\n");
                    totalPrestamos += l.getPrestamos();
                }

                double promedio = libros.size() > 0 ? (double) totalPrestamos / libros.size() : 0;
                writer.write("      <estadisticas>\n");
                writer.write("        <totalPrestamos>" + totalPrestamos + "</totalPrestamos>\n");
                writer.write("        <prestamosMedio>" + String.format("%.2f", promedio) + "</prestamosMedio>\n");
                writer.write("      </estadisticas>\n");
                writer.write("    </categoria>\n");
            }

            writer.write("  </categorias>\n");
            writer.write("  <resumenGlobal>\n");
            writer.write("    <totalCategorias>" + categorias.size() + "</totalCategorias>\n");
            writer.write("    <totalLibros>" + lista.size() + "</totalLibros>\n");
            writer.write("  </resumenGlobal>\n");
            writer.write("</biblioteca>");
            System.out.println(" XML de biblioteca creado: " + archivo);
        } catch (IOException e) {
            System.out.println("Error al escribir XML: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // --- Exportar a JSON ---
    public static void exportarJSON(ArrayList<Libro> lista, String archivo) {
        Map<String, ArrayList<Libro>> categorias = new LinkedHashMap<>();
        for (Libro l : lista) {
            categorias.computeIfAbsent(l.getCategoria(), k -> new ArrayList<>()).add(l);
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo))) {
            writer.write("{\n  \"biblioteca\": {\n");
            writer.write("    \"informacion\": {\n");
            writer.write("      \"nombre\": \"Biblioteca Municipal\",\n");
            writer.write("      \"fecha\": \"" + LocalDate.now() + "\",\n");
            writer.write("      \"totalLibros\": " + lista.size() + "\n");
            writer.write("    },\n");
            writer.write("    \"categorias\": {\n");

            int catIndex = 0;
            int totalCategorias = categorias.size();
            for (Map.Entry<String, ArrayList<Libro>> entrada : categorias.entrySet()) {
                String cat = entrada.getKey();
                ArrayList<Libro> libros = entrada.getValue();

                writer.write("      \"" + escaparJSON(cat) + "\": {\n");
                writer.write("        \"totalLibros\": " + libros.size() + ",\n");
                writer.write("        \"libros\": [\n");

                int totalPrestamos = 0;
                for (int i = 0; i < libros.size(); i++) {
                    Libro l = libros.get(i);
                    writer.write("          {\n");
                    writer.write("            \"isbn\": \"" + escaparJSON(l.getIsbn()) + "\",\n");
                    writer.write("            \"titulo\": \"" + escaparJSON(l.getTitulo()) + "\",\n");
                    writer.write("            \"autor\": \"" + escaparJSON(l.getAutor()) + "\",\n");
                    writer.write("            \"anio\": " + l.getAnioPublicacion() + ",\n");
                    writer.write("            \"paginas\": " + l.getNumPaginas() + ",\n");
                    writer.write("            \"disponible\": " + l.isDisponible() + ",\n");
                    writer.write("            \"prestamos\": " + l.getPrestamos() + "\n");
                    writer.write("          }" + (i < libros.size() - 1 ? "," : ""));
                    writer.newLine();
                    totalPrestamos += l.getPrestamos();
                }

                double promedio = libros.size() > 0 ? (double) totalPrestamos / libros.size() : 0;
                writer.write("        ],\n");
                writer.write("        \"estadisticas\": {\n");
                writer.write("          \"totalPrestamos\": " + totalPrestamos + ",\n");
                writer.write("          \"prestamosMedio\": " + String.format("%.2f", promedio) + "\n");
                writer.write("        }\n");
                writer.write("      }" + (++catIndex < totalCategorias ? "," : ""));
                writer.newLine();
            }

            writer.write("    }\n");
            writer.write("  }\n");
            writer.write("}");
            System.out.println(" JSON de biblioteca creado: " + archivo);
        } catch (IOException e) {
            System.out.println("Error al escribir JSON: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
