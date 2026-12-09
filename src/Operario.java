import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class Operario implements Runnable {

    private final ZonaDeCarga zona;
    private final Semaphore impresoras;

    private final AtomicInteger procesados;
    private final ConcurrentHashMap<Integer, Pedido> registro;
    private final AtomicReference<Double> recaudacion;

    public Operario(
            ZonaDeCarga zona,
            Semaphore impresoras,
            AtomicInteger procesados,
            ConcurrentHashMap<Integer, Pedido> registro,
            AtomicReference<Double> recaudacion) {

        this.zona = zona;
        this.impresoras = impresoras;
        this.procesados = procesados;
        this.registro = registro;
        this.recaudacion = recaudacion;
    }

    @Override
    public void run() {

        String nombre = Thread.currentThread().getName();

        try {

            while (true) {

                Pedido pedido = zona.extraerPedido();

                // Si no quedan pedidos y la jornada está cerrada
                if (pedido == null) {
                    break;
                }

                System.out.println("[" + nombre +
                        "] Empaquetando pedido #" + pedido.getId());

                Thread.sleep(ThreadLocalRandom.current()
                        .nextInt(400, 801));

                // Solicitar permiso para utilizar una impresora
                impresoras.acquire();

                try {

                    System.out.println("[" + nombre +
                            "] Imprimiendo etiqueta del Pedido #" +
                            pedido.getId());

                    Thread.sleep(200);

                } finally {

                    // Liberar siempre la impresora
                    impresoras.release();
                }

                // Registrar pedido procesado
                registro.put(pedido.getId(), pedido);

                procesados.incrementAndGet();

                recaudacion.updateAndGet(
                        total -> total + pedido.getImporte()
                );

                System.out.println("[" + nombre +
                        "] Pedido #" + pedido.getId() +
                        " procesado correctamente.");

            }

        } catch (InterruptedException e) {

            System.out.println("[" + nombre +
                    "] Interrumpido durante el trabajo.");

            Thread.currentThread().interrupt();
        }

        System.out.println("[" + nombre +
                "] Termina su jornada.");
    }
}
