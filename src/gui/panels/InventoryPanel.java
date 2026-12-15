
package gui.panels;

import classes.Product;
import classes.StockMovement;
import data.ProductData;
import data.StockData;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import logic.InventoryLogic;

public class InventoryPanel extends JPanel {

        private final ProductData productData;
        private final StockData stockData;
        private final InventoryLogic inventoryManager;

        private JTable inventoryTable;
        private DefaultTableModel inventoryModel;

        private JTable movementTable;
        private DefaultTableModel movementModel;

        private JTextField searchField;
        private JTextField productIdField;
        private JTextField quantityField;
        private JTextField remarksField;

        private JComboBox<String> movementFilter;

        private JLabel totalProductsLabel;
        private JLabel lowStockLabel;
        private JLabel outOfStockLabel;
        private JLabel selectedMovementLabel;

        private JLabel inventoryEmptyLabel;
        private JPanel inventoryTableContainer;
        private CardLayout inventoryCardLayout;

        public InventoryPanel(
                        ProductData productData,
                        StockData stockData,
                        InventoryLogic inventoryManager) {

                if (productData == null || stockData == null
                                || inventoryManager == null) {
                        throw new IllegalArgumentException(
                                        "Inventory dependencies cannot be null.");
                }

                this.productData = productData;
                this.stockData = stockData;
                this.inventoryManager = inventoryManager;

                setLayout(new BorderLayout(10, 10));
                setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

                initializeComponents();
                refreshTables();
        }

        private void initializeComponents() {

                JLabel titleLabel = new JLabel("Inventory Management");
                titleLabel.setFont(new Font("Arial", Font.BOLD, 24));

                JPanel headerPanel = new JPanel(new BorderLayout());
                headerPanel.add(titleLabel, BorderLayout.WEST);

                JPanel summaryPanel = createSummaryPanel();

                JPanel topPanel = new JPanel(new BorderLayout(10, 10));
                topPanel.add(headerPanel, BorderLayout.NORTH);
                topPanel.add(summaryPanel, BorderLayout.CENTER);

                add(topPanel, BorderLayout.NORTH);

                JPanel contentPanel = new JPanel(
                                new GridLayout(3, 1, 10, 10));

                contentPanel.add(createInventorySection());
                contentPanel.add(createAdjustmentSection());
                contentPanel.add(createMovementSection());

                add(contentPanel, BorderLayout.CENTER);
        }

        // ================= SUMMARY =================

        private JPanel createSummaryPanel() {

                JPanel panel = new JPanel(new GridLayout(1, 3, 10, 10));

                totalProductsLabel = new JLabel("Total Products: 0");
                lowStockLabel = new JLabel("Low Stock: 0");
                outOfStockLabel = new JLabel("Out of Stock: 0");

                totalProductsLabel.setFont(
                                new Font("Arial", Font.BOLD, 14));
                lowStockLabel.setFont(
                                new Font("Arial", Font.BOLD, 14));
                outOfStockLabel.setFont(
                                new Font("Arial", Font.BOLD, 14));

                panel.add(totalProductsLabel);
                panel.add(lowStockLabel);
                panel.add(outOfStockLabel);

                return panel;
        }

        // ================= INVENTORY SECTION =================

        private JPanel createInventorySection() {

                JPanel panel = new JPanel(new BorderLayout(8, 8));
                panel.setBorder(BorderFactory.createTitledBorder(
                                "Inventory Records"));

                JPanel searchPanel = new JPanel(
                                new FlowLayout(FlowLayout.LEFT));

                searchField = new JTextField(18);

                JButton searchButton = new JButton("Search");
                JButton refreshButton = new JButton("Refresh");

                searchPanel.add(new JLabel("Search Product:"));
                searchPanel.add(searchField);
                searchPanel.add(searchButton);
                searchPanel.add(refreshButton);

                searchButton.addActionListener(e -> searchInventory());
                refreshButton.addActionListener(e -> refreshTables());

                String[] columns = {
                                "Product ID",
                                "Product Name",
                                "Category",
                                "Current Stock",
                                "Minimum Stock Level",
                                "Stock Status"
                };

                inventoryModel = new DefaultTableModel(columns, 0) {

                        @Override
                        public boolean isCellEditable(int row, int column) {
                                return false;
                        }
                };

                inventoryTable = new JTable(inventoryModel);
                inventoryTable.setSelectionMode(
                                ListSelectionModel.SINGLE_SELECTION);

                inventoryTable.getSelectionModel().addListSelectionListener(e -> {

                        if (!e.getValueIsAdjusting()
                                        && inventoryTable.getSelectedRow() != -1) {

                                int row = inventoryTable.getSelectedRow();

                                String selectedProductId = inventoryTable.getValueAt(row, 0).toString();

                                productIdField.setText(selectedProductId);
                        }
                });

                JScrollPane scrollPane = new JScrollPane(inventoryTable);

                inventoryCardLayout = new CardLayout();
                inventoryTableContainer = new JPanel(inventoryCardLayout);

                inventoryEmptyLabel = new JLabel(
                                "No products available in the inventory.",
                                SwingConstants.CENTER);

                inventoryEmptyLabel.setFont(
                                new Font("Arial", Font.ITALIC, 14));

                inventoryTableContainer.add(scrollPane, "TABLE");
                inventoryTableContainer.add(inventoryEmptyLabel, "EMPTY");

                // Restore all products when the search field is cleared
                searchField.getDocument().addDocumentListener(
                                new DocumentListener() {

                                        @Override
                                        public void insertUpdate(DocumentEvent e) {
                                                // Search button handles searching.
                                        }

                                        @Override
                                        public void removeUpdate(DocumentEvent e) {
                                                if (searchField.getText().trim().isEmpty()) {
                                                        refreshInventoryTable();
                                                }
                                        }

                                        @Override
                                        public void changedUpdate(DocumentEvent e) {
                                        }
                                });

                panel.add(searchPanel, BorderLayout.NORTH);
                panel.add(inventoryTableContainer, BorderLayout.CENTER);

                return panel;
        }

        private JPanel createAdjustmentSection() {

                JPanel panel = new JPanel(
                                new FlowLayout(FlowLayout.LEFT, 10, 10));

                panel.setBorder(BorderFactory.createTitledBorder(
                                "Stock Adjustment"));

                productIdField = new JTextField(10);
                productIdField.setEditable(false);

                quantityField = new JTextField(7);
                remarksField = new JTextField(15);

                JButton addStockButton = new JButton("Add Stock");
                JButton deductStockButton = new JButton("Deduct Stock");
                JButton clearButton = new JButton("Clear");

                addStockButton.addActionListener(
                                e -> adjustStock(true));

                deductStockButton.addActionListener(
                                e -> adjustStock(false));

                clearButton.addActionListener(
                                e -> clearInputs());

                panel.add(new JLabel("Selected Product ID:"));
                panel.add(productIdField);

                panel.add(new JLabel("Quantity:"));
                panel.add(quantityField);

                panel.add(new JLabel("Remarks:"));
                panel.add(remarksField);

                panel.add(addStockButton);
                panel.add(deductStockButton);
                panel.add(clearButton);

                return panel;
        }

        private JPanel createMovementSection() {

                JPanel panel = new JPanel(new BorderLayout(8, 8));
                panel.setBorder(BorderFactory.createTitledBorder(
                                "Stock Movement History"));

                JPanel controls = new JPanel(
                                new FlowLayout(FlowLayout.LEFT));

                movementFilter = new JComboBox<>(
                                new String[] { "All Movements", "IN", "OUT" });

                controls.add(new JLabel("Filter by Type:"));
                controls.add(movementFilter);

                movementFilter.addActionListener(
                                e -> refreshMovementTable());

                String[] columns = {
                                "Movement ID",
                                "Product ID",
                                "Movement Type",
                                "Quantity",
                                "Date",
                                "Remarks"
                };

                movementModel = new DefaultTableModel(columns, 0) {

                        @Override
                        public boolean isCellEditable(int row, int column) {
                                return false;
                        }
                };

                movementTable = new JTable(movementModel);
                movementTable.setSelectionMode(
                                ListSelectionModel.SINGLE_SELECTION);

                selectedMovementLabel = new JLabel(
                                "Select a movement record to view it.");

                movementTable.getSelectionModel().addListSelectionListener(e -> {

                        if (!e.getValueIsAdjusting()
                                        && movementTable.getSelectedRow() != -1) {

                                int row = movementTable.getSelectedRow();

                                selectedMovementLabel.setText(
                                                "Selected Movement: "
                                                                + movementTable.getValueAt(row, 0));
                        }
                });

                JScrollPane scrollPane = new JScrollPane(movementTable);

                panel.add(controls, BorderLayout.NORTH);
                panel.add(scrollPane, BorderLayout.CENTER);
                panel.add(selectedMovementLabel, BorderLayout.SOUTH);

                return panel;
        }

        private void searchInventory() {

                String keyword = searchField.getText()
                                .trim()
                                .toLowerCase();

                inventoryModel.setRowCount(0);

                List<Product> products = inventoryManager.getInventoryRecords();

                if (keyword.isEmpty()) {
                        refreshInventoryTable();
                        return;
                }

                int matchCount = 0;

                for (Product product : products) {

                        String productId = product.getProductId().toLowerCase();

                        String productName = product.getProductName().toLowerCase();

                        if (productId.contains(keyword)
                                        || productName.contains(keyword)) {

                                addInventoryRow(product);
                                matchCount++;
                        }
                }

                if (matchCount == 0) {

                        if (products.isEmpty()) {
                                showInventoryEmptyMessage(
                                                "No products available in the inventory.");
                        } else {
                                showInventoryEmptyMessage(
                                                "No matching products found.");
                        }

                } else {
                        inventoryCardLayout.show(
                                        inventoryTableContainer, "TABLE");
                }
        }

        private void adjustStock(boolean add) {

                int selectedRow = inventoryTable.getSelectedRow();

                if (selectedRow == -1) {

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Please select a product from the inventory table.",
                                        "No Product Selected",
                                        JOptionPane.WARNING_MESSAGE);

                        return;
                }

                String productId = inventoryTable.getValueAt(selectedRow, 0).toString();

                String quantityText = quantityField.getText().trim();
                String remarks = remarksField.getText().trim();

                if (quantityText.isEmpty()) {

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Please enter the quantity.",
                                        "Missing Quantity",
                                        JOptionPane.WARNING_MESSAGE);

                        return;
                }

                int quantity;

                try {
                        quantity = Integer.parseInt(quantityText);

                } catch (NumberFormatException e) {

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Quantity must be a positive whole number.",
                                        "Invalid Quantity",
                                        JOptionPane.ERROR_MESSAGE);

                        return;
                }

                if (quantity <= 0) {

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Quantity must be greater than zero.",
                                        "Invalid Quantity",
                                        JOptionPane.ERROR_MESSAGE);

                        return;
                }

                try {

                        if (add) {
                                inventoryManager.addStock(
                                                productId, quantity, remarks);
                        } else {
                                inventoryManager.deductStock(
                                                productId, quantity, remarks);
                        }

                        JOptionPane.showMessageDialog(
                                        this,
                                        add
                                                        ? "Stock added successfully!"
                                                        : "Stock deducted successfully!",
                                        "Success",
                                        JOptionPane.INFORMATION_MESSAGE);

                        clearInputs();

                } catch (Exception e) {

                        JOptionPane.showMessageDialog(
                                        this,
                                        e.getMessage(),
                                        "Stock Adjustment Error",
                                        JOptionPane.ERROR_MESSAGE);
                }
        }

        public void refreshTables() {

                refreshInventoryTable();
                refreshMovementTable();
                refreshSummary();
        }

        private void refreshInventoryTable() {

                inventoryModel.setRowCount(0);

                List<Product> products = inventoryManager.getInventoryRecords();

                if (products.isEmpty()) {

                        showInventoryEmptyMessage(
                                        "No products available in the inventory.");

                        return;
                }

                for (Product product : products) {
                        addInventoryRow(product);
                }

                inventoryCardLayout.show(
                                inventoryTableContainer, "TABLE");
        }

        private void addInventoryRow(Product product) {

                String status;

                if (product.getStockQuantity() == 0) {
                        status = "OUT OF STOCK";
                } else if (product.isLowStock()) {
                        status = "LOW STOCK";
                } else {
                        status = "IN STOCK";
                }

                inventoryModel.addRow(new Object[] {
                                product.getProductId(),
                                product.getProductName(),
                                product.getCategory(),
                                product.getStockQuantity(),
                                product.getMinimumStockLevel(),
                                status
                });
        }

        private void showInventoryEmptyMessage(String message) {

                inventoryEmptyLabel.setText(message);

                inventoryCardLayout.show(
                                inventoryTableContainer, "EMPTY");
        }

        private void refreshMovementTable() {

                movementModel.setRowCount(0);

                List<StockMovement> movements = inventoryManager.getStockMovementHistory();

                String selectedType = (String) movementFilter.getSelectedItem();

                for (StockMovement movement : movements) {

                        if ("All Movements".equals(selectedType)
                                        || movement.getMovementType()
                                                        .equalsIgnoreCase(selectedType)) {

                                movementModel.addRow(new Object[] {
                                                movement.getMovementId(),
                                                movement.getProductId(),
                                                movement.getMovementType(),
                                                movement.getQuantity(),
                                                movement.getMovementDate().format(
                                                                DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a")),
                                                movement.getRemarks()
                                });
                        }
                }
        }

        private void refreshSummary() {

                List<Product> products = inventoryManager.getInventoryRecords();

                int totalProducts = products.size();
                int lowStock = 0;
                int outOfStock = 0;

                for (Product product : products) {

                        if (product.getStockQuantity() == 0) {
                                outOfStock++;
                        } else if (product.isLowStock()) {
                                lowStock++;
                        }
                }

                totalProductsLabel.setText(
                                "Total Products: " + totalProducts);

                lowStockLabel.setText(
                                "Low Stock: " + lowStock);

                outOfStockLabel.setText(
                                "Out of Stock: " + outOfStock);
        }

        private void clearInputs() {

                productIdField.setText("");
                quantityField.setText("");
                remarksField.setText("");

                inventoryTable.clearSelection();

                refreshTables();
        }
}
