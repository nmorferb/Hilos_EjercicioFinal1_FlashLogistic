
import java.util.concurrent.atomic.AtomicInteger;

public class MonitorSistema implements Runnable {

    private final ZonaDeCarga zona;
    private final AtomicInteger procesados;

    private volatile boolean monitorActivo = true;

    public MonitorSistema(
            ZonaDeCarga zona,
            AtomicInteger procesados) {

        this.zona = zona;
        this.procesados = procesados;
    }

    public void detenerMonitor() {
        monitorActivo = false;
    }

    @Override
    public void run() {

        while (monitorActivo) {

            System.out.println("\n========== MONITOR DEL SISTEMA ==========");

            System.out.println("Pedidos en espera: "
                    + zona.getPedidosEnEspera());

            System.out.println("Pedidos procesados: "
                    + procesados.get());

            System.out.println("=========================================\n");

            try {

                Thread.sleep(1000);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
                break;
            }
        }

        System.out.println("[MonitorSistema] Monitor detenido.");
    }
}
