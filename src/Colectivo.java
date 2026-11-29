import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Colectivo {
    // locks
    public static final int CAPACIDAD_MAXIMA = 25;
    private static final int TIEMPO_DE_ESPERA_MINUTOS = 20;

    private final Lock lock = new ReentrantLock();
    private final Condition subir = lock.newCondition();
    private final Condition bajar = lock.newCondition();
    private final Condition puedeViajar = lock.newCondition();

    private int cantPasajeros;
    private boolean sePuedeSubir;
    private boolean sePuedeBajar;

    public Colectivo() {
        this.cantPasajeros = 0;
        this.sePuedeSubir = true;
        this.sePuedeBajar = false;
    }

    public void viajar() throws InterruptedException {
        String v = Thread.currentThread().getName();
        lock.lock();
        try {
            while ((!sePuedeSubir || cantPasajeros >= CAPACIDAD_MAXIMA) && Reloj.parqueAbierto()) {
                subir.await(); // espera a poder subir al colectivo
            }
            if (Reloj.parqueAbierto()) {
                cantPasajeros++;
                Reloj.informar(v + " sube al colectivo de tour (" + cantPasajeros + "/" + CAPACIDAD_MAXIMA + ").");
                puedeViajar.signal(); // avisa al conductor que llego un nuevo visitante
                while (!sePuedeBajar && Reloj.parqueAbierto()) {
                    bajar.await(); // espera a que llegue el colectivo a destino y poder bajarse
                }
                cantPasajeros--;
                if (Reloj.parqueAbierto()) {
                    Reloj.informar(v + " baja del colectivo de tour (" + cantPasajeros + "/" + CAPACIDAD_MAXIMA + ").");
                }
                puedeViajar.signal();

            }
        } finally {
            lock.unlock();
        }
    }

    public boolean esperarPasajeros() throws InterruptedException {
        boolean partio = false;
        lock.lock();
        try {
            while (cantPasajeros == 0 && Reloj.parqueAbierto()) {
                puedeViajar.await();
            }
            if (Reloj.parqueAbierto()) {
                int inicio = Reloj.getCantMinutos();
                while (cantPasajeros < CAPACIDAD_MAXIMA
                        && (Reloj.getCantMinutos() - inicio) < TIEMPO_DE_ESPERA_MINUTOS
                        && Reloj.parqueAbierto()) {
                    puedeViajar.await(Reloj.convertirMinutos(1), TimeUnit.MILLISECONDS);
                }
                sePuedeSubir = false;
                if (Reloj.parqueAbierto()) {
                    Reloj.informar("Colectivo de tour parte con " + cantPasajeros + " pasajeros.");
                    partio = true;
                }
            }
            return partio;
        } finally {
            lock.unlock();
        }
    }

    public void llegar() throws InterruptedException {
        Reloj.informar("Colectivo tour llegó al parque.");
        lock.lock();
        try {
            sePuedeBajar = true;

            bajar.signalAll();

            while (cantPasajeros > 0) {
                puedeViajar.await();
            }
            sePuedeBajar = false;
        } finally {
            lock.unlock();
        }
    }

    public void buscarPasajeros() {
        if (Reloj.parqueAbierto()) {
            Reloj.informar("Colectivo de tour volvio a buscar mas visitantes.");
            lock.lock();
            sePuedeSubir = true;
            subir.signalAll();
            lock.unlock();
        }
    }

    public void notificarCierre() {
        lock.lock();
        try {
            puedeViajar.signal();
            subir.signalAll();
            bajar.signalAll();
        } finally {
            lock.unlock();
        }
    }

}