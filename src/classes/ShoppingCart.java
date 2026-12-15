
package classes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ShoppingCart {

    private final Map<String, CartItem> items;

    public ShoppingCart() {
        items = new LinkedHashMap<>();
    }

    // Inner class for cart items
    public static class CartItem {

        private final Product product;
        private int quantity;

        public CartItem(Product product, int quantity) {
            if (product == null) {
                throw new IllegalArgumentException("Product cannot be null.");
            }

            setQuantity(quantity);
            this.product = product;
        }

        public Product getProduct() {
            return product;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            if (quantity <= 0) {
                throw new IllegalArgumentException(
                    "Quantity must be greater than zero."
                );
            }

            if (quantity > product.getStockQuantity()) {
                throw new IllegalArgumentException(
                    "Not enough stock available."
                );
            }

            this.quantity = quantity;
        }

        public double getSubtotal() {
            return product.getPrice() * quantity;
        }
    }

    // Add product to cart
    public void addProduct(Product product, int quantity) {

        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                "Quantity must be greater than zero."
            );
        }

        String id = product.getProductId();

        CartItem existingItem = items.get(id);

        int newQuantity = quantity;

        if (existingItem != null) {
            newQuantity += existingItem.getQuantity();
        }

        if (newQuantity > product.getStockQuantity()) {
            throw new IllegalArgumentException(
                "Not enough stock available."
            );
        }

        if (existingItem == null) {
            items.put(id, new CartItem(product, quantity));
        } else {
            existingItem.setQuantity(newQuantity);
        }
    }

    // Update product quantity
    public void updateQuantity(String productId, int quantity) {

        CartItem item = items.get(productId);

        if (item == null) {
            throw new IllegalArgumentException(
                "Product is not in the cart."
            );
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                "Quantity must be greater than zero."
            );
        }

        item.setQuantity(quantity);
    }

    // Remove product from cart
    public void removeProduct(String productId) {

        if (productId == null || !items.containsKey(productId)) {
            throw new IllegalArgumentException(
                "Product is not in the cart."
            );
        }

        items.remove(productId);
    }

    // Get cart items
    public List<CartItem> getItems() {
        return Collections.unmodifiableList(
            new ArrayList<>(items.values())
        );
    }

    // Calculate subtotal for one product
    public double getProductSubtotal(String productId) {

        CartItem item = items.get(productId);

        if (item == null) {
            throw new IllegalArgumentException(
                "Product is not in the cart."
            );
        }

        return item.getSubtotal();
    }

    // Calculate total cart amount
    public double calculateSubtotal() {

        double total = 0;

        for (CartItem item : items.values()) {
            total += item.getSubtotal();
        }

        return total;
    }

    // Get number of different products
    public int getTotalItems() {
        return items.size();
    }

    // Get total product quantity
    public int getTotalQuantity() {

        int total = 0;

        for (CartItem item : items.values()) {
            total += item.getQuantity();
        }

        return total;
    }

    // Check if cart is empty
    public boolean isEmpty() {
        return items.isEmpty();
    }

    // Clear all cart items
    public void clearCart() {
        items.clear();
    }
}
