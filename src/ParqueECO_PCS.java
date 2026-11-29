import java.util.Random;

public class ParqueECO_PCS {
    // Locks
    private final Shop shop;
    private final Snorkel snorkel;
    private final Faro_Mirador faro;
    private final Carrera_De_Gomones gomones;
    private final Restaurante[] restaurantes;
    private final Entrada entrada;
    private final Reloj reloj = new Reloj();
    private int visitantesDentro = 0;
    private final Random random = new Random();

    Bicicletas bicicletas = new Bicicletas();
    Tren tren = new Tren();

    public ParqueECO_PCS() {
        this.shop = new Shop();
        this.snorkel = new Snorkel();
        this.faro = new Faro_Mirador();
        this.gomones = new Carrera_De_Gomones();
        this.entrada = new Entrada();
        restaurantes = new Restaurante[] {
                new Restaurante("Restaurante 1", 20),
                new Restaurante("Restaurante 2", 20),
                new Restaurante("Restaurante 3", 20)
        };
    }

    public Carrera_De_Gomones getGomones() {
        return gomones;
    }

    public Reloj getReloj() {
        return reloj;
    }

    public void irAlShop() throws InterruptedException {
        shop.realizarActividad();
    }

    public void hacerSnorkel() throws InterruptedException {
        snorkel.realizarActividad();
    }

    public void subirFaroMirador() throws InterruptedException {
        faro.realizarActividad();
    }

    public void hacerCarreraDeGomones(int nroBolso) throws InterruptedException {
        if (Reloj.actividadesAbiertas()) {
            String v = Thread.currentThread().getName();
            Reloj.informar(v + " Va a hacer Carrera de gomones");
            if (random.nextBoolean()) {
                bicicletas.viajarEnBicicleta(v);
            } else {
                tren.viajarEnTren(v);
            }
            gomones.realizarActividad(v, nroBolso);
        }
    }

    public Restaurante elegirRestaurante() {
        return restaurantes[random.nextInt(restaurantes.length)];
    }

    public boolean ingresar() throws InterruptedException {
        boolean entro = false;
        if (Reloj.parqueAbierto()) {
            String v = Thread.currentThread().getName();
            synchronized (this) {
                while (!Reloj.aperturaRealizada()) {
                    Reloj.informar(v + " espera que el parque abra para ingresar.");
                    wait();
                }
            }
            entro = entrada.entrar(v);
            if (entro) {
                synchronized (this) {
                    Reloj.informar(
                            v + " ingreso al parque. Cantidad de visitantes en el parque: " + ++visitantesDentro);
                }
            }
        }
        return entro;
    }

    public void salir() throws InterruptedException {
        synchronized (this) {
            Reloj.informar(Thread.currentThread().getName() + " se retira del parque. Visitantes dentro del parque: "
                    + --visitantesDentro);
            notify();
        }

    }

    public void cerrarActividades() throws InterruptedException {
        System.out.println("Cerrando actividades del parque");
        gomones.notificarCierre();

    }

    public void cerrarParque() throws InterruptedException {
        Reloj.informar("Parque cerrando");
        for (int i = 0; i < restaurantes.length; i++) {
            restaurantes[i].notificarCierre();
        }
        synchronized (this) {
            while (visitantesDentro > 0) {
                wait(); // espera que no hay ningun visitante dentro
            }
        }
        System.out.println("El parque cerro");
    }

    public synchronized void notificarApertura() {
        notifyAll();
    }

}