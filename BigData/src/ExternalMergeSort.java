import java.io.*;
import java.util.*;

public class ExternalMergeSort {

    // Capacidad maxima de 10tb
    private final long LIMITE_MEMORIA = 512L * 1024 * 1024;
    private final int MAX_ARCHIVOS_ABIERTOS = 10;

    public void ejecutar(String rutaEntrada, String rutaSalida) throws IOException {
        /*
            Dividir el archivo gigante en pedazos que quepan en RAM y ordenarlos
           Mezclar esos pedazos sistemáticamente hasta obtener un solo archivo final.
        */
        System.out.println("PT 1: PARTICION");
        List<File> temporales = faseParticion(rutaEntrada);

        System.out.println("PT2: MERCH");
        List<File> resultado = mergePorRondas(temporales);
        File finalFile = resultado.get(0);
        new File(rutaSalida).delete();
        finalFile.renameTo(new File(rutaSalida));

        System.out.println("Archivo final generado: " + rutaSalida);
    }

    private List<File> faseParticion(String ruta) throws IOException {
        /*
           Mientras existan datos en el disco:
             - Carga registros hasta llenar 512MB de RAM.
             - Ordenar la lista en memoria QuickSort/MergeSort interno.
             - Escribir el bloque ordenado en un archivo temporal.dat.
        */
        List<File> archivosTemps = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new FileReader(ruta));
        String linea;
        int contador = 0;

        while (true) {
            List<Aficionado> chunk = new ArrayList<>();
            long memoriaEstimada = 0;

            while ((linea = reader.readLine()) != null) {
                chunk.add(new Aficionado(linea));
                // Estimación de peso del objeto para evitar OutOfMemoryError
                memoriaEstimada += 300;
                if (memoriaEstimada >= LIMITE_MEMORIA) break;
            }

            if (chunk.isEmpty()) break;

            Collections.sort(chunk); // Ordenamiento en RAM

            File temp = new File("temp_" + (contador++) + ".dat");
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(temp))) {
                for (Aficionado a : chunk) {
                    bw.write(a.toString());
                    bw.newLine();
                }
            }
            archivosTemps.add(temp);
            System.out.println("Chunk creado: " + temp.getName());
        }
        reader.close();
        return archivosTemps;
    }
    private List<File> mergePorRondas(List<File> archivos) throws IOException {
        /* Mezclar 100 archivos a la vez es ineficiente y consume mucha RAM.
           Mezclarlos en grupos pequeños EN Rondas de 10 en 10 hasta que solo quede uno.
        */
        List<File> actuales = archivos;
        int ronda = 0;

        while (actuales.size() > 1) {
            System.out.println("Ronda de merge #" + (++ronda));
            List<File> nuevos = new ArrayList<>();

            for (int i = 0; i < actuales.size(); i += MAX_ARCHIVOS_ABIERTOS) {
                // Seleccionar un subgrupo de máximo 10 archivos
                List<File> grupo = actuales.subList(
                        i, Math.min(i + MAX_ARCHIVOS_ABIERTOS, actuales.size())
                );

                // Unir ese subgrupo en un nuevo archivo temporal de mayor tamaño
                File merged = mergeKWay(grupo, "merge_r" + ronda + "_" + i + ".dat");
                nuevos.add(merged);

                // Liberar espacio que borra archivos de la ronda anterior ya procesados
                for (File f : grupo) f.delete();
            }
            actuales = nuevos;
        }
        return actuales;
    }

    private File mergeKWay(List<File> archivos, String nombreSalida) throws IOException {
        /*
           Usar una Cola de Prioridad para comparar los punteros de los archivos.
           El Heap siempre mantiene en la cima el ID más pequeño de entre todos los archivos abiertos.
           Complejidad: O(Log K), donde K es el número de archivos en el grupo.
        */
        PriorityQueue<NodoMezcla> heap = new PriorityQueue<>();

        // Leer el primer elemento de cada archivo del grupo
        for (File f : archivos) {
            BufferedReader br = new BufferedReader(new FileReader(f));
            String linea = br.readLine();
            if (linea != null) {
                heap.add(new NodoMezcla(new Aficionado(linea), br));
            }
        }

        File salida = new File(nombreSalida);
        BufferedWriter writer = new BufferedWriter(new FileWriter(salida));

        while (!heap.isEmpty()) {
            // Extraer el mínimo
            NodoMezcla min = heap.poll();
            writer.write(min.dato.toString());
            writer.newLine();

            //Lee el siguiente elemento SOLAMENTE del archivo del que sacamos el mínimo
            String siguiente = min.lector.readLine();
            if (siguiente != null) {
                min.dato = new Aficionado(siguiente);
                heap.add(min); // Se reinserta y el Heap se reordena
            } else {
                min.lector.close(); 
            }
        }

        writer.close();
        return salida;
    }
}