package ec.edu.unl.babernow.dominio;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.List;
import java.util.regex.Pattern;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;


/** Base de todos los usuarios. La contraseña nunca se guarda en texto plano. */
public abstract class Usuario {

    public static final String ROL_CLIENTE = "CLIENTE";
    public static final String ROL_BARBERO = "BARBERO";
    public static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";

    private static final Pattern CORREO = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$");
    // al menos una minuscula, una mayuscula, un caracter especial y 8 caracteres
    private static final Pattern CLAVE = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9]).{8,}$");
    private static final SecureRandom RANDOM = new SecureRandom();

    private final int id;
    protected String nombre;
    protected final String correo;
    private final String rol;
    private final byte[] sal = new byte[16];
    private final byte[] hash;

    protected Usuario(int id, String nombre, String correo, String clave, String rol) {
        if (id <= 0) {
            throw new IllegalArgumentException("El id del usuario debe ser mayor que cero.");
        }
        validarTexto(nombre, "nombre");
        validarTexto(rol, "rol");
        if (correo == null || !CORREO.matcher(correo.trim()).matches()) {
            throw new IllegalArgumentException("El correo ingresado no tiene un formato válido.");
        }
        validarClave(clave);
        this.id = id;
        this.nombre = nombre.trim();
        this.correo = correo.trim().toLowerCase();
        this.rol = rol;
        RANDOM.nextBytes(sal);
        this.hash = calcularHash(clave, sal);
    }

    public static void validarClave(String clave) {
        if (clave == null || !CLAVE.matcher(clave).matches()) {
            throw new IllegalArgumentException(
                "La contraseña debe tener mínimo 8 caracteres, con mayúsculas, minúsculas y al menos un carácter especial.");
        }
    }

    private static byte[] calcularHash(String clave, byte[] sal) {
        try {
            PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), sal, 120_000, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo proteger la contraseña.", e);
        }
    }

    public boolean verificarClave(String clave) {
        return clave != null && MessageDigest.isEqual(hash, calcularHash(clave, sal));
    }

    public static void validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " no puede estar vacío.");
        }
    }

    public abstract String mostrarDatos();
    public abstract List<Cita> citasVisibles();

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getRol() { return rol; }
}
