package ec.edu.unl.babernow.vista;

import ec.edu.unl.babernow.dominio.Administrador;
import ec.edu.unl.babernow.dominio.Barbero;
import ec.edu.unl.babernow.dominio.Cliente;
import ec.edu.unl.babernow.dominio.Negocio;
import ec.edu.unl.babernow.dominio.Usuario;
import java.time.LocalTime; 
import java.util.ArrayList;
import java.util.List;

/** Prueba polimórfica de la APE: una List<Usuario> con objetos de tres subclases. */
public class PruebaPolimorfica {

    public static void main(String[] args) {
        Negocio negocio = new Negocio(1, "Barbería Loja Style", "Av. Universitaria", "0723456789",
                LocalTime.of(9, 0), LocalTime.of(20, 0));

        List<Usuario> usuarios = new ArrayList<>();
        usuarios.add(new Cliente(1, "Ana Jaramillo", "ana@mail.com", "Clave#123", "0991234567"));
        usuarios.add(new Barbero(2, "Marco Torres", "marco@babernow.com", "Marco#2026", "Fade"));
        usuarios.add(new Administrador(3, "Luis Armijos", "luis@babernow.com", "Admin#2026", "Propietario", negocio));

        System.out.println("=== Prueba polimórfica: List<Usuario> ===");
        for (Usuario u : usuarios) {
            System.out.println(u.mostrarDatos()); // mismo mensaje, salida distinta según la subclase
        }

        // Para la pregunta de control 2: descomente la línea y capture el error del IDE.
        // Usuario u = new Usuario(9, "Ana", "ana@mail.com", "Clave#123", "CLIENTE");
    }
}
