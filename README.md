<div align="center">

# ✂️ BarberNow

**Sistema de reservas para barberías — versión de consola**

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.x-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit-5.10-25A162?style=for-the-badge&logo=junit5&logoColor=white)
![IntelliJ IDEA](https://img.shields.io/badge/IntelliJ_IDEA-000000?style=for-the-badge&logo=intellijidea&logoColor=white)
![POO](https://img.shields.io/badge/Paradigma-POO-blue?style=for-the-badge)
![Consola](https://img.shields.io/badge/Interfaz-Consola-lightgrey?style=for-the-badge&logo=gnometerminal&logoColor=white)

</div>

---

## 📖 Descripción

BarberNow permite gestionar barberías y reservar citas desde la consola. Hay cuatro tipos de acceso (invitado, cliente, barbero y administrador), cada uno con sus propias opciones.

Proyecto académico de **Programación Orientada a Objetos** que aplica encapsulamiento, herencia, polimorfismo y clases abstractas.

## 📑 Contenido

- [Características](#-características)
- [Requisitos](#-requisitos)
- [Cómo ejecutarlo](#-cómo-ejecutarlo)
- [Cuentas de ejemplo](#-cuentas-de-ejemplo)
- [Qué puede hacer cada usuario](#-qué-puede-hacer-cada-usuario)
- [Estructura del proyecto](#-estructura-del-proyecto)
- [Conceptos de POO aplicados](#-conceptos-de-poo-aplicados)
- [Pruebas](#-pruebas)
- [Notas importantes](#-notas-importantes)
- [Escenarios de validación](#-escenarios-de-validación)

## ✨ Características

- 🔐 Contraseñas protegidas con hash (PBKDF2), nunca en texto plano.
- 📅 Reserva de citas con validación de horario de atención y de disponibilidad del barbero.
- 🚫 Cancelación de citas, que libera el horario.
- 💈 Administración de servicios y barberos por negocio.
- 👥 Vistas diferentes según el rol del usuario.

## 📋 Requisitos

| Herramienta | Versión |
|-------------|---------|
| JDK | 17 o superior |
| Maven | 3.x (opcional) |
| IDE recomendado | IntelliJ IDEA |

## 🚀 Cómo ejecutarlo

### Opción 1: IntelliJ IDEA

1. `File > Open` y elige la carpeta `babernow` (la que tiene el `pom.xml`). Espera a que Maven termine de cargar.
2. Abre `src/main/java/ec/edu/unl/babernow/vista/Main.java`.
3. Haz clic en el triángulo verde junto a `public static void main` y elige `Run 'Main.main()'`.
4. En la ventana **Run** (abajo) haz clic y escribe los números del menú, luego Enter.

### Opción 2: Maven por terminal

```bash
mvn package
java -jar target/babernow-2.0.jar
```

### Opción 3: Sin Maven

```bash
javac -encoding UTF-8 -d out $(find src/main/java -name "*.java")
java -cp out ec.edu.unl.babernow.vista.Main
```
# Ejemplos de Ejcución 
### - Ver barberías Disponibles
<img width="372" height="470" alt="OPCION 1 -BARBERIAS" src="https://github.com/user-attachments/assets/1964e04f-c1bd-40ae-87d5-c202926f4b74" />


### - Registro e inicio de sesión como cliente
<img width="496" height="352" alt="registro e inicio de secion" src="https://github.com/user-attachments/assets/f77bccaa-6ea7-46e6-b074-a583b78d930a" />

### - Reservar cita 
<img width="486" height="358" alt="Reservar cita" src="https://github.com/user-attachments/assets/4a2111ec-6000-4290-ac02-4f6b99661782" />


## 🔑 Cuentas de ejemplo

> Solo para pruebas.

| Rol | Correo | Contraseña | Negocio |
|-----|--------|------------|---------|
| Administrador | `luis@babernow.com` | `Admin#2026` | Barbería Loja Style |
| Administrador | `rosa@babernow.com` | `Rosa#2026` | Barbería El Corte Lojano |
| Barbero | `marco@babernow.com` | `Marco#2026` | Loja Style |
| Barbero | `andres@babernow.com` | `Andres#2026` | Loja Style |
| Barbero | `diego@babernow.com` | `Diego#2026` | El Corte Lojano |
| Cliente | — | — | Se crea con la opción **"Registrarme como cliente"** |

## 👤 Qué puede hacer cada usuario

| Rol | Acciones |
|-----|----------|
| **Sin sesión** | Ver barberías, registrarse, iniciar sesión |
| **Cliente** | Ver barberías, ver barberos disponibles, reservar, ver sus citas, cancelar una cita |
| **Barbero** | Ver su agenda |
| **Administrador** | Ver su barbería, ver sus citas, agregar/quitar servicios, agregar barberos |

## 🗂️ Estructura del proyecto

```text
babernow/
├── pom.xml
└── src/
    ├── main/java/ec/edu/unl/babernow/
    │   ├── dominio/     Usuario (abstract), Cliente, Barbero, Administrador,
    │   │                Negocio, Servicio, Cita
    │   ├── negocio/     GestorBaberNow (reglas del sistema)
    │   └── vista/       Main (menús de consola), PruebaPolimorfica
    └── test/java/ec/edu/unl/babernow/
                         BaberNowTest
```

## 🧩 Conceptos de POO aplicados

**APE-04: herencia y polimorfismo**

- `Usuario` es una clase **abstracta** con atributos `protected` (`nombre`, `correo`) y los métodos abstractos `mostrarDatos()` y `citasVisibles()`.
- `Cliente`, `Barbero` y `Administrador` los sobrescriben con `@Override`.
- `GestorBaberNow.citasVisibles` no usa `instanceof`: llama a `u.citasVisibles()` (**polimorfismo**).
- Opción `9. Ver mis datos` en los tres menús, que invoca `mostrarDatos()` desde una referencia `Usuario`.
- `vista/PruebaPolimorfica.java` recorre una `List<Usuario>` con tres subclases. Incluye una línea comentada para provocar el error de la clase abstracta.

## 🧪 Pruebas

```bash
mvn test
```

Las pruebas (JUnit 5) cubren registro, contraseñas, inicio de sesión, servicios, reservas, horarios y cancelaciones.

## ⚠️ Notas importantes

- Los datos están **en memoria**: se pierden al cerrar el programa.
- Las contraseñas se escriben **visibles** en la consola de IntelliJ.
- Los ids de los barberos son aleatorios de 6 cifras: cópialos de la opción **"Ver barberías"**.
- Formato de fecha y hora al reservar: `aaaa-mm-dd` y `hh:mm` (por ejemplo `2026-12-01` y `10:00`).

## ✅ Escenarios de validación

1. **Registro de cliente y reserva de cita:** menú invitado `2 → 3`; menú cliente `3` y `4`.
2. **Administración de la barbería:** iniciar sesión con `luis@babernow.com`; menú administrador `3`, `5` y `2`.

## 👥 Créditos y Colaboradores

<div align="center">

| Avatar | Usuario de GitHub | Perfil |
| :---: | :--- | :--- |
| <img src="https://github.com/JoseCamilo667.png" width="40" style="border-radius: 50%;"> | **JoseCamilo667** | [@JoseCamilo667](https://github.com/JoseCamilo667) |
| <img src="https://github.com/Davidluna28.png" width="40" style="border-radius: 50%;"> | **Davidluna28** | [@Davidluna28](https://github.com/Davidluna28) |
| <img src="https://github.com/Cebillo.png" width="40" style="border-radius: 50%;"> | **Cebillo** | [@Cebillo](https://github.com/Cebillo) |
| <img src="https://github.com/tyronx7.png" width="40" style="border-radius: 50%;"> | **tyronx7** | [@tyronx7](https://github.com/tyronx7) |

</div>
