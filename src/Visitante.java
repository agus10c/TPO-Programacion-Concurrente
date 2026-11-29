import java.util.Random;
import java.util.List;
import java.util.ArrayList;

public class Visitante implements Runnable {

    private static final int PROB_IRSE = 20; // chance de retirarse en cada vuelta del loop en %
    private static int contadorVisitantes = 0;

    private final Random random = new Random();
    private final int id;
    private final ParqueECO_PCS parque;
    private final boolean esDeTour;
    private Colectivo colectivo;
    private List<Integer> actividadesDisponibles;

    public Visitante(ParqueECO_PCS parque) {
        this.id = incrementarId();
        this.parque = parque;
        this.esDeTour = false;
        this.colectivo = null;
        actividadesDisponibles = new ArrayList<>();
        actividadesDisponibles.add(1);
        actividadesDisponibles.add(2);
        actividadesDisponibles.add(3);
        actividadesDisponibles.add(4);
        actividadesDisponibles.add(5);
        actividadesDisponibles.add(6);
    }

    // Constructor para TOUR
    public Visitante(ParqueECO_PCS parque, Colectivo colectivo) {
        this.id = incrementarId();
        this.parque = parque;
        this.colectivo = colectivo;
        this.esDeTour = true;
        actividadesDisponibles = new ArrayList<>();
        actividadesDisponibles.add(1);
        actividadesDisponibles.add(2);
        actividadesDisponibles.add(3);
        actividadesDisponibles.add(4);
        actividadesDisponibles.add(5);
        actividadesDisponibles.add(6);

    }

    private static synchronized int incrementarId() {
        return ++contadorVisitantes;
    }

    public int getId() {
        return id;
    }

    public boolean esDeTour() {
        return esDeTour;
    }

    @Override
    public void run() {
        try {
            if (esDeTour) {
                colectivo.viajar();
            }
            if (parque.ingresar()) {
                vidaEnElParque();
                parque.salir();
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Reloj.informar("Visitante " + id + " interrumpido.");
        }
    }

    private void vidaEnElParque() throws InterruptedException {
        while (Reloj.parqueAbierto() && random.nextInt(100) >= PROB_IRSE) {
            int elegida = random.nextInt(actividadesDisponibles.size());
            realizarActividad(elegida);
            Reloj.esperarMinutos(10);
        }

    }

    private void realizarActividad(int actividadElegida) throws InterruptedException {
        switch (actividadElegida) {
            case 1:
                parque.irAlShop();
                break;
            case 2:
                parque.hacerSnorkel();
                break;
            case 3:
                parque.subirFaroMirador();
                break;
            case 4:
                parque.hacerCarreraDeGomones(id);
                break;
            case 5: {
                parque.elegirRestaurante().comer("merendar");
                actividadesDisponibles.remove(Integer.valueOf(5));
                break;
            }
            case 6: {
                parque.elegirRestaurante().comer("alomorzar");
                actividadesDisponibles.remove(Integer.valueOf(6));
                break;
            }
        }

    }

}