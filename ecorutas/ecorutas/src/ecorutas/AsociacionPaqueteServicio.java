package ecorutas;

/**
 * Vincula un servicio del catálogo con un paquete turístico.
 */
public class AsociacionPaqueteServicio {
    private final String codigoPaquete;
    private final String codigoServicio;
    private int cantidad;
    private boolean incluidoEnPrecioBase;

    public AsociacionPaqueteServicio(String codigoPaquete, String codigoServicio,
                                     int cantidad, boolean incluidoEnPrecioBase) {
        this.codigoPaquete = codigoPaquete;
        this.codigoServicio = codigoServicio;
        this.cantidad = Math.max(1, cantidad);
        this.incluidoEnPrecioBase = incluidoEnPrecioBase;
    }

    public String getCodigoPaquete() {
        return codigoPaquete;
    }

    public String getCodigoServicio() {
        return codigoServicio;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = Math.max(1, cantidad);
    }

    public boolean isIncluidoEnPrecioBase() {
        return incluidoEnPrecioBase;
    }

    public void setIncluidoEnPrecioBase(boolean incluidoEnPrecioBase) {
        this.incluidoEnPrecioBase = incluidoEnPrecioBase;
    }

    public boolean mismaClave(String codPaquete, String codServicio) {
        return codigoPaquete.equals(codPaquete)
                && codigoServicio.equalsIgnoreCase(codServicio);
    }
}
