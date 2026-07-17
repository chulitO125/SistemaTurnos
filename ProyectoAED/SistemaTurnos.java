package ProyectoAED;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Scanner;

class Turno {
    int numero;
    String nombre;
    String tipoAtencion;
    int prioridad;
    long horaRegistro;

    public Turno(int numero, String nombre, String tipoAtencion, int prioridad) {
        this.numero = numero;
        this.nombre = nombre;
        this.tipoAtencion = tipoAtencion;
        this.prioridad = prioridad;
        this.horaRegistro = System.currentTimeMillis();
    }

    public String codigoTurno() {
        return "T" + String.format("%03d", numero);
    }
    public void mostrarDatos() {
        System.out.println(codigoTurno() + " - " + nombre + " - " + tipoAtencion);
    }
}

public class SistemaTurnos {
    // COLA DE PRIORIDAD
    static PriorityQueue<Turno> colaTurnos = new PriorityQueue<>(       
        Comparator.comparingInt((Turno t) -> t.prioridad).reversed()
                  .thenComparingInt(t -> t.numero)
    );

    static int contadorTurnos = 1;
    static int totalAtendidos = 0;
    static long totalEsperaSegundos = 0;

    public static void registrarPersona(Scanner sc) {
        System.out.print("Ingrese nombre del paciente: ");
        String nombre = sc.nextLine();

        System.out.println("Tipo de atencion:");
        System.out.println("1. Normal");
        System.out.println("2. Preferencial");
        System.out.println("3. Emergencia");
        System.out.print("Elija una opcion: ");
        int tipo = sc.nextInt();
        sc.nextLine();

        String tipoAtencion;
        int prioridad;
        // ACA SE ASIGNA EL TIPO DE ATENCION Y SU PRIORIDAD ELEGIDA
        if (tipo == 3) {
            tipoAtencion = "Emergencia";
            prioridad = 3;
        } else if (tipo == 2) {
            tipoAtencion = "Preferencial";
            prioridad = 2;
        } else {
            tipoAtencion = "Normal";
            prioridad = 1;
        }

        Turno nuevo = new Turno(contadorTurnos, nombre, tipoAtencion, prioridad);
        contadorTurnos++;
        // Se agrega el nuevo turno a la cola
        colaTurnos.offer(nuevo);    

        System.out.println("\nTurno registrado correctamente:");
        nuevo.mostrarDatos();
    }

    public static void mostrarSiguienteTurno() {
        // peek Permite consultar el siguiente turno sin eliminarlo de la cola
        Turno siguiente = colaTurnos.peek();    
        if (siguiente == null) {
            System.out.println("\nNo hay turnos en espera.");
        } else {
            System.out.println("\nSiguiente turno:");
            siguiente.mostrarDatos();
        }
    }

    public static void atenderTurno() {
        // poll obtiene y elimina el turno con mayor prioridad
        Turno atendido = colaTurnos.poll();     
        if (atendido == null) {
            System.out.println("\nNo hay turnos para atender.");
        } else {
            // Se calcula el tiempo del paciente desde que fue registrado
            long espera = (System.currentTimeMillis() - atendido.horaRegistro) / 1000;
            // Se acumulan los tiempos para calcular el promedio de atencion
            totalEsperaSegundos += espera;
            totalAtendidos++;

            System.out.println("\nTurno atendido:");
            atendido.mostrarDatos();
            System.out.println("Tiempo de espera: " + espera + " segundos");
        }
    }

    public static void mostrarListaEspera() {
        if (colaTurnos.isEmpty()) {     // Verificar si está vacía
            System.out.println("\nNo hay personas en espera.");
            return;
        }

        System.out.println("\nLISTA DE ESPERA ORDENADA POR PRIORIDAD:");
        // Se crea una copia de la cola para mostrar, pero sin alterar la cola original
        PriorityQueue<Turno> copia = new PriorityQueue<>(colaTurnos);

        while (!copia.isEmpty()) {      
            Turno turno = copia.poll();
            System.out.println("[" + turno.codigoTurno() + " | "
                    + turno.nombre + " | "
                    + turno.tipoAtencion + " | Prioridad: "
                    + turno.prioridad + "]");
        }
    }

    public static void mostrarPromedioEspera() {
        if (totalAtendidos == 0) {
            System.out.println("\nAun no se ha atendido ningun turno.");
        } else {
            // Calcula el promedio con la division del tiempo total de espera entre los turnos atendidos
            double promedio = (double) totalEsperaSegundos / totalAtendidos;
            System.out.println("\nTiempo promedio de espera: " + promedio + " segundos");
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int opcion;

        do {
            System.out.println("\nSISTEMA DE TURNOS PARA ATENCION");
            System.out.println("1. Registrar paciente");
            System.out.println("2. Mostrar siguiente turno");
            System.out.println("3. Atender turno");
            System.out.println("4. Mostrar lista de espera");
            System.out.println("5. Calcular tiempo promedio de espera");
            System.out.println("6. Salir");
            System.out.print("Ingrese una opcion: ");

            opcion = sc.nextInt();
            sc.nextLine();

            switch (opcion) {
                case 1:
                    registrarPersona(sc);
                    break;

                case 2:
                    mostrarSiguienteTurno();
                    break;

                case 3:
                    atenderTurno();
                    break;

                case 4:
                    mostrarListaEspera();
                    break;

                case 5:
                    mostrarPromedioEspera();
                    break;

                case 6:
                    System.out.println("Programa finalizado.");
                    break;

                default:
                    System.out.println("Opcion no valida.");
            }

        } while (opcion != 6);
    }
}