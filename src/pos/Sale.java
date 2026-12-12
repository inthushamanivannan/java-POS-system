package pos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class Sale {
    private static final AtomicInteger COUNTER = new AtomicInteger(1);
    private final String transactionNumber;
    private final List<BillItem> items = new ArrayList<BillItem>();
    public Sale() {
        this.transactionNumber = String.format("%03d", COUNTER.getAndIncrement());
    }
    public String getTransactionNumber() { return transactionNumber; }
    public void addItem(Product p, int quantity) {
        for (int i = 0; i < items.size(); i++) {
            BillItem old = items.get(i);
            if (old.getProduct().getLabelCode().equalsIgnoreCase(p.getLabelCode())) {
                items.set(i, new BillItem(p, old.getQuantity() + quantity));
                return;
            }
        }
        items.add(new BillItem(p, quantity));
    }
    public void removeItem(int index) { if (index >= 0 && index < items.size()) items.remove(index); }
    public void clear() { items.clear(); }
    public List<BillItem> getItems() { return Collections.unmodifiableList(items); }
    public double getSubtotal() {
        double total = 0;
        for (BillItem item : items) total += item.getLineTotal();
        return total;
    }
}

