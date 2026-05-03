import java.io.*;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("=== EXTERNAL MERGE SORT ===");
        System.out.println("1. Usar archivo de prueba");
        System.out.println("2. Usar archivo propio");
        System.out.print("Selecciona una opción: ");

        int opcion = sc.nextInt();
        sc.nextLine();

        String entrada = "";
        String salida = "aficionados_ORDENADOS.txt";

        try {

            if (opcion == 1) {
                entrada = "aficionados_prueba.txt";
                generarArchivoPrueba(entrada);
                System.out.println("Archivo de prueba generado: " + entrada);

            } else if (opcion == 2) {
                System.out.print("Ingresa la ruta del archivo de entrada: ");
                entrada = sc.nextLine();
            } else {
                System.out.println("Opción inválida.");
                return;
            }

            ExternalMergeSort ems = new ExternalMergeSort();
            ems.ejecutar(entrada, salida);

            System.out.println("Archivo ordenado generado en: " + salida);

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }

        sc.close();
    }

    private static void generarArchivoPrueba(String ruta) throws IOException {
        System.out.println("Generando registros aleatorios, por favor espera...");
        BufferedWriter bw = new BufferedWriter(new FileWriter(ruta));

        String[] nombres = {"Juan", "Ana", "Luis", "Maria", "Carlos", "Elena", "Pedro", "Lucia"};
        String[] apellidos = {"Perez", "Gomez", "Rodriguez", "Sanchez", "Garcia", "Fernandez"};
        String[] paises = {"Mexico", "Argentina", "España", "Brasil", "Colombia", "Chile"};

        java.util.Random random = new java.util.Random();

        // Generamos 100,000 registros
        for (int i = 0; i < 100000; i++) {
            String nombreCompleto = nombres[random.nextInt(nombres.length)] + " " + apellidos[random.nextInt(apellidos.length)];
            int idAleatorio = random.nextInt(1000000); // IDs entre 0 y 999,999
            String pais = paises[random.nextInt(paises.length)];

            bw.write(nombreCompleto + "," + idAleatorio + "," + pais + "\n");
        }

        bw.close();
        System.out.println("Generación completada.");
    }
}