package ec.edu.unl.babernow.negocio;

import ec.edu.unl.babernow.dominio.Administrador;
import ec.edu.unl.babernow.dominio.Barbero;
import ec.edu.unl.babernow.dominio.Cita;
import ec.edu.unl.babernow.dominio.Cliente;
import ec.edu.unl.babernow.dominio.Negocio;
import ec.edu.unl.babernow.dominio.Servicio;
import ec.edu.unl.babernow.dominio.Usuario;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Reglas del sistema. La consola usa un solo hilo sobre este objeto. */
public class GestorBaberNow {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Negocio> negocios = new ArrayList<>();
    private final Map<String, Usuario> sesiones = new HashMap<>();

    // ---------- datos de ejemplo ----------
    public void cargarDatosIniciales() {
        Negocio n1 = new Negocio(1, "Barbería Loja Style", "Av. Universitaria y Miguel Riofrío", "0723456789",
                LocalTime.of(9, 0), LocalTime.of(20, 0));
        Administrador a1 = new Administrador(nuevoId(), "Luis Armijos", "luis@babernow.com", "Admin#2026", "Propietario", n1);
        usuarios.add(a1);
        a1.agregarServicio("Corte clásico", 5.0, 30);
        a1.agregarServicio("Arreglo de barba", 3.5, 20);
        a1.agregarServicio("Corte y barba", 8.0, 45);
        registrarPersonal(a1, new Barbero(nuevoId(), "Marco Torres", "marco@babernow.com", "Marco#2026", "Fade"));
        registrarPersonal(a1, new Barbero(nuevoId(), "Andrés León", "andres@babernow.com", "Andres#2026", "Barba"));
        negocios.add(n1);

        Negocio n2 = new Negocio(2, "Barbería El Corte Lojano", "Calle Bolívar y Sucre", "0724567890",
                LocalTime.of(10, 0), LocalTime.of(19, 0));
        Administrador a2 = new Administrador(nuevoId(), "Rosa Maldonado", "rosa@babernow.com", "Rosa#2026", "Gerente", n2);
        usuarios.add(a2);
        a2.agregarServicio("Corte moderno", 6.0, 30);
        a2.agregarServicio("Perfilado de cejas", 2.0, 15);
        registrarPersonal(a2, new Barbero(nuevoId(), "Diego Cueva", "diego@babernow.com", "Diego#2026", "Degradado"));
        negocios.add(n2);
    }

    // ---------- cuentas y sesiones ----------
    public Cliente registrarCliente(String nombre, String correo, String clave, String telefono) {
        Cliente nuevo = new Cliente(nuevoId(), nombre, correo, clave, telefono); // el id es aleatorio
        validarCorreoLibre(nuevo.getCorreo());
        usuarios.add(nuevo);
        return nuevo;
    }

    /** Devuelve un token de sesión. El mensaje de error no dice si falló el correo o la contraseña. */
    public String iniciarSesion(String correo, String clave) {
        for (Usuario u : usuarios) {
            if (u.getCorreo().equalsIgnoreCase(correo == null ? "" : correo.trim()) && u.verificarClave(clave)) {
                byte[] bytes = new byte[32];
                RANDOM.nextBytes(bytes);
                String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
                sesiones.put(token, u);
                return token;
            }
        }
        throw new IllegalArgumentException("Correo o contraseña incorrectos.");
    }

    public Usuario usuarioDeSesion(String token) {
        return token == null ? null : sesiones.get(token);
    }

    public void cerrarSesion(String token) {
        if (token != null) {
            sesiones.remove(token);
        }
    }

    // ---------- administrador ----------
    public Barbero crearBarbero(Administrador admin, String nombre, String especialidad, String correo, String clave) {
        if (admin == null) {
            throw new IllegalArgumentException("El administrador no puede ser nulo.");
        }
        Barbero nuevo = new Barbero(nuevoId(), nombre, correo, clave, especialidad);
        registrarPersonal(admin, nuevo);
        return nuevo;
    }

    private void registrarPersonal(Administrador admin, Barbero barbero) {
        validarCorreoLibre(barbero.getCorreo());
        admin.agregarBarbero(barbero);
        usuarios.add(barbero);
    }

    // ---------- cliente ----------
    public List<Barbero> barberosDisponibles(int idNegocio, int idServicio, LocalDateTime fecha) {
        Negocio n = buscarNegocio(idNegocio);
        return n.barberosDisponibles(fecha, buscarServicio(n, idServicio).getDuracionMinutos());
    }

    public Cita reservarCita(Cliente cliente, int idNegocio, int idBarbero, int idServicio, LocalDateTime fecha) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe iniciar sesión como cliente.");
        }
        Negocio n = buscarNegocio(idNegocio);
        Barbero barbero = null;
        for (Barbero b : n.getBarberos()) {
            if (b.getId() == idBarbero) {
                barbero = b;
                break;
            }
        }
        return cliente.reservarCita(n, barbero, buscarServicio(n, idServicio), fecha);
    }

    // ---------- consultas segun el rol ----------
    public List<Cita> citasVisibles(Usuario u) {
        List<Cita> lista = new ArrayList<>(u.citasVisibles());
        lista.sort(Comparator.comparing(Cita::getFechaHora));
        return lista;
    }

    public List<Negocio> getNegocios() { return Collections.unmodifiableList(negocios); }

    public Negocio buscarNegocio(int id) {
        for (Negocio n : negocios) {
            if (n.getIdNegocio() == id) {
                return n;
            }
        }
        throw new IllegalArgumentException("La barbería indicada no existe.");
    }

    private Servicio buscarServicio(Negocio n, int id) {
        for (Servicio s : n.getServicios()) {
            if (s.getIdServicio() == id) {
                return s;
            }
        }
        throw new IllegalArgumentException("El servicio indicado no existe.");
    }

    // ---------- utilidades ----------
    private void validarCorreoLibre(String correo) {
        for (Usuario u : usuarios) {
            if (u.getCorreo().equalsIgnoreCase(correo)) {
                throw new IllegalArgumentException("Ya existe un usuario con ese correo.");
            }
        }
    }

    /** Id aleatorio de 6 cifras que no se repite. */
    private int nuevoId() {
        int id;
        boolean usado;
        do {
            id = 100000 + RANDOM.nextInt(900000);
            usado = false;
            for (Usuario u : usuarios) {
                if (u.getId() == id) {
                    usado = true;
                }
            }
        } while (usado);
        return id;
    }
}
