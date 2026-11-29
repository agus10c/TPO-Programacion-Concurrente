import java.util.Random;
import java.util.concurrent.Semaphore;

public class Faro_Mirador {
    // semaforos
    private static final int CAPACIDAD_ESCALERA = 20;

    private final Random random = new Random();

    private final Semaphore escalera = new Semaphore(CAPACIDAD_ESCALERA, true);
    private final Semaphore tomarAsignacion = new Semaphore(1, true);
    private final Semaphore tobogan1 = new Semaphore(1, true);
    private final Semaphore tobogan2 = new Semaphore(1, true);
    private int toboganAsignado = 1;

    public int obtenerAsignacion(String v) throws InterruptedException {
        tomarAsignacion.acquire();
        int tobogan = toboganAsignado;
        toboganAsignado = (toboganAsignado == 1) ? 2 : 1;
        tomarAsignacion.release();
        Reloj.informar("El admin del Faro le asigno el tobogan " + tobogan + " a " + v);
        return tobogan;
    }

    public void realizarActividad() throws InterruptedException {
        if (Reloj.actividadesAbiertas()) {
            String v = Thread.currentThread().getName();
            escalera.acquire();
            Reloj.informar(v + " Sube las escaleras de caracol.");
            Reloj.esperarMinutos(3);
            Reloj.informar(v + " llega a la cima del faro - mirador");
            escalera.release();

            int tobogan = obtenerAsignacion(v);

            if (tobogan == 1) {
                tobogan1.acquire();
                Reloj.informar(v + " se tira por el tobogan 1.");
                Reloj.esperarMinutos(2 + random.nextInt(2));
                tobogan1.release();
            } else {
                tobogan2.acquire();
                Reloj.informar(v + " se tira por el tobogan 2.");
                Reloj.esperarMinutos(2 + random.nextInt(2));
                tobogan2.release();
            }
            Reloj.informar(v + " llega a la pileta.");
        }

    }

}