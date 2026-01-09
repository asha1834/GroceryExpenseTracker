package com.grocery.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.grocery.model.GroceryItem;

public class GroceryDAO {

    private static final String URL =
            "jdbc:mysql://localhost:3306/grocery_db";
    private static final String USER = "root";
    private static final String PASSWORD = "Keerthish@1823";

    // ===================== DRIVER LOAD =====================
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ MySQL Driver Loaded");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("❌ MySQL Driver NOT found", e);
        }
    }

    // ===================== INSERT =====================
    public void addItem(GroceryItem item) {

        String sql = """
            INSERT INTO grocery (name, category, qty, price, total, expiry)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (
            Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getCategory());
            ps.setInt(3, item.getQty());
            ps.setDouble(4, item.getPrice());
            ps.setDouble(5, item.getQty() * item.getPrice()); // ✅ total
            ps.setDate(6, item.getExpiry());

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===================== READ ALL =====================
    public List<GroceryItem> getAllItems() {

        List<GroceryItem> list = new ArrayList<>();
        String sql = "SELECT * FROM grocery ORDER BY id DESC";

        try (
            Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql)
        ) {
            while (rs.next()) {
                GroceryItem g = new GroceryItem();
                g.setId(rs.getInt("id"));
                g.setName(rs.getString("name"));
                g.setCategory(rs.getString("category"));
                g.setQty(rs.getInt("qty"));
                g.setPrice(rs.getDouble("price"));
                g.setTotal(rs.getDouble("total"));   // ✅ from DB
                g.setExpiry(rs.getDate("expiry"));

                list.add(g);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ===================== READ BY ID =====================
    public GroceryItem getItemById(int id) {

        GroceryItem g = null;
        String sql = "SELECT * FROM grocery WHERE id = ?";

        try (
            Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                g = new GroceryItem();
                g.setId(rs.getInt("id"));
                g.setName(rs.getString("name"));
                g.setCategory(rs.getString("category"));
                g.setQty(rs.getInt("qty"));
                g.setPrice(rs.getDouble("price"));
                g.setTotal(rs.getDouble("total"));   // ✅ consistent
                g.setExpiry(rs.getDate("expiry"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return g;
    }

    // ===================== UPDATE (FULL EDIT) =====================
    public void updateItem(GroceryItem g) {

        String sql = """
            UPDATE grocery
            SET name=?, category=?, qty=?, price=?, total=?, expiry=?
            WHERE id=?
        """;

        try (
            Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(1, g.getName());
            ps.setString(2, g.getCategory());
            ps.setInt(3, g.getQty());
            ps.setDouble(4, g.getPrice());
            ps.setDouble(5, g.getQty() * g.getPrice()); // ✅ recalculated
            ps.setDate(6, g.getExpiry());
            ps.setInt(7, g.getId());

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===================== DELETE =====================
    public void deleteItem(int id) {

        String sql = "DELETE FROM grocery WHERE id=?";

        try (
            Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
