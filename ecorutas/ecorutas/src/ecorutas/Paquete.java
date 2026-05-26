package ecorutas;

public class Paquete {
    private final String codigo;
    private String destino;
    private int duracionDias;
    private TipoPaquete tipo;
    private double precioPorPersona;
    private int plazasTotales;
    private int plazasDisponibles;
    private String fechaSalidaFija;
    private final ListaEnlazada<Integer> historialReservasIds;

    public Paquete(String codigo, String destino, int duracionDias, TipoPaquete tipo,
                   double precioPorPersona, int plazasTotales) {
        this.codigo = codigo;
        this.destino = destino;
        this.duracionDias = duracionDias;
        this.tipo = tipo;
        this.precioPorPersona = precioPorPersona;
        this.plazasTotales = plazasTotales;
        this.plazasDisponibles = plazasTotales;
        this.fechaSalidaFija = null;
        this.historialReservasIds = new ListaEnlazada<>();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        this.destino = destino;
    }

    public int getDuracionDias() {
        return duracionDias;
    }

    public void setDuracionDias(int duracionDias) {
        this.duracionDias = duracionDias;
    }

    public TipoPaquete getTipo() {
        return tipo;
    }

    public void setTipo(TipoPaquete tipo) {
        this.tipo = tipo;
    }

    public double getPrecioPorPersona() {
        return precioPorPersona;
    }

    public void setPrecioPorPersona(double precioPorPersona) {
        this.precioPorPersona = precioPorPersona;
    }

    public int getPlazasTotales() {
        return plazasTotales;
    }

    public void setPlazasTotales(int plazasTotales) {
        this.plazasTotales = plazasTotales;
    }

    public int getPlazasDisponibles() {
        return plazasDisponibles;
    }

    public void setPlazasDisponibles(int plazasDisponibles) {
        this.plazasDisponibles = plazasDisponibles;
    }

    public String getFechaSalidaFija() {
        return fechaSalidaFija;
    }

    public void setFechaSalidaFija(String fechaSalidaFija) {
        this.fechaSalidaFija = fechaSalidaFija;
    }

    public ListaEnlazada<Integer> getHistorialReservasIds() {
        return historialReservasIds;
    }

    public void agregarReservaHistorial(int idReserva) {
        historialReservasIds.agregarFinal(idReserva);
    }

    public int plazasOcupadas() {
        return plazasTotales - plazasDisponibles;
    }

    public enum TipoPaquete {
        NACIONAL, INTERNACIONAL
    }
}
