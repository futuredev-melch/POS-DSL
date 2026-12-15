
package app;

import javax.swing.SwingUtilities;

import classes.ShoppingCart;
import data.ProductData;
import data.SalesData;
import data.StockData;
import gui.MainFrame;
import utils.SampleData;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // Initialize shared data instances.
            ProductData productData = new ProductData();
            SalesData salesData = new SalesData();
            StockData stockData = new StockData();

            // Initialize shared shopping cart.
            ShoppingCart shoppingCart = new ShoppingCart();

            // Load sample products.
            SampleData.initializeProducts(productData);

            // Create the main application window.
            MainFrame mainFrame = new MainFrame(
                    productData,
                    salesData,
                    stockData,
                    shoppingCart
            );

            mainFrame.setVisible(true);
        });
    }
}
