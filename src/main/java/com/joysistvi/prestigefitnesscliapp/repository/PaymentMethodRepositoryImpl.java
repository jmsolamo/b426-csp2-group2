package com.joysistvi.prestigefitnesscliapp.repository;

import com.joysistvi.prestigefitnesscliapp.config.DbConnection;
import com.joysistvi.prestigefitnesscliapp.model.PaymentMethod;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentMethodRepositoryImpl implements PaymentMethodRepository {

    private final DbConnection dbConnection;

    public PaymentMethodRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    private PaymentMethod mapRow(ResultSet rs) throws SQLException {
        PaymentMethod pm = new PaymentMethod();
        pm.setId(rs.getInt("id"));
        pm.setMethodName(rs.getString("method_name"));
        pm.setMethodType(rs.getString("method_type"));
        pm.setAccountNumber(rs.getString("account_number"));
        pm.setAccountName(rs.getString("account_name"));
        pm.setArchived(rs.getBoolean("is_archived"));
        pm.setCreatedAt(rs.getTimestamp("created_at"));
        return pm;
    }

    @Override
    public boolean save(PaymentMethod pm) {
        String sql = "INSERT INTO payment_method (method_name, method_type, account_number, account_name, is_archived) VALUES (?, ?, ?, ?, false)";
        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pm.getMethodName());
            ps.setString(2, pm.getMethodType());
            ps.setString(3, pm.getAccountNumber());
            ps.setString(4, pm.getAccountName());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (save): " + e.getMessage());
            return false;
        }
    }

    @Override
    public PaymentMethod findById(int id) {
        String sql = "SELECT * FROM payment_method WHERE id = ?";
        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findById): " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<PaymentMethod> findAllActive() {
        String sql = "SELECT * FROM payment_method WHERE is_archived = false ORDER BY method_type, method_name";
        List<PaymentMethod> list = new ArrayList<>();
        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findAllActive): " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<PaymentMethod> findAllArchived() {
        String sql = "SELECT * FROM payment_method WHERE is_archived = true ORDER BY method_type, method_name";
        List<PaymentMethod> list = new ArrayList<>();
        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findAllArchived): " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<PaymentMethod> findByType(String methodType) {
        String sql = "SELECT * FROM payment_method WHERE method_type = ? AND is_archived = false ORDER BY method_name";
        List<PaymentMethod> list = new ArrayList<>();
        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, methodType);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findByType): " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<PaymentMethod> search(String keyword) {
        String sql = "SELECT * FROM payment_method WHERE (method_name LIKE ? OR method_type LIKE ? OR account_number LIKE ? OR account_name LIKE ?) AND is_archived = false ORDER BY method_type, method_name";
        List<PaymentMethod> list = new ArrayList<>();
        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (search): " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean update(PaymentMethod pm) {
        String sql = "UPDATE payment_method SET method_name = ?, method_type = ?, account_number = ?, account_name = ? WHERE id = ?";
        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pm.getMethodName());
            ps.setString(2, pm.getMethodType());
            ps.setString(3, pm.getAccountNumber());
            ps.setString(4, pm.getAccountName());
            ps.setInt(5, pm.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (update): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean archive(int id) {
        String sql = "UPDATE payment_method SET is_archived = true WHERE id = ? AND is_archived = false";
        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (archive): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean restore(int id) {
        String sql = "UPDATE payment_method SET is_archived = false WHERE id = ? AND is_archived = true";
        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (restore): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM payment_method WHERE id = ?";
        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (deleteById): " + e.getMessage());
            return false;
        }
    }
}
