package pos;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class ProductRepository {
    private final Map<String, Product> products = new LinkedHashMap<String, Product>();
    public int load(File csvFile) throws IOException {
        products.clear();
        if (!csvFile.isFile() || !csvFile.canRead()) throw new IOException("Products CSV file is missing or cannot be read: " + csvFile.getAbsolutePath());
        int lineNo = 0, loaded = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(csvFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.trim().isEmpty()) continue;
                if (lineNo == 1 && line.toLowerCase().startsWith("label_code")) continue;
                String[] fields = line.split(",", -1);
                if (fields.length != 3) { System.err.println("Skipping invalid CSV row " + lineNo + ": expected 3 fields"); continue; }
                String code = fields[0].trim();
                String name = fields[1].trim();
                try {
                    double price = Double.parseDouble(fields[2].trim());
                    if (code.isEmpty() || name.isEmpty() || !Double.isFinite(price) || price <= 0 || products.containsKey(code.toUpperCase())) {
                        System.err.println("Skipping invalid CSV row " + lineNo + ": invalid or duplicate product");
                        continue;
                    }
                    products.put(code.toUpperCase(), new Product(code, name, price));
                    loaded++;
                } catch (NumberFormatException ex) {
                    System.err.println("Skipping invalid CSV row " + lineNo + ": price is not numeric");
                }
            }
        }
        return loaded;
    }
    public Product find(String code) { return products.get(code.trim().toUpperCase()); }
    public int size() { return products.size(); }
}

