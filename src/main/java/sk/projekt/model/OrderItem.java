package sk.projekt.model;

/**
 * Reprezentuje jednu položku v objednávke. Spája produkt s jeho množstvom.
 * Je to nemenný (immutable) objekt.
 */
public final class OrderItem {
    private final Product product; // Drží celý objekt, nie len ID
    private final int quantity;

    /**
     * Konštruktor pre vytvorenie položky objednávky.
     * @param product Produkt, ktorý je súčasťou položky. Nesmie byť null.
     * @param quantity Množstvo produktu. Musí byť kladné číslo.
     * @throws IllegalArgumentException ak je produkt null alebo množstvo je nekladné.
     */
    public OrderItem(Product product, int quantity) {
        // Kontrola, aby sme nevytvorili neplatnú položku
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }

    @Override
    public String toString() {
        return "OrderItem{" +
                "product=" + product +
                ", quantity=" + quantity +
                '}';
    }
}
