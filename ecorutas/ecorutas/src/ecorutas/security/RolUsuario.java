package ecorutas.security;

public enum RolUsuario {
    ADMINISTRADOR,
    EMPLEADO,
    CLIENTE;

    public boolean puedeGestionarCatalogos() {
        return this == ADMINISTRADOR || this == EMPLEADO;
    }

    public boolean puedeVerReportes() {
        return this == ADMINISTRADOR || this == EMPLEADO;
    }

    public boolean puedeGestionarReservas() {
        return true;
    }
}
