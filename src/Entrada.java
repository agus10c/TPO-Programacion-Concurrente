import java.util.Random;
import java.util.concurrent.Semaphore;

public class Entrada {
    private final int MOLINETES = 6;
    private Semaphore molinetes = new Semaphore(MOLINETES, true);

    private final Random random = new Random();

    public boolean entrar(String v) throws InterruptedException {
        boolean entro = false;
        molinetes.acquire();
        try {
            if (Reloj.ingresoAbierto()) {
                int enUso = MOLINETES - molinetes.availablePermits();
                Reloj.informar(v + " cruza un molinete (molinetes ocupados: " + enUso + "/" + MOLINETES + ").");
                Reloj.esperarMinutos(1 + random.nextInt(4));
                entro = true;
            } else {
                Reloj.informar(v + " no pudo ingresar (el horario de ingreso ha terminado).");
            }
        } finally {
            molinetes.release();
        }
        return entro;
    }

}
