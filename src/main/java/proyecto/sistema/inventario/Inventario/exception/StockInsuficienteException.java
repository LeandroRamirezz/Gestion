package proyecto.sistema.inventario.Inventario.exception;

public class StockInsuficienteException extends InventarioException {
    private final float stockDisponible;
    private final int stockRequerido;

    public StockInsuficienteException(float disponible, int requerido) {
        super(String.format("Stock insuficiente. Disponible: %.2f, Requerido: %d", disponible, requerido));
        this.stockDisponible = disponible;
        this.stockRequerido = requerido;
    }

    public float getStockDisponible() { return stockDisponible; }
    public int getStockRequerido() { return stockRequerido; }
}