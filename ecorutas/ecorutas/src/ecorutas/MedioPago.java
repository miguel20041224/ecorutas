package ecorutas;

public enum MedioPago {
    EFECTIVO(0),
    TARJETA_DEBITO(1),
    TARJETA_CREDITO(2),
    TRANSFERENCIA(3);

    private final int indice;

    MedioPago(int indice) {
        this.indice = indice;
    }

    public int getIndice() {
        return indice;
    }

    public static MedioPago desdeOpcion(int op) {
        switch (op) {
            case 1:
                return EFECTIVO;
            case 2:
                return TARJETA_DEBITO;
            case 3:
                return TARJETA_CREDITO;
            case 4:
                return TRANSFERENCIA;
            default:
                return null;
        }
    }
}
