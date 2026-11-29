import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.Random;

public class Restaurante {
    // Cola bloqueante
    private final String nombre;
    private final Random random = new Random();
    private final int CAPACIDAD;
    private final BlockingQueue<Integer> lugares;

    public Restaurante(String nombre, int capacidad) {
        this.nombre = nombre;
        this.CAPACIDAD = capacidad;
        this.lugares = new ArrayBlockingQueue<>(capacidad, true); // Se despiertan los hilos en orden
        for (int i = 0; i < capacidad; i++) {
            lugares.add(1);
        }
    }

    public void notificarCierre() {
        lugares.clear();
        for (int i = 0; i < CAPACIDAD; i++) {
            lugares.add(0);
        }
    }

    public void comer(String comida) throws InterruptedException {
        if (Reloj.parqueAbierto()) {
            String v = Thread.currentThread().getName();
            Reloj.informar(v + " espera en la cola para entrar en " + nombre + ".");
            int permiso = lugares.take(); // bloquea si esta lleno
            if (permiso > 0) {
                Reloj.informar(v + " entra a " + comida + " en " + nombre + ".");
                Reloj.esperarMinutos(10 + random.nextInt(10));
                Reloj.informar(v + " terminó de " + comida + " en " + nombre + ".");
            } else {
                Reloj.informar("El parque cerro mientras " + v + " estaba haciendo la cola para entrar en " + nombre
                        + " asi que se retiro");
            }
            if (Reloj.actividadesAbiertas()) {
                lugares.offer(permiso); // Libera el lugar, utilizo offer para que no largue una excepcion si la cola
                                        // esta llena
            }
        }
    }
}
