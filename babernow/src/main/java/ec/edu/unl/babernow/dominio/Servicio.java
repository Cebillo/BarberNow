package ec.edu.unl.babernow.dominio;

public class Servicio {

    public static final int DURACION_MINIMA_MINUTOS = 15;

    private final int idServicio;
    private final String nombre;
    private final double precio;
    private final int duracionMinutos;
    private boolean activo = true;

    public Servicio(int idServicio, String nombre, double precio, int duracionMinutos) {
        if (idServicio <= 0) {
            throw new IllegalArgumentException("El id del servicio debe ser mayor que cero.");
        }
        Usuario.validarTexto(nombre, "nombre");
        if (!(precio > 0)) {
            throw new IllegalArgumentException("El precio del servicio debe ser mayor que cero.");
        }
        if (duracionMinutos < DURACION_MINIMA_MINUTOS) {
            throw new IllegalArgumentException("La duración debe ser de al menos " + DURACION_MINIMA_MINUTOS + " minutos.");
        }
        this.idServicio = idServicio;
        this.nombre = nombre.trim();
        this.precio = precio;
        this.duracionMinutos = duracionMinutos;
    }

    // "quitar" un servicio solo lo desactiva: las citas ya hechas conservan sus datos
    void desactivar() { activo = false; }

    public int getIdServicio() { return idServicio; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public int getDuracionMinutos() { return duracionMinutos; }
    public boolean isActivo() { return activo; }
}
