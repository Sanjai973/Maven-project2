package com.example.dao;

import java.sql.*;
import java.util.*;
import com.example.model.Book;

public class BookDAO {
    
    private static final String URL = "jdbc:mysql://localhost:3306/librarydb";
    private static final String USER = "root";  // change to your MySQL username
    private static final String PASS = "root";  // change to your MySQL password

    private Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // Add a new book
    public boolean addBook(Book b) {
        String sql = "INSERT INTO books(title, author, available) VALUES(?,?,?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, b.getTitle());
            ps.setString(2, b.getAuthor());
            ps.setBoolean(3, b.isAvailable());
            
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get all books
    public List<Book> getAllBooks() {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT * FROM books ORDER BY id DESC";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                list.add(new Book(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getBoolean("available")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Delete a book by ID
    public boolean deleteBook(int id) {
        String sql = "DELETE FROM books WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Borrow a book (set available=0)
    public boolean borrowBook(int id) {
        String sql = "UPDATE books SET available=0 WHERE id=? AND available=1";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            return ps.executeUpdate() > 0; // only updates if currently available
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Return a book (set available=1)
    public boolean returnBook(int id) {
        String sql = "UPDATE books SET available=1 WHERE id=? AND available=0";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            return ps.executeUpdate() > 0; // only updates if currently borrowed
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
