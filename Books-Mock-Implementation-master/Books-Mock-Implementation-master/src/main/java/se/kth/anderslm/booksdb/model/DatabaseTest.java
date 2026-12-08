package se.kth.anderslm.booksdb.model;

import java.sql.*;

public class DatabaseTest {

    public static void main(String[] args) {

        String url = "jdbc:postgresql://localhost:5432/booksdb";
        String user = "books_app";
        String password = "abbemohamed05";

        String sql = "SELECT * FROM T_Book";

        try (Connection connection =
                     DriverManager.getConnection(url, user, password);

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet rs = statement.executeQuery()) {

            System.out.println("Connection successful!");

            while (rs.next()) {
                String isbn = rs.getString("ISBN");
                String title = rs.getString("title");
                int rating = rs.getInt("rating");

                System.out.println(isbn + " | " + title + " | " + rating);
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}