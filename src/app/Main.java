
package app;

import gui.MainFrame;
import javax.swing.SwingUtilities;
import data.ProductData;
import data.SalesData;
import data.StockData;

import classes.ShoppingCart;

import utils.SampleData;

import gui.panels.POSPanel;

import javax.swing.*;
import java.awt.*;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
                // Initialize shared data
        ProductData productData = new ProductData();
        SalesData salesData = new SalesData();
        StockData stockData = new StockData();

        // Initialize shared shopping cart
        ShoppingCart shoppingCart = new ShoppingCart();

        // Load sample products
        SampleData.initializeProducts(productData);

        // Create main application window
        JFrame frame = new JFrame("DSL-POS System");

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 750);
        frame.setLocationRelativeTo(null);

        // Create POS panel using shared instances
        POSPanel posPanel = new POSPanel(
                productData,
                shoppingCart
        );

        frame.add(posPanel);

        frame.setVisible(true);

            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);

            
        });
    }
}
