package LoginVista;

public class SesionUsuario {

    private static int idUsuario;
    private static String nombre;
    private static String rol;

    // Iniciar sesión
    public static void iniciarSesion(int id, String nombreUsuario, String rolUsuario) {
        idUsuario = id;
        nombre = nombreUsuario;
        rol = rolUsuario;
    }

    // Obtener datos de sesión
    public static int getIdUsuario() {
        return idUsuario;
    }

    public static String getNombre() {
        return nombre;
    }

    public static String getRol() {
        return rol;
    }

    // Cerrar sesión
    public static void cerrarSesion() {
        idUsuario = 0;
        nombre = null;
        rol = null;
    }
}
