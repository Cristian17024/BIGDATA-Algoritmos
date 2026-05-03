import java.io.BufferedReader;

public class NodoMezcla implements Comparable<NodoMezcla> {
    public Aficionado dato;
    public BufferedReader lector;

    public NodoMezcla(Aficionado dato, BufferedReader lector) {
        this.dato = dato;
        this.lector = lector;
    }

    @Override
    public int compareTo(NodoMezcla otro) {
        // La PriorityQueue usará esto para mantener al ID más pequeño arriba
        return this.dato.compareTo(otro.dato);
    }
}