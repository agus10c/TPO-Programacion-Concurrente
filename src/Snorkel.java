import java.util.Random;
import java.util.concurrent.Semaphore;

public class Snorkel {
    // semaforos
    private static final int CANTIDAD_EQUIPOS = 10;
    private static final int CANTIDAD_ASISTENTES = 2;

    private final Semaphore equiposCompletos;
    private final Semaphore asistentes;

    private final Random random = new Random();

    public Snorkel() {
        this.equiposCompletos = new Semaphore(CANTIDAD_EQUIPOS, true);
        this.asistentes = new Semaphore(CANTIDAD_ASISTENTES, true);
    }

    private boolean solicitarEquipo(String v) throws InterruptedException {
        boolean equipoObtenido = false;
        if (Reloj.actividadesAbiertas()) {
            Reloj.informar(v + " espera a que un asistente lo atienda.");
            asistentes.acquire();
            try {
                Reloj.informar(v + " esta siendo atendido por un asistente de snorkel.");
                Reloj.esperarMinutos(1 + random.nextInt(3));
                if (equiposCompletos.availablePermits() == 0) {
                    Reloj.informar(v + " espera a que haya equipo disponible.");
                }
                equiposCompletos.acquire();
                Reloj.informar(v + " recibió snorkel, salvavidas y patas de rana.");
                equipoObtenido = true;
            } finally {
                asistentes.release();
            }
        }
        return equipoObtenido;
    }

    private void devolverEquipo(String v) {
        equiposCompletos.release();
        Reloj.informar(v + " devolvió el equipo de snorkel.");
    }

    public void realizarActividad() throws InterruptedException {
        if (Reloj.actividadesAbiertas()) {
            String v = Thread.currentThread().getName();
            Reloj.informar(v + " Va a hacer Snorkel");
            if (solicitarEquipo(v)) {
                Reloj.informar(v + " realiza snorkel.");
                Reloj.esperarMinutos(10 + (random.nextInt(11)));
                devolverEquipo(v);
            }
        }
    }

}