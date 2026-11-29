import java.util.List;
import java.util.Random;

public class ChoferCamioneta extends Thread {

    private final Camioneta camioneta;

    private final Random random = new Random();

    public ChoferCamioneta(Camioneta camioneta) {
        this.camioneta = camioneta;
    }

    @Override
    public void run() {
        try {
            List<Integer> bolsos;
            while (Reloj.actividadesAbiertas()) {
                if (camioneta.cantidadBolsosPendientes() < 6 && Reloj.actividadesAbiertas()) {
                    Reloj.esperarMinutos(10);
                }
                bolsos = camioneta.retirarBolsosPendientes();
                if (bolsos != null) {
                    Reloj.informar("Camioneta lleva " + bolsos.size() + " bolsos.");
                    Reloj.esperarMinutos(5 + random.nextInt(3));
                    for (int nro : bolsos) {
                        camioneta.depositarBolso(nro);
                    }
                    Reloj.informar("La camioneta dejó los bolsos para que los retiren.");

                    if (Reloj.actividadesAbiertas())
                        Reloj.esperarMinutos(5 + random.nextInt(3));
                }
            }
            if (camioneta.cantidadBolsosPendientes() > 0) {
                bolsos = camioneta.retirarBolsosPendientes();
                Reloj.informar("Camioneta lleva los ultimos " + bolsos.size() + " bolsos.");
                Reloj.esperarMinutos(5 + random.nextInt(3));
                for (int nro : bolsos) {
                    camioneta.depositarBolso(nro);
                }
                Reloj.informar("La camioneta dejó los bolsos para que los retiren.");
            }
            System.out.println("Camioneta finalizo");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}