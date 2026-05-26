package ecorutas;

public class Cola<T> {
    private Nodo<T> frente;
    private Nodo<T> ultimo;
    private int tamano;

    public void encolar(T dato) {
        Nodo<T> n = new Nodo<>(dato);
        if (ultimo == null) {
            frente = ultimo = n;
        } else {
            ultimo.siguiente = n;
            ultimo = n;
        }
        tamano++;
    }

    public T desencolar() {
        if (frente == null) {
            return null;
        }
        T v = frente.dato;
        frente = frente.siguiente;
        if (frente == null) {
            ultimo = null;
        }
        tamano--;
        return v;
    }

    public T verFrente() {
        return frente == null ? null : frente.dato;
    }

    public boolean estaVacia() {
        return frente == null;
    }

    public int tamano() {
        return tamano;
    }
}
