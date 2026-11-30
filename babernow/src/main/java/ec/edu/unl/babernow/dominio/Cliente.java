package ec.edu.unl.babernow.dominio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

public class Cliente extends Usuario {

    private static final Pattern TELEFONO = Pattern.compile("^[0-9]{7,10}$");

    private final String telefono;
    private final List<Cita> citas = new ArrayList<>();

    public Cliente(int id, String nombre, String correo, String clave, String telefono) {
        super(id, nombre, correo, clave, ROL_CLIENTE);
        if (telefono == null || !TELEFONO.matcher(telefono.trim()).matches()) {
            throw new IllegalArgumentException("El teléfono debe tener entre 7 y 10 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    public Cita reservarCita(Negocio negocio, Barbero barbero, Servicio servicio, LocalDateTime fechaHora) {
        if (negocio == null) {
            throw new IllegalArgumentException("Debe seleccionar una barbería válida.");
        }
        if (barbero == null || !negocio.getBarberos().contains(barbero)) {
            throw new IllegalArgumentException("El barbero seleccionado no pertenece a esta barbería.");
        }
        if (servicio == null || !negocio.getServicios().contains(servicio)) {
            throw new IllegalArgumentException("El servicio seleccionado no pertenece a esta barbería.");
        }
        if (!servicio.isActivo()) {
            throw new IllegalArgumentException("El servicio seleccionado ya no está disponible.");
        }
        if (fechaHora == null) {
            throw new IllegalArgumentException("Debe indicar la fecha y hora de la cita.");
        }
        if (!negocio.dentroDeHorario(fechaHora, servicio.getDuracionMinutos())) {
            throw new IllegalArgumentException("La cita debe estar dentro del horario de atención (" + negocio.getHorarioAtencion() + ").");
        }
        if (!barbero.estaDisponible(fechaHora, servicio.getDuracionMinutos())) {
            throw new IllegalArgumentException("El barbero ya tiene una cita en ese horario o no está disponible.");
        }
        Cita cita = new Cita(negocio, this, barbero, servicio, fechaHora);
        citas.add(cita);
        barbero.agregarCita(cita);
        return cita;
    }

    /** Solo cancela citas propias. */
    public boolean cancelarCita(int idCita) {
        for (Cita c : citas) {
            if (c.getIdCita() == idCita && !Cita.ESTADO_CANCELADA.equals(c.getEstado())) {
                c.cancelar();
                return true;
            }
        }
        return false;
    }

    @Override
    public String mostrarDatos() { return "Cliente: " + nombre + " | Tel: " + telefono; }

    @Override
    public List<Cita> citasVisibles() { return consultarCitas(); }

    public List<Cita> consultarCitas() { return Collections.unmodifiableList(citas); }
    public String getTelefono() { return telefono; }
}
