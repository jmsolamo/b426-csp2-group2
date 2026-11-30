package com.joysistvi.prestigefitnesscliapp.repository;

import com.joysistvi.prestigefitnesscliapp.config.DbConnection;
import com.joysistvi.prestigefitnesscliapp.model.MembershipCard;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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
                + "WHERE mc.user_id = ? AND mc.status IN ('ACTIVE', 'REPLACED') AND mc.is_archived = 0 "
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
    public MembershipCard findLostByUserId(int userId) {
        return findByUserIdAndStatus(userId, "LOST");
    }

    private MembershipCard findByUserIdAndStatus(int userId, String status) {
        String sql = "SELECT mc.*, CONCAT(u.first_name, ' ', u.last_name) AS owner_name "
                + "FROM membership_card mc JOIN users u ON mc.user_id = u.id "
                + "WHERE mc.user_id = ? AND mc.status = ? AND mc.is_archived = 0 "
                + "ORDER BY mc.id DESC LIMIT 1";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, status);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findByUserIdAndStatus): " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<MembershipCard> findByStatus(String status) {
        List<MembershipCard> cards = new ArrayList<>();
        String sql = "SELECT mc.*, CONCAT(u.first_name, ' ', u.last_name) AS owner_name "
                + "FROM membership_card mc JOIN users u ON mc.user_id = u.id "
                + "WHERE mc.status = ? AND mc.is_archived = 0 ORDER BY mc.id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cards.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findByStatus): " + e.getMessage());
        }
        return cards;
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
    public int saveReturningId(MembershipCard card) {
        String sql = "INSERT INTO membership_card (user_id, card_no, balance, status) VALUES (?, ?, ?, ?)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, card.getUserId());
            ps.setString(2, card.getCardNo());
            ps.setBigDecimal(3, card.getBalance());
            ps.setString(4, card.getStatus());

            if (ps.executeUpdate() > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (saveReturningId): " + e.getMessage());
        }
        return -1;
    }

    @Override
    public boolean updateCardNo(int id, String cardNo) {
        String sql = "UPDATE membership_card SET card_no = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cardNo);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (updateCardNo): " + e.getMessage());
            return false;
        }
    }

    @Override
    public String replaceLostCardAtomically(int lostCardId, int userId, BigDecimal balanceToTransfer) {
        String blockSql = "UPDATE membership_card SET status = 'BLOCKED', balance = 0 WHERE id = ? AND user_id = ? AND status = 'LOST'";
        String insertSql = "INSERT INTO membership_card (user_id, card_no, balance, status) VALUES (?, 'TEMP', ?, 'REPLACED')";
        String updateCardNoSql = "UPDATE membership_card SET card_no = ? WHERE id = ?";

        Connection conn = null;
        try {
            conn = dbConnection.connect();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(blockSql)) {
                ps.setInt(1, lostCardId);
                ps.setInt(2, userId);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return null;
                }
            }

            int generatedId = -1;
            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userId);
                ps.setBigDecimal(2, balanceToTransfer);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return null;
                }
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        generatedId = rs.getInt(1);
                    }
                }
            }

            if (generatedId <= 0) {
                conn.rollback();
                return null;
            }

            String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("MMddyyyy"));
            String newCardNo = "PRST" + dateStr + String.format("%02d", generatedId);

            try (PreparedStatement ps = conn.prepareStatement(updateCardNoSql)) {
                ps.setString(1, newCardNo);
                ps.setInt(2, generatedId);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return null;
                }
            }

            conn.commit();
            return newCardNo;

        } catch (SQLException e) {
            System.out.println("Repository Error (replaceLostCardAtomically): " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            return null;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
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
