package com.joysistvi.prestigefitnesscliapp.repository;

import com.joysistvi.prestigefitnesscliapp.config.DbConnection;
import com.joysistvi.prestigefitnesscliapp.model.SubscribedMember;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SubscribedMemberRepositoryImpl implements SubscribedMemberRepository {

    private final DbConnection dbConnection;

    private static final String BASE_SELECT =
            "SELECT sm.id, sm.user_id, sm.membership_plan_id, sm.start_date, " +
                    "sm.expiration_date, sm.status, sm.is_archived, sm.created_at, " +
                    "CONCAT(u.first_name, ' ', u.last_name) AS member_name, " +
                    "mp.plan_name " +
                    "FROM subscribed_members sm " +
                    "JOIN users u ON sm.user_id = u.id " +
                    "JOIN membership_plan mp ON sm.membership_plan_id = mp.id ";

    public SubscribedMemberRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    private SubscribedMember mapRow(ResultSet rs) throws SQLException {
        SubscribedMember sm = new SubscribedMember(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getInt("membership_plan_id"),
                rs.getDate("start_date"),
                rs.getDate("expiration_date"),
                rs.getString("status"),
                rs.getBoolean("is_archived"),
                rs.getTimestamp("created_at")
        );
        sm.setMemberName(rs.getString("member_name"));
        sm.setPlanName(rs.getString("plan_name"));
        return sm;
    }

    @Override
    public List<SubscribedMember> findAllActive() {
        List<SubscribedMember> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE sm.is_archived = 0 ORDER BY sm.id ASC";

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
    public List<SubscribedMember> findAllArchived() {
        List<SubscribedMember> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE sm.is_archived = 1 ORDER BY sm.id ASC";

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
    public SubscribedMember findById(int id) {
        String sql = BASE_SELECT + "WHERE sm.id = ?";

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
    public List<SubscribedMember> findByUserId(int userId) {
        List<SubscribedMember> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE sm.user_id = ? ORDER BY sm.id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findByUserId): " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<SubscribedMember> findByMembershipPlanId(int membershipPlanId) {
        List<SubscribedMember> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE sm.membership_plan_id = ? ORDER BY sm.id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, membershipPlanId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findByMembershipPlanId): " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<SubscribedMember> search(String keyword) {
        List<SubscribedMember> list = new ArrayList<>();
        String sql = BASE_SELECT +
                "WHERE sm.is_archived = 0 AND (" +
                "CONCAT(u.first_name, ' ', u.last_name) LIKE ? OR " +
                "mp.plan_name LIKE ? OR sm.status LIKE ?) " +
                "ORDER BY sm.id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword.trim() + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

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
    public boolean save(SubscribedMember subscribedMember) {
        String sql = "INSERT INTO subscribed_members (user_id, membership_plan_id, start_date, expiration_date, status) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, subscribedMember.getUserId());
            ps.setInt(2, subscribedMember.getMembershipPlanId());
            ps.setDate(3, subscribedMember.getStartDate());
            ps.setDate(4, subscribedMember.getExpirationDate());
            ps.setString(5, subscribedMember.getStatus());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (save): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(SubscribedMember subscribedMember) {
        String sql = "UPDATE subscribed_members SET user_id = ?, membership_plan_id = ?, " +
                "start_date = ?, expiration_date = ?, status = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, subscribedMember.getUserId());
            ps.setInt(2, subscribedMember.getMembershipPlanId());
            ps.setDate(3, subscribedMember.getStartDate());
            ps.setDate(4, subscribedMember.getExpirationDate());
            ps.setString(5, subscribedMember.getStatus());
            ps.setInt(6, subscribedMember.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (update): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE subscribed_members SET status = ? WHERE id = ?";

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
    public boolean archiveById(int id) {
        String sql = "UPDATE subscribed_members SET is_archived = 1 WHERE id = ?";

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
        String sql = "UPDATE subscribed_members SET is_archived = 0 WHERE id = ?";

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
        String sql = "DELETE FROM subscribed_members WHERE id = ?";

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
