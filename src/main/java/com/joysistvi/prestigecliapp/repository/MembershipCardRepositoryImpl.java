package com.joysistvi.prestigecliapp.repository;

import com.joysistvi.prestigecliapp.config.DbConnection;
import com.joysistvi.prestigecliapp.model.MembershipCard;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MembershipCardRepositoryImpl implements MembershipCardRepository {

    private final DbConnection dbConnection;

    public MembershipCardRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    private MembershipCard mapRow(ResultSet rs) throws SQLException {
        MembershipCard card = new MembershipCard(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("card_no"),
                rs.getBigDecimal("balance"),
                rs.getString("status"),
                rs.getBoolean("is_archived"),
                rs.getTimestamp("created_at")
        );
        try {
            card.setOwnerName(rs.getString("owner_name"));
        } catch (SQLException ignored) {}
        return card;
    }

    @Override
    public List<MembershipCard> findAllActive() {
        List<MembershipCard> cards = new ArrayList<>();
        String sql = "SELECT mc.*, CONCAT(u.first_name, ' ', u.last_name) AS owner_name "
                + "FROM membership_card mc JOIN users u ON mc.user_id = u.id "
                + "WHERE mc.is_archived = 0 ORDER BY mc.id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cards.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findAllActive): " + e.getMessage());
        }
        return cards;
    }

    @Override
    public List<MembershipCard> findAllArchived() {
        List<MembershipCard> cards = new ArrayList<>();
        String sql = "SELECT mc.*, CONCAT(u.first_name, ' ', u.last_name) AS owner_name "
                + "FROM membership_card mc JOIN users u ON mc.user_id = u.id "
                + "WHERE mc.is_archived = 1 ORDER BY mc.id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cards.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findAllArchived): " + e.getMessage());
        }
        return cards;
    }

    @Override
    public MembershipCard findById(int id) {
        String sql = "SELECT mc.*, CONCAT(u.first_name, ' ', u.last_name) AS owner_name "
                + "FROM membership_card mc JOIN users u ON mc.user_id = u.id WHERE mc.id = ?";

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
    public MembershipCard findActiveByUserId(int userId) {
        String sql = "SELECT mc.*, CONCAT(u.first_name, ' ', u.last_name) AS owner_name "
                + "FROM membership_card mc JOIN users u ON mc.user_id = u.id "
                + "WHERE mc.user_id = ? AND mc.status = 'ACTIVE' AND mc.is_archived = 0 "
                + "ORDER BY mc.id DESC LIMIT 1";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findActiveByUserId): " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<MembershipCard> search(String keyword) {
        List<MembershipCard> cards = new ArrayList<>();
        String sql = "SELECT mc.*, CONCAT(u.first_name, ' ', u.last_name) AS owner_name "
                + "FROM membership_card mc JOIN users u ON mc.user_id = u.id "
                + "WHERE mc.is_archived = 0 "
                + "AND (mc.card_no LIKE ? OR u.first_name LIKE ? OR u.last_name LIKE ?) "
                + "ORDER BY mc.id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cards.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (search): " + e.getMessage());
        }
        return cards;
    }

    @Override
    public boolean save(MembershipCard card) {
        String sql = "INSERT INTO membership_card (user_id, card_no, balance, status) VALUES (?, ?, ?, ?)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, card.getUserId());
            ps.setString(2, card.getCardNo());
            ps.setBigDecimal(3, card.getBalance());
            ps.setString(4, card.getStatus());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (save): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(MembershipCard card) {
        String sql = "UPDATE membership_card SET card_no = ?, status = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, card.getCardNo());
            ps.setString(2, card.getStatus());
            ps.setInt(3, card.getId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (update): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateBalance(int id, BigDecimal newBalance) {
        String sql = "UPDATE membership_card SET balance = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBigDecimal(1, newBalance);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (updateBalance): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean archiveById(int id) {
        String sql = "UPDATE membership_card SET is_archived = 1 WHERE id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (archiveById): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean restoreById(int id) {
        String sql = "UPDATE membership_card SET is_archived = 0 WHERE id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (restoreById): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM membership_card WHERE id = ?";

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
