
import java.util.LinkedList;
import java.util.Queue;

public class ZonaDeCarga {

    private final Queue<Pedido> pedidos = new LinkedList<>();

    private final int CAPACIDAD = 5;

    public volatile boolean jornadaActiva = true;

    // Introducir pedidos (Productor)
    public synchronized void introducirPedido(Pedido pedido)
            throws InterruptedException {

        while (pedidos.size() == CAPACIDAD && jornadaActiva) {
            wait();
        }

        if (!jornadaActiva) {
            return;
        }

        pedidos.add(pedido);

        System.out.println("[ZonaDeCarga] Pedido añadido: "
                + pedido.getId());

        notifyAll();
    }

    // Extraer pedidos (Consumidor)
    public synchronized Pedido extraerPedido()
            throws InterruptedException {

        while (pedidos.isEmpty() && jornadaActiva) {
            wait();
        }

        if (pedidos.isEmpty() && !jornadaActiva) {
            return null;
        }

        Pedido pedido = pedidos.poll();

        System.out.println("[ZonaDeCarga] Pedido retirado: "
                + pedido.getId());

        notifyAll();

        return pedido;
    }

    // Consultar número de pedidos pendientes
    public synchronized int getPedidosEnEspera() {
        return pedidos.size();
    }

    // Avisar a todos los hilos cuando se cierre el almacén
    public synchronized void cerrarJornada() {
        jornadaActiva = false;
        notifyAll();
    }
}

