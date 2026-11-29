public class Reloj {
    private static final int APERTURA = 9 * 60;
    private static final int CIERRE_INGRESO = 17 * 60;
    private static final int CIERRE_ACTIVIDADES = 18 * 60;
    private static final int CIERRE_PARQUE = 19 * 60;

    private static final int HORA_INICIAL = 8;
    private static final int MINUTO_INICIAL = 0;
    private static int cantMinutos = HORA_INICIAL * 60 + MINUTO_INICIAL; // total acumulado desde el arranque de la
    private static final long MS_POR_MINUTO = 30; // simulación

    public static synchronized int getCantMinutos() {
        return cantMinutos;
    }

    public void avanzarMinuto() throws InterruptedException {
        Thread.sleep(MS_POR_MINUTO);
        synchronized (Reloj.class) {
            cantMinutos++;
        }
    }

    public static synchronized String imprimirTiempo() {
        int minutos = cantMinutos;

        return String.format("%02d:%02d", (minutos / 60) % 24, minutos % 60);
    }

    public static long convertirMinutos(int minutos) {
        return minutos * MS_POR_MINUTO;
    }

    public static void esperarMinutos(int minutos) throws InterruptedException {
        if (minutos <= 0) {
            System.out.println("Esperar Minutos con valor invalido: " + minutos);
        } else {
            Thread.sleep(convertirMinutos(minutos));
        }
    }

    public static void informar(String s) {
        System.out.println("[" + imprimirTiempo() + "] " + s);
    }

    public static synchronized boolean aperturaRealizada() {
        return cantMinutos >= APERTURA;
    }

    public static synchronized boolean ingresoAbierto() {
        return cantMinutos < CIERRE_INGRESO;
    }

    public static synchronized boolean actividadesAbiertas() {
        return cantMinutos < CIERRE_ACTIVIDADES;
    }

    public static synchronized boolean parqueAbierto() {
        return cantMinutos < CIERRE_PARQUE;
    }

    public static boolean eshoraApertura() {
        return getCantMinutos() == APERTURA;
    }

    public static boolean eshoraCierreActividades() {
        return getCantMinutos() == CIERRE_ACTIVIDADES;
    }

    public static boolean eshoraCierreParque() {
        return getCantMinutos() == CIERRE_PARQUE;
    }

}
