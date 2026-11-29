public class Tiempo extends Thread {
    private final ParqueECO_PCS parque;
    private final Reloj reloj;

    public Tiempo(ParqueECO_PCS parque) {
        this.parque = parque;
        this.reloj = parque.getReloj();
    }

    @Override
    public void run() {
        boolean activo = true;
        try {
            while (activo) {

                reloj.avanzarMinuto();
                if (Reloj.eshoraApertura()) {
                    parque.notificarApertura();
                }
                if (Reloj.eshoraCierreActividades()) {
                    parque.cerrarActividades();
                }
                if (Reloj.eshoraCierreParque()) {
                    parque.cerrarParque();
                    activo = false;
                }

            }
        } catch (Exception e) {
            System.out.println("Error en notificacion del tiempo");
        }
        System.out.println("Tiempo finalizado.");
    }

}