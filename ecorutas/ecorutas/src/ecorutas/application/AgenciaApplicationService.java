package ecorutas.application;

import ecorutas.AgenciaEcorutas;
import ecorutas.CategoriaServicio;
import ecorutas.Cliente;
import ecorutas.EstadoServicio;
import ecorutas.ListaEnlazada;
import ecorutas.LineaServicioReserva;
import ecorutas.MedioPago;
import ecorutas.Paquete;
import ecorutas.Reserva;
import ecorutas.ServicioAdicional;
import ecorutas.SolicitudAtencion;

import java.time.LocalDate;

/**
 * Fachada de aplicación para consola, Swing y futuros DAOs.
 */
public class AgenciaApplicationService {

    private final AgenciaEcorutas agencia;

    public AgenciaApplicationService() {
        this(new AgenciaEcorutas());
    }

    public AgenciaApplicationService(AgenciaEcorutas agencia) {
        this.agencia = agencia;
    }

    public AgenciaEcorutas getAgencia() {
        return agencia;
    }

    public LocalDate getFechaHoySimulada() {
        return agencia.getFechaHoySimulada();
    }

    public void setFechaHoySimulada(LocalDate fecha) {
        agencia.setFechaHoySimulada(fecha);
    }

    public Cliente[] listarClientes() {
        return agencia.snapshotClientes();
    }

    public Paquete[] listarPaquetes() {
        return agencia.snapshotPaquetes();
    }

    public ServicioAdicional[] listarServicios() {
        return agencia.snapshotServicios();
    }

    public Reserva[] listarReservas() {
        return agencia.snapshotReservas();
    }

    public String crearCliente(String documento, String nombre, int edad, String genero,
                             String telefono, String correo, Cliente.TipoCliente tipo) {
        return agencia.crearCliente(documento, nombre, edad, genero, telefono, correo, tipo);
    }

    public String crearPaquete(String codigo, String destino, int dias, Paquete.TipoPaquete tipo,
                               double precio, int plazas, String fechaFijaOpcional) {
        return agencia.crearPaquete(codigo, destino, dias, tipo, precio, plazas, fechaFijaOpcional);
    }

    public String crearServicio(String codigo, String nombre, double precioUnitario,
                                ServicioAdicional.ModoCalculo modo, int cupoMaxCola,
                                CategoriaServicio categoria, EstadoServicio estado, boolean disponible) {
        return agencia.crearServicio(codigo, nombre, precioUnitario, modo, cupoMaxCola,
                categoria, estado, disponible);
    }

    public String actualizarServicio(String codigo, String nombre, double precioUnitario,
                                     ServicioAdicional.ModoCalculo modo, int cupoMaxCola,
                                     CategoriaServicio categoria, EstadoServicio estado,
                                     Boolean disponible) {
        return agencia.actualizarServicio(codigo, nombre, precioUnitario, modo, cupoMaxCola,
                categoria, estado, disponible);
    }

    public String eliminarServicio(String codigo) {
        return agencia.eliminarServicio(codigo);
    }

    public String asociarServicioAPaquete(String codigoPaquete, String codigoServicio,
                                          int cantidad, boolean incluidoEnPrecioBase) {
        return agencia.asociarServicioAPaquete(codigoPaquete, codigoServicio, cantidad,
                incluidoEnPrecioBase);
    }

    public double calcularPrecioTotalPaquetePorPersona(String codigoPaquete) {
        return agencia.calcularPrecioTotalPaquetePorPersona(codigoPaquete);
    }

    public String crearReserva(String documentoCliente, String codigoPaquete, int personas,
                               ListaEnlazada<LineaServicioReserva> lineas, LocalDate fechaSalida,
                               double porcentajePromoCampana) {
        return agencia.crearReserva(documentoCliente, codigoPaquete, personas, lineas,
                fechaSalida, porcentajePromoCampana);
    }

    public String confirmarReserva(int id) {
        return agencia.confirmarReserva(id);
    }

    public String cancelarReserva(int id) {
        return agencia.cancelarReserva(id);
    }

    public String registrarPago(int idReserva, MedioPago medio, double monto) {
        return agencia.registrarPago(idReserva, medio, monto);
    }

    public String encolarAtencion(SolicitudAtencion solicitud) {
        return agencia.encolarAtencion(solicitud);
    }

    public String atenderSiguienteSolicitud() {
        return agencia.atenderSiguienteSolicitud();
    }

    public String generarReportesTexto() {
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        java.io.PrintStream anterior = System.out;
        try {
            System.setOut(new java.io.PrintStream(buffer, true, java.nio.charset.StandardCharsets.UTF_8));
            agencia.imprimirReportes();
        } finally {
            System.setOut(anterior);
        }
        return buffer.toString(java.nio.charset.StandardCharsets.UTF_8);
    }
}
