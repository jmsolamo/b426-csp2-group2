package com.joysistvi.prestigefitnesscliapp.repository;

import com.joysistvi.prestigefitnesscliapp.config.DbConnection;
import com.joysistvi.prestigefitnesscliapp.model.MembershipPlan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MembershipPlanRepositoryImpl implements MembershipPlanRepository {

    private final DbConnection dbConnection;

    public MembershipPlanRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    private MembershipPlan mapRow(ResultSet rs) throws SQLException {
        return new MembershipPlan(
                rs.getInt("id"),
                rs.getString("plan_name"),
                rs.getString("description"),
                rs.getInt("duration"),
                rs.getBigDecimal("price"),
                rs.getBoolean("is_archived"),
                rs.getTimestamp("created_at")
        );
    }

    @Override
    public List<MembershipPlan> findAllActive() {
        List<MembershipPlan> plans = new ArrayList<>();
        String sql = "SELECT * FROM membership_plan WHERE is_archived = 0 ORDER BY id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                plans.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findAllActive): " + e.getMessage());
        }
        return plans;
    }

    @Override
    public List<MembershipPlan> findAllArchived() {
        List<MembershipPlan> plans = new ArrayList<>();
        String sql = "SELECT * FROM membership_plan WHERE is_archived = 1 ORDER BY id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                plans.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findAllArchived): " + e.getMessage());
        }
        return plans;
    }

    @Override
    public MembershipPlan findById(int id) {
        String sql = "SELECT * FROM membership_plan WHERE id = ?";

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
    public List<MembershipPlan> search(String keyword) {
        List<MembershipPlan> plans = new ArrayList<>();
        String sql = "SELECT * FROM membership_plan WHERE is_archived = 0 "
                + "AND (plan_name LIKE ? OR description LIKE ?) ORDER BY id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    plans.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (search): " + e.getMessage());
        }
        return plans;
    }

    @Override
    public boolean save(MembershipPlan plan) {
        String sql = "INSERT INTO membership_plan (plan_name, description, duration, price) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, plan.getPlanName());
            ps.setString(2, plan.getDescription());
            ps.setInt(3, plan.getDuration());
            ps.setBigDecimal(4, plan.getPrice());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (save): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(MembershipPlan plan) {
        String sql = "UPDATE membership_plan SET plan_name = ?, description = ?, "
                + "duration = ?, price = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, plan.getPlanName());
            ps.setString(2, plan.getDescription());
            ps.setInt(3, plan.getDuration());
            ps.setBigDecimal(4, plan.getPrice());
            ps.setInt(5, plan.getId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (update): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean archiveById(int id) {
        String sql = "UPDATE membership_plan SET is_archived = 1 WHERE id = ?";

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
        String sql = "UPDATE membership_plan SET is_archived = 0 WHERE id = ?";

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
        String sql = "DELETE FROM membership_plan WHERE id = ?";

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
