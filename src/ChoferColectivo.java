import java.util.Random;

public class ChoferColectivo extends Thread {
    private Colectivo colectivo;

    private final Random random = new Random();

    public ChoferColectivo(Colectivo colectivo) {
        this.colectivo = colectivo;
    }

    @Override
    public void run() {
        try {
            while (Reloj.parqueAbierto()) {
                if (colectivo.esperarPasajeros()) {
                    Reloj.esperarMinutos(10 + random.nextInt(3)); // simula viaje de ida
                    colectivo.llegar();
                    if (Reloj.parqueAbierto()) {
                        Reloj.esperarMinutos(10 + random.nextInt(3)); // simula viaje de vuelta
                        colectivo.buscarPasajeros();
                    }
                }
            }
            System.out.println("Colectivo de tour termina");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}