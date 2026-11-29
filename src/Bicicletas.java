import java.util.Random;
import java.util.concurrent.Semaphore;

public class Bicicletas {
    private static final int CANT_BICICLETAS = 10;
    private final Semaphore bicicletas = new Semaphore(CANT_BICICLETAS, true);
    private final Random random = new Random();

    public void viajarEnBicicleta(String v) throws InterruptedException {
        bicicletas.acquire();
        try {
            Reloj.informar(v + " toma una bicicleta.");
            Reloj.esperarMinutos(5 + random.nextInt(5));
            Reloj.informar(v + " llega al inicio de la carrera en bicicleta.");
        } finally {
            bicicletas.release();
            ;
        }
    }
}
