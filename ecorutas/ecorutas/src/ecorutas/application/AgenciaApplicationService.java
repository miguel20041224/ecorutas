package ecorutas.application;

import ecorutas.AgenciaEcorutas;
import ecorutas.ListaEnlazada;
import ecorutas.LineaServicioReserva;
import ecorutas.MedioPago;
import ecorutas.SolicitudAtencion;

import java.time.LocalDate;

/**
 * Capa de aplicación: delega en {@link AgenciaEcorutas} sin duplicar reglas de negocio.
 * Las vistas Swing (fase 2) y los DAOs (fase 3) consumirán este servicio.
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

    public String crearCliente(String documento, String nombre, int edad, String genero,
                             String telefono, String correo, ecorutas.Cliente.TipoCliente tipo) {
        return agencia.crearCliente(documento, nombre, edad, genero, telefono, correo, tipo);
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
}
