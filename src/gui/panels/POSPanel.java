
package gui.panels;

import classes.Product;
import classes.ShoppingCart;
import classes.ShoppingCart.CartItem;
import data.ProductData;
import logic.ShoppingCartLogic;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public class POSPanel extends JPanel {

    private final ProductData productData;
    private final ShoppingCartLogic cartLogic;
    private final ShoppingCart shoppingCart;
    private final Consumer<ShoppingCart> checkoutHandler;

    private JTable productTable;
    private JTable cartTable;

    private DefaultTableModel productTableModel;
    private DefaultTableModel cartTableModel;

    private JTextField searchField;
    private JTextField quantityField;

    private JLabel subtotalLabel;
    private JLabel itemCountLabel;

    // Constructor without checkout handler
    public POSPanel(
            ProductData productData,
            ShoppingCartLogic cartLogic) {

        this(productData, cartLogic, null);
    }

    // Constructor with checkout handler
    public POSPanel(
            ProductData productData,
            ShoppingCartLogic cartLogic,
            Consumer<ShoppingCart> checkoutHandler) {

        if (productData == null || cartLogic == null) {
            throw new IllegalArgumentException(
                    "ProductData and ShoppingCartLogic cannot be null.");
        }

        this.productData = productData;
        this.cartLogic = cartLogic;
        this.shoppingCart = cartLogic.getShoppingCart();
        this.checkoutHandler = checkoutHandler;

        initializeComponents();
        refreshProductTable();
        refreshCartTable();

    }

    // Initialize the main POS interface
    private void initializeComponents() {

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("POINT OF SALE");
        heading.setFont(new Font("Arial", Font.BOLD, 24));

        add(heading, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(
                new GridLayout(2, 1, 10, 10));

        contentPanel.add(createProductPanel());
        contentPanel.add(createCartPanel());

        add(contentPanel, BorderLayout.CENTER);
    }

    // Create available products section
    private JPanel createProductPanel() {

        JPanel panel = new JPanel(new BorderLayout(8, 8));

        panel.setBorder(BorderFactory.createTitledBorder(
                "Available Products"));

        // Search section
        JPanel searchPanel = new JPanel(
                new BorderLayout(5, 5));

        searchField = new JTextField();
        searchField.setToolTipText(
                "Search by product ID or name");

        searchPanel.add(new JLabel("Search: "), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        panel.add(searchPanel, BorderLayout.NORTH);

        // Product table
        productTableModel = new DefaultTableModel(
                new String[] {
                        "Product ID",
                        "Product Name",
                        "Price",
                        "Stock"
                },
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(productTableModel);

        productTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        productTable.setRowHeight(25);

        panel.add(
                new JScrollPane(productTable),
                BorderLayout.CENTER);

        // Quantity and add button
        JPanel actionPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        quantityField = new JTextField("1", 5);

        JButton addButton = new JButton("Add to Cart");

        actionPanel.add(new JLabel("Quantity:"));
        actionPanel.add(quantityField);
        actionPanel.add(addButton);

        panel.add(actionPanel, BorderLayout.SOUTH);

        // Search listener
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        refreshProductTable();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        refreshProductTable();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        refreshProductTable();
                    }
                });

        addButton.addActionListener(e -> addToCart());

        return panel;
    }

    // Create shopping cart section
    private JPanel createCartPanel() {

        JPanel panel = new JPanel(new BorderLayout(8, 8));

        panel.setBorder(BorderFactory.createTitledBorder(
                "Shopping Cart"));

        // Cart table
        cartTableModel = new DefaultTableModel(
                new String[] {
                        "Product ID",
                        "Product Name",
                        "Unit Price",
                        "Quantity",
                        "Subtotal"
                },
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        cartTable = new JTable(cartTableModel);

        cartTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        cartTable.setRowHeight(25);

        panel.add(
                new JScrollPane(cartTable),
                BorderLayout.CENTER);

        // Cart action buttons
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        JButton updateButton = new JButton("Update Quantity");
        JButton removeButton = new JButton("Remove Item");
        JButton clearButton = new JButton("Clear Cart");

        buttonPanel.add(updateButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(clearButton);

        // Cart summary
        JPanel summaryPanel = new JPanel(
                new BorderLayout(10, 5));

        JPanel totalsPanel = new JPanel(
                new GridLayout(2, 1, 3, 3));

        itemCountLabel = new JLabel("Items: 0");

        subtotalLabel = new JLabel("Subtotal: ₱0.00");

        subtotalLabel.setFont(
                new Font("Arial", Font.BOLD, 18));

        totalsPanel.add(itemCountLabel);
        totalsPanel.add(subtotalLabel);

        JButton checkoutButton = new JButton("Checkout");

        checkoutButton.setFont(
                new Font("Arial", Font.BOLD, 14));

        summaryPanel.add(
                totalsPanel,
                BorderLayout.CENTER);

        summaryPanel.add(
                checkoutButton,
                BorderLayout.EAST);

        // Combine buttons and summary
        JPanel bottomPanel = new JPanel(
                new BorderLayout(5, 5));

        bottomPanel.add(
                buttonPanel,
                BorderLayout.NORTH);

        bottomPanel.add(
                summaryPanel,
                BorderLayout.SOUTH);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        // Button actions
        updateButton.addActionListener(e -> updateCartQuantity());
        removeButton.addActionListener(e -> removeCartItem());
        clearButton.addActionListener(e -> clearCart());
        checkoutButton.addActionListener(e -> checkout());

        return panel;
    }

    // Refresh available products
    private void refreshProductTable() {

        productTableModel.setRowCount(0);

        String keyword = searchField.getText()
                .trim()
                .toLowerCase(Locale.ROOT);

        List<Product> products = productData.getAllProducts();

        for (Product product : products) {

            boolean matches = product.getProductId()
                    .toLowerCase(Locale.ROOT)
                    .contains(keyword)
                    ||
                    product.getProductName()
                            .toLowerCase(Locale.ROOT)
                            .contains(keyword);

            if (matches) {

                productTableModel.addRow(new Object[] {
                        product.getProductId(),
                        product.getProductName(),
                        String.format(
                                "₱%.2f",
                                product.getPrice()),
                        product.getStockQuantity()
                });
            }
        }
    }

    // Add selected product to cart
    private void addToCart() {

        int selectedRow = productTable.getSelectedRow();

        if (selectedRow == -1) {
            showMessage("Please select a product first.");
            return;
        }

        try {

            int quantity = Integer.parseInt(
                    quantityField.getText().trim());

            String productId = productTableModel.getValueAt(
                    selectedRow, 0).toString();

            cartLogic.addProduct(productId, quantity);

            refreshCartTable();
            quantityField.setText("1");

            showMessage("Product successfully added to cart.");

        } catch (NumberFormatException ex) {

            showMessage("Please enter a valid quantity.");

        } catch (IllegalArgumentException ex) {

            showMessage(ex.getMessage());
        }
    }

    // Update selected cart item quantity
    private void updateCartQuantity() {

        int selectedRow = cartTable.getSelectedRow();

        if (selectedRow == -1) {
            showMessage("Please select a cart item.");
            return;
        }

        String productId = cartTableModel.getValueAt(
                selectedRow, 0).toString();

        String input = JOptionPane.showInputDialog(
                this,
                "Enter new quantity:",
                "Update Quantity",
                JOptionPane.QUESTION_MESSAGE);

        if (input == null) {
            return;
        }

        try {

            int quantity = Integer.parseInt(input.trim());

            cartLogic.updateQuantity(productId, quantity);

            refreshCartTable();

            showMessage("Cart quantity successfully updated.");

        } catch (NumberFormatException ex) {

            showMessage("Please enter a valid whole number.");

        } catch (IllegalArgumentException ex) {

            showMessage(ex.getMessage());
        }
    }

    // Remove selected cart item
    private void removeCartItem() {

        int selectedRow = cartTable.getSelectedRow();

        if (selectedRow == -1) {
            showMessage("Please select an item to remove.");
            return;
        }

        String productId = cartTableModel.getValueAt(
                selectedRow, 0).toString();

        try {

            cartLogic.removeProduct(productId);

            refreshCartTable();

            showMessage("Product removed from cart.");

        } catch (IllegalArgumentException ex) {

            showMessage(ex.getMessage());
        }
    }

    // Clear shopping cart with confirmation
    private void clearCart() {

        if (cartLogic.isEmpty()) {
            showMessage("The shopping cart is already empty.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to clear the shopping cart?",
                "Confirm Clear Cart",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {

            cartLogic.clearCart();

            refreshCartTable();

            showMessage("Shopping cart cleared.");
        }
    }

    // Refresh shopping cart table and subtotal
    private void refreshCartTable() {

        cartTableModel.setRowCount(0);

        for (CartItem item : shoppingCart.getItems()) {

            Product product = item.getProduct();

            cartTableModel.addRow(new Object[] {
                    product.getProductId(),
                    product.getProductName(),
                    String.format(
                            "₱%.2f",
                            product.getPrice()),
                    item.getQuantity(),
                    String.format(
                            "₱%.2f",
                            item.getSubtotal())
            });
        }

        subtotalLabel.setText(
                String.format(
                        "Subtotal: ₱%,.2f",
                        cartLogic.getSubtotal()));

        itemCountLabel.setText(
                "Items: " + cartLogic.getTotalQuantity());
    }

    public void refreshData() {
    refreshProductTable();
    refreshCartTable();
}

    // Prepare cart for checkout
    private void checkout() {

        if (cartLogic.isEmpty()) {
            showMessage("Cannot proceed. Your cart is empty.");
            return;
        }

        if (checkoutHandler == null) {

            showMessage(
                    "Cart is ready, but the checkout module "
                            + "has not been connected yet.");

            return;
        }

        // Pass the existing cart instance to checkout
        checkoutHandler.accept(shoppingCart);
    }

    // Display messages
    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "POS System",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
