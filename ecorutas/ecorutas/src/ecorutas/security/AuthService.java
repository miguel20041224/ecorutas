package ecorutas.security;

import ecorutas.ListaEnlazada;

/**
 * Autenticación en memoria (fase 2). La fase 3 migrará a tabla {@code usuarios} en BD.
 */
public class AuthService {

    private final ListaEnlazada<Usuario> usuarios = new ListaEnlazada<>();

    public AuthService() {
        usuarios.agregarFinal(new Usuario("admin", "admin123", "Administrador General",
                RolUsuario.ADMINISTRADOR, null));
        usuarios.agregarFinal(new Usuario("empleado", "empleado123", "María Empleada",
                RolUsuario.EMPLEADO, null));
        usuarios.agregarFinal(new Usuario("cliente", "cliente123", "Juan Viajero",
                RolUsuario.CLIENTE, null));
    }

    public Usuario autenticar(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        String u = username.trim();
        var nodo = usuarios.getCabeza();
        while (nodo != null) {
            Usuario user = nodo.dato;
            if (user.getUsername().equalsIgnoreCase(u) && user.getPassword().equals(password)) {
                return user;
            }
            nodo = nodo.siguiente;
        }
        return null;
    }

    public String registrarClienteUsuario(String username, String password, String nombre,
                                          String documento) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return "Usuario y contraseña son obligatorios.";
        }
        if (buscar(username) != null) {
            return "El nombre de usuario ya existe.";
        }
        usuarios.agregarFinal(new Usuario(username.trim(), password, nombre,
                RolUsuario.CLIENTE, documento));
        return "Usuario cliente registrado. Ya puede iniciar sesión.";
    }

    public String recuperarMensaje(String username, String emailHint) {
        Usuario u = buscar(username);
        if (u == null) {
            return "No existe un usuario con ese nombre.";
        }
        return "Recuperación básica: use la contraseña por defecto asignada al registrarse "
                + "o contacte a la agencia. Usuario: " + u.getUsername()
                + (emailHint != null && !emailHint.isBlank() ? " (correo indicado: " + emailHint + ")" : "");
    }

    private Usuario buscar(String username) {
        var nodo = usuarios.getCabeza();
        while (nodo != null) {
            if (nodo.dato.getUsername().equalsIgnoreCase(username.trim())) {
                return nodo.dato;
            }
            nodo = nodo.siguiente;
        }
        return null;
    }
}
