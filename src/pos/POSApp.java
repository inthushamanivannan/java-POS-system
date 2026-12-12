package pos;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.text.DecimalFormat;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;

public class POSApp extends JFrame {
    private final Color DARK_MAROON = new Color(74, 16, 37);
    private final Color WINE_MAROON = new Color(112, 38, 63);
    private final Color CREAM = new Color(248, 243, 237);
    private final Color SOFT_GOLD = new Color(217, 183, 126);
    private final Color WHITE = Color.WHITE;
    private final ProductRepository repository = new ProductRepository();
    private Sale sale = new Sale();
    private final JTextField codeField = new JTextField(14);
    private final JTextField quantityField = new JTextField("1", 5);
    private final JLabel status = new JLabel(" ");
    private final JLabel totalLabel = new JLabel("Subtotal: Rs. 0.00");
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"Label Code", "Product", "Unit Price", "Qty", "Line Total"}, 0) {
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final DecimalFormat money = new DecimalFormat("#,##0.00");
    private final File csv = new File("data/products.csv");

    public POSApp() {
        super("Quest 07 | SARAVANA STORES");
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050,700);
        setLocationRelativeTo(null);
        getContentPane().setBackground(CREAM);
        buildUI(); loadProducts();
    }
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(CREAM);
        root.setOpaque(true);
        root.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JLabel heading = new JLabel("SARAVANA STORES");
        heading.setForeground(DARK_MAROON);
        heading.setFont(new Font("SansSerif", Font.BOLD, 28));
        JLabel sub = new JLabel("Stationery & School Supplies");
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(CREAM);
        
        top.add(heading, BorderLayout.NORTH); top.add(sub, BorderLayout.SOUTH);
        root.add(top, BorderLayout.NORTH);
        JPanel entry = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        entry.setBackground(CREAM);
        entry.add(new JLabel("Label code:")); entry.add(codeField); entry.add(new JLabel("Quantity:")); entry.add(quantityField);
        JButton add = new JButton("Add Item");
        add.setBackground(DARK_MAROON);
        add.setForeground(WHITE);
        add.setFont(new Font("Segoe UI",Font.BOLD, 14));
        add.setFocusPainted(false);
        add.setBorder(BorderFactory.createEmptyBorder(10, 18,10, 18));
        
        add.addActionListener(e->addItem());
        entry.add(add);
        
        JButton reload = new JButton("Reload CSV"); reload.addActionListener(e -> loadProducts()); entry.add(reload);
        codeField.addActionListener(e -> addItem()); quantityField.addActionListener(e -> addItem());
        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setBackground(CREAM);
        center.add(entry, BorderLayout.NORTH);
        table.setRowHeight(27);
        table.setBackground(Color.WHITE);
        table.setForeground(DARK_MAROON);
        table.setRowHeight(32);
        table.setFont(new Font("SansSerif",Font.PLAIN,14));
        
        table.getTableHeader().setBackground(DARK_MAROON);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,14));
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(CREAM);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton remove = new JButton("Remove Selected"); remove.addActionListener(e -> removeSelected());
        JButton clear = new JButton("Clear Bill"); clear.addActionListener(e -> clearBill());
        JButton pdf = new JButton("Generate PDF Bill"); pdf.addActionListener(e -> generatePDF());
        actions.add(remove); actions.add(clear); actions.add(pdf);
        totalLabel.setForeground(DARK_MAROON);
        totalLabel.setFont(new Font("SansSerif",Font.BOLD,20));
        bottom.add(actions, BorderLayout.NORTH); bottom.add(totalLabel, BorderLayout.CENTER); bottom.add(status, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH); setContentPane(root);
    }
    private void loadProducts() {
        try { int count = repository.load(csv); status.setText("Loaded " + count + " products from " + csv.getPath()); }
        catch (Exception ex) { status.setText("Product data error: " + ex.getMessage()); JOptionPane.showMessageDialog(this, ex.getMessage(), "CSV Error", JOptionPane.ERROR_MESSAGE); }
    }
    private void addItem() {
        String code = codeField.getText().trim();
        if (code.isEmpty()) { error("Please enter a product label code."); return; }
        String q = quantityField.getText().trim();
        if (!q.matches("[0-9]+")) { error("Quantity must be a whole number greater than zero."); return; }
        int qty;
        try { qty = Integer.parseInt(q); } catch (NumberFormatException ex) { error("Quantity is too large."); return; }
        if (qty < 1 || qty > 1000) { error("Quantity must be between 1 and 1000."); return; }
        Product product = repository.find(code);
        if (product == null) { error("Unknown label code. Please check the code and try again."); return; }
        sale.addItem(product, qty); refreshTable(); status.setText("Added " + product.getProductName() + " successfully.");
        codeField.setText(""); quantityField.setText("1"); codeField.requestFocusInWindow();
    }
    private void removeSelected() {
        int row = table.getSelectedRow(); if (row < 0) { error("Select an item to remove."); return; }
        sale.removeItem(table.convertRowIndexToModel(row)); refreshTable(); status.setText("Selected item removed.");
    }
    private void clearBill() {
        if (sale.getItems().isEmpty()) return;
        int choice = JOptionPane.showConfirmDialog(this, "Clear the current bill?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) { sale.clear(); refreshTable(); status.setText("Current bill cleared."); }
    }
    private void generatePDF() {
        if (sale.getItems().isEmpty()) { error("Add at least one item before generating a PDF bill."); return; }
        JFileChooser chooser = new JFileChooser(); chooser.setSelectedFile(new File("Bill_" + System.currentTimeMillis() + ".pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File out = chooser.getSelectedFile(); if (!out.getName().toLowerCase().endsWith(".pdf")) out = new File(out.getParentFile(), out.getName() + ".pdf");
        if (out.exists()) { int confirm = JOptionPane.showConfirmDialog(this, "File exists. Replace it?", "Confirm overwrite", JOptionPane.YES_NO_OPTION); if (confirm != JOptionPane.YES_OPTION) return; }
        try { new PDFBillGenerator().generate(sale, out); JOptionPane.showMessageDialog(this, "PDF bill created successfully:\n" + out.getAbsolutePath()); status.setText("PDF saved: " + out.getAbsolutePath()); }
        catch (Exception ex) { error("Could not create PDF: " + ex.getMessage()); }
    }
    private void refreshTable() {
        model.setRowCount(0);
        for (BillItem item : sale.getItems()) model.addRow(new Object[]{item.getProduct().getLabelCode(), item.getProduct().getProductName(), money.format(item.getProduct().getUnitPrice()), item.getQuantity(), money.format(item.getLineTotal())});
        totalLabel.setText("Subtotal / Final Total: Rs. " + money.format(sale.getSubtotal()));
    }
    private void error(String message) { status.setText(message); JOptionPane.showMessageDialog(this, message, "Validation", JOptionPane.WARNING_MESSAGE); }
    public static void main(String[] args) { SwingUtilities.invokeLater(() -> new POSApp().setVisible(true)); }
}

