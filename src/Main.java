public class Main {
    public static void main(String[] args) throws Exception {
        ParqueECO_PCS parque = new ParqueECO_PCS();
        Tiempo tiempo = new Tiempo(parque);
        Generador_De_Visitantes generadorVisitantes = new Generador_De_Visitantes(parque);
        ChoferCamioneta choferCamioneta = new ChoferCamioneta(parque.getGomones().getCamioneta());
        choferCamioneta.start();
        tiempo.start();
        generadorVisitantes.start();
        tiempo.join();
        generadorVisitantes.join();
        choferCamioneta.join();
    }
}