package Nivel3;

// MainHotel.java
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MainHotel {
    public static void main(String[] args) {
        // Crear clientes
        Cliente c1 = new Cliente(1, "Juan García", "juan@email.com", "666111222");
        Cliente c2 = new Cliente(2, "María López", "maria@email.com", "666333444");
        Cliente c3 = new Cliente(3, "Ana Pérez", "ana@email.com", "666555666");

        // Crear habitaciones
        Habitacion h101 = new Habitacion(101, "Doble", 90.00, false);
        Habitacion h205 = new Habitacion(205, "Suite", 200.00, true);
        Habitacion h301 = new Habitacion(301, "Individual", 60.00, true);

        // Crear reservas
        List<Reserva> reservas = new ArrayList<>();
        reservas.add(new Reserva(1, c1, h101, LocalDate.parse("2025-10-20"), LocalDate.parse("2025-10-23"), "Confirmada"));
        reservas.add(new Reserva(2, c2, h205, LocalDate.parse("2025-10-21"), LocalDate.parse("2025-10-25"), "Confirmada"));
        reservas.add(new Reserva(3, c3, h301, LocalDate.parse("2025-09-01"), LocalDate.parse("2025-09-03"), "Completada"));
        reservas.add(new Reserva(4, c1, h205, LocalDate.parse("2025-11-05"), LocalDate.parse("2025-11-07"), "Cancelada"));

        // Exportar archivos
        ExportadorHotel.exportarCSV(reservas, "reservas.csv");
        ExportadorHotel.exportarXML(reservas, "reservas.xml");
        ExportadorHotel.exportarJSON(reservas, "reservas.json");

        // ZIP
        List<String> rutas = new ArrayList<>();
        rutas.add("reservas.csv");
        rutas.add("reservas.xml");
        rutas.add("reservas.json");
        ExportadorHotel.comprimirEnZip(rutas, "exportaciones_reservas.zip");
    }
}

