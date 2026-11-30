package ec.edu.unl.babernow.dominio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** El barbero es un usuario: tiene correo y contraseña propios para poder entrar al sitio. */
public class Barbero extends Usuario {

    private final String especialidad;
    private boolean activo = true;
    private final List<Cita> agenda = new ArrayList<>();

    public Barbero(int id, String nombre, String correo, String clave, String especialidad) {
        super(id, nombre, correo, clave, ROL_BARBERO);
        validarTexto(especialidad, "especialidad");
        this.especialidad = especialidad.trim();
    }

    /** Un barbero solo ve su propia agenda. */
    public List<Cita> consultarAgenda() {
        return Collections.unmodifiableList(agenda);
    }

    public boolean estaDisponible(LocalDateTime inicio, int duracionMinutos) {
        if (duracionMinutos <= 0) {
            throw new IllegalArgumentException("La duración debe ser mayor que cero.");
        }
        if (!activo || inicio == null) {
            return false;
        }
        LocalDateTime fin = inicio.plusMinutes(duracionMinutos);
        for (Cita c : agenda) {
            if (Cita.ESTADO_CANCELADA.equals(c.getEstado())) {
                continue; // las canceladas liberan el horario
            }
            if (inicio.isBefore(c.getFin()) && c.getFechaHora().isBefore(fin)) {
                return false;
            }
        }
        return true;
    }

    void agregarCita(Cita cita) {
        if (cita == null) {
        throw new IllegalArgumentException("La cita no puede ser nula.");
        }
        if (cita.getBarbero() != this) {
            throw new IllegalArgumentException("La cita pertenece a otro barbero.");
        }
        agenda.add(cita);
    }

    @Override
    public String mostrarDatos() { return "Barbero: " + nombre + " | Especialidad: " + especialidad; }

    @Override
    public List<Cita> citasVisibles() { return consultarAgenda(); }

    public String getEspecialidad() { return especialidad; }
    public boolean isActivo() { return activo; }
}
