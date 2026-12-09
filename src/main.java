import java.util.concurrent.Semaphore;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class main {

    public static void main(String[] args) {

        // Recursos compartidos
        ZonaDeCarga zona = new ZonaDeCarga();

        Semaphore impresoras = new Semaphore(2);

        AtomicInteger generadorIds = new AtomicInteger(0);

        AtomicInteger procesados = new AtomicInteger(0);

        ConcurrentHashMap<Integer, Pedido> registro =
                new ConcurrentHashMap<>();

        AtomicReference<Double> recaudacion =
                new AtomicReference<>(0.0);

        // Crear productores
        Thread productor1 = new Thread(
                new RecepcionPedidos(zona, generadorIds),
                "RecepcionPedidos-1"
        );

        Thread productor2 = new Thread(
                new RecepcionPedidos(zona, generadorIds),
                "RecepcionPedidos-2"
        );

        // Crear consumidores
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

        // Crear monitor
        MonitorSistema monitor = new MonitorSistema(
                zona,
                procesados
        );

        Thread hiloMonitor = new Thread(
                monitor,
                "MonitorSistema"
        );

        // El monitor será un hilo demonio
        hiloMonitor.setDaemon(true);

        // INICIO DEL SISTEMA
        System.out.println("==================================");
        System.out.println("   FLASHLOGISTICS - BLACK FRIDAY");
        System.out.println("==================================");

        hiloMonitor.start();

        operario1.start();
        operario2.start();
        operario3.start();

        productor1.start();
        productor2.start();

        try {

            // Simular caída de red a los 4 segundos
            Thread.sleep(4000);

            System.out.println("\n[MAIN] Simulando caída de red...");

            productor1.interrupt();

            // Esperar a que terminen los productores
            productor1.join();
            productor2.join();

            System.out.println("\n[MAIN] Todos los productores han terminado.");

            // Cerrar recepción y despertar a los operarios
            zona.cerrarJornada();

            System.out.println("[MAIN] Jornada cerrada. "
                    + "Los operarios terminarán los pedidos pendientes.");

            // Esperar a que terminen los operarios
            operario1.join();
            operario2.join();
            operario3.join();

            // Detener el monitor
            monitor.detenerMonitor();

            // Esperar a que termine el monitor
            hiloMonitor.interrupt();
            hiloMonitor.join();

            // INFORME FINAL
            System.out.println("\n==================================");
            System.out.println("       INFORME FINAL");
            System.out.println("==================================");

            System.out.println("Pedidos generados: "
                    + generadorIds.get());

            System.out.println("Pedidos procesados: "
                    + procesados.get());

            System.out.println("Pedidos registrados: "
                    + registro.size());

            System.out.printf("Recaudación total: %.2f €%n",
                    recaudacion.get());

            System.out.println("==================================");
            System.out.println(" FLASHLOGISTICS: SISTEMA FINALIZADO");
            System.out.println("==================================");

        } catch (InterruptedException e) {

            System.out.println("[MAIN] El hilo principal ha sido interrumpido.");

            Thread.currentThread().interrupt();
        }
    }
}
