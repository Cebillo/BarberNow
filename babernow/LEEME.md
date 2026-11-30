# BaberNow (versión de consola, sin sitio web)

## Cómo ejecutarlo en IntelliJ IDEA (Java 17 o superior)
1. File > Open > elige la carpeta `babernow` (la que tiene el `pom.xml`) y espera a que Maven termine de cargar.
2. Abre `src/main/java/ec/edu/unl/babernow/vista/Main.java`.
3. Clic en el triángulo verde junto a `public static void main` > Run 'Main.main()'.
4. En la ventana Run (abajo) haz clic y escribe los números del menú y Enter.

Con Maven por terminal:   mvn package   y luego   java -jar target/babernow-2.0.jar
Sin Maven:   javac -encoding UTF-8 -d out $(find src/main/java -name "*.java")
             java -cp out ec.edu.unl.babernow.vista.Main

## Cuentas de ejemplo (solo para pruebas)
Administrador  luis@babernow.com   Admin#2026   (Barbería Loja Style)
Administrador  rosa@babernow.com   Rosa#2026    (Barbería El Corte Lojano)
Barberos       marco@babernow.com  Marco#2026 | andres@babernow.com  Andres#2026 | diego@babernow.com  Diego#2026
Cliente        se crea con la opción "Registrarme como cliente".

## Qué puede hacer cada usuario
Sin sesión     Ver barberías, registrarse, iniciar sesión.
Cliente        Ver barberías, ver barberos disponibles, reservar, ver sus citas, cancelar una cita.
Barbero        Ver su agenda.
Administrador  Ver su barbería, ver sus citas, agregar/quitar servicios, agregar barberos.

## Notas
- Los datos están en memoria: se pierden al cerrar el programa.
- Las contraseñas se escriben visibles en la consola de IntelliJ.
- Los ids de los barberos son aleatorios de 6 cifras: cópialos de "Ver barberías".
- Formato de fecha y hora al reservar: aaaa-mm-dd y hh:mm (por ejemplo 2026-12-01 y 10:00).

## Cambios de la APE-05 (herencia y polimorfismo)
- `Usuario` (abstract): atributos `protected` (nombre, correo) y métodos abstractos `mostrarDatos()` y `citasVisibles()`.
- `Cliente`, `Barbero` y `Administrador` los sobrescriben con `@Override`.
- `GestorBaberNow.citasVisibles` ya no usa `instanceof`: llama `u.citasVisibles()` (polimorfismo).
- Nueva opción `9. Ver mis datos` en los tres menús (se invoca `mostrarDatos()` desde una referencia `Usuario`).
- `vista/PruebaPolimorfica.java`: recorre una `List<Usuario>` con tres subclases (captura de la pregunta de control 1).
  Contiene una línea comentada para provocar el error de la clase abstracta (pregunta de control 2).

## Escenarios del negocio para la validación
1. Registro de cliente y reserva de cita (menú invitado 2 -> 3; menú cliente 3 y 4).
2. Administración de la barbería (login luis@babernow.com; menú administrador 3, 5 y 2).
