package ecorutas;

public class Pila<T> {
    private Nodo<T> tope;
    private int tamano;

    public void apilar(T dato) {
        Nodo<T> n = new Nodo<>(dato);
        n.siguiente = tope;
        tope = n;
        tamano++;
    }

    public T desapilar() {
        if (tope == null) {
            return null;
        }
        T v = tope.dato;
        tope = tope.siguiente;
        tamano--;
        return v;
    }

    public T verTope() {
        return tope == null ? null : tope.dato;
    }

    public boolean estaVacia() {
        return tope == null;
    }

    public int tamano() {
        return tamano;
    }
}
