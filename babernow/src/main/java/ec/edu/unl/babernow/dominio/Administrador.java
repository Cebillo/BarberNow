package ec.edu.unl.babernow.dominio;


import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


/** El administrador solo puede ver las citas, agrega/quita servicios y agrega barberos de SU negocio. */
public class Administrador extends Usuario {

    private final String cargo;
    private final Negocio negocio;

    public Administrador(int id, String nombre, String correo, String clave, String cargo, Negocio negocio) {
        super(id, nombre, correo, clave, ROL_ADMINISTRADOR);
        validarTexto(cargo, "cargo");
        if (negocio == null) {
            throw new IllegalArgumentException("El administrador debe tener un negocio asignado.");
        }
        this.cargo = cargo.trim();
        this.negocio = negocio;
    }

    public Servicio agregarServicio(String nombre, double precio, int duracion) {
        return negocio.agregarServicio(nombre, precio, duracion);
    }

    public boolean quitarServicio(int idServicio) {
        return negocio.quitarServicio(idServicio);
    }

    public void agregarBarbero(Barbero barbero) {
        negocio.asignarBarbero(barbero);
    }

    public List<Cita> consultarCitas() {
        List<Cita> todas = new ArrayList<>();
        for (Barbero b : negocio.getBarberos()) {
            todas.addAll(b.consultarAgenda());
        }
        todas.sort(Comparator.comparing(Cita::getFechaHora));
        return todas;
    }

    @Override
    public String mostrarDatos() { return "Administrador: " + nombre + " | Cargo: " + cargo + " | " + negocio.getNombre(); }

    @Override
    public List<Cita> citasVisibles() { return consultarCitas(); }

    public String getCargo() { return cargo; }
    public Negocio getNegocio() { return negocio; }
}
