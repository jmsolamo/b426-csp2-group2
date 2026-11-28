package com.joysistvi.prestigecliapp.repository;

import com.joysistvi.prestigecliapp.config.DbConnection;
import com.joysistvi.prestigecliapp.model.PurchaseHistory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PurchaseHistoryRepositoryImpl implements PurchaseHistoryRepository {

    private final DbConnection dbConnection;

    private static final String BASE_SELECT =
            "SELECT ph.id, ph.membership_card_id, ph.purchase_reference, ph.purchase_type, " +
                    "ph.item_id, ph.amount, ph.status, ph.purchase_date, " +
                    "mc.card_no, CONCAT(u.first_name, ' ', u.last_name) AS member_name " +
                    "FROM purchase_history ph " +
                    "JOIN membership_card mc ON ph.membership_card_id = mc.id " +
                    "JOIN users u ON mc.user_id = u.id ";

    public PurchaseHistoryRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    private PurchaseHistory mapRow(ResultSet rs) throws SQLException {
        PurchaseHistory ph = new PurchaseHistory(
                rs.getInt("id"),
                rs.getInt("membership_card_id"),
                rs.getString("purchase_reference"),
                rs.getString("purchase_type"),
                rs.getInt("item_id"),
                rs.getDouble("amount"),
                rs.getString("status"),
                rs.getTimestamp("purchase_date")
        );
        ph.setCardNo(rs.getString("card_no"));
        ph.setMemberName(rs.getString("member_name"));
        return ph;
    }

    @Override
    public List<PurchaseHistory> findAll() {
        List<PurchaseHistory> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY ph.id DESC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findAll): " + e.getMessage());
        }
        return list;
    }

    @Override
    public PurchaseHistory findById(int id) {
        String sql = BASE_SELECT + "WHERE ph.id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findById): " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<PurchaseHistory> findByMembershipCardId(int membershipCardId) {
        List<PurchaseHistory> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE ph.membership_card_id = ? ORDER BY ph.id DESC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, membershipCardId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findByMembershipCardId): " + e.getMessage());
        }
        return list;
    }

    @Override
    public PurchaseHistory findByPurchaseReference(String purchaseReference) {
        String sql = BASE_SELECT + "WHERE ph.purchase_reference = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, purchaseReference);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findByPurchaseReference): " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<PurchaseHistory> findByPurchaseType(String purchaseType) {
        List<PurchaseHistory> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE ph.purchase_type = ? ORDER BY ph.id DESC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, purchaseType);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findByPurchaseType): " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<PurchaseHistory> search(String keyword) {
        List<PurchaseHistory> list = new ArrayList<>();
        String sql = BASE_SELECT +
                "WHERE ph.purchase_reference LIKE ? OR ph.purchase_type LIKE ? " +
                "OR ph.status LIKE ? OR CONCAT(u.first_name, ' ', u.last_name) LIKE ? " +
                "ORDER BY ph.id DESC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword.trim() + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (search): " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean save(PurchaseHistory purchaseHistory) {
        String sql = "INSERT INTO purchase_history (membership_card_id, purchase_reference, purchase_type, " +
                "item_id, amount, status) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, purchaseHistory.getMembershipCardId());
            ps.setString(2, purchaseHistory.getPurchaseReference());
            ps.setString(3, purchaseHistory.getPurchaseType());
            ps.setInt(4, purchaseHistory.getItemId());
            ps.setDouble(5, purchaseHistory.getAmount());
            ps.setString(6, purchaseHistory.getStatus());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (save): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE purchase_history SET status = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (updateStatus): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM purchase_history WHERE id = ?";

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
