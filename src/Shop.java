import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Shop {
    // Monitor
    private final Random random = new Random();
    private final int CAJAS = 2;
    private int cajasOcupadas = 0;
    private final Suvenir[] suvenires = {
            new Suvenir("Remera ECO", 15),
            new Suvenir("Llavero ECO", 15),
            new Suvenir("Gorra ECO", 15)
    };
    private final List<Integer> disponibles = new ArrayList<>();

    public Shop() {
        for (int i = 0; i < suvenires.length; i++) {
            disponibles.add(i);
        }
    }

    public void comprar(String v) throws InterruptedException {
        Suvenir suvenirElegido = elegirConStock(v);
        if (suvenirElegido != null) {
            synchronized (this) {
                while (cajasOcupadas >= CAJAS) {
                    wait();
                }
                cajasOcupadas++;
            }
            Reloj.informar(
                    v + " paga en una de las cajas del shop (" + suvenirElegido.getNombre()
                            + ").");
            Reloj.esperarMinutos(1 + random.nextInt(3));
            Reloj.informar(v + " compro " + suvenirElegido.getNombre());
            synchronized (this) {
                cajasOcupadas--;
                notify();
            }
        } else {
            Reloj.informar(v + " encuentra el shop agotado y se retira.");
        }
    }

    private synchronized Suvenir elegirConStock(String v) {
        Suvenir suvenirElegido = null;
        if (!disponibles.isEmpty()) {
            int eleccion = disponibles.get(random.nextInt(disponibles.size()));
            suvenirElegido = suvenires[eleccion];
            suvenirElegido.decrementarStock();
            Reloj.informar(v + " toma un " + suvenirElegido.getNombre() + " (quedan "
                    + suvenirElegido.getStock() + ").");
            if (suvenirElegido.getStock() <= 0) {
                disponibles.remove(Integer.valueOf(eleccion));
            }
        }
        return suvenirElegido;
    }

    public void realizarActividad() throws InterruptedException {
        if (Reloj.parqueAbierto()) {
            String v = Thread.currentThread().getName();
            Reloj.informar(v + " va a comprar al shop");
            comprar(v);
        }
    }

}