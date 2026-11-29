import java.util.Random;
import java.util.concurrent.Semaphore;

public class Tren {
    private static final int CAPACIDAD_TREN = 15;
    private final Semaphore lugar = new Semaphore(CAPACIDAD_TREN, true);
    private final Random random = new Random();

    public void viajarEnTren(String v) throws InterruptedException {
        lugar.acquire();
        try {
            Reloj.informar(v + " sube al tren.");
            Reloj.esperarMinutos(5 + random.nextInt(5));
            Reloj.informar(v + " llega al inicio de la carrera en tren.");
        } finally {
            lugar.release();
        }
    }

}
