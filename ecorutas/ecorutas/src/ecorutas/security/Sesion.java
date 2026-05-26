package ecorutas.security;

import ecorutas.application.AgenciaApplicationService;

public final class Sesion {

    private static Sesion instancia;
    private Usuario usuario;
    private AgenciaApplicationService agenciaService;

    private Sesion() {
    }

    public static Sesion get() {
        if (instancia == null) {
            instancia = new Sesion();
        }
        return instancia;
    }

    public void iniciar(Usuario usuario, AgenciaApplicationService agenciaService) {
        this.usuario = usuario;
        this.agenciaService = agenciaService;
    }

    public void cerrar() {
        this.usuario = null;
        this.agenciaService = null;
    }

    public boolean activa() {
        return usuario != null && agenciaService != null;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public AgenciaApplicationService getAgenciaService() {
        return agenciaService;
    }
}
