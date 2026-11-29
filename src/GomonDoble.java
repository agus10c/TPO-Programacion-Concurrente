import java.util.Random;

public class GomonDoble {
    // Monitor
    private final int numero;
    private final Random random = new Random();
    private boolean viajeCompletado;
    private String visitante1 = null;
    private String visitante2 = null;

    public GomonDoble(int numero) {
        this.numero = numero;
    }

    public synchronized boolean getViajeCompletado() {
        return viajeCompletado;
    }

    public void usarGomon(String v, int i) {
        if (i == 1) {
            visitante1 = v;
            Reloj.informar(v + " se sube a un gomon " + numero + " doble vacio");
            synchronized (this) {
                viajeCompletado = false;
            }
        } else {
            visitante2 = v;
            Reloj.informar(v + " se sube al gomon doble " + numero + " con " + visitante1);
        }
    }

    public synchronized void esperarFin() throws InterruptedException {
        while (!viajeCompletado && Reloj.actividadesAbiertas()) {
            wait();
        }
    }

    public void viajarEnGomon() throws InterruptedException {
        Reloj.informar(visitante1 + " y " + visitante2 + " bajan el rio en gomon " + numero);
        Reloj.esperarMinutos(10 + random.nextInt(5));
    }

    public synchronized void dejarGomon() {
        if (visitante1 != null) {
            Reloj.informar(
                    visitante1 + " y " + visitante2 + " llegan al final de la carrera y dejan el gomon " + numero);
        }
        viajeCompletado = true;
        notify();
    }

    public synchronized void notificarCierre() {
        notify();
    }

}