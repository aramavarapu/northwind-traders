package com.pluralsight;
import org.apache.commons.dbcp2.BasicDataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        BasicDataSource dataSource = new BasicDataSource();
        dataSource.setUrl("jdbc:mysql://localhost:3306/northwind");
        dataSource.setUsername("root");
        dataSource.setPassword(System.getenv("DB_PASSWORD"));

        Scanner scanner = new Scanner(System.in);

        displayCategories(dataSource);

        System.out.print("Enter a category id: ");
        String input = scanner.nextLine().trim();

        try {
            int categoryId = Integer.parseInt(input);
            displayProductsByCategory(dataSource, categoryId);
        } catch (NumberFormatException e) {
            System.out.println("Not a whole number");
        }
    }

    private static void displayCategories(BasicDataSource dataSource) {
        String sql = "SELECT CategoryID, CategoryName FROM Categories ORDER BY CategoryID";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {

            System.out.println("Categories");
            System.out.println("----------");
            while (results.next()) {
                System.out.printf("%d - %s%n", results.getInt("CategoryID"), results.getString("CategoryName"));
            }
            System.out.println();

        } catch (SQLException e) {
            System.out.println("An error happened");
        }
    }

    private static void displayProductsByCategory(BasicDataSource dataSource, int categoryId) {
        String sql = "SELECT ProductID, ProductName, UnitPrice, UnitsInStock " + "FROM Products " + "WHERE CategoryID = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, categoryId);

            try (ResultSet results = statement.executeQuery()) {
                boolean found = false;

                System.out.printf("%-5s %-35s %-8s %s%n", "Id", "Name", "Price", "Stock");
                System.out.printf("%-5s %-35s %-8s %s%n", "---", "----", "-----", "-----");

                while (results.next()) {
                    found = true;
                    System.out.printf("%-5d %-35s %-8.2f %d%n", results.getInt("ProductID"), results.getString("ProductName"), results.getBigDecimal("UnitPrice"), results.getInt("UnitsInStock"));
                }

                if (!found) {
                    System.out.println("No products found for category id " + categoryId + ".");
                }
            }

        } catch (SQLException e) {
            System.out.println("An error happened");
        }
    }
}
