import java.util.concurrent.CountDownLatch;

public class Largada {
    // CountDownLatch + metodos sincronizados
    private final CountDownLatch latch;

    private boolean cambiarLargada = true;

    public Largada(int cantidad) {
        this.latch = new CountDownLatch(cantidad);
    }

    public void esperarLargada() throws InterruptedException {
        latch.countDown();
        synchronized (this) {
            if (latch.getCount() == 0)
                System.out.println("Largada lista. Comienza la carrera!");
        }
        latch.await();
    }

    public synchronized boolean cambiarLargada() {
        return cambiarLargada && Reloj.actividadesAbiertas();
    }

    public synchronized void cambiada() {
        cambiarLargada = false;
    }

    public synchronized void largar() {
        while (latch.getCount() > 0) {
            latch.countDown();
        }
    }

}
