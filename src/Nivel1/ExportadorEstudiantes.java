package Nivel1;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class ExportadorEstudiantes {

    // --- Exportar a CSV ---
    public static void exportarCSV(ArrayList<Estudiante> lista, String archivo) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo))) {
            writer.write("ID;Nombre;Apellidos;Edad;Nota");
            writer.newLine();

            double suma = 0;
            for (Estudiante e : lista) {
                writer.write(e.getId() + ";" + e.getNombre() + ";" + e.getApellidos() + ";" + e.getEdad() + ";" + e.getNota());
                writer.newLine();
                suma += e.getNota();
            }

            double media = suma / lista.size();
            writer.newLine();
            writer.write("# Nota media;" + String.format("%.2f", media));
            System.out.println(" CSV creado: " + archivo);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // --- Exportar a XML ---
    public static void exportarXML(ArrayList<Estudiante> lista, String archivo) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo))) {
            double suma = 0, max = Double.MIN_VALUE, min = Double.MAX_VALUE;
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<clase>\n");
            writer.write("  <metadata>\n");
            writer.write("    <fecha>" + LocalDate.now() + "</fecha>\n");
            writer.write("    <totalEstudiantes>" + lista.size() + "</totalEstudiantes>\n");
            writer.write("  </metadata>\n");
            writer.write("  <estudiantes>\n");

            for (Estudiante e : lista) {
                writer.write("    <estudiante id=\"" + e.getId() + "\">\n");
                writer.write("      <nombre>" + e.getNombre() + "</nombre>\n");
                writer.write("      <apellidos>" + e.getApellidos() + "</apellidos>\n");
                writer.write("      <edad>" + e.getEdad() + "</edad>\n");
                writer.write("      <nota>" + e.getNota() + "</nota>\n");
                writer.write("    </estudiante>\n");
                suma += e.getNota();
                if (e.getNota() > max) max = e.getNota();
                if (e.getNota() < min) min = e.getNota();
            }

            double media = suma / lista.size();
            writer.write("  </estudiantes>\n");
            writer.write("  <resumen>\n");
            writer.write("    <notaMedia>" + String.format("%.2f", media) + "</notaMedia>\n");
            writer.write("    <notaMaxima>" + max + "</notaMaxima>\n");
            writer.write("    <notaMinima>" + min + "</notaMinima>\n");
            writer.write("  </resumen>\n");
            writer.write("</clase>");
            System.out.println(" XML creado: " + archivo);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // --- Exportar a JSON ---
    public static void exportarJSON(ArrayList<Estudiante> lista, String archivo) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo))) {
            double suma = 0, max = Double.MIN_VALUE, min = Double.MAX_VALUE;
            int aprobados = 0, suspensos = 0;

            writer.write("{\n  \"clase\": {\n");
            writer.write("    \"metadata\": {\n");
            writer.write("      \"fecha\": \"" + LocalDate.now() + "\",\n");
            writer.write("      \"totalEstudiantes\": " + lista.size() + "\n");
            writer.write("    },\n");
            writer.write("    \"estudiantes\": [\n");

            for (int i = 0; i < lista.size(); i++) {
                Estudiante e = lista.get(i);
                writer.write("      {\n");
                writer.write("        \"id\": " + e.getId() + ",\n");
                writer.write("        \"nombre\": \"" + e.getNombre() + "\",\n");
                writer.write("        \"apellidos\": \"" + e.getApellidos() + "\",\n");
                writer.write("        \"edad\": " + e.getEdad() + ",\n");
                writer.write("        \"nota\": " + e.getNota() + "\n");
                writer.write("      }" + (i < lista.size() - 1 ? "," : ""));
                writer.newLine();

                suma += e.getNota();
                if (e.getNota() > max) max = e.getNota();
                if (e.getNota() < min) min = e.getNota();
                if (e.getNota() >= 5) aprobados++; else suspensos++;
            }

            double media = suma / lista.size();
            writer.write("    ],\n");
            writer.write("    \"estadisticas\": {\n");
            writer.write("      \"notaMedia\": " + String.format("%.2f", media) + ",\n");
            writer.write("      \"notaMaxima\": " + max + ",\n");
            writer.write("      \"notaMinima\": " + min + ",\n");
            writer.write("      \"aprobados\": " + aprobados + ",\n");
            writer.write("      \"suspensos\": " + suspensos + "\n");
            writer.write("    }\n");
            writer.write("  }\n}");
            System.out.println(" JSON creado: " + archivo);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
