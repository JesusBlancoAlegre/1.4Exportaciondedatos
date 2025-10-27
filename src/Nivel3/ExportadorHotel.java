package Nivel3;

// ExportadorHotel.java
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.io.FileOutputStream;

public class ExportadorHotel {

    private static final DateTimeFormatter DF_FILENAME = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final DateTimeFormatter DF_DISPLAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // --- Helpers de escape ---
    private static String escaparCSV(String texto) {
        if (texto == null) return "";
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

    private static String timestamp() {
        return LocalDate.now().format(DF_FILENAME);
    }

    // ----------------- EXPORTAR CSV (aplanado) -----------------
    public static void exportarCSV(List<Reserva> reservas, String archivoBase) {
        String archivo = archivoBase == null || archivoBase.isEmpty() ? "reservas.csv" : archivoBase;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo))) {

            // Cabecera (columnas aplanadas)
            writer.write("ID;ClienteID;ClienteNombre;ClienteEmail;HabitacionNum;TipoHabitacion;FechaEntrada;FechaSalida;Noches;PrecioTotal;Estado");
            writer.newLine();

            for (Reserva r : reservas) {
                String linea = r.getId() + ";" +
                        r.getCliente().getId() + ";" +
                        escaparCSV(r.getCliente().getNombre()) + ";" +
                        escaparCSV(r.getCliente().getEmail()) + ";" +
                        r.getHabitacion().getNumero() + ";" +
                        escaparCSV(r.getHabitacion().getTipo()) + ";" +
                        escaparCSV(r.fechaEntradaStr()) + ";" +
                        escaparCSV(r.fechaSalidaStr()) + ";" +
                        r.getNoches() + ";" +
                        String.format(Locale.US, "%.2f", r.getPrecioTotal()) + ";" +
                        escaparCSV(r.getEstado());
                writer.write(linea);
                writer.newLine();
            }

            System.out.println(" CSV de reservas creado: " + archivo);
        } catch (IOException e) {
            System.out.println("Error al escribir CSV: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ----------------- EXPORTAR XML (anidado) -----------------
    public static void exportarXML(List<Reserva> reservas, String archivoBase) {
        String archivo = archivoBase == null || archivoBase.isEmpty() ? "reservas.xml" : archivoBase;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo))) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<hotel>\n");
            writer.write("  <informacion>\n");
            writer.write("    <nombre>Hotel Paradise</nombre>\n");
            writer.write("    <fecha>" + LocalDate.now().format(DF_DISPLAY) + "</fecha>\n");
            writer.write("    <totalReservas>" + reservas.size() + "</totalReservas>\n");
            writer.write("  </informacion>\n");

            writer.write("  <reservas totalReservas=\"" + reservas.size() + "\">\n");
            for (Reserva r : reservas) {
                writer.write("    <reserva id=\"" + r.getId() + "\" estado=\"" + escaparXML(r.getEstado()) + "\">\n");

                // Cliente
                writer.write("      <cliente>\n");
                writer.write("        <id>" + r.getCliente().getId() + "</id>\n");
                writer.write("        <nombre>" + escaparXML(r.getCliente().getNombre()) + "</nombre>\n");
                writer.write("        <email>" + escaparXML(r.getCliente().getEmail()) + "</email>\n");
                writer.write("        <telefono>" + escaparXML(r.getCliente().getTelefono()) + "</telefono>\n");
                writer.write("      </cliente>\n");

                // Habitacion
                writer.write("      <habitacion numero=\"" + r.getHabitacion().getNumero() + "\" tipo=\"" + escaparXML(r.getHabitacion().getTipo()) + "\">\n");
                writer.write("        <precioPorNoche>" + String.format(Locale.US, "%.2f", r.getHabitacion().getPrecioPorNoche()) + "</precioPorNoche>\n");
                writer.write("        <disponible>" + r.getHabitacion().isDisponible() + "</disponible>\n");
                writer.write("      </habitacion>\n");

                // Fechas y precio
                writer.write("      <fechas>\n");
                writer.write("        <entrada>" + escaparXML(r.fechaEntradaStr()) + "</entrada>\n");
                writer.write("        <salida>" + escaparXML(r.fechaSalidaStr()) + "</salida>\n");
                writer.write("        <noches>" + r.getNoches() + "</noches>\n");
                writer.write("      </fechas>\n");

                writer.write("      <precio>\n");
                writer.write("        <total>" + String.format(Locale.US, "%.2f", r.getPrecioTotal()) + "</total>\n");
                writer.write("        <porNoche>" + String.format(Locale.US, "%.2f", r.getHabitacion().getPrecioPorNoche()) + "</porNoche>\n");
                writer.write("      </precio>\n");

                writer.write("    </reserva>\n");
            }
            writer.write("  </reservas>\n");

            // Estadísticas básicas
            Map<String, Integer> porEstado = new LinkedHashMap<>();
            Map<String, Double> ingresosPorTipo = new LinkedHashMap<>();
            int totalReservas = reservas.size();
            int nochesTotales = 0;
            double ingresosTotales = 0.0;

            for (Reserva r : reservas) {
                porEstado.put(r.getEstado(), porEstado.getOrDefault(r.getEstado(), 0) + 1);
                String tipo = r.getHabitacion().getTipo();
                ingresosPorTipo.put(tipo, ingresosPorTipo.getOrDefault(tipo, 0.0) + r.getPrecioTotal());
                nochesTotales += r.getNoches();
                ingresosTotales += r.getPrecioTotal();
            }

            writer.write("  <estadisticas>\n");
            writer.write("    <porTipoHabitacion>\n");
            for (Map.Entry<String, Double> e : ingresosPorTipo.entrySet()) {
                writer.write("      <" + e.getKey().replaceAll("\\s+", "") + ">\n");
                writer.write("        <ingresos>" + String.format(Locale.US, "%.2f", e.getValue()) + "</ingresos>\n");
                writer.write("      </" + e.getKey().replaceAll("\\s+", "") + ">\n");
            }
            writer.write("    </porTipoHabitacion>\n");

            writer.write("    <porEstado>\n");
            for (Map.Entry<String, Integer> e : porEstado.entrySet()) {
                writer.write("      <" + e.getKey() + ">" + e.getValue() + "</" + e.getKey() + ">\n");
            }
            writer.write("    </porEstado>\n");

            writer.write("    <resumen>\n");
            writer.write("      <totalReservas>" + totalReservas + "</totalReservas>\n");
            writer.write("      <ingresosTotal>" + String.format(Locale.US, "%.2f", ingresosTotales) + "</ingresosTotal>\n");
            writer.write("      <nochesReservadas>" + nochesTotales + "</nochesReservadas>\n");
            writer.write("    </resumen>\n");
            writer.write("  </estadisticas>\n");

            writer.write("</hotel>\n");

            System.out.println(" XML de reservas creado: " + archivo);
        } catch (IOException e) {
            System.out.println("Error al escribir XML: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ----------------- EXPORTAR JSON (estructura óptima) -----------------
    public static void exportarJSON(List<Reserva> reservas, String archivoBase) {
        String archivo = archivoBase == null || archivoBase.isEmpty() ? "reservas.json" : archivoBase;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo))) {

            // Preparamos colecciones de clientes y habitaciones para evitar duplicación
            Map<Integer, Cliente> clientes = new LinkedHashMap<>();
            Map<Integer, Habitacion> habitaciones = new LinkedHashMap<>();
            for (Reserva r : reservas) {
                clientes.putIfAbsent(r.getCliente().getId(), r.getCliente());
                habitaciones.putIfAbsent(r.getHabitacion().getNumero(), r.getHabitacion());
            }

            writer.write("{\n  \"hotel\": {\n");
            writer.write("    \"informacion\": {\n");
            writer.write("      \"nombre\": \"Hotel Paradise\",\n");
            writer.write("      \"fecha\": \"" + LocalDate.now().format(DF_DISPLAY) + "\"\n");
            writer.write("    },\n");

            // Clientes
            writer.write("    \"clientes\": {\n");
            int ci = 0, cTotal = clientes.size();
            for (Map.Entry<Integer, Cliente> e : clientes.entrySet()) {
                Cliente c = e.getValue();
                writer.write("      \"" + c.getId() + "\": {\n");
                writer.write("        \"nombre\": \"" + escaparJSON(c.getNombre()) + "\",\n");
                writer.write("        \"email\": \"" + escaparJSON(c.getEmail()) + "\",\n");
                writer.write("        \"telefono\": \"" + escaparJSON(c.getTelefono()) + "\"\n");
                writer.write("      }" + (++ci < cTotal ? "," : ""));
                writer.newLine();
            }
            writer.write("    },\n");

            // Habitaciones
            writer.write("    \"habitaciones\": {\n");
            int hi = 0, hTotal = habitaciones.size();
            for (Map.Entry<Integer, Habitacion> e : habitaciones.entrySet()) {
                Habitacion h = e.getValue();
                writer.write("      \"" + h.getNumero() + "\": {\n");
                writer.write("        \"tipo\": \"" + escaparJSON(h.getTipo()) + "\",\n");
                writer.write("        \"precioPorNoche\": " + String.format(Locale.US, "%.2f", h.getPrecioPorNoche()) + ",\n");
                writer.write("        \"disponible\": " + h.isDisponible() + "\n");
                writer.write("      }" + (++hi < hTotal ? "," : ""));
                writer.newLine();
            }
            writer.write("    },\n");

            // Reservas (referenciando clientes y habitaciones por ID)
            writer.write("    \"reservas\": [\n");
            for (int i = 0; i < reservas.size(); i++) {
                Reserva r = reservas.get(i);
                writer.write("      {\n");
                writer.write("        \"id\": " + r.getId() + ",\n");
                writer.write("        \"clienteId\": " + r.getCliente().getId() + ",\n");
                writer.write("        \"habitacionNumero\": " + r.getHabitacion().getNumero() + ",\n");
                writer.write("        \"fechaEntrada\": \"" + r.fechaEntradaStr() + "\",\n");
                writer.write("        \"fechaSalida\": \"" + r.fechaSalidaStr() + "\",\n");
                writer.write("        \"noches\": " + r.getNoches() + ",\n");
                writer.write("        \"precioTotal\": " + String.format(Locale.US, "%.2f", r.getPrecioTotal()) + ",\n");
                writer.write("        \"estado\": \"" + escaparJSON(r.getEstado()) + "\"\n");
                writer.write("      }" + (i < reservas.size() - 1 ? "," : ""));
                writer.newLine();
            }
            writer.write("    ],\n");

            // Estadísticas (similares a XML)
            Map<String, Integer> porEstado = new LinkedHashMap<>();
            Map<String, Double> ingresosPorTipo = new LinkedHashMap<>();
            int nochesTotales = 0;
            double ingresosTotales = 0.0;
            for (Reserva r : reservas) {
                porEstado.put(r.getEstado(), porEstado.getOrDefault(r.getEstado(), 0) + 1);
                ingresosPorTipo.put(r.getHabitacion().getTipo(),
                        ingresosPorTipo.getOrDefault(r.getHabitacion().getTipo(), 0.0) + r.getPrecioTotal());
                nochesTotales += r.getNoches();
                ingresosTotales += r.getPrecioTotal();
            }

            writer.write("    \"estadisticas\": {\n");
            writer.write("      \"porTipoHabitacion\": {\n");
            int tcount = 0, ttotal = ingresosPorTipo.size();
            for (Map.Entry<String, Double> e : ingresosPorTipo.entrySet()) {
                writer.write("        \"" + escaparJSON(e.getKey()) + "\": {\n");
                writer.write("          \"ingresos\": " + String.format(Locale.US, "%.2f", e.getValue()) + "\n");
                writer.write("        }" + (++tcount < ttotal ? "," : ""));
                writer.newLine();
            }
            writer.write("      },\n");

            writer.write("      \"porEstado\": {\n");
            int sc = 0, stotal = porEstado.size();
            for (Map.Entry<String, Integer> e : porEstado.entrySet()) {
                writer.write("        \"" + escaparJSON(e.getKey()) + "\": " + e.getValue() + ( ++sc < stotal ? "," : ""));
                writer.newLine();
            }
            writer.write("      },\n");

            writer.write("      \"resumen\": {\n");
            writer.write("        \"totalReservas\": " + reservas.size() + ",\n");
            writer.write("        \"ingresosTotal\": " + String.format(Locale.US, "%.2f", ingresosTotales) + ",\n");
            writer.write("        \"nochesReservadas\": " + nochesTotales + "\n");
            writer.write("      }\n");
            writer.write("    }\n");

            writer.write("  }\n}");
            System.out.println(" JSON de reservas creado: " + archivo);
        } catch (IOException e) {
            System.out.println("Error al escribir JSON: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ZIP
    public static void comprimirEnZip(List<String> rutasArchivos, String archivoZip) {
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(archivoZip))) {
            for (String ruta : rutasArchivos) {
                ZipEntry entry = new ZipEntry(new java.io.File(ruta).getName());
                zos.putNextEntry(entry);
                java.nio.file.Files.copy(java.nio.file.Paths.get(ruta), zos);
                zos.closeEntry();
            }
            System.out.println(" ZIP creado: " + archivoZip);
        } catch (IOException e) {
            System.out.println("Error creando ZIP: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

