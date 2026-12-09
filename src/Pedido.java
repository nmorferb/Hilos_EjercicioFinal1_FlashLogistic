
import java.util.concurrent.ThreadLocalRandom;

public class Pedido {

    private final int id;
    private final String cliente;
    private final double importe;

    public Pedido(int id, String cliente) {
        this.id = id;
        this.cliente = cliente;
        this.importe = ThreadLocalRandom.current()
                .nextDouble(10, 500);
    }

    public int getId() {
        return id;
    }

    public String getCliente() {
        return cliente;
    }

    public double getImporte() {
        return importe;
    }

    @Override
    public String toString() {
        return "Pedido #" + id +
                " | Cliente: " + cliente +
                " | Importe: " + String.format("%.2f", importe) + "€";
    }
}
