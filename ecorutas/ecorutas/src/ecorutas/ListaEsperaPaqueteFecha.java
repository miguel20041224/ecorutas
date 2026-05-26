package ecorutas;

public class ListaEsperaPaqueteFecha {
    private final String codigoPaquete;
    private final String fecha;
    private final Cola<EntradaListaEspera> cola;

    public ListaEsperaPaqueteFecha(String codigoPaquete, String fecha) {
        this.codigoPaquete = codigoPaquete;
        this.fecha = fecha;
        this.cola = new Cola<>();
    }

    public String getCodigoPaquete() {
        return codigoPaquete;
    }

    public String getFecha() {
        return fecha;
    }

    public Cola<EntradaListaEspera> getCola() {
        return cola;
    }

    public boolean mismaClave(String codPaquete, String fechaSalida) {
        return codigoPaquete.equals(codPaquete) && fecha.equals(fechaSalida);
    }

    public static class EntradaListaEspera {
        public final String documentoCliente;
        public final int personas;
        public final int idReserva;

        public EntradaListaEspera(String documentoCliente, int personas, int idReserva) {
            this.documentoCliente = documentoCliente;
            this.personas = personas;
            this.idReserva = idReserva;
        }
    }
}
