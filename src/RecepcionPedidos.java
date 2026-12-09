
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class RecepcionPedidos implements Runnable {

    private final ZonaDeCarga zona;
    private final AtomicInteger generadorIds;

    public RecepcionPedidos(ZonaDeCarga zona,
                            AtomicInteger generadorIds) {
        this.zona = zona;
        this.generadorIds = generadorIds;
    }

    @Override
    public void run() {

        String nombreHilo = Thread.currentThread().getName();

        for (int i = 1; i <= 10; i++) {

            try {

                Thread.sleep(ThreadLocalRandom.current()
                        .nextInt(200, 501));

                int id = generadorIds.incrementAndGet();

                Pedido pedido = new Pedido(
                        id,
                        "Cliente-" + id
                );

                zona.introducirPedido(pedido);

                System.out.println("[" + nombreHilo +
                        "] Pedido recibido: " + pedido);

            } catch (InterruptedException e) {

                System.out.println("[" + nombreHilo +
                        "] AVISO: Interrupción por caída de red.");

                Thread.currentThread().interrupt();

                break;
            }
        }

        System.out.println("[" + nombreHilo +
                "] Finaliza la recepción de pedidos.");
    }
}

