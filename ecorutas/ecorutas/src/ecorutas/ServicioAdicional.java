package ecorutas;

public class ServicioAdicional {
    private final String codigo;
    private String nombre;
    private double precioUnitario;
    private ModoCalculo modo;
    private int cupoMaxCola;
    private final Cola<InscripcionServicioCupo> colaInscripciones;

    public ServicioAdicional(String codigo, String nombre, double precioUnitario,
                             ModoCalculo modo, int cupoMaxCola) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioUnitario = precioUnitario;
        this.modo = modo;
        this.cupoMaxCola = cupoMaxCola;
        this.colaInscripciones = new Cola<>();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public ModoCalculo getModo() {
        return modo;
    }

    public void setModo(ModoCalculo modo) {
        this.modo = modo;
    }

    public int getCupoMaxCola() {
        return cupoMaxCola;
    }

    public void setCupoMaxCola(int cupoMaxCola) {
        this.cupoMaxCola = cupoMaxCola;
    }

    public Cola<InscripcionServicioCupo> getColaInscripciones() {
        return colaInscripciones;
    }

    public int personasEnCola() {
        return colaInscripciones.tamano();
    }

    public enum ModoCalculo {
        POR_PERSONA,
        POR_PERSONA_POR_DIA,
        POR_DIA_GRUPO,
        POR_TRAYECTO
    }

    public static class InscripcionServicioCupo {
        public final String documentoCliente;
        public final int personas;
        public final int idReserva;

        public InscripcionServicioCupo(String documentoCliente, int personas, int idReserva) {
            this.documentoCliente = documentoCliente;
            this.personas = personas;
            this.idReserva = idReserva;
        }
    }
}
