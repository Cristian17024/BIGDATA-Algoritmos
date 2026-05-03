import java.io.Serializable;

public class Aficionado implements Comparable<Aficionado> {
    private int id;
    private String nombre;
    private String pais;

    public Aficionado(String linea) {
        String[] datos = linea.split(",");
        this.nombre = datos[0].trim();
        this.id = Integer.parseInt(datos[1].trim());
        this.pais = datos[2].trim();
    }

    public int getId() { return id; }

    @Override
    public int compareTo(Aficionado otro) {
        return Integer.compare(this.id, otro.id);
    }

    @Override
    public String toString() {
        return nombre + "," + id + "," + pais;
    }
}