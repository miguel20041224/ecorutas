package ecorutas;

import java.time.LocalDate;

public class Reserva {
    private final int id;
    private final String documentoCliente;
    private final String codigoPaquete;
    private final int cantidadPersonas;
    private final ListaEnlazada<LineaServicioReserva> serviciosAdicionales;
    private EstadoReserva estado;
    private double montoBruto;
    private double montoDescuento;
    private double montoTotal;
    private final int diasAntelacion;
    private final double porcentajePromocion;
    private final LocalDate fechaSalida;
    private MedioPago medioPago;
    private double montoPagado;

    public Reserva(int id, String documentoCliente, String codigoPaquete, int cantidadPersonas,
                   ListaEnlazada<LineaServicioReserva> serviciosAdicionales, EstadoReserva estado,
                   double montoBruto, double montoDescuento, double montoTotal, int diasAntelacion,
                   double porcentajePromocion, LocalDate fechaSalida) {
        this.id = id;
        this.documentoCliente = documentoCliente;
        this.codigoPaquete = codigoPaquete;
        this.cantidadPersonas = cantidadPersonas;
        this.serviciosAdicionales = serviciosAdicionales;
        this.estado = estado;
        this.montoBruto = montoBruto;
        this.montoDescuento = montoDescuento;
        this.montoTotal = montoTotal;
        this.diasAntelacion = diasAntelacion;
        this.porcentajePromocion = porcentajePromocion;
        this.fechaSalida = fechaSalida;
        this.medioPago = null;
        this.montoPagado = 0;
    }

    public int getId() {
        return id;
    }

    public String getDocumentoCliente() {
        return documentoCliente;
    }

    public String getCodigoPaquete() {
        return codigoPaquete;
    }

    public int getCantidadPersonas() {
        return cantidadPersonas;
    }

    public ListaEnlazada<LineaServicioReserva> getServiciosAdicionales() {
        return serviciosAdicionales;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public void setEstado(EstadoReserva estado) {
        this.estado = estado;
    }

    public double getMontoBruto() {
        return montoBruto;
    }

    public void setMontoBruto(double montoBruto) {
        this.montoBruto = montoBruto;
    }

    public double getMontoDescuento() {
        return montoDescuento;
    }

    public void setMontoDescuento(double montoDescuento) {
        this.montoDescuento = montoDescuento;
    }

    public double getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(double montoTotal) {
        this.montoTotal = montoTotal;
    }

    public int getDiasAntelacion() {
        return diasAntelacion;
    }

    public double getPorcentajePromocion() {
        return porcentajePromocion;
    }

    public LocalDate getFechaSalida() {
        return fechaSalida;
    }

    public MedioPago getMedioPago() {
        return medioPago;
    }

    public void setMedioPago(MedioPago medioPago) {
        this.medioPago = medioPago;
    }

    public double getMontoPagado() {
        return montoPagado;
    }

    public void setMontoPagado(double montoPagado) {
        this.montoPagado = montoPagado;
    }
}
