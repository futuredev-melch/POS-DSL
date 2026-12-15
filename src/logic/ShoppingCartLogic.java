
package logic;

import classes.Product;
import classes.ShoppingCart;
import data.ProductData;

public class ShoppingCartLogic {

    private final ProductData productData;
    private final ShoppingCart shoppingCart;

    // Constructor
    public ShoppingCartLogic(
            ProductData productData,
            ShoppingCart shoppingCart) {

        if (productData == null || shoppingCart == null) {
            throw new IllegalArgumentException(
                    "ProductData and ShoppingCart cannot be null."
            );
        }

        this.productData = productData;
        this.shoppingCart = shoppingCart;
    }

    // Add product to shopping cart
    public void addProduct(String productId, int quantity) {

        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Product ID is required."
            );
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero."
            );
        }

        Product product = productData.findProductById(
                productId.trim()
        );

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product not found."
            );
        }

        shoppingCart.addProduct(product, quantity);
    }

    // Update cart item quantity
    public void updateQuantity(String productId, int quantity) {

        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Product ID is required."
            );
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero."
            );
        }

        shoppingCart.updateQuantity(productId.trim(), quantity);
    }

    // Remove product from shopping cart
    public void removeProduct(String productId) {

        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Product ID is required."
            );
        }

        shoppingCart.removeProduct(productId.trim());
    }

    // Clear shopping cart
    public void clearCart() {
        shoppingCart.clearCart();
    }

    // Get shopping cart
    public ShoppingCart getShoppingCart() {
        return shoppingCart;
    }

    // Calculate cart subtotal
    public double getSubtotal() {
        return shoppingCart.calculateSubtotal();
    }

    // Get total number of different products
    public int getTotalItems() {
        return shoppingCart.getTotalItems();
    }

    // Get total product quantity
    public int getTotalQuantity() {
        return shoppingCart.getTotalQuantity();
    }

    // Check if shopping cart is empty
    public boolean isEmpty() {
        return shoppingCart.isEmpty();
    }
}
