package pos;

public class Product {
    private final String labelCode;
    private final String productName;
    private final double unitPrice;

    public Product(String labelCode, String productName, double unitPrice) {
        this.labelCode = labelCode;
        this.productName = productName;
        this.unitPrice = unitPrice;
    }
    public String getLabelCode() { return labelCode; }
    public String getProductName() { return productName; }
    public double getUnitPrice() { return unitPrice; }
}
