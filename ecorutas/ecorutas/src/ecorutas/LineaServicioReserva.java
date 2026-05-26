package ecorutas;

public class LineaServicioReserva {
    private final String codigoServicio;
    private int cantidad;

    public LineaServicioReserva(String codigoServicio, int cantidad) {
        this.codigoServicio = codigoServicio;
        this.cantidad = cantidad;
    }

    public String getCodigoServicio() {
        return codigoServicio;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}
