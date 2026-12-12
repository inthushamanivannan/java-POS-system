package pos;

public class BillItem {
    private final Product product;
    private final int quantity;
    public BillItem(Product product, int quantity) { this.product = product; this.quantity = quantity; }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public double getLineTotal() { return product.getUnitPrice() * quantity; }
}

