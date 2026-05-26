package ecorutas;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class AgenciaEcorutas {

    private final ListaEnlazada<Cliente> clientes = new ListaEnlazada<>();
    private final ListaEnlazada<Paquete> paquetes = new ListaEnlazada<>();
    private final ListaEnlazada<ServicioAdicional> serviciosAdicionales = new ListaEnlazada<>();
    private final ListaEnlazada<AsociacionPaqueteServicio> serviciosPorPaquete = new ListaEnlazada<>();
    private final ListaEnlazada<Reserva> reservas = new ListaEnlazada<>();
    private final Cola<SolicitudAtencion> colaAtencion = new Cola<>();
    private final ListaEnlazada<ListaEsperaPaqueteFecha> listasEsperaPorFecha = new ListaEnlazada<>();
    private final Pila<RegistroVentaServicio> pilaVentasServicios = new Pila<>();
    private final int[] conteoPagosPorMedio = new int[4];
    private final double[] recaudadoPorMedio = new double[4];

    private int siguienteIdReserva = 1;
    private LocalDate fechaHoySimulada = LocalDate.of(2026, 5, 1);

    public LocalDate getFechaHoySimulada() {
        return fechaHoySimulada;
    }

    public void setFechaHoySimulada(LocalDate fechaHoySimulada) {
        this.fechaHoySimulada = fechaHoySimulada;
    }

    public String crearCliente(String documento, String nombre, int edad, String genero,
                               String telefono, String correo, Cliente.TipoCliente tipo) {
        if (buscarCliente(documento) != null) {
            return "Error: ya existe un cliente con documento " + documento;
        }
        clientes.agregarFinal(new Cliente(documento, nombre, edad, genero, telefono, correo, tipo));
        return "Cliente registrado correctamente.";
    }

    public String crearPaquete(String codigo, String destino, int dias, Paquete.TipoPaquete tipo,
                               double precio, int plazas, String fechaFijaOpcional) {
        if (buscarPaquete(codigo) != null) {
            return "Error: ya existe un paquete con código " + codigo;
        }
        Paquete p = new Paquete(codigo, destino, dias, tipo, precio, plazas);
        if (fechaFijaOpcional != null && !fechaFijaOpcional.isBlank()) {
            p.setFechaSalidaFija(fechaFijaOpcional.trim());
        }
        paquetes.agregarFinal(p);
        return "Paquete creado correctamente.";
    }

    public String crearServicio(String codigo, String nombre, double precioUnitario,
                                ServicioAdicional.ModoCalculo modo, int cupoMaxCola,
                                CategoriaServicio categoria, EstadoServicio estado, boolean disponible) {
        if (codigo == null || codigo.isBlank()) {
            return "Error: el código del servicio es obligatorio.";
        }
        String cod = codigo.trim().toUpperCase();
        if (buscarServicio(cod) != null) {
            return "Error: ya existe un servicio con código " + cod;
        }
        if (nombre == null || nombre.isBlank()) {
            return "Error: el nombre del servicio es obligatorio.";
        }
        if (precioUnitario < 0) {
            return "Error: precio unitario inválido.";
        }
        if (cupoMaxCola < 0) {
            return "Error: cupo máximo inválido (use 0 si no aplica).";
        }
        serviciosAdicionales.agregarFinal(new ServicioAdicional(cod, nombre.trim(), precioUnitario,
                modo, cupoMaxCola, categoria, estado, disponible));
        return "Servicio " + cod + " registrado correctamente.";
    }

    public String actualizarServicio(String codigo, String nombre, double precioUnitario,
                                     ServicioAdicional.ModoCalculo modo, int cupoMaxCola,
                                     CategoriaServicio categoria, EstadoServicio estado,
                                     Boolean disponible) {
        ServicioAdicional s = buscarServicio(codigo);
        if (s == null) {
            return "Error: servicio no encontrado.";
        }
        if (nombre != null && !nombre.isBlank()) {
            s.setNombre(nombre.trim());
        }
        if (precioUnitario >= 0) {
            s.setPrecioUnitario(precioUnitario);
        }
        if (modo != null) {
            s.setModo(modo);
        }
        if (cupoMaxCola >= 0) {
            s.setCupoMaxCola(cupoMaxCola);
        }
        if (categoria != null) {
            s.setCategoria(categoria);
        }
        if (estado != null) {
            s.setEstado(estado);
        }
        if (disponible != null) {
            s.setDisponible(disponible);
        }
        return "Servicio " + s.getCodigo() + " actualizado.";
    }

    public String eliminarServicio(String codigo) {
        ServicioAdicional s = buscarServicio(codigo);
        if (s == null) {
            return "Error: servicio no encontrado.";
        }
        if (servicioEnUsoEnReservasActivas(s.getCodigo())) {
            return "Error: el servicio está en reservas activas y no puede eliminarse.";
        }
        if (servicioAsociadoAPaquete(s.getCodigo())) {
            return "Error: el servicio está asociado a paquetes. Desasócielo primero.";
        }
        final String cod = s.getCodigo();
        boolean ok = serviciosAdicionales.eliminarPrimeroQueCumple(
                e -> e.getCodigo().equalsIgnoreCase(cod));
        return ok ? "Servicio " + cod + " eliminado." : "Error al eliminar el servicio.";
    }

    public String asociarServicioAPaquete(String codigoPaquete, String codigoServicio,
                                          int cantidad, boolean incluidoEnPrecioBase) {
        Paquete p = buscarPaquete(codigoPaquete);
        if (p == null) {
            return "Error: paquete no encontrado.";
        }
        ServicioAdicional s = buscarServicio(codigoServicio);
        if (s == null) {
            return "Error: servicio no encontrado.";
        }
        if (!s.estaOperativo()) {
            return "Error: el servicio no está disponible para asociar.";
        }
        AsociacionPaqueteServicio existente = buscarAsociacionPaqueteServicio(p.getCodigo(), s.getCodigo());
        if (existente != null) {
            existente.setCantidad(cantidad);
            existente.setIncluidoEnPrecioBase(incluidoEnPrecioBase);
            return "Asociación actualizada para paquete " + p.getCodigo() + " y servicio " + s.getCodigo() + ".";
        }
        serviciosPorPaquete.agregarFinal(new AsociacionPaqueteServicio(
                p.getCodigo(), s.getCodigo(), cantidad, incluidoEnPrecioBase));
        return "Servicio " + s.getCodigo() + " asociado al paquete " + p.getCodigo() + ".";
    }

    public String desasociarServicioDePaquete(String codigoPaquete, String codigoServicio) {
        AsociacionPaqueteServicio a = buscarAsociacionPaqueteServicio(codigoPaquete, codigoServicio);
        if (a == null) {
            return "Error: no existe esa asociación.";
        }
        final String codP = a.getCodigoPaquete();
        final String codS = a.getCodigoServicio();
        boolean ok = serviciosPorPaquete.eliminarPrimeroQueCumple(
                e -> e.mismaClave(codP, codS));
        return ok ? "Servicio desasociado del paquete." : "Error al desasociar.";
    }

    public double calcularPrecioTotalPaquetePorPersona(String codigoPaquete) {
        Paquete p = buscarPaquete(codigoPaquete);
        if (p == null) {
            return -1;
        }
        double total = p.getPrecioPorPersona();
        Nodo<AsociacionPaqueteServicio> n = serviciosPorPaquete.getCabeza();
        while (n != null) {
            AsociacionPaqueteServicio a = n.dato;
            if (a.getCodigoPaquete().equals(p.getCodigo()) && a.isIncluidoEnPrecioBase()) {
                ServicioAdicional s = buscarServicio(a.getCodigoServicio());
                if (s != null && s.estaOperativo()) {
                    ListaEnlazada<LineaServicioReserva> unaLinea = new ListaEnlazada<>();
                    unaLinea.agregarFinal(new LineaServicioReserva(s.getCodigo(), a.getCantidad()));
                    total += calcularBrutoServicios(p, 1, unaLinea);
                }
            }
            n = n.siguiente;
        }
        return total;
    }

    public void imprimirServiciosDePaquete(String codigoPaquete) {
        Paquete p = buscarPaquete(codigoPaquete);
        if (p == null) {
            System.out.println("Paquete no encontrado.");
            return;
        }
        System.out.println("Servicios del paquete " + p.getCodigo() + " (" + p.getDestino() + "):");
        boolean alguno = false;
        Nodo<AsociacionPaqueteServicio> n = serviciosPorPaquete.getCabeza();
        while (n != null) {
            AsociacionPaqueteServicio a = n.dato;
            if (a.getCodigoPaquete().equals(p.getCodigo())) {
                alguno = true;
                ServicioAdicional s = buscarServicio(a.getCodigoServicio());
                String nom = s != null ? s.getNombre() : a.getCodigoServicio();
                System.out.println("  " + a.getCodigoServicio() + " | " + nom
                        + " | cant " + a.getCantidad()
                        + " | incluido en base: " + (a.isIncluidoEnPrecioBase() ? "sí" : "no"));
            }
            n = n.siguiente;
        }
        if (!alguno) {
            System.out.println("  (sin servicios asociados)");
        }
        System.out.println("  Precio referencia por persona (base + incluidos): $"
                + formatear(calcularPrecioTotalPaquetePorPersona(p.getCodigo())));
    }


    public String encolarAtencion(SolicitudAtencion sol) {
        colaAtencion.encolar(sol);
        return "Solicitud registrada correctamente.";
    }

    public String atenderSiguienteSolicitud() {
        SolicitudAtencion s = colaAtencion.desencolar();
        if (s == null) {
            return "No hay solicitudes pendientes.";
        }
        return "Atendido: " + s;
    }

    public String crearReserva(String documentoCliente, String codigoPaquete, int personas,
                               ListaEnlazada<LineaServicioReserva> lineas, LocalDate fechaSalida,
                               double porcentajePromoCampana) {
        Cliente c = buscarCliente(documentoCliente);
        if (c == null) {
            return "Error: cliente no existe.";
        }
        Paquete p = buscarPaquete(codigoPaquete);
        if (p == null) {
            return "Error: paquete no existe.";
        }
        if (personas <= 0) {
            return "Error: cantidad de personas inválida.";
        }
        if (existeReservaActivaDuplicada(documentoCliente, codigoPaquete, fechaSalida)) {
            return "Error: ya existe una reserva activa para ese cliente, paquete y fecha.";
        }
        if (p.getFechaSalidaFija() != null
                && !p.getFechaSalidaFija().equals(fechaSalida.toString())) {
            return "Error: este paquete solo tiene salida fija " + p.getFechaSalidaFija() + ".";
        }

        String validacionServicios = validarColasServiciosLimitados(documentoCliente, personas, lineas);
        if (validacionServicios != null) {
            return validacionServicios;
        }

        int diasAnt = (int) ChronoUnit.DAYS.between(fechaHoySimulada, fechaSalida);
        if (diasAnt < 0) {
            return "Error: la fecha de salida no puede ser anterior a la fecha simulada del sistema.";
        }

        double brutoPaquete = p.getPrecioPorPersona() * personas;
        double brutoServicios = calcularBrutoServicios(p, personas, lineas);
        double bruto = brutoPaquete + brutoServicios;

        int anio = fechaSalida.getYear();
        int reservasPrevias = contarReservasClienteEnAnio(documentoCliente, anio, -1);
        boolean frecuente = reservasPrevias >= 2;
        boolean anticipado = diasAnt > 60;
        boolean grupoGrande = personas > 10;

        double factor = 1.0;
        if (frecuente) {
            factor *= (1 - 0.12);
        }
        if (anticipado) {
            factor *= (1 - 0.08);
        }
        if (grupoGrande) {
            factor *= (1 - 0.10);
        }
        double promo = Math.max(0, Math.min(20, porcentajePromoCampana));
        if (promo > 0) {
            factor *= (1 - promo / 100.0);
        }

        double neto = bruto * factor;
        double descuento = bruto - neto;

        int id = siguienteIdReserva++;
        Reserva r = new Reserva(id, documentoCliente, codigoPaquete, personas, lineas,
                EstadoReserva.PENDIENTE, bruto, descuento, neto, diasAnt, promo, fechaSalida);
        reservas.agregarFinal(r);
        c.agregarReservaHistorial(id);
        p.agregarReservaHistorial(id);

        registrarVentasServiciosEnPila(id, p, personas, lineas);
        inscribirEnColasServiciosLimitados(documentoCliente, personas, id, lineas);

        return "Reserva #" + id + " creada en estado PENDIENTE. Monto total: $" + formatear(neto)
                + " (descuentos: $" + formatear(descuento) + ").";
    }

    public String confirmarReserva(int idReserva) {
        Reserva r = buscarReserva(idReserva);
        if (r == null) {
            return "Error: reserva no encontrada.";
        }
        if (r.getEstado() == EstadoReserva.CANCELADA) {
            return "Error: la reserva está cancelada.";
        }
        if (r.getEstado() == EstadoReserva.CONFIRMADA) {
            return "La reserva ya estaba confirmada.";
        }
        Paquete p = buscarPaquete(r.getCodigoPaquete());
        if (p == null) {
            return "Error interno: paquete inexistente.";
        }
        if (p.getPlazasDisponibles() < r.getCantidadPersonas()) {
            return "No hay plazas suficientes. La reserva permanece PENDIENTE. Plazas disponibles: "
                    + p.getPlazasDisponibles() + ".";
        }
        p.setPlazasDisponibles(p.getPlazasDisponibles() - r.getCantidadPersonas());
        r.setEstado(EstadoReserva.CONFIRMADA);
        return "Reserva #" + idReserva + " CONFIRMADA. Plazas disponibles ahora: " + p.getPlazasDisponibles() + ".";
    }

    public String cancelarReserva(int idReserva) {
        Reserva r = buscarReserva(idReserva);
        if (r == null) {
            return "Error: reserva no encontrada.";
        }
        if (r.getEstado() == EstadoReserva.CANCELADA) {
            return "La reserva ya estaba cancelada.";
        }
        Paquete p = buscarPaquete(r.getCodigoPaquete());
        long diasParaSalida = ChronoUnit.DAYS.between(fechaHoySimulada, r.getFechaSalida());
        double penalidadRetencion = 0;
        if (r.getEstado() == EstadoReserva.CONFIRMADA && diasParaSalida < 15) {
            penalidadRetencion = r.getMontoPagado() * 0.20;
        }
        double devolucion = r.getMontoPagado() - penalidadRetencion;
        if (r.getEstado() == EstadoReserva.CONFIRMADA && p != null) {
            p.setPlazasDisponibles(p.getPlazasDisponibles() + r.getCantidadPersonas());
        }
        r.setEstado(EstadoReserva.CANCELADA);
        r.setMontoPagado(0);

        return "Reserva #" + idReserva + " CANCELADA. Devolución aproximada al cliente: $"
                + formatear(devolucion)
                + (penalidadRetencion > 0 ? " (retención 20% por cancelación con menos de 15 días: $"
                + formatear(penalidadRetencion) + ")" : "");
    }

    public String registrarPago(int idReserva, MedioPago medio, double monto) {
        Reserva r = buscarReserva(idReserva);
        if (r == null) {
            return "Error: reserva no encontrada.";
        }
        if (r.getEstado() != EstadoReserva.CONFIRMADA) {
            return "Solo se registran pagos de reservas CONFIRMADAS.";
        }
        if (monto <= 0) {
            return "Monto inválido.";
        }
        r.setMedioPago(medio);
        r.setMontoPagado(r.getMontoPagado() + monto);
        int idx = medio.getIndice();
        conteoPagosPorMedio[idx]++;
        recaudadoPorMedio[idx] += monto;
        return "Pago registrado. Total pagado en la reserva: $" + formatear(r.getMontoPagado()) + ".";
    }

    public String agregarAListaEspera(String codPaquete, String fecha, String documento, int personas, int idReserva) {
        ListaEsperaPaqueteFecha lista = buscarOcrearListaEspera(codPaquete, fecha);
        lista.getCola().encolar(new ListaEsperaPaqueteFecha.EntradaListaEspera(documento, personas, idReserva));
        return "Cliente agregado a lista de espera para " + codPaquete + " fecha " + fecha + ".";
    }

    public void imprimirReportes() {
        int totalReservas = reservas.tamano();
        int confirmadas = contarPorEstado(EstadoReserva.CONFIRMADA);
        int pendientes = contarPorEstado(EstadoReserva.PENDIENTE);
        int canceladas = contarPorEstado(EstadoReserva.CANCELADA);

        System.out.println("=== REPORTES ECORUTAS ===");
        System.out.println("Fecha simulada del sistema: " + fechaHoySimulada);
        System.out.println();
        System.out.println("Total reservas registradas: " + totalReservas);
        System.out.println("Reservas confirmadas: " + confirmadas);
        System.out.println();

        System.out.println("Clientes registrados por género:");
        int[] porGenero = new int[3];
        contarClientesPorGenero(porGenero);
        System.out.println("  M: " + porGenero[0] + "  F: " + porGenero[1] + "  Otros: " + porGenero[2]);
        System.out.println();

        TotalesFacturacion tf = calcularTotalesFacturacion();
        System.out.println("Monto total facturado (reservas confirmadas): $" + formatear(tf.totalFacturado));
        System.out.println("  Parte paquetes (precio lista): $" + formatear(tf.totalPaquetes));
        System.out.println("  Parte servicios adicionales (precio lista): $" + formatear(tf.totalServicios));
        System.out.println();

        double totalMedios = 0;
        for (int i = 0; i < recaudadoPorMedio.length; i++) {
            totalMedios += recaudadoPorMedio[i];
        }
        System.out.println("Recaudado por medio de pago:");
        String[] nombres = {"Efectivo", "Tarjeta débito", "Tarjeta crédito", "Transferencia"};
        for (int i = 0; i < 4; i++) {
            double pct = totalMedios > 0 ? (recaudadoPorMedio[i] / totalMedios) * 100.0 : 0;
            System.out.println("  " + nombres[i] + ": $" + formatear(recaudadoPorMedio[i])
                    + " (" + String.format("%.2f", pct) + "% del recaudado por medios)");
        }
        System.out.print("  Pagos registrados por medio: ");
        for (int i = 0; i < 4; i++) {
            System.out.print(nombres[i] + "=" + conteoPagosPorMedio[i] + "  ");
        }
        System.out.println();
        System.out.println();

        System.out.println("Recaudado por destino y % sobre total facturado:");
        ListaEnlazada<String> destinos = new ListaEnlazada<>();
        ListaEnlazada<Double> montosDest = new ListaEnlazada<>();
        acumularPorDestino(destinos, montosDest);
        for (int i = 0; i < destinos.tamano(); i++) {
            double m = montosDest.obtener(i);
            double pct = tf.totalFacturado > 0 ? (m / tf.totalFacturado) * 100.0 : 0;
            System.out.println("  " + destinos.obtener(i) + ": $" + formatear(m)
                    + " (" + String.format("%.2f", pct) + "%)");
        }
        System.out.println();

        System.out.println("Monto por servicio adicional (lista, reservas confirmadas):");
        ListaEnlazada<String> codSer = new ListaEnlazada<>();
        ListaEnlazada<Double> monSer = new ListaEnlazada<>();
        acumularPorServicio(codSer, monSer);
        for (int i = 0; i < codSer.tamano(); i++) {
            ServicioAdicional s = buscarServicio(codSer.obtener(i));
            String nom = s != null ? s.getNombre() : codSer.obtener(i);
            System.out.println("  " + nom + ": $" + formatear(monSer.obtener(i)));
        }
        System.out.println();

        System.out.println("Monto total descuentos aplicados (todas las reservas): $"
                + formatear(sumaDescuentos()));
        System.out.println();

        MinMaxCliente mm = buscarMinMaxGastoCliente();
        if (mm != null) {
            System.out.println("Cliente que más gastó: " + mm.maxNombre + " (" + mm.maxDoc + ")  $"
                    + formatear(mm.maxMonto));
            System.out.println("Cliente que menos gastó: " + mm.minNombre + " (" + mm.minDoc + ")  $"
                    + formatear(mm.minMonto));
        } else {
            System.out.println("No hay datos suficientes de gasto por cliente (reservas confirmadas).");
        }
        System.out.println();

        int tr = confirmadas + pendientes + canceladas;
        if (tr > 0) {
            System.out.println("Estados reserva: confirmadas "
                    + String.format("%.2f", confirmadas * 100.0 / tr) + "% | pendientes "
                    + String.format("%.2f", pendientes * 100.0 / tr) + "% | canceladas "
                    + String.format("%.2f", canceladas * 100.0 / tr) + "%");
        }
        System.out.println();

        System.out.println("Ocupación por paquete (plazas ocupadas / totales):");
        Nodo<Paquete> np = paquetes.getCabeza();
        while (np != null) {
            Paquete p = np.dato;
            double occ = p.getPlazasTotales() > 0 ? (p.plazasOcupadas() * 100.0 / p.getPlazasTotales()) : 0;
            System.out.println("  " + p.getCodigo() + " " + p.getDestino() + ": "
                    + String.format("%.2f", occ) + "%");
            np = np.siguiente;
        }
        System.out.println();

        int nac = contarReservasTipoPaquete(Paquete.TipoPaquete.NACIONAL);
        int inter = contarReservasTipoPaquete(Paquete.TipoPaquete.INTERNACIONAL);
        int tt = nac + inter;
        if (tt > 0) {
            System.out.println("Reservas por tipo de paquete: nacional "
                    + String.format("%.2f", nac * 100.0 / tt) + "% | internacional "
                    + String.format("%.2f", inter * 100.0 / tt) + "%");
        }
        System.out.println();

        System.out.println("Estadísticas por rango de edad (titulares con reserva confirmada y pago > 0):");
        imprimirEstadisticasEdad();

        System.out.println();
        System.out.println("Solicitudes de atención pendientes: " + colaAtencion.tamano());
        System.out.println("Listas de espera por paquete/fecha:");
        Nodo<ListaEsperaPaqueteFecha> ne = listasEsperaPorFecha.getCabeza();
        if (ne == null) {
            System.out.println("  (ninguna)");
        }
        while (ne != null) {
            ListaEsperaPaqueteFecha le = ne.dato;
            System.out.println("  " + le.getCodigoPaquete() + " " + le.getFecha()
                    + ": " + le.getCola().tamano() + " en espera");
            ne = ne.siguiente;
        }

        System.out.println();
        System.out.println("Promedio de plazas vendidas por paquete (personas confirmadas / #paquetes): "
                + String.format("%.2f", promedioPlazasVendidasPorPaquete()));

        int resConServ = contarReservasConServicio();
        int totR = totalReservas > 0 ? totalReservas : 1;
        System.out.println("Reservas con al menos un servicio adicional: "
                + String.format("%.2f", resConServ * 100.0 / totR) + "%");

        System.out.println();
        System.out.println("--- Últimas ventas de servicios (10) ---");
        imprimirMuestraPila(10);
    }

    public void imprimirClientes() {
        Nodo<Cliente> n = clientes.getCabeza();
        if (n == null) {
            System.out.println("(sin clientes)");
            return;
        }
        while (n != null) {
            Cliente c = n.dato;
            System.out.println(c.getDocumento() + " | " + c.getNombre() + " | " + c.getTipoCliente());
            n = n.siguiente;
        }
    }

    public void imprimirPaquetes() {
        Nodo<Paquete> n = paquetes.getCabeza();
        if (n == null) {
            System.out.println("(sin paquetes)");
            return;
        }
        while (n != null) {
            Paquete p = n.dato;
            String linea = p.getCodigo() + " | " + p.getDestino() + " | " + p.getTipo()
                    + " | plazas disp: " + p.getPlazasDisponibles();
            if (p.getFechaSalidaFija() != null) {
                linea = linea + " | salida fija: " + p.getFechaSalidaFija();
            }
            System.out.println(linea);
            n = n.siguiente;
        }
    }

    public void imprimirServiciosCatalogo() {
        Nodo<ServicioAdicional> n = serviciosAdicionales.getCabeza();
        if (n == null) {
            System.out.println("(sin servicios)");
            return;
        }
        while (n != null) {
            ServicioAdicional s = n.dato;
            String linea = s.getCodigo() + " | " + s.getNombre() + " | " + s.getCategoria()
                    + " | $" + formatear(s.getPrecioUnitario())
                    + " | " + s.getEstado() + " | disp: " + (s.isDisponible() ? "sí" : "no");
            if (s.getCupoMaxCola() > 0) {
                linea = linea + " | cupo: " + s.getCupoMaxCola();
            }
            System.out.println(linea);
            n = n.siguiente;
        }
    }

    public void imprimirReservas() {
        Nodo<Reserva> n = reservas.getCabeza();
        if (n == null) {
            System.out.println("(sin reservas)");
            return;
        }
        while (n != null) {
            Reserva r = n.dato;
            System.out.println("#" + r.getId() + " | " + r.getDocumentoCliente()
                    + " | " + r.getCodigoPaquete() + " | pers " + r.getCantidadPersonas()
                    + " | " + r.getEstado() + " | total $" + formatear(r.getMontoTotal())
                    + " | salida " + r.getFechaSalida());
            n = n.siguiente;
        }
    }

    private ListaEsperaPaqueteFecha buscarOcrearListaEspera(String codPaquete, String fecha) {
        Nodo<ListaEsperaPaqueteFecha> n = listasEsperaPorFecha.getCabeza();
        while (n != null) {
            if (n.dato.mismaClave(codPaquete, fecha)) {
                return n.dato;
            }
            n = n.siguiente;
        }
        ListaEsperaPaqueteFecha nueva = new ListaEsperaPaqueteFecha(codPaquete, fecha);
        listasEsperaPorFecha.agregarFinal(nueva);
        return nueva;
    }

    private void registrarVentasServiciosEnPila(int idReserva, Paquete p, int personas,
                                                ListaEnlazada<LineaServicioReserva> lineas) {
        Nodo<LineaServicioReserva> n = lineas.getCabeza();
        while (n != null) {
            LineaServicioReserva lin = n.dato;
            ServicioAdicional s = buscarServicio(lin.getCodigoServicio());
            if (s != null) {
                double montoLinea = montoLineaServicio(p, personas, s, lin.getCantidad());
                pilaVentasServicios.apilar(new RegistroVentaServicio(idReserva, s.getCodigo(),
                        lin.getCantidad(), montoLinea));
            }
            n = n.siguiente;
        }
    }

    private String validarColasServiciosLimitados(String doc, int personasReserva,
                                                  ListaEnlazada<LineaServicioReserva> lineas) {
        Nodo<LineaServicioReserva> n = lineas.getCabeza();
        while (n != null) {
            LineaServicioReserva lin = n.dato;
            ServicioAdicional s = buscarServicio(lin.getCodigoServicio());
            if (s == null) {
                return "Error: servicio " + lin.getCodigoServicio() + " no existe en el catálogo.";
            }
            if (!s.estaOperativo()) {
                return "Error: el servicio " + s.getNombre() + " no está disponible (estado: "
                        + s.getEstado() + ").";
            }
            if (s.getCupoMaxCola() > 0) {
                int personasInscripcion = personasReserva * Math.max(1, lin.getCantidad());
                if (s.getColaInscripciones().tamano() + personasInscripcion > s.getCupoMaxCola()) {
                    return "Error: cupo de inscripción agotado para " + s.getNombre()
                            + " (máximo " + s.getCupoMaxCola() + " personas).\n"
                            + "Alternativas sugeridas: " + sugerirServiciosAlternativos(s.getCodigo());
                }
            }
            n = n.siguiente;
        }
        return null;
    }

    private void inscribirEnColasServiciosLimitados(String doc, int personas, int idReserva,
                                                    ListaEnlazada<LineaServicioReserva> lineas) {
        Nodo<LineaServicioReserva> n = lineas.getCabeza();
        while (n != null) {
            LineaServicioReserva lin = n.dato;
            ServicioAdicional s = buscarServicio(lin.getCodigoServicio());
            if (s != null && s.getCupoMaxCola() > 0) {
                int pers = personas * Math.max(1, lin.getCantidad());
                s.getColaInscripciones().encolar(
                        new ServicioAdicional.InscripcionServicioCupo(doc, pers, idReserva));
            }
            n = n.siguiente;
        }
    }

    private String sugerirServiciosAlternativos(String codigoExcluido) {
        String texto = "";
        boolean primero = true;
        Nodo<ServicioAdicional> n = serviciosAdicionales.getCabeza();
        while (n != null) {
            ServicioAdicional s = n.dato;
            if (!s.getCodigo().equals(codigoExcluido) && s.getCupoMaxCola() == 0) {
                if (!primero) {
                    texto = texto + ", ";
                }
                texto = texto + s.getNombre() + " (" + s.getCodigo() + ")";
                primero = false;
            }
            n = n.siguiente;
        }
        if (texto.length() == 0) {
            return "ninguno sin cupo limitado.";
        }
        return texto;
    }

    private void imprimirMuestraPila(int max) {
        Pila<RegistroVentaServicio> aux = new Pila<>();
        int c = 0;
        while (!pilaVentasServicios.estaVacia() && c < max) {
            RegistroVentaServicio r = pilaVentasServicios.desapilar();
            aux.apilar(r);
            System.out.println("  Reserva #" + r.getIdReserva() + " servicio " + r.getCodigoServicio()
                    + " cant " + r.getCantidad() + " monto $" + formatear(r.getMontoLinea()));
            c++;
        }
        while (!aux.estaVacia()) {
            pilaVentasServicios.apilar(aux.desapilar());
        }
        if (c == 0) {
            System.out.println("  (sin registros)");
        }
    }

    private void imprimirEstadisticasEdad() {
        int[] n = new int[4];
        double[] m = new double[4];
        Nodo<Reserva> nr = reservas.getCabeza();
        while (nr != null) {
            Reserva r = nr.dato;
            if (r.getEstado() == EstadoReserva.CONFIRMADA && r.getMontoPagado() > 0) {
                Cliente c = buscarCliente(r.getDocumentoCliente());
                if (c != null) {
                    int e = c.getEdad();
                    int idx;
                    if (e < 18) {
                        idx = 0;
                    } else if (e <= 40) {
                        idx = 1;
                    } else if (e <= 65) {
                        idx = 2;
                    } else {
                        idx = 3;
                    }
                    n[idx]++;
                    m[idx] += r.getMontoTotal();
                }
            }
            nr = nr.siguiente;
        }
        String[] lbl = {"<18", "18-40", "41-65", ">65"};
        for (int i = 0; i < 4; i++) {
            System.out.println("  " + lbl[i] + ": clientes=" + n[i]
                    + "  monto total reservas=$" + formatear(m[i]));
        }
    }

    private double promedioPlazasVendidasPorPaquete() {
        int totalPersonas = 0;
        Nodo<Reserva> n = reservas.getCabeza();
        while (n != null) {
            if (n.dato.getEstado() == EstadoReserva.CONFIRMADA) {
                totalPersonas += n.dato.getCantidadPersonas();
            }
            n = n.siguiente;
        }
        int np = paquetes.tamano();
        return np == 0 ? 0 : (double) totalPersonas / np;
    }

    private int contarReservasConServicio() {
        int c = 0;
        Nodo<Reserva> n = reservas.getCabeza();
        while (n != null) {
            if (n.dato.getServiciosAdicionales().tamano() > 0) {
                c++;
            }
            n = n.siguiente;
        }
        return c;
    }

    private int contarReservasTipoPaquete(Paquete.TipoPaquete tipo) {
        int c = 0;
        Nodo<Reserva> n = reservas.getCabeza();
        while (n != null) {
            Paquete p = buscarPaquete(n.dato.getCodigoPaquete());
            if (p != null && p.getTipo() == tipo) {
                c++;
            }
            n = n.siguiente;
        }
        return c;
    }

    private double sumaDescuentos() {
        double s = 0;
        Nodo<Reserva> n = reservas.getCabeza();
        while (n != null) {
            s += n.dato.getMontoDescuento();
            n = n.siguiente;
        }
        return s;
    }

    private static class TotalesFacturacion {
        double totalFacturado;
        double totalPaquetes;
        double totalServicios;
    }

    private TotalesFacturacion calcularTotalesFacturacion() {
        TotalesFacturacion t = new TotalesFacturacion();
        Nodo<Reserva> n = reservas.getCabeza();
        while (n != null) {
            Reserva r = n.dato;
            if (r.getEstado() == EstadoReserva.CONFIRMADA) {
                Paquete p = buscarPaquete(r.getCodigoPaquete());
                if (p != null) {
                    double paq = p.getPrecioPorPersona() * r.getCantidadPersonas();
                    double ser = calcularBrutoServicios(p, r.getCantidadPersonas(), r.getServiciosAdicionales());
                    t.totalPaquetes += paq;
                    t.totalServicios += ser;
                    t.totalFacturado += r.getMontoTotal();
                }
            }
            n = n.siguiente;
        }
        return t;
    }

    private void acumularPorDestino(ListaEnlazada<String> destinos, ListaEnlazada<Double> montos) {
        Nodo<Reserva> n = reservas.getCabeza();
        while (n != null) {
            Reserva r = n.dato;
            if (r.getEstado() == EstadoReserva.CONFIRMADA) {
                Paquete p = buscarPaquete(r.getCodigoPaquete());
                if (p != null) {
                    agregarOsumar(destinos, montos, p.getDestino(), r.getMontoTotal());
                }
            }
            n = n.siguiente;
        }
    }

    private void acumularPorServicio(ListaEnlazada<String> codigos, ListaEnlazada<Double> montos) {
        Nodo<Reserva> n = reservas.getCabeza();
        while (n != null) {
            Reserva r = n.dato;
            if (r.getEstado() == EstadoReserva.CONFIRMADA) {
                Paquete p = buscarPaquete(r.getCodigoPaquete());
                if (p != null) {
                    Nodo<LineaServicioReserva> ln = r.getServiciosAdicionales().getCabeza();
                    while (ln != null) {
                        LineaServicioReserva lin = ln.dato;
                        ServicioAdicional s = buscarServicio(lin.getCodigoServicio());
                        if (s != null) {
                            double m = montoLineaServicio(p, r.getCantidadPersonas(), s, lin.getCantidad());
                            agregarOsumar(codigos, montos, s.getCodigo(), m);
                        }
                        ln = ln.siguiente;
                    }
                }
            }
            n = n.siguiente;
        }
    }

    private void agregarOsumar(ListaEnlazada<String> claves, ListaEnlazada<Double> vals, String clave, double monto) {
        int idx = indiceClave(claves, clave);
        if (idx < 0) {
            claves.agregarFinal(clave);
            vals.agregarFinal(monto);
        } else {
            vals.establecer(idx, vals.obtener(idx) + monto);
        }
    }

    private int indiceClave(ListaEnlazada<String> claves, String clave) {
        for (int i = 0; i < claves.tamano(); i++) {
            if (claves.obtener(i).equals(clave)) {
                return i;
            }
        }
        return -1;
    }

    private static class MinMaxCliente {
        String maxDoc;
        String maxNombre;
        double maxMonto;
        String minDoc;
        String minNombre;
        double minMonto;
    }

    private MinMaxCliente buscarMinMaxGastoCliente() {
        ListaEnlazada<String> docs = new ListaEnlazada<>();
        ListaEnlazada<Double> gastos = new ListaEnlazada<>();
        Nodo<Reserva> n = reservas.getCabeza();
        while (n != null) {
            Reserva r = n.dato;
            if (r.getEstado() == EstadoReserva.CONFIRMADA) {
                agregarOsumar(docs, gastos, r.getDocumentoCliente(), r.getMontoTotal());
            }
            n = n.siguiente;
        }
        if (docs.tamano() == 0) {
            return null;
        }
        int imax = 0;
        int imin = 0;
        for (int i = 1; i < docs.tamano(); i++) {
            double g = gastos.obtener(i);
            if (g > gastos.obtener(imax)) {
                imax = i;
            }
            if (g < gastos.obtener(imin)) {
                imin = i;
            }
        }
        MinMaxCliente mm = new MinMaxCliente();
        mm.maxDoc = docs.obtener(imax);
        mm.minDoc = docs.obtener(imin);
        mm.maxMonto = gastos.obtener(imax);
        mm.minMonto = gastos.obtener(imin);
        Cliente cmax = buscarCliente(mm.maxDoc);
        Cliente cmin = buscarCliente(mm.minDoc);
        mm.maxNombre = cmax != null ? cmax.getNombre() : mm.maxDoc;
        mm.minNombre = cmin != null ? cmin.getNombre() : mm.minDoc;
        return mm;
    }

    private int contarPorEstado(EstadoReserva e) {
        int c = 0;
        Nodo<Reserva> n = reservas.getCabeza();
        while (n != null) {
            if (n.dato.getEstado() == e) {
                c++;
            }
            n = n.siguiente;
        }
        return c;
    }

    private void contarClientesPorGenero(int[] salidaMFO) {
        Nodo<Cliente> n = clientes.getCabeza();
        while (n != null) {
            String g = n.dato.getGenero();
            if (g != null && g.equalsIgnoreCase("M")) {
                salidaMFO[0]++;
            } else if (g != null && g.equalsIgnoreCase("F")) {
                salidaMFO[1]++;
            } else {
                salidaMFO[2]++;
            }
            n = n.siguiente;
        }
    }

    private int contarReservasClienteEnAnio(String documento, int anio, int excluirId) {
        int c = 0;
        Nodo<Reserva> n = reservas.getCabeza();
        while (n != null) {
            Reserva r = n.dato;
            if (r.getId() != excluirId
                    && r.getDocumentoCliente().equals(documento)
                    && r.getFechaSalida().getYear() == anio
                    && r.getEstado() != EstadoReserva.CANCELADA) {
                c++;
            }
            n = n.siguiente;
        }
        return c;
    }

    private boolean existeReservaActivaDuplicada(String doc, String codPaquete, LocalDate fecha) {
        Nodo<Reserva> n = reservas.getCabeza();
        while (n != null) {
            Reserva r = n.dato;
            if (r.getDocumentoCliente().equals(doc)
                    && r.getCodigoPaquete().equals(codPaquete)
                    && r.getFechaSalida().equals(fecha)
                    && (r.getEstado() == EstadoReserva.PENDIENTE || r.getEstado() == EstadoReserva.CONFIRMADA)) {
                return true;
            }
            n = n.siguiente;
        }
        return false;
    }

    private double calcularBrutoServicios(Paquete p, int personas, ListaEnlazada<LineaServicioReserva> lineas) {
        double t = 0;
        Nodo<LineaServicioReserva> n = lineas.getCabeza();
        while (n != null) {
            ServicioAdicional s = buscarServicio(n.dato.getCodigoServicio());
            if (s != null) {
                t += montoLineaServicio(p, personas, s, n.dato.getCantidad());
            }
            n = n.siguiente;
        }
        return t;
    }

    private double montoLineaServicio(Paquete p, int personas, ServicioAdicional s, int cantidad) {
        int c = Math.max(1, cantidad);
        switch (s.getModo()) {
            case POR_PERSONA:
                return s.getPrecioUnitario() * personas * c;
            case POR_PERSONA_POR_DIA:
                return s.getPrecioUnitario() * personas * p.getDuracionDias() * c;
            case POR_DIA_GRUPO:
                return s.getPrecioUnitario() * p.getDuracionDias() * c;
            case POR_TRAYECTO:
                return s.getPrecioUnitario() * c;
            default:
                return 0;
        }
    }

    private Cliente buscarCliente(String documento) {
        Nodo<Cliente> n = clientes.getCabeza();
        while (n != null) {
            if (n.dato.getDocumento().equals(documento)) {
                return n.dato;
            }
            n = n.siguiente;
        }
        return null;
    }

    private Paquete buscarPaquete(String codigo) {
        Nodo<Paquete> n = paquetes.getCabeza();
        while (n != null) {
            if (n.dato.getCodigo().equals(codigo)) {
                return n.dato;
            }
            n = n.siguiente;
        }
        return null;
    }

    private ServicioAdicional buscarServicio(String codigo) {
        Nodo<ServicioAdicional> n = serviciosAdicionales.getCabeza();
        while (n != null) {
            if (n.dato.getCodigo().equalsIgnoreCase(codigo)) {
                return n.dato;
            }
            n = n.siguiente;
        }
        return null;
    }

    private Reserva buscarReserva(int id) {
        Nodo<Reserva> n = reservas.getCabeza();
        while (n != null) {
            if (n.dato.getId() == id) {
                return n.dato;
            }
            n = n.siguiente;
        }
        return null;
    }


    private AsociacionPaqueteServicio buscarAsociacionPaqueteServicio(String codPaquete, String codServicio) {
        Nodo<AsociacionPaqueteServicio> n = serviciosPorPaquete.getCabeza();
        while (n != null) {
            if (n.dato.mismaClave(codPaquete, codServicio)) {
                return n.dato;
            }
            n = n.siguiente;
        }
        return null;
    }

    private boolean servicioAsociadoAPaquete(String codigoServicio) {
        Nodo<AsociacionPaqueteServicio> n = serviciosPorPaquete.getCabeza();
        while (n != null) {
            if (n.dato.getCodigoServicio().equalsIgnoreCase(codigoServicio)) {
                return true;
            }
            n = n.siguiente;
        }
        return false;
    }

    private boolean servicioEnUsoEnReservasActivas(String codigoServicio) {
        Nodo<Reserva> n = reservas.getCabeza();
        while (n != null) {
            Reserva r = n.dato;
            if (r.getEstado() != EstadoReserva.CANCELADA) {
                Nodo<LineaServicioReserva> ln = r.getServiciosAdicionales().getCabeza();
                while (ln != null) {
                    if (ln.dato.getCodigoServicio().equalsIgnoreCase(codigoServicio)) {
                        return true;
                    }
                    ln = ln.siguiente;
                }
            }
            n = n.siguiente;
        }
        return false;
    }


    public Cliente[] snapshotClientes() {
        return snapshotDesdeLista(clientes);
    }

    public Paquete[] snapshotPaquetes() {
        return snapshotDesdeLista(paquetes);
    }

    public ServicioAdicional[] snapshotServicios() {
        return snapshotDesdeLista(serviciosAdicionales);
    }

    public Reserva[] snapshotReservas() {
        return snapshotDesdeLista(reservas);
    }

    @SuppressWarnings("unchecked")
    private <T> T[] snapshotDesdeLista(ListaEnlazada<T> lista) {
        int n = lista.tamano();
        Nodo<T> node = lista.getCabeza();
        if (n == 0 || node == null) {
            return (T[]) new Object[0];
        }
        T[] arr = (T[]) java.lang.reflect.Array.newInstance(node.dato.getClass(), n);
        int i = 0;
        while (node != null && i < n) {
            arr[i++] = node.dato;
            node = node.siguiente;
        }
        return arr;
    }

    private static String formatear(double v) {
        return String.format("%.0f", v);
    }
}
