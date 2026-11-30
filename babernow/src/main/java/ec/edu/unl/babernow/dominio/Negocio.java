package ec.edu.unl.babernow.dominio;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Negocio {

    private final int idNegocio;
    private final String nombre;
    private final String direccion;
    private final String telefono;
    private final LocalTime apertura;
    private final LocalTime cierre;
    private final List<Servicio> servicios = new ArrayList<>();
    private final List<Barbero> barberos = new ArrayList<>();
    private int siguienteServicio = 1;

    public Negocio(int idNegocio, String nombre, String direccion, String telefono, LocalTime apertura, LocalTime cierre) {
        if (idNegocio <= 0) {
            throw new IllegalArgumentException("El id del negocio debe ser mayor que cero.");
        }
        Usuario.validarTexto(nombre, "nombre");
        Usuario.validarTexto(direccion, "dirección");
        Usuario.validarTexto(telefono, "teléfono");
        if (apertura == null || cierre == null || !apertura.isBefore(cierre)) {
            throw new IllegalArgumentException("El horario de atención no es válido.");
        }
        this.idNegocio = idNegocio;
        this.nombre = nombre;
        this.direccion = direccion;
        this.telefono = telefono;
        this.apertura = apertura;
        this.cierre = cierre;
    }

    Servicio agregarServicio(String nombre, double precio, int duracion) {
        for (Servicio s : servicios) {
            if (s.isActivo() && s.getNombre().equalsIgnoreCase(nombre == null ? "" : nombre.trim())) {
                throw new IllegalArgumentException("Ya existe un servicio activo con ese nombre.");
            }
        }
        Servicio nuevo = new Servicio(siguienteServicio, nombre, precio, duracion);
        siguienteServicio++;
        servicios.add(nuevo);
        return nuevo;
    }

    boolean quitarServicio(int idServicio) {
        for (Servicio s : servicios) {
            if (s.getIdServicio() == idServicio && s.isActivo()) {
                s.desactivar();
                return true;
            }
        }
        return false;
    }

    void asignarBarbero(Barbero barbero) {
        if (barbero == null) {
            throw new IllegalArgumentException("El barbero no puede ser nulo.");
        }
        if (barberos.contains(barbero)) {
            throw new IllegalArgumentException("El barbero ya está asignado a este negocio.");
        }
        barberos.add(barbero);
    }

    /** La cita debe empezar y terminar el mismo día, dentro del horario de atención. */
    public boolean dentroDeHorario(LocalDateTime inicio, int duracionMinutos) {
        if (inicio == null || duracionMinutos <= 0) {
            return false;
        }
        LocalDateTime fin = inicio.plusMinutes(duracionMinutos);
        return fin.toLocalDate().equals(inicio.toLocalDate())
                && !inicio.toLocalTime().isBefore(apertura)
                && !fin.toLocalTime().isAfter(cierre);
    }

    public List<Barbero> barberosDisponibles(LocalDateTime inicio, int duracionMinutos) {
        List<Barbero> libres = new ArrayList<>();
        if (!dentroDeHorario(inicio, duracionMinutos)) {
            return libres;
        }
        for (Barbero b : barberos) {
            if (b.estaDisponible(inicio, duracionMinutos)) {
                libres.add(b);
            }
        }
        return libres;
    }

    public List<Servicio> getServiciosActivos() {
        List<Servicio> activos = new ArrayList<>();
        for (Servicio s : servicios) {
            if (s.isActivo()) {
                activos.add(s);
            }
        }
        return activos;
    }

    public List<Servicio> getServicios() { return Collections.unmodifiableList(servicios); }
    public List<Barbero> getBarberos() { return Collections.unmodifiableList(barberos); }
    public int getIdNegocio() { return idNegocio; }
    public String getNombre() { return nombre; }
    public String getDireccion() { return direccion; }
    public String getTelefono() { return telefono; }
    public String getHorarioAtencion() { return apertura + " - " + cierre; }
}
