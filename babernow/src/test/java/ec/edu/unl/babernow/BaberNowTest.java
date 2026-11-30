package ec.edu.unl.babernow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.unl.babernow.dominio.Administrador;
import ec.edu.unl.babernow.dominio.Barbero;
import ec.edu.unl.babernow.dominio.Cita;
import ec.edu.unl.babernow.dominio.Cliente;
import ec.edu.unl.babernow.dominio.Negocio;
import ec.edu.unl.babernow.dominio.Servicio;
import ec.edu.unl.babernow.negocio.GestorBaberNow;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class BaberNowTest {

    private Negocio negocio;
    private Administrador admin;
    private Barbero barbero;
    private Servicio servicio;

    @BeforeEach
    public void preparar() {
        negocio = new Negocio(1, "Loja Style", "Av. Universitaria", "0723456789", LocalTime.of(9, 0), LocalTime.of(20, 0));
        admin = new Administrador(1, "Luis", "luis@correo.com", "Admin#2026", "Propietario", negocio);
        barbero = new Barbero(2, "Marco Torres", "marco@correo.com", "Marco#2026", "Fade");
        admin.agregarBarbero(barbero);
        servicio = admin.agregarServicio("Corte clásico", 5.0, 30);
    }

    private LocalDateTime manana(int hora, int minuto) {
        return LocalDateTime.now(Cita.ZONA).plusDays(1).withHour(hora).withMinute(minuto).withSecond(0).withNano(0);
    }

    private Cliente ana() {
        return new Cliente(3, "Ana Jaramillo", "ana@correo.com", "Clave#123", "0991234567");
    }

    @Test
    public void registroClienteValido() {
        assertEquals(Cliente.ROL_CLIENTE, ana().getRol());
    }

    @Test
    public void contrasenaDebeTenerMayusculaMinusculaYEspecial() {
        assertThrows(IllegalArgumentException.class, () -> new Cliente(3, "Ana", "ana@correo.com", "clave1234", "0991234567"));
        assertThrows(IllegalArgumentException.class, () -> new Cliente(3, "Ana", "ana@correo.com", "CLAVE#1234", "0991234567"));
        assertThrows(IllegalArgumentException.class, () -> new Cliente(3, "Ana", "ana@correo.com", "Clave1234", "0991234567"));
    }

    @Test
    public void contrasenaNoSeGuardaEnTextoPlano() {
        Cliente c = ana();
        assertTrue(c.verificarClave("Clave#123"));
        assertFalse(c.verificarClave("Clave#124"));
    }

    @Test
    public void idDeClienteEsAleatorioYUnico() {
        GestorBaberNow g = new GestorBaberNow();
        Cliente a = g.registrarCliente("Ana", "a@correo.com", "Clave#123", "0991234567");
        Cliente b = g.registrarCliente("Beto", "b@correo.com", "Clave#123", "0991234568");
        assertNotEquals(a.getId(), b.getId());
        assertThrows(IllegalArgumentException.class, () -> g.registrarCliente("Otro", "A@correo.com", "Clave#123", "0991234569"));
    }

    @Test
    public void loginCorrectoEIncorrecto() {
        GestorBaberNow g = new GestorBaberNow();
        g.registrarCliente("Ana", "a@correo.com", "Clave#123", "0991234567");
        assertEquals("Ana", g.usuarioDeSesion(g.iniciarSesion("a@correo.com", "Clave#123")).getNombre());
        assertThrows(IllegalArgumentException.class, () -> g.iniciarSesion("a@correo.com", "Mala#1234"));
    }

    @Test
    public void servicioConPrecioInvalido() {
        assertThrows(IllegalArgumentException.class, () -> admin.agregarServicio("Gratis", 0, 30));
    }

    @Test
    public void administradorQuitaServicioYNoSePuedeReservar() {
        assertTrue(admin.quitarServicio(servicio.getIdServicio()));
        assertThrows(IllegalArgumentException.class, () -> ana().reservarCita(negocio, barbero, servicio, manana(10, 0)));
    }

    @Test
    public void reservaDisponibleYSolapada() {
        Cliente c = ana();
        Cita cita = c.reservarCita(negocio, barbero, servicio, manana(10, 0));
        assertEquals(Cita.ESTADO_CONFIRMADA, cita.getEstado());
        assertThrows(IllegalArgumentException.class, () -> c.reservarCita(negocio, barbero, servicio, manana(10, 15)));
        assertEquals(1, barbero.consultarAgenda().size());
        assertEquals(1, admin.consultarCitas().size());
    }

    @Test
    public void reservaFueraDeHorarioRechazada() {
        assertThrows(IllegalArgumentException.class, () -> ana().reservarCita(negocio, barbero, servicio, manana(3, 0)));
        assertThrows(IllegalArgumentException.class, () -> ana().reservarCita(negocio, barbero, servicio, manana(19, 45)));
    }

    @Test
    public void cancelarLiberaElHorario() {
        Cliente c = ana();
        Cita cita = c.reservarCita(negocio, barbero, servicio, manana(10, 0));
        assertTrue(c.cancelarCita(cita.getIdCita()));
        assertFalse(c.cancelarCita(cita.getIdCita()));
        assertEquals(1, negocio.barberosDisponibles(manana(10, 0), 30).size());
    }
}
