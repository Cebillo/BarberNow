package ec.edu.unl.babernow.dominio;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicInteger;

public class Cita {

    public static final String ESTADO_CONFIRMADA = "CONFIRMADA";
    public static final String ESTADO_CANCELADA = "CANCELADA";
    public static final ZoneId ZONA = ZoneId.of("America/Guayaquil");

    private static final AtomicInteger CONTADOR = new AtomicInteger();

    private final int idCita;
    private final Negocio negocio;
    private final Cliente cliente;
    private final Barbero barbero;
    private final Servicio servicio;
    private final LocalDateTime fechaHora;
    private String estado = ESTADO_CONFIRMADA;

    Cita(Negocio negocio, Cliente cliente, Barbero barbero, Servicio servicio, LocalDateTime fechaHora) {
        if (negocio == null || cliente == null || barbero == null || servicio == null || fechaHora == null) {
            throw new IllegalArgumentException("Los datos de la cita no pueden ser nulos.");
        }
        if (fechaHora.isBefore(LocalDateTime.now(ZONA))) {
            throw new IllegalArgumentException("La fecha y hora de la cita no puede ser en el pasado.");
        }
        this.idCita = CONTADOR.incrementAndGet(); // solo se gasta un id si la cita es valida
        this.negocio = negocio;
        this.cliente = cliente;
        this.barbero = barbero;
        this.servicio = servicio;
        this.fechaHora = fechaHora;
    }

    void cancelar() { estado = ESTADO_CANCELADA; }

    public LocalDateTime getFin() { return fechaHora.plusMinutes(servicio.getDuracionMinutos()); }
    public int getIdCita() { return idCita; }
    public Negocio getNegocio() { return negocio; }
    public Cliente getCliente() { return cliente; }
    public Barbero getBarbero() { return barbero; }
    public Servicio getServicio() { return servicio; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public String getEstado() { return estado; }
}

