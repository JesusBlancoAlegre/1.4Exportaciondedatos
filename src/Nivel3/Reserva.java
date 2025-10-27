package Nivel3;

// Reserva.java
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;

public class Reserva {
    private int id;
    private Cliente cliente;
    private Habitacion habitacion;
    private LocalDate fechaEntrada;
    private LocalDate fechaSalida;
    private int noches;
    private double precioTotal;
    private String estado; // "Confirmada", "Cancelada", "Completada"

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Constructor calcula noches y precio total
    public Reserva(int id, Cliente cliente, Habitacion habitacion, LocalDate fechaEntrada, LocalDate fechaSalida, String estado) {
        this.id = id;
        this.cliente = cliente;
        this.habitacion = habitacion;
        this.fechaEntrada = fechaEntrada;
        this.fechaSalida = fechaSalida;
        this.noches = (int) ChronoUnit.DAYS.between(fechaEntrada, fechaSalida);
        if (this.noches < 0) this.noches = 0;
        this.precioTotal = this.noches * habitacion.getPrecioPorNoche();
        this.estado = estado;
    }

    public int getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public Habitacion getHabitacion() { return habitacion; }
    public LocalDate getFechaEntrada() { return fechaEntrada; }
    public LocalDate getFechaSalida() { return fechaSalida; }
    public int getNoches() { return noches; }
    public double getPrecioTotal() { return precioTotal; }
    public String getEstado() { return estado; }

    // Formateo fecha útil para exportación
    public String fechaEntradaStr() { return fechaEntrada.format(DF); }
    public String fechaSalidaStr() { return fechaSalida.format(DF); }
}

