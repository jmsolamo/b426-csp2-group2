package com.joysistvi.prestigefitnesscliapp.repository;

import com.joysistvi.prestigefitnesscliapp.config.DbConnection;
import com.joysistvi.prestigefitnesscliapp.model.ClassParticipant;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClassParticipantRepositoryImpl implements ClassParticipantRepository {

    private final DbConnection dbConnection;

    private static final String BASE_SELECT =
            "SELECT cp.id, cp.user_id, cp.fitness_class_id, cp.enrollment_date, " +
                    "cp.status, cp.is_archived, cp.created_at, " +
                    "CONCAT(u.first_name, ' ', u.last_name) AS member_name, " +
                    "fc.class_name " +
                    "FROM class_participants cp " +
                    "JOIN users u ON cp.user_id = u.id " +
                    "JOIN fitness_class fc ON cp.fitness_class_id = fc.id ";

    public ClassParticipantRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    private ClassParticipant mapRow(ResultSet rs) throws SQLException {
        ClassParticipant cp = new ClassParticipant(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getInt("fitness_class_id"),
                rs.getTimestamp("enrollment_date"),
                rs.getString("status"),
                rs.getBoolean("is_archived"),
                rs.getTimestamp("created_at")
        );
        cp.setMemberName(rs.getString("member_name"));
        cp.setClassName(rs.getString("class_name"));
        return cp;
    }

    @Override
    public List<ClassParticipant> findAllActive() {
        List<ClassParticipant> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE cp.is_archived = 0 ORDER BY cp.id ASC";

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
    public List<ClassParticipant> findAllArchived() {
        List<ClassParticipant> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE cp.is_archived = 1 ORDER BY cp.id ASC";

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
    public ClassParticipant findById(int id) {
        String sql = BASE_SELECT + "WHERE cp.id = ?";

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
    public List<ClassParticipant> findByUserId(int userId) {
        List<ClassParticipant> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE cp.user_id = ? ORDER BY cp.id ASC";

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
    public List<ClassParticipant> findByFitnessClassId(int fitnessClassId) {
        List<ClassParticipant> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE cp.fitness_class_id = ? ORDER BY cp.id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, fitnessClassId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findByFitnessClassId): " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<ClassParticipant> search(String keyword) {
        List<ClassParticipant> list = new ArrayList<>();
        String sql = BASE_SELECT +
                "WHERE cp.is_archived = 0 AND (" +
                "CONCAT(u.first_name, ' ', u.last_name) LIKE ? OR " +
                "fc.class_name LIKE ? OR cp.status LIKE ?) " +
                "ORDER BY cp.id ASC";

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
    public ClassParticipant findByUserIdAndClassId(int userId, int fitnessClassId) {
        String sql = BASE_SELECT + "WHERE cp.user_id = ? AND cp.fitness_class_id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, fitnessClassId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findByUserIdAndClassId): " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean save(ClassParticipant classParticipant) {
        String sql = "INSERT INTO class_participants (user_id, fitness_class_id, status) VALUES (?, ?, ?)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, classParticipant.getUserId());
            ps.setInt(2, classParticipant.getFitnessClassId());
            ps.setString(3, classParticipant.getStatus());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (save): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(ClassParticipant classParticipant) {
        String sql = "UPDATE class_participants SET user_id = ?, fitness_class_id = ?, status = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, classParticipant.getUserId());
            ps.setInt(2, classParticipant.getFitnessClassId());
            ps.setString(3, classParticipant.getStatus());
            ps.setInt(4, classParticipant.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (update): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE class_participants SET status = ? WHERE id = ?";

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
    public boolean markConfirmedPendingByClassId(int fitnessClassId) {
        String sql = "UPDATE class_participants SET status = 'PENDING' " +
                "WHERE fitness_class_id = ? AND is_archived = 0 AND status = 'CONFIRMED'";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, fitnessClassId);
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Repository Error (markConfirmedPendingByClassId): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean archiveById(int id) {
        String sql = "UPDATE class_participants SET is_archived = 1 WHERE id = ?";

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
        String sql = "UPDATE class_participants SET is_archived = 0 WHERE id = ?";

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
        String sql = "DELETE FROM class_participants WHERE id = ?";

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
