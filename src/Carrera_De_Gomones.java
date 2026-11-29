import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;

public class Carrera_De_Gomones {
    // Monitor
    private static final int CANT_GOMONES_INDIVIDUALES = 8;
    private static final int CANT_GOMONES_DOBLES = 3;
    private static final int GOMONES_PARA_LARGADA = 6;

    private final Random random = new Random();

    private final Camioneta camioneta;

    private int gomonesIndividualesLibres = CANT_GOMONES_INDIVIDUALES;
    private final Queue<GomonDoble> gomonesDoblesDisponibles = new LinkedList<>();
    private GomonDoble gomonDobleParaEmparejar = null;
    private Largada largadaActual = new Largada(GOMONES_PARA_LARGADA);

    public Camioneta getCamioneta() {
        return camioneta;
    }

    public Carrera_De_Gomones() {
        this.camioneta = new Camioneta();
        for (int i = 1; i <= CANT_GOMONES_DOBLES; i++) {
            gomonesDoblesDisponibles.add(new GomonDoble(i));
        }
    }

    public void esperarLargada(String v) throws InterruptedException {
        Largada largada;
        synchronized (this) {
            largada = largadaActual;
        }
        largada.esperarLargada();
        synchronized (this) {
            if (largada.cambiarLargada()) {
                largada.cambiada();
                largadaActual = new Largada(GOMONES_PARA_LARGADA);
            }
        }
    }

    public void notificarCierre() throws InterruptedException {
        synchronized (this) {
            notifyAll();
            if (gomonDobleParaEmparejar != null) {
                gomonDobleParaEmparejar.notificarCierre();
            }
            largadaActual.largar();
        }
        camioneta.notificarCierre();
    }

    public void viajarEnGomonIndividual(String v) throws InterruptedException {

        synchronized (this) {
            while (gomonesIndividualesLibres <= 0 && Reloj.actividadesAbiertas()) {
                wait();
            }
            if (!Reloj.actividadesAbiertas()) {
                Reloj.informar("Las actividades cerraron mientras " + v
                        + " esperaba por un gomon inidividual. No pudo hacer la actividad");
                return;
            }
            gomonesIndividualesLibres--;
        }
        esperarLargada(v);

        Reloj.informar(v + " baja el rio en gomon individual");
        Reloj.esperarMinutos(10 + random.nextInt(5));
        Reloj.informar(v + " llega al final de la carrera y deja el gomon individual");
        synchronized (this) {
            gomonesIndividualesLibres++;
            notifyAll();
        }
    }

    public void viajarEnGomonDoble(String v) throws InterruptedException {
        GomonDoble gomon = null;
        boolean emparejado = false;

        synchronized (this) {
            if (gomonDobleParaEmparejar == null) {
                // Buscar un gomón disponible para ser el primer visitante.
                while (gomonesDoblesDisponibles.isEmpty() && Reloj.actividadesAbiertas()) {
                    this.wait();
                }
                if (!Reloj.actividadesAbiertas()) {
                    Reloj.informar("Las actividades cerraron mientras " + v
                            + " esperaba por un gomon doble. No pudo hacer la actividad");
                    return;
                }
                if (gomonDobleParaEmparejar == null) { // sigue sin haber gomon para emparejar
                    gomon = gomonesDoblesDisponibles.poll();
                    gomon.usarGomon(v, 1);
                    gomonDobleParaEmparejar = gomon;
                } else {
                    gomon = gomonDobleParaEmparejar;
                    gomon.usarGomon(v, 2);
                    gomonDobleParaEmparejar = null;
                    emparejado = true; // caso del segundo visitante
                }
            } else {
                // Hay un gomón esperando al segundo visitante.
                gomon = gomonDobleParaEmparejar;
                gomon.usarGomon(v, 2);
                gomonDobleParaEmparejar = null;
                emparejado = true;
            }
        }

        if (!emparejado) {
            // caso del primer visitante que toma gomon doble vacio
            gomon.esperarFin();
            if (gomon.getViajeCompletado()) {
                synchronized (this) {
                    gomonesDoblesDisponibles.add(gomon);
                    this.notifyAll();
                }
            } else {
                Reloj.informar(v
                        + "se cambia a un gomon individual porque cerraron las actividades y no consiguio pareja");
                viajarEnGomonIndividual(v);
            }

        } else {
            // caso de visitante que se empareja en gomon doble
            esperarLargada(v);
            gomon.viajarEnGomon();
            gomon.dejarGomon();
        }

    }

    public void realizarActividad(String v, int nroBolso) throws InterruptedException {
        boolean guardado = camioneta.guardarBolso(v, nroBolso);
        if (guardado) {
            boolean esDoble = random.nextBoolean();

            if (esDoble) {
                viajarEnGomonDoble(v);
            } else {
                viajarEnGomonIndividual(v);
            }

            camioneta.retirarBolso(v, nroBolso);
        } else {
            Reloj.informar(v + " no pudo guardar su bolso, llego despues que las actividades cerraran");
        }
    }

}