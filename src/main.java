import java.util.concurrent.Semaphore;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class main {

    public static void main(String[] args) throws InterruptedException {

        ZonaDeCarga zona = new ZonaDeCarga();

        Semaphore impresoras = new Semaphore(2);

        AtomicInteger generadorIds = new AtomicInteger(0);
        AtomicInteger procesados = new AtomicInteger(0);

        ConcurrentHashMap<Integer, Pedido> registro =
                new ConcurrentHashMap<>();

        AtomicReference<Double> recaudacion =
                new AtomicReference<>(0.0);

        // Productores
        Thread productor1 = new Thread(
                new RecepcionPedidos(zona, generadorIds),
                "RecepcionPedidos-1"
        );

        Thread productor2 = new Thread(
                new RecepcionPedidos(zona, generadorIds),
                "RecepcionPedidos-2"
        );

        // Consumidores
        Thread operario1 = new Thread(
                new Operario(zona, impresoras, procesados,
                        registro, recaudacion),
                "Operario-1"
        );

        Thread operario2 = new Thread(
                new Operario(zona, impresoras, procesados,
                        registro, recaudacion),
                "Operario-2"
        );

        Thread operario3 = new Thread(
                new Operario(zona, impresoras, procesados,
                        registro, recaudacion),
                "Operario-3"
        );

        // Monitor
        MonitorSistema monitor = new MonitorSistema(zona, procesados);

        Thread hiloMonitor = new Thread(monitor, "MonitorSistema");
        hiloMonitor.setDaemon(true);

        // Iniciar hilos
        hiloMonitor.start();

        operario1.start();
        operario2.start();
        operario3.start();

        productor1.start();
        productor2.start();

        // Simular caída de red
        Thread.sleep(4000);

        System.out.println("[MAIN] Simulando caída de red...");

        productor1.interrupt();

        // Esperar a los productores
        productor1.join();
        productor2.join();

        System.out.println("[MAIN] Productores finalizados.");

        // Cerrar jornada
        zona.cerrarJornada();

        System.out.println("[MAIN] Cerrando recepción de pedidos.");

        // Esperar a los operarios
        operario1.join();
        operario2.join();
        operario3.join();

        // Detener monitor
        monitor.detenerMonitor();
        hiloMonitor.interrupt();
        hiloMonitor.join();

        // Informe final
        System.out.println("\n===== INFORME FINAL =====");

        System.out.println("Pedidos generados: " + generadorIds.get());

        System.out.println("Pedidos procesados: " + procesados.get());

        System.out.println("Pedidos registrados: " + registro.size());

        System.out.printf("Recaudación total: %.2f €%n",
                recaudacion.get());

        System.out.println("=========================");
    }
}

