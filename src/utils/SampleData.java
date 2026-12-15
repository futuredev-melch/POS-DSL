
package utils;

import data.ProductData;
import classes.Product;

public class SampleData {

    // Initialize sample products
    public static void initializeProducts(ProductData productData) {

        if (productData == null) {
            throw new IllegalArgumentException(
                "ProductData cannot be null."
            );
        }

        // Sample products
        Product[] sampleProducts = {

            new Product("P001", "Wireless Mouse",
                    "Accessories", 450.00, 25, 5),

            new Product("P002", "Mechanical Keyboard",
                    "Accessories", 1500.00, 15, 5),

            new Product("P003", "USB Flash Drive 32GB",
                    "Storage", 250.00, 40, 10),

            new Product("P004", "HDMI Cable",
                    "Accessories", 180.00, 30, 5),

            new Product("P005", "Laptop Stand",
                    "Accessories", 650.00, 12, 5),

            new Product("P006", "USB-C Hub",
                    "Accessories", 950.00, 8, 5),

            new Product("P007", "SSD 500GB",
                    "Storage", 2800.00, 10, 3),

            new Product("P008", "Webcam 1080p",
                    "Peripherals", 1200.00, 6, 5)
        };

        // Add products only if they do not already exist
        for (Product product : sampleProducts) {

            if (!productData.productExists(product.getProductId())) {
                productData.addProduct(product);
            }
        }

    }
}
