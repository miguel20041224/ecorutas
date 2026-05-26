package ecorutas.security;

public class Usuario {
    private final String username;
    private final String password;
    private final String nombreCompleto;
    private final RolUsuario rol;
    private final String documentoCliente;

    public Usuario(String username, String password, String nombreCompleto,
                   RolUsuario rol, String documentoCliente) {
        this.username = username;
        this.password = password;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol;
        this.documentoCliente = documentoCliente;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public String getDocumentoCliente() {
        return documentoCliente;
    }
}
