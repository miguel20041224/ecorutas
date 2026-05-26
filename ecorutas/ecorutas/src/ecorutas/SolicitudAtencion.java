package ecorutas;

public class SolicitudAtencion {
    public enum Tipo {
        CONSULTA_RESERVA,
        CONFIRMAR_RESERVA,
        CANCELAR_RESERVA,
        OTRO
    }

    private final Tipo tipo;
    private final String descripcion;
    private final int idReserva;

    public SolicitudAtencion(Tipo tipo, String descripcion, int idReserva) {
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.idReserva = idReserva;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getIdReserva() {
        return idReserva;
    }

    @Override
    public String toString() {
        return tipo + ": " + descripcion + (idReserva >= 0 ? " (reserva #" + idReserva + ")" : "");
    }
}
