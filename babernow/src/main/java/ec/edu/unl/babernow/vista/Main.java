package ec.edu.unl.babernow.vista;

import ec.edu.unl.babernow.dominio.Administrador;
import ec.edu.unl.babernow.dominio.Barbero;
import ec.edu.unl.babernow.dominio.Cita;
import ec.edu.unl.babernow.dominio.Cliente;
import ec.edu.unl.babernow.dominio.Negocio;
import ec.edu.unl.babernow.dominio.Servicio;
import ec.edu.unl.babernow.dominio.Usuario;
import ec.edu.unl.babernow.negocio.GestorBaberNow;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Interfaz de texto de BaberNow: usa las mismas reglas del GestorBaberNow, sin sitio web. */
public class Main {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final GestorBaberNow gestor = new GestorBaberNow();
    private static Scanner entrada;
    // token de la sesion iniciada (null si nadie ha iniciado sesion)
    private static String token = null;

    public static void main(String[] args) {
        // salida y entrada en UTF-8 para que se vean bien las tildes en la consola
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        entrada = new Scanner(System.in, StandardCharsets.UTF_8);
        gestor.cargarDatosIniciales();

        System.out.println("=== BaberNow (consola) ===");
        boolean salir = false;
        while (!salir) {
            try {
                // el menu depende del tipo de usuario que inicio sesion
                Usuario actual = gestor.usuarioDeSesion(token);
                if (actual == null) {
                    salir = menuInvitado();
                } else if (actual instanceof Cliente) {
                    menuCliente((Cliente) actual);
                } else if (actual instanceof Barbero) {
                    menuBarbero((Barbero) actual);
                } else if (actual instanceof Administrador) {
                    menuAdministrador((Administrador) actual);
                }
            } catch (IllegalArgumentException e) {
                // errores de validacion del dominio y de lectura de datos: el programa continua
                System.out.println("Error: " + e.getMessage());
            } catch (NoSuchElementException e) {
                salir = true; // se cerro la entrada de datos
            }
        }
        System.out.println("Hasta luego.");
    }

    // ---------------- menus ----------------

    private static boolean menuInvitado() {
        System.out.println("\n--- Menú principal ---");
        System.out.println("1. Ver barberías");
        System.out.println("2. Registrarme como cliente");
        System.out.println("3. Iniciar sesión");
        System.out.println("0. Salir");
        switch (leerEntero("Elija una opción: ")) {
            case 1:
                verBarberias();
                break;
            case 2:
                registrarCliente();
                break;
            case 3:
                iniciarSesion();
                break;
            case 0:
                return true;
            default:
                System.out.println("Opción no válida.");
        }
        return false;
    }

    private static void menuCliente(Cliente cliente) {
        System.out.println("\n--- Cliente: " + cliente.getNombre() + " ---");
        System.out.println("1. Ver barberías");
        System.out.println("2. Ver barberos disponibles");
        System.out.println("3. Reservar una cita");
        System.out.println("4. Mis citas");
        System.out.println("5. Cancelar una cita");
        System.out.println("9. Ver mis datos");
        System.out.println("0. Cerrar sesión");
        switch (leerEntero("Elija una opción: ")) {
            case 1:
                verBarberias();
                break;
            case 2:
                verBarberosDisponibles();
                break;
            case 3:
                reservarCita(cliente);
                break;
            case 4:
                mostrarCitas(gestor.citasVisibles(cliente), false);
                break;
            case 5:
                cancelarCita(cliente);
                break;
            case 9:
                verMisDatos();
                break;
            case 0:
                cerrarSesion();
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }

    private static void menuBarbero(Barbero barbero) {
        System.out.println("\n--- Barbero: " + barbero.getNombre() + " ---");
        System.out.println("1. Ver mi agenda");
        System.out.println("9. Ver mis datos");
        System.out.println("0. Cerrar sesión");
        switch (leerEntero("Elija una opción: ")) {
            case 1:
                // un barbero solo ve las citas de su propia agenda
                mostrarCitas(gestor.citasVisibles(barbero), true);
                break;
            case 9:
                verMisDatos();
                break;
            case 0:
                cerrarSesion();
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }

    private static void menuAdministrador(Administrador admin) {
        System.out.println("\n--- Administrador: " + admin.getNombre() + " (" + admin.getNegocio().getNombre() + ") ---");
        System.out.println("1. Ver mi barbería");
        System.out.println("2. Ver las citas de mi barbería");
        System.out.println("3. Agregar un servicio");
        System.out.println("4. Quitar un servicio");
        System.out.println("5. Agregar un barbero");
        System.out.println("9. Ver mis datos");
        System.out.println("0. Cerrar sesión");
        switch (leerEntero("Elija una opción: ")) {
            case 1:
                imprimirNegocio(admin.getNegocio());
                break;
            case 2:
                mostrarCitas(gestor.citasVisibles(admin), true);
                break;
            case 3:
                agregarServicio(admin);
                break;
            case 4:
                quitarServicio(admin);
                break;
            case 5:
                agregarBarbero(admin);
                break;
            case 9:
                verMisDatos();
                break;
            case 0:
                cerrarSesion();
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }

    // ---------------- cuentas ----------------

    private static void registrarCliente() {
        String nombre = leerTexto("Nombre: ");
        String correo = leerTexto("Correo: ");
        String clave = leerTexto("Contraseña (mínimo 8, con mayúscula, minúscula y un carácter especial): ");
        String telefono = leerTexto("Teléfono (7 a 10 dígitos): ");
        Cliente nuevo = gestor.registrarCliente(nombre, correo, clave, telefono);
        System.out.println("Cuenta creada para " + nuevo.getNombre() + ". Ya puede iniciar sesión.");
    }

    private static void iniciarSesion() {
        String correo = leerTexto("Correo: ");
        String clave = leerTexto("Contraseña: ");
        token = gestor.iniciarSesion(correo, clave);
        Usuario u = gestor.usuarioDeSesion(token);
        System.out.println("Bienvenido/a. " + u.mostrarDatos());
    }

    /** Polimorfismo: se invoca mostrarDatos() desde una referencia Usuario; cada subclase responde distinto. */
    private static void verMisDatos() {
        Usuario u = gestor.usuarioDeSesion(token);
        System.out.println(u.mostrarDatos());
    }

    private static void cerrarSesion() {
        gestor.cerrarSesion(token);
        token = null;
        System.out.println("Sesión cerrada.");
    }

    // ---------------- cliente ----------------

    private static void verBarberias() {
        for (Negocio n : gestor.getNegocios()) {
            imprimirNegocio(n);
        }
    }

    private static void verBarberosDisponibles() {
        int idNegocio = leerEntero("Id de la barbería: ");
        int idServicio = leerEntero("Id del servicio: ");
        LocalDateTime inicio = leerFechaHora();
        List<Barbero> libres = gestor.barberosDisponibles(idNegocio, idServicio, inicio);
        if (libres.isEmpty()) {
            System.out.println("No hay barberos disponibles en ese horario.");
            return;
        }
        System.out.println("Barberos disponibles el " + inicio.format(FORMATO) + ":");
        for (Barbero b : libres) {
            System.out.println("  [" + b.getId() + "] " + b.getNombre() + " - " + b.getEspecialidad());
        }
    }

    private static void reservarCita(Cliente cliente) {
        int idNegocio = leerEntero("Id de la barbería: ");
        int idBarbero = leerEntero("Id del barbero: ");
        int idServicio = leerEntero("Id del servicio: ");
        LocalDateTime inicio = leerFechaHora();
        Cita cita = gestor.reservarCita(cliente, idNegocio, idBarbero, idServicio, inicio);
        System.out.println("Reserva exitosa:");
        System.out.println("  " + describir(cita, false));
    }

    private static void cancelarCita(Cliente cliente) {
        mostrarCitas(gestor.citasVisibles(cliente), false);
        int idCita = leerEntero("Id de la cita a cancelar: ");
        if (cliente.cancelarCita(idCita)) {
            System.out.println("Cita cancelada.");
        } else {
            // false: no existe, no es del cliente o ya estaba cancelada
            System.out.println("No se encontró una cita activa con ese id entre sus citas.");
        }
    }

    // ---------------- administrador ----------------

    private static void agregarServicio(Administrador admin) {
        String nombre = leerTexto("Nombre del servicio: ");
        double precio = leerDecimal("Precio: ");
        int duracion = leerEntero("Duración en minutos (mínimo " + Servicio.DURACION_MINIMA_MINUTOS + "): ");
        Servicio s = admin.agregarServicio(nombre, precio, duracion);
        System.out.println("Servicio agregado: [" + s.getIdServicio() + "] " + s.getNombre());
    }

    private static void quitarServicio(Administrador admin) {
        imprimirServicios(admin.getNegocio());
        int id = leerEntero("Id del servicio a quitar: ");
        if (admin.quitarServicio(id)) {
            System.out.println("Servicio quitado (las citas ya hechas se conservan).");
        } else {
            System.out.println("No existe un servicio activo con ese id.");
        }
    }

    private static void agregarBarbero(Administrador admin) {
        String nombre = leerTexto("Nombre del barbero: ");
        String especialidad = leerTexto("Especialidad: ");
        String correo = leerTexto("Correo: ");
        String clave = leerTexto("Contraseña (mínimo 8, con mayúscula, minúscula y un carácter especial): ");
        Barbero b = gestor.crearBarbero(admin, nombre, especialidad, correo, clave);
        System.out.println("Barbero agregado: [" + b.getId() + "] " + b.getNombre());
    }

    // ---------------- impresion ----------------

    private static void imprimirNegocio(Negocio n) {
        System.out.println("\n[" + n.getIdNegocio() + "] " + n.getNombre());
        System.out.println("   Dirección: " + n.getDireccion() + " | Tel: " + n.getTelefono());
        System.out.println("   Horario: " + n.getHorarioAtencion());
        System.out.println("   Servicios:");
        imprimirServicios(n);
        System.out.println("   Barberos:");
        for (Barbero b : n.getBarberos()) {
            System.out.println("     [" + b.getId() + "] " + b.getNombre() + " - " + b.getEspecialidad());
        }
    }

    private static void imprimirServicios(Negocio n) {
        for (Servicio s : n.getServiciosActivos()) {
            System.out.println("     [" + s.getIdServicio() + "] " + s.getNombre()
                    + " - $" + s.getPrecio() + " (" + s.getDuracionMinutos() + " min)");
        }
    }

    private static void mostrarCitas(List<Cita> citas, boolean verCliente) {
        if (citas.isEmpty()) {
            System.out.println("No hay citas registradas.");
            return;
        }
        for (Cita c : citas) {
            System.out.println("  " + describir(c, verCliente));
        }
    }

    private static String describir(Cita c, boolean verCliente) {
        String cliente = verCliente
                ? c.getCliente().getNombre() + " (" + c.getCliente().getTelefono() + ") | " : "";
        return "Cita #" + c.getIdCita() + " | " + c.getNegocio().getNombre() + " | " + cliente
                + c.getBarbero().getNombre() + " | " + c.getServicio().getNombre() + " | "
                + c.getFechaHora().format(FORMATO) + " a " + c.getFin().toLocalTime()
                + " | " + c.getEstado();
    }

    // ---------------- lectura de datos ----------------

    private static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return entrada.nextLine();
    }

    private static int leerEntero(String mensaje) {
        try {
            return Integer.parseInt(leerTexto(mensaje).trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Debe ingresar un número entero.");
        }
    }

    private static double leerDecimal(String mensaje) {
        try {
            double valor = Double.parseDouble(leerTexto(mensaje).trim().replace(',', '.'));
            if (!Double.isFinite(valor)) {
                throw new NumberFormatException();
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Debe ingresar un número válido (por ejemplo 5.50).");
        }
    }

    private static LocalDateTime leerFechaHora() {
        String fecha = leerTexto("Fecha (aaaa-mm-dd): ");
        String hora = leerTexto("Hora (hh:mm): ");
        try {
            return LocalDateTime.of(LocalDate.parse(fecha.trim()), LocalTime.parse(hora.trim()));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha u hora con formato inválido (use aaaa-mm-dd y hh:mm).");
        }
    }
}
