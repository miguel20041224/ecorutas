package ecorutas;

public class ListaEnlazada<T> {
    private Nodo<T> cabeza;
    private int tamano;

    public void agregarFinal(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            Nodo<T> p = cabeza;
            while (p.siguiente != null) {
                p = p.siguiente;
            }
            p.siguiente = nuevo;
        }
        tamano++;
    }

    public boolean eliminarPrimeroQueCumple(Predicado<T> pred) {
        if (cabeza == null) {
            return false;
        }
        if (pred.cumple(cabeza.dato)) {
            cabeza = cabeza.siguiente;
            tamano--;
            return true;
        }
        Nodo<T> ant = cabeza;
        Nodo<T> act = cabeza.siguiente;
        while (act != null) {
            if (pred.cumple(act.dato)) {
                ant.siguiente = act.siguiente;
                tamano--;
                return true;
            }
            ant = act;
            act = act.siguiente;
        }
        return false;
    }

    public T obtener(int indice) {
        if (indice < 0 || indice >= tamano) {
            return null;
        }
        Nodo<T> p = cabeza;
        for (int i = 0; i < indice; i++) {
            p = p.siguiente;
        }
        return p.dato;
    }

    public void establecer(int indice, T dato) {
        if (indice < 0 || indice >= tamano) {
            return;
        }
        Nodo<T> p = cabeza;
        for (int i = 0; i < indice; i++) {
            p = p.siguiente;
        }
        p.dato = dato;
    }

    public int tamano() {
        return tamano;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    public Nodo<T> getCabeza() {
        return cabeza;
    }

    public T buscar(Predicado<T> pred) {
        Nodo<T> p = cabeza;
        while (p != null) {
            if (pred.cumple(p.dato)) {
                return p.dato;
            }
            p = p.siguiente;
        }
        return null;
    }

    public boolean existe(Predicado<T> pred) {
        return buscar(pred) != null;
    }

    public interface Predicado<E> {
        boolean cumple(E e);
    }
}
