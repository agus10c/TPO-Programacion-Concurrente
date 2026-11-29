import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Camioneta {
    // Locks
    private final Lock lockBolsos = new ReentrantLock(true);
    private final Condition hayBolsosPendientes = lockBolsos.newCondition();
    private final Condition hayBolsosParaRetrirar = lockBolsos.newCondition();
    private final List<Integer> bolsosPendientes = new LinkedList<>();
    private final Set<Integer> bolsosParaRetirar = new HashSet<>();

    public boolean guardarBolso(String v, int nroBolso) {
        // El visitante guarda su bolso
        boolean guardado = false;
        lockBolsos.lock();
        try {
            if (Reloj.actividadesAbiertas()) {
                bolsosPendientes.add(nroBolso);
                Reloj.informar(v + " guarda su bolso N°" + nroBolso + ".");
                hayBolsosPendientes.signalAll();
                guardado = true;
            }
        } finally {
            lockBolsos.unlock();
        }
        return guardado;
    }

    public void retirarBolso(String v, int nroBolso) throws InterruptedException {
        // El visitante retira su bolso
        lockBolsos.lock();
        try {
            while (!bolsosParaRetirar.contains(nroBolso)) {
                hayBolsosParaRetrirar.await();
            }
            bolsosParaRetirar.remove(nroBolso);
            Reloj.informar(v + " retira su bolso N°" + nroBolso + ".");

        } finally {
            lockBolsos.unlock();
        }
    }

    public List<Integer> retirarBolsosPendientes() throws InterruptedException {
        // El chofer retira los bolsos pendientes para llevarselos
        List<Integer> copia = null;
        lockBolsos.lock();
        try {
            while (bolsosPendientes.isEmpty() && Reloj.actividadesAbiertas()) {
                hayBolsosPendientes.await();
            }
            if (!bolsosPendientes.isEmpty()) {
                copia = new LinkedList<>(bolsosPendientes);
                bolsosPendientes.clear();
            }
        } finally {
            lockBolsos.unlock();
        }
        return copia;
    }

    public void depositarBolso(int nroBolso) {
        lockBolsos.lock();
        try {
            bolsosParaRetirar.add(nroBolso);
            hayBolsosParaRetrirar.signalAll(); // avisa a los visitantes que esperan para retirar

        } finally {
            lockBolsos.unlock();
        }
    }

    public int cantidadBolsosPendientes() {
        lockBolsos.lock();
        try {
            return bolsosPendientes.size();
        } finally {
            lockBolsos.unlock();
        }
    }

    public void notificarCierre() {
        lockBolsos.lock();
        try {
            hayBolsosPendientes.signal();
        } finally {
            lockBolsos.unlock();
        }
    }

}
