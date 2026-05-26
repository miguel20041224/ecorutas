package ecorutas;

public class Cliente {
    private final String documento;
    private String nombre;
    private int edad;
    private String genero;
    private String telefono;
    private String correo;
    private TipoCliente tipoCliente;
    private final ListaEnlazada<Integer> historialReservasIds;

    public Cliente(String documento, String nombre, int edad, String genero,
                   String telefono, String correo, TipoCliente tipoCliente) {
        this.documento = documento;
        this.nombre = nombre;
        this.edad = edad;
        this.genero = genero;
        this.telefono = telefono;
        this.correo = correo;
        this.tipoCliente = tipoCliente;
        this.historialReservasIds = new ListaEnlazada<>();
    }

    public String getDocumento() {
        return documento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public TipoCliente getTipoCliente() {
        return tipoCliente;
    }

    public void setTipoCliente(TipoCliente tipoCliente) {
        this.tipoCliente = tipoCliente;
    }

    public ListaEnlazada<Integer> getHistorialReservasIds() {
        return historialReservasIds;
    }

    public void agregarReservaHistorial(int idReserva) {
        historialReservasIds.agregarFinal(idReserva);
    }

    public enum TipoCliente {
        PARTICULAR, EMPRESA
    }
}
