package ecorutas;

public class RegistroVentaServicio {
    private final int idReserva;
    private final String codigoServicio;
    private final int cantidad;
    private final double montoLinea;

    public RegistroVentaServicio(int idReserva, String codigoServicio, int cantidad, double montoLinea) {
        this.idReserva = idReserva;
        this.codigoServicio = codigoServicio;
        this.cantidad = cantidad;
        this.montoLinea = montoLinea;
    }

    public int getIdReserva() {
        return idReserva;
    }

    public String getCodigoServicio() {
        return codigoServicio;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getMontoLinea() {
        return montoLinea;
    }
}
