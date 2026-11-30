package com.joysistvi.prestigefitnesscliapp.repository;

import com.joysistvi.prestigefitnesscliapp.config.DbConnection;
import com.joysistvi.prestigefitnesscliapp.model.FitnessClass;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FitnessClassRepositoryImpl implements FitnessClassRepository {

    private final DbConnection dbConnection;

    public FitnessClassRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    private FitnessClass mapRow(ResultSet rs) throws SQLException {
        FitnessClass fc = new FitnessClass(
                rs.getInt("id"),
                rs.getInt("instructor_id"),
                rs.getString("class_name"),
                rs.getString("category"),
                rs.getString("description"),
                rs.getInt("duration_minutes"),
                rs.getBigDecimal("class_fee"),
                rs.getInt("capacity"),
                rs.getDate("schedule_date"),
                rs.getTime("start_time"),
                rs.getTime("end_time"),
                rs.getString("status"),
                rs.getBoolean("is_archived"),
                rs.getTimestamp("created_at")
        );
        try {
            fc.setInstructorName(rs.getString("instructor_name"));
        } catch (SQLException ignored) {}
        return fc;
    }

    @Override
    public List<FitnessClass> findAllActive() {
        List<FitnessClass> classes = new ArrayList<>();
        String sql = "SELECT fc.*, CONCAT(u.first_name, ' ', u.last_name) AS instructor_name "
                + "FROM fitness_class fc JOIN users u ON fc.instructor_id = u.id "
                + "WHERE fc.is_archived = 0 ORDER BY fc.id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                classes.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findAllActive): " + e.getMessage());
        }
        return classes;
    }

    @Override
    public List<FitnessClass> findAllArchived() {
        List<FitnessClass> classes = new ArrayList<>();
        String sql = "SELECT fc.*, CONCAT(u.first_name, ' ', u.last_name) AS instructor_name "
                + "FROM fitness_class fc JOIN users u ON fc.instructor_id = u.id "
                + "WHERE fc.is_archived = 1 ORDER BY fc.id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                classes.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findAllArchived): " + e.getMessage());
        }
        return classes;
    }

    @Override
    public FitnessClass findById(int id) {
        String sql = "SELECT fc.*, CONCAT(u.first_name, ' ', u.last_name) AS instructor_name "
                + "FROM fitness_class fc JOIN users u ON fc.instructor_id = u.id WHERE fc.id = ?";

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
    public List<FitnessClass> findByInstructorId(int instructorId) {
        List<FitnessClass> classes = new ArrayList<>();
        String sql = "SELECT fc.*, CONCAT(u.first_name, ' ', u.last_name) AS instructor_name "
                + "FROM fitness_class fc JOIN users u ON fc.instructor_id = u.id "
                + "WHERE fc.instructor_id = ? AND fc.is_archived = 0 ORDER BY fc.id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, instructorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    classes.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findByInstructorId): " + e.getMessage());
        }
        return classes;
    }

    @Override
    public int countParticipants(int fitnessClassId) {
        String sql = "SELECT COUNT(*) FROM class_participants "
                + "WHERE fitness_class_id = ? AND is_archived = 0 AND status != 'CANCELLED'";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, fitnessClassId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (countParticipants): " + e.getMessage());
        }
        return 0;
    }

    @Override
    public List<FitnessClass> search(String keyword) {
        List<FitnessClass> classes = new ArrayList<>();
        String sql = "SELECT fc.*, CONCAT(u.first_name, ' ', u.last_name) AS instructor_name "
                + "FROM fitness_class fc JOIN users u ON fc.instructor_id = u.id "
                + "WHERE fc.is_archived = 0 "
                + "AND (CAST(fc.id AS CHAR) LIKE ? "
                + "OR fc.class_name LIKE ? "
                + "OR fc.category LIKE ? "
                + "OR fc.description LIKE ? "
                + "OR CONCAT(u.first_name, ' ', u.last_name) LIKE ? "
                + "OR CAST(fc.class_fee AS CHAR) LIKE ? "
                + "OR DATE_FORMAT(fc.schedule_date, '%m-%d-%Y') LIKE ? "
                + "OR CAST(fc.schedule_date AS CHAR) LIKE ? "
                + "OR TIME_FORMAT(fc.start_time, '%H:%i') LIKE ? "
                + "OR TIME_FORMAT(fc.end_time, '%H:%i') LIKE ? "
                + "OR CONCAT(fc.duration_minutes, ' mins') LIKE ? "
                + "OR fc.status LIKE ?) "
                + "ORDER BY fc.id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            for (int i = 1; i <= 12; i++) {
                ps.setString(i, pattern);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    classes.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (search): " + e.getMessage());
        }
        return classes;
    }

    @Override
    public boolean save(FitnessClass fc) {
        String sql = "INSERT INTO fitness_class (instructor_id, class_name, category, description, "
                + "duration_minutes, class_fee, capacity, schedule_date, start_time, end_time, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, fc.getInstructorId());
            ps.setString(2, fc.getClassName());
            ps.setString(3, fc.getCategory());
            ps.setString(4, fc.getDescription());
            ps.setInt(5, fc.getDurationMinutes());
            ps.setBigDecimal(6, fc.getClassFee());
            ps.setInt(7, fc.getCapacity());
            ps.setDate(8, fc.getScheduleDate());
            ps.setTime(9, fc.getStartTime());
            ps.setTime(10, fc.getEndTime());
            ps.setString(11, fc.getStatus() != null ? fc.getStatus() : "UPCOMING");
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (save): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(FitnessClass fc) {
        String sql = "UPDATE fitness_class SET instructor_id = ?, class_name = ?, category = ?, "
                + "description = ?, duration_minutes = ?, class_fee = ?, capacity = ?, "
                + "schedule_date = ?, start_time = ?, end_time = ?, status = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, fc.getInstructorId());
            ps.setString(2, fc.getClassName());
            ps.setString(3, fc.getCategory());
            ps.setString(4, fc.getDescription());
            ps.setInt(5, fc.getDurationMinutes());
            ps.setBigDecimal(6, fc.getClassFee());
            ps.setInt(7, fc.getCapacity());
            ps.setDate(8, fc.getScheduleDate());
            ps.setTime(9, fc.getStartTime());
            ps.setTime(10, fc.getEndTime());
            ps.setString(11, fc.getStatus());
            ps.setInt(12, fc.getId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (update): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean archiveById(int id) {
        String sql = "UPDATE fitness_class SET is_archived = 1 WHERE id = ?";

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
        String sql = "UPDATE fitness_class SET is_archived = 0 WHERE id = ?";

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
        String sql = "DELETE FROM fitness_class WHERE id = ?";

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
