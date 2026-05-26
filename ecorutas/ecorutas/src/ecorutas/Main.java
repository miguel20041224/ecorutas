package ecorutas;

import java.time.LocalDate;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        AgenciaEcorutas agencia = new AgenciaEcorutas();

        boolean salir = false;
        while (!salir) {
            System.out.println("\n===== ECORUTAS =====");
            System.out.println("Fecha simulada hoy: " + agencia.getFechaHoySimulada());
            System.out.println("1. Registrar cliente");
            System.out.println("2. Registrar paquete");
            System.out.println("3. Ver catálogos (clientes, paquetes, servicios, reservas)");
            System.out.println("4. Crear reserva");
            System.out.println("5. Confirmar reserva");
            System.out.println("6. Cancelar reserva");
            System.out.println("7. Registrar pago");
            System.out.println("8. Registrar solicitud de atención");
            System.out.println("9. Atender siguiente solicitud");
            System.out.println("10. Agregar a lista de espera (paquete con fecha)");
            System.out.println("11. Cambiar fecha simulada del sistema");
            System.out.println("12. Ver reportes");
            System.out.println("0. Salir");
            System.out.print("Opción: ");
            String op = sc.nextLine().trim();
            switch (op) {
                case "1":
                    registrarCliente(sc, agencia);
                    break;
                case "2":
                    registrarPaquete(sc, agencia);
                    break;
                case "3":
                    System.out.println("--- CLIENTES ---");
                    agencia.imprimirClientes();
                    System.out.println("--- PAQUETES ---");
                    agencia.imprimirPaquetes();
                    System.out.println("--- SERVICIOS ---");
                    agencia.imprimirServiciosCatalogo();
                    System.out.println("--- RESERVAS ---");
                    agencia.imprimirReservas();
                    break;
                case "4":
                    crearReservaMenu(sc, agencia);
                    break;
                case "5":
                    System.out.print("ID reserva: ");
                    confirmar(sc, agencia);
                    break;
                case "6":
                    System.out.print("ID reserva: ");
                    cancelar(sc, agencia);
                    break;
                case "7":
                    registrarPagoMenu(sc, agencia);
                    break;
                case "8":
                    encolarAtencionMenu(sc, agencia);
                    break;
                case "9":
                    System.out.println(agencia.atenderSiguienteSolicitud());
                    break;
                case "10":
                    listaEsperaMenu(sc, agencia);
                    break;
                case "11":
                    System.out.print("Nueva fecha (AAAA-MM-DD): ");
                    try {
                        agencia.setFechaHoySimulada(LocalDate.parse(sc.nextLine().trim()));
                        System.out.println("Fecha actualizada.");
                    } catch (Exception e) {
                        System.out.println("Fecha inválida.");
                    }
                    break;
                case "12":
                    agencia.imprimirReportes();
                    break;
                case "0":
                    salir = true;
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }
        System.out.println("Fin del programa.");
    }

    private static void registrarCliente(Scanner sc, AgenciaEcorutas agencia) {
        System.out.print("Documento: ");
        String doc = sc.nextLine().trim();
        System.out.print("Nombre: ");
        String nom = sc.nextLine().trim();
        System.out.print("Edad: ");
        int edad = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Género (M/F/otro): ");
        String gen = sc.nextLine().trim();
        System.out.print("Teléfono: ");
        String tel = sc.nextLine().trim();
        System.out.print("Correo: ");
        String cor = sc.nextLine().trim();
        System.out.print("Tipo cliente (1=Particular 2=Empresa): ");
        int t = Integer.parseInt(sc.nextLine().trim());
        Cliente.TipoCliente tipo = t == 2 ? Cliente.TipoCliente.EMPRESA : Cliente.TipoCliente.PARTICULAR;
        System.out.println(agencia.crearCliente(doc, nom, edad, gen, tel, cor, tipo));
    }

    private static void registrarPaquete(Scanner sc, AgenciaEcorutas agencia) {
        System.out.print("Código: ");
        String cod = sc.nextLine().trim();
        System.out.print("Destino: ");
        String dest = sc.nextLine().trim();
        System.out.print("Duración días: ");
        int dias = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Tipo (1=Nacional 2=Internacional): ");
        int tt = Integer.parseInt(sc.nextLine().trim());
        Paquete.TipoPaquete tipo = tt == 2 ? Paquete.TipoPaquete.INTERNACIONAL : Paquete.TipoPaquete.NACIONAL;
        System.out.print("Precio por persona: ");
        double precio = Double.parseDouble(sc.nextLine().trim());
        System.out.print("Plazas totales: ");
        int plazas = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Fecha salida fija (AAAA-MM-DD o vacío): ");
        String ff = sc.nextLine().trim();
        System.out.println(agencia.crearPaquete(cod, dest, dias, tipo, precio, plazas, ff));
    }

    private static void crearReservaMenu(Scanner sc, AgenciaEcorutas agencia) {
        System.out.print("Documento cliente: ");
        String doc = sc.nextLine().trim();
        System.out.print("Código paquete: ");
        String codp = sc.nextLine().trim();
        System.out.print("Cantidad personas: ");
        int pers = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Fecha salida (AAAA-MM-DD): ");
        LocalDate fecha = LocalDate.parse(sc.nextLine().trim());
        System.out.print("% promoción campaña (0-20): ");
        double promo = Double.parseDouble(sc.nextLine().trim());

        ListaEnlazada<LineaServicioReserva> lineas = new ListaEnlazada<>();
        System.out.println("Servicios adicionales (código vacío para terminar). Use códigos registrados en el catálogo.");
        while (true) {
            System.out.print("Código servicio (vacío=fin): ");
            String cs = sc.nextLine().trim();
            if (cs.isEmpty()) {
                break;
            }
            System.out.print("Cantidad (trayectos/guías/etc., mín 1): ");
            int cant = Integer.parseInt(sc.nextLine().trim());
            lineas.agregarFinal(new LineaServicioReserva(cs.toUpperCase(), Math.max(1, cant)));
        }
        System.out.println(agencia.crearReserva(doc, codp, pers, lineas, fecha, promo));
    }

    private static void confirmar(Scanner sc, AgenciaEcorutas agencia) {
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.println(agencia.confirmarReserva(id));
    }

    private static void cancelar(Scanner sc, AgenciaEcorutas agencia) {
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.println(agencia.cancelarReserva(id));
    }

    private static void registrarPagoMenu(Scanner sc, AgenciaEcorutas agencia) {
        System.out.print("ID reserva: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.println("Medio: 1=Efectivo 2=Débito 3=Crédito 4=Transferencia");
        int m = Integer.parseInt(sc.nextLine().trim());
        MedioPago mp = MedioPago.desdeOpcion(m);
        if (mp == null) {
            System.out.println("Medio inválido.");
            return;
        }
        System.out.print("Monto a registrar: ");
        double mon = Double.parseDouble(sc.nextLine().trim());
        System.out.println(agencia.registrarPago(id, mp, mon));
    }

    private static void encolarAtencionMenu(Scanner sc, AgenciaEcorutas agencia) {
        System.out.println("Tipo: 1=Consulta reserva 2=Confirmar 3=Cancelar 4=Otro");
        int t = Integer.parseInt(sc.nextLine().trim());
        SolicitudAtencion.Tipo tipo;
        switch (t) {
            case 1:
                tipo = SolicitudAtencion.Tipo.CONSULTA_RESERVA;
                break;
            case 2:
                tipo = SolicitudAtencion.Tipo.CONFIRMAR_RESERVA;
                break;
            case 3:
                tipo = SolicitudAtencion.Tipo.CANCELAR_RESERVA;
                break;
            default:
                tipo = SolicitudAtencion.Tipo.OTRO;
        }
        System.out.print("Descripción: ");
        String desc = sc.nextLine().trim();
        System.out.print("ID reserva (-1 si no aplica): ");
        int idr = Integer.parseInt(sc.nextLine().trim());
        System.out.println(agencia.encolarAtencion(new SolicitudAtencion(tipo, desc, idr)));
    }

    private static void menuServicios(Scanner sc, AgenciaEcorutas agencia) {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- SERVICIOS TURÍSTICOS ---");
            System.out.println("1. Registrar servicio");
            System.out.println("2. Actualizar servicio");
            System.out.println("3. Eliminar servicio");
            System.out.println("4. Ver catálogo de servicios");
            System.out.println("5. Asociar servicio a paquete");
            System.out.println("6. Desasociar servicio de paquete");
            System.out.println("7. Ver servicios de un paquete");
            System.out.println("0. Volver");
            System.out.print("Opción: ");
            String op = sc.nextLine().trim();
            switch (op) {
                case "1":
                    registrarServicio(sc, agencia);
                    break;
                case "2":
                    actualizarServicioMenu(sc, agencia);
                    break;
                case "3":
                    System.out.print("Código servicio: ");
                    System.out.println(agencia.eliminarServicio(sc.nextLine().trim()));
                    break;
                case "4":
                    agencia.imprimirServiciosCatalogo();
                    break;
                case "5":
                    asociarServicioPaqueteMenu(sc, agencia);
                    break;
                case "6":
                    System.out.print("Código paquete: ");
                    String cp = sc.nextLine().trim();
                    System.out.print("Código servicio: ");
                    String cs = sc.nextLine().trim();
                    System.out.println(agencia.desasociarServicioDePaquete(cp, cs));
                    break;
                case "7":
                    System.out.print("Código paquete: ");
                    agencia.imprimirServiciosDePaquete(sc.nextLine().trim());
                    break;
                case "0":
                    volver = true;
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }
    }

    private static void registrarServicio(Scanner sc, AgenciaEcorutas agencia) {
        System.out.print("Código: ");
        String cod = sc.nextLine().trim();
        System.out.print("Nombre: ");
        String nom = sc.nextLine().trim();
        System.out.print("Precio unitario: ");
        double precio = Double.parseDouble(sc.nextLine().trim());
        System.out.println("Modo cálculo: 1=Por persona 2=Por persona/día 3=Por día grupo 4=Por trayecto");
        ServicioAdicional.ModoCalculo modo = modoDesdeOpcion(Integer.parseInt(sc.nextLine().trim()));
        System.out.print("Cupo máximo cola (0=sin límite): ");
        int cupo = Integer.parseInt(sc.nextLine().trim());
        CategoriaServicio cat = leerCategoria(sc);
        System.out.println("Estado: 1=Activo 2=Inactivo 3=Suspendido");
        EstadoServicio est = estadoDesdeOpcion(Integer.parseInt(sc.nextLine().trim()));
        System.out.print("Disponible (s/n): ");
        boolean disp = sc.nextLine().trim().equalsIgnoreCase("s");
        System.out.println(agencia.crearServicio(cod, nom, precio, modo, cupo, cat, est, disp));
    }

    private static void actualizarServicioMenu(Scanner sc, AgenciaEcorutas agencia) {
        System.out.print("Código servicio: ");
        String cod = sc.nextLine().trim();
        System.out.print("Nuevo nombre (vacío=mantener): ");
        String nom = sc.nextLine().trim();
        System.out.print("Nuevo precio (-1=mantener): ");
        double precio = Double.parseDouble(sc.nextLine().trim());
        System.out.println("Modo: 0=mantener 1=Por persona 2=Por persona/día 3=Por día grupo 4=Por trayecto");
        int modoOp = Integer.parseInt(sc.nextLine().trim());
        ServicioAdicional.ModoCalculo modo = modoOp == 0 ? null : modoDesdeOpcion(modoOp);
        System.out.print("Cupo (-1=mantener): ");
        int cupo = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Categoría 0=mantener o elegir (1-8): ");
        String catLine = sc.nextLine().trim();
        CategoriaServicio cat = catLine.isEmpty() || "0".equals(catLine)
                ? null : categoriaDesdeOpcion(Integer.parseInt(catLine));
        System.out.println("Estado 0=mantener 1=Activo 2=Inactivo 3=Suspendido");
        int estOp = Integer.parseInt(sc.nextLine().trim());
        EstadoServicio est = estOp == 0 ? null : estadoDesdeOpcion(estOp);
        System.out.print("Disponible (s/n/vacío=mantener): ");
        String dispLine = sc.nextLine().trim();
        Boolean disp = dispLine.isEmpty() ? null : dispLine.equalsIgnoreCase("s");
        System.out.println(agencia.actualizarServicio(cod,
                nom.isEmpty() ? null : nom,
                precio < 0 ? -1 : precio,
                modo, cupo < 0 ? -1 : cupo, cat, est, disp));
    }

    private static void asociarServicioPaqueteMenu(Scanner sc, AgenciaEcorutas agencia) {
        System.out.print("Código paquete: ");
        String cp = sc.nextLine().trim();
        System.out.print("Código servicio: ");
        String cs = sc.nextLine().trim();
        System.out.print("Cantidad: ");
        int cant = Integer.parseInt(sc.nextLine().trim());
        System.out.print("¿Incluido en precio base del paquete? (s/n): ");
        boolean incl = sc.nextLine().trim().equalsIgnoreCase("s");
        System.out.println(agencia.asociarServicioAPaquete(cp, cs, cant, incl));
    }

    private static ServicioAdicional.ModoCalculo modoDesdeOpcion(int op) {
        switch (op) {
            case 2:
                return ServicioAdicional.ModoCalculo.POR_PERSONA_POR_DIA;
            case 3:
                return ServicioAdicional.ModoCalculo.POR_DIA_GRUPO;
            case 4:
                return ServicioAdicional.ModoCalculo.POR_TRAYECTO;
            default:
                return ServicioAdicional.ModoCalculo.POR_PERSONA;
        }
    }

    private static CategoriaServicio leerCategoria(Scanner sc) {
        System.out.println("Categoría: 1=Hospedaje 2=Transporte 3=Alimentación 4=Guía 5=Seguro 6=Actividad 7=Tour 8=Otro");
        return categoriaDesdeOpcion(Integer.parseInt(sc.nextLine().trim()));
    }

    private static CategoriaServicio categoriaDesdeOpcion(int op) {
        switch (op) {
            case 1:
                return CategoriaServicio.HOSPEDAJE;
            case 2:
                return CategoriaServicio.TRANSPORTE;
            case 3:
                return CategoriaServicio.ALIMENTACION;
            case 4:
                return CategoriaServicio.GUIA_TURISTICO;
            case 5:
                return CategoriaServicio.SEGURO;
            case 6:
                return CategoriaServicio.ACTIVIDAD;
            case 7:
                return CategoriaServicio.TOUR;
            default:
                return CategoriaServicio.OTRO;
        }
    }

    private static EstadoServicio estadoDesdeOpcion(int op) {
        switch (op) {
            case 2:
                return EstadoServicio.INACTIVO;
            case 3:
                return EstadoServicio.SUSPENDIDO;
            default:
                return EstadoServicio.ACTIVO;
        }
    }

    private static void listaEsperaMenu(Scanner sc, AgenciaEcorutas agencia) {
        System.out.print("Código paquete: ");
        String cod = sc.nextLine().trim();
        System.out.print("Fecha (AAAA-MM-DD): ");
        String f = sc.nextLine().trim();
        System.out.print("Documento cliente: ");
        String doc = sc.nextLine().trim();
        System.out.print("Personas: ");
        int p = Integer.parseInt(sc.nextLine().trim());
        System.out.print("ID reserva asociada: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.println(agencia.agregarAListaEspera(cod, f, doc, p, id));
    }
}
