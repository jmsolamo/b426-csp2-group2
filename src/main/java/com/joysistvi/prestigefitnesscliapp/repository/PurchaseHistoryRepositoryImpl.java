package com.joysistvi.prestigefitnesscliapp.repository;

import com.joysistvi.prestigefitnesscliapp.config.DbConnection;
import com.joysistvi.prestigefitnesscliapp.model.PurchaseHistory;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PurchaseHistoryRepositoryImpl implements PurchaseHistoryRepository {

    private final DbConnection dbConnection;

    private static final String BASE_SELECT =
            "SELECT ph.id, ph.membership_card_id, ph.purchase_reference, ph.category, " +
                    "ph.category_id, ph.amount, ph.status, ph.purchase_date, " +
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
                rs.getString("category"),
                rs.getInt("category_id"),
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
        String sql = BASE_SELECT + "WHERE ph.purchase_reference = ? ORDER BY ph.id DESC";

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
    public List<PurchaseHistory> findByCategory(String category) {
        List<PurchaseHistory> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE ph.category = ? ORDER BY ph.id DESC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, category);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findByCategory): " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<PurchaseHistory> search(String keyword) {
        List<PurchaseHistory> list = new ArrayList<>();
        String sql = BASE_SELECT +
                "WHERE CAST(ph.id AS CHAR) LIKE ? " +
                "OR CAST(ph.membership_card_id AS CHAR) LIKE ? " +
                "OR mc.card_no LIKE ? " +
                "OR ph.purchase_reference LIKE ? " +
                "OR ph.category LIKE ? " +
                "OR CAST(ph.category_id AS CHAR) LIKE ? " +
                "OR ph.status LIKE ? " +
                "OR CAST(ph.amount AS CHAR) LIKE ? " +
                "OR CONCAT(CASE WHEN LOWER(ph.status) = 'refund' THEN '+' WHEN LOWER(ph.status) = 'success' THEN '-' ELSE '' END, CAST(ABS(ph.amount) AS CHAR)) LIKE ? " +
                "OR DATE_FORMAT(ph.purchase_date, '%m-%d-%Y %H:%i:%s') LIKE ? " +
                "OR CONCAT(u.first_name, ' ', u.last_name) LIKE ? " +
                "ORDER BY ph.id DESC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword.trim() + "%";
            for (int i = 1; i <= 11; i++) {
                ps.setString(i, pattern);
            }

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
        String sql = "INSERT INTO purchase_history (membership_card_id, purchase_reference, category, " +
                "category_id, amount, status) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, purchaseHistory.getMembershipCardId());
            ps.setString(2, purchaseHistory.getPurchaseReference());
            ps.setString(3, purchaseHistory.getCategory());
            ps.setInt(4, purchaseHistory.getCategoryId());
            ps.setDouble(5, purchaseHistory.getAmount());
            String status = (purchaseHistory.getStatus() == null || purchaseHistory.getStatus().isBlank())
                    ? "Success" : purchaseHistory.getStatus().trim();
            ps.setString(6, status);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (save): " + e.getMessage());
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

    @Override
    public boolean enrollInClassAtomically(int userId, int fitnessClassId, int membershipCardId,
                                           BigDecimal classFee, String purchaseRef) {
        Connection conn = null;
        try {
            conn = dbConnection.connect();
            conn.setAutoCommit(false);

            String deductSql = "UPDATE membership_card SET balance = balance - ? " +
                    "WHERE id = ? AND balance >= ?";
            try (PreparedStatement ps = conn.prepareStatement(deductSql)) {
                ps.setBigDecimal(1, classFee);
                ps.setInt(2, membershipCardId);
                ps.setBigDecimal(3, classFee);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    System.out.println("Transaction Error: Failed to deduct balance.");
                    return false;
                }
            }

            if (!insertPurchaseAndUpdateRef(conn, membershipCardId, "Fitness Class", fitnessClassId, classFee, purchaseRef, "Success")) {
                conn.rollback();
                System.out.println("Transaction Error: Failed to record purchase.");
                return false;
            }

            String existingCpSql = "SELECT id FROM class_participants WHERE user_id = ? AND fitness_class_id = ? FOR UPDATE";
            Integer existingCpId = null;
            try (PreparedStatement ps = conn.prepareStatement(existingCpSql)) {
                ps.setInt(1, userId);
                ps.setInt(2, fitnessClassId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        existingCpId = rs.getInt("id");
                    }
                }
            }

            if (existingCpId != null) {
                String reactivateSql = "UPDATE class_participants SET status = 'CONFIRMED', enrollment_date = NOW(), is_archived = 0 WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(reactivateSql)) {
                    ps.setInt(1, existingCpId);
                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        System.out.println("Transaction Error: Failed to register participant.");
                        return false;
                    }
                }
            } else {
                String cpSql = "INSERT INTO class_participants " +
                        "(user_id, fitness_class_id, status) VALUES (?, ?, 'CONFIRMED')";
                try (PreparedStatement ps = conn.prepareStatement(cpSql)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, fitnessClassId);
                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        System.out.println("Transaction Error: Failed to register participant.");
                        return false;
                    }
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.out.println("Transaction Error (enrollInClass): " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public boolean subscribeMemberAtomically(int userId, int membershipPlanId, int membershipCardId,
                                              BigDecimal planPrice, Date startDate, Date expirationDate,
                                              String purchaseRef) {
        Connection conn = null;
        try {
            conn = dbConnection.connect();
            conn.setAutoCommit(false);

            String deductSql = "UPDATE membership_card SET balance = balance - ? " +
                    "WHERE id = ? AND balance >= ?";
            try (PreparedStatement ps = conn.prepareStatement(deductSql)) {
                ps.setBigDecimal(1, planPrice);
                ps.setInt(2, membershipCardId);
                ps.setBigDecimal(3, planPrice);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    System.out.println("Transaction Error: Failed to deduct balance.");
                    return false;
                }
            }

            if (!insertPurchaseAndUpdateRef(conn, membershipCardId, "Membership Plan", membershipPlanId, planPrice, purchaseRef, "Success")) {
                conn.rollback();
                System.out.println("Transaction Error: Failed to record purchase.");
                return false;
            }

            String subSql = "INSERT INTO subscribed_members " +
                    "(user_id, membership_plan_id, start_date, expiration_date, status) " +
                    "VALUES (?, ?, ?, ?, 'ACTIVE')";
            try (PreparedStatement ps = conn.prepareStatement(subSql)) {
                ps.setInt(1, userId);
                ps.setInt(2, membershipPlanId);
                ps.setDate(3, startDate);
                ps.setDate(4, expirationDate);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    System.out.println("Transaction Error: Failed to create subscription.");
                    return false;
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.out.println("Transaction Error (subscribeMember): " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public boolean bookTrainingAtomically(int userId, int personalTrainingId, int membershipCardId,
                                           BigDecimal totalAmount, Date bookingDate, Time startTime,
                                           Time endTime, int totalMinutes, String purchaseRef) {
        Connection conn = null;
        try {
            conn = dbConnection.connect();
            conn.setAutoCommit(false);

            String conflictSql = "SELECT tb.id FROM training_booking tb " +
                    "JOIN personal_training pt ON tb.personal_training_id = pt.id " +
                    "WHERE pt.instructor_id = (SELECT instructor_id FROM personal_training WHERE id = ?) " +
                    "AND tb.booking_date = ? " +
                    "AND tb.is_archived = 0 " +
                    "AND tb.status <> 'CANCELLED' " +
                    "AND tb.start_time < ? " +
                    "AND tb.end_time > ? " +
                    "LIMIT 1 FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(conflictSql)) {
                ps.setInt(1, personalTrainingId);
                ps.setDate(2, bookingDate);
                ps.setTime(3, endTime);
                ps.setTime(4, startTime);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        conn.rollback();
                        System.out.println("Transaction Error: Trainer already has a booking overlapping this time.");
                        return false;
                    }
                }
            }

            String deductSql = "UPDATE membership_card SET balance = balance - ? " +
                    "WHERE id = ? AND balance >= ?";
            try (PreparedStatement ps = conn.prepareStatement(deductSql)) {
                ps.setBigDecimal(1, totalAmount);
                ps.setInt(2, membershipCardId);
                ps.setBigDecimal(3, totalAmount);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    System.out.println("Transaction Error: Failed to deduct balance.");
                    return false;
                }
            }

            if (!insertPurchaseAndUpdateRef(conn, membershipCardId, "Personal Instructor", personalTrainingId, totalAmount, purchaseRef, "Success")) {
                conn.rollback();
                System.out.println("Transaction Error: Failed to record purchase.");
                return false;
            }

            String bookSql = "INSERT INTO training_booking " +
                    "(user_id, personal_training_id, booking_date, start_time, end_time, " +
                    "total_minutes, total_amount, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, 'PENDING')";
            try (PreparedStatement ps = conn.prepareStatement(bookSql)) {
                ps.setInt(1, userId);
                ps.setInt(2, personalTrainingId);
                ps.setDate(3, bookingDate);
                ps.setTime(4, startTime);
                ps.setTime(5, endTime);
                ps.setInt(6, totalMinutes);
                ps.setBigDecimal(7, totalAmount);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    System.out.println("Transaction Error: Failed to create booking.");
                    return false;
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.out.println("Transaction Error (bookTraining): " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public boolean recordFailedPurchase(int membershipCardId, String category, int categoryId,
                                        BigDecimal amount, String purchaseRef) {
        Connection conn = null;
        try {
            conn = dbConnection.connect();
            conn.setAutoCommit(false);
            boolean ok = insertPurchaseAndUpdateRef(conn, membershipCardId, category, categoryId, amount, purchaseRef, "Failed");
            if (ok) {
                conn.commit();
            } else {
                conn.rollback();
            }
            return ok;
        } catch (SQLException e) {
            System.out.println("Transaction Error (recordFailedPurchase): " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public boolean cancelFitnessClassAndRefundAllAtomically(int fitnessClassId, BigDecimal fallbackFee,
                                                            String refundPrefix) {
        Connection conn = null;
        try {
            conn = dbConnection.connect();
            conn.setAutoCommit(false);

            String cancelClassSql = "UPDATE fitness_class SET status = 'CANCELLED' WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(cancelClassSql)) {
                ps.setInt(1, fitnessClassId);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            String partSql = "SELECT id, user_id FROM class_participants " +
                    "WHERE fitness_class_id = ? AND is_archived = 0 AND status <> 'CANCELLED' FOR UPDATE";
            List<int[]> participants = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(partSql)) {
                ps.setInt(1, fitnessClassId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        participants.add(new int[]{rs.getInt("id"), rs.getInt("user_id")});
                    }
                }
            }

            int refundedCount = 0;
            for (int[] p : participants) {
                if (!refundSingleParticipant(conn, p[0], p[1], fitnessClassId, fallbackFee, refundPrefix)) {
                    conn.rollback();
                    return false;
                }
                refundedCount++;
            }

            conn.commit();
            if (refundedCount > 0) {
                System.out.println("Refunded " + refundedCount + " enrolled participant(s) to their membership card.");
            }
            return true;

        } catch (SQLException e) {
            System.out.println("Transaction Error (cancelFitnessClassAndRefundAll): " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public boolean refundRescheduledParticipantAtomically(int userId, int fitnessClassId,
                                                          BigDecimal fallbackFee, String refundPrefix) {
        Connection conn = null;
        try {
            conn = dbConnection.connect();
            conn.setAutoCommit(false);

            String findSql = "SELECT id, status FROM class_participants " +
                    "WHERE user_id = ? AND fitness_class_id = ? AND is_archived = 0 FOR UPDATE";
            int cpId = -1;
            String cpStatus = null;
            try (PreparedStatement ps = conn.prepareStatement(findSql)) {
                ps.setInt(1, userId);
                ps.setInt(2, fitnessClassId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        cpId = rs.getInt("id");
                        cpStatus = rs.getString("status");
                    }
                }
            }

            if (cpId <= 0 || "CANCELLED".equalsIgnoreCase(cpStatus)) {
                conn.rollback();
                System.out.println("Error: No active enrollment found for refund.");
                return false;
            }

            if (!refundSingleParticipant(conn, cpId, userId, fitnessClassId, fallbackFee, refundPrefix)) {
                conn.rollback();
                return false;
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.out.println("Transaction Error (refundRescheduledParticipant): " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    private static final class OriginalPurchase {
        final BigDecimal amount;
        final String reference;

        OriginalPurchase(BigDecimal amount, String reference) {
            this.amount = amount;
            this.reference = reference;
        }
    }

    @Override
    public boolean cancelTrainingBookingAndRefundAtomically(int bookingId, Integer scopedInstructorId,
                                                            String fallbackPrefix) {
        Connection conn = null;
        try {
            conn = dbConnection.connect();
            conn.setAutoCommit(false);

            String lockSql = "SELECT tb.user_id, tb.personal_training_id, tb.total_amount, tb.status, tb.is_archived, tb.created_at, " +
                    "pt.instructor_id " +
                    "FROM training_booking tb " +
                    "JOIN personal_training pt ON tb.personal_training_id = pt.id " +
                    "WHERE tb.id = ? FOR UPDATE";
            int userId = -1;
            int ptId = -1;
            BigDecimal bookingAmount = null;
            String currentStatus = null;
            boolean archived = false;
            int instructorId = -1;
            Timestamp bookingCreatedAt = null;

            try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        userId = rs.getInt("user_id");
                        ptId = rs.getInt("personal_training_id");
                        bookingAmount = rs.getBigDecimal("total_amount");
                        currentStatus = rs.getString("status");
                        archived = rs.getInt("is_archived") == 1;
                        instructorId = rs.getInt("instructor_id");
                        bookingCreatedAt = rs.getTimestamp("created_at");
                    }
                }
            }

            if (userId <= 0 || archived || (scopedInstructorId != null && instructorId != scopedInstructorId)) {
                conn.rollback();
                System.out.println("Error: Training schedule #" + bookingId + " not found.");
                return false;
            }
            if ("CANCELLED".equalsIgnoreCase(currentStatus)) {
                conn.rollback();
                System.out.println("Error: Schedule is already cancelled.");
                return false;
            }
            if ("COMPLETED".equalsIgnoreCase(currentStatus)) {
                conn.rollback();
                System.out.println("Error: Cannot cancel a completed schedule.");
                return false;
            }

            OriginalPurchase original = resolveOriginalTrainingPurchase(conn, userId, ptId, bookingAmount, bookingCreatedAt);
            BigDecimal refundAmount = (original != null && original.amount != null
                    && original.amount.compareTo(BigDecimal.ZERO) > 0) ? original.amount : bookingAmount;
            String originalRef = (original != null && original.reference != null && !original.reference.isBlank())
                    ? original.reference.trim() : null;

            if (!creditRefundToMemberCard(conn, userId, "Personal Instructor", ptId, refundAmount, originalRef, fallbackPrefix)) {
                conn.rollback();
                return false;
            }

            String cancelSql = "UPDATE training_booking SET status = 'CANCELLED' WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(cancelSql)) {
                ps.setInt(1, bookingId);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.out.println("Transaction Error (cancelTrainingBookingAndRefund): " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    private boolean refundSingleParticipant(Connection conn, int cpId, int userId, int fitnessClassId,
                                            BigDecimal fallbackFee, String refundPrefix) throws SQLException {
        OriginalPurchase original = resolveOriginalPurchase(conn, userId, fitnessClassId);
        BigDecimal refundAmount = (original != null && original.amount != null
                && original.amount.compareTo(BigDecimal.ZERO) > 0) ? original.amount : fallbackFee;
        String originalRef = (original != null && original.reference != null && !original.reference.isBlank())
                ? original.reference.trim() : null;

        if (!creditRefundToMemberCard(conn, userId, "Fitness Class", fitnessClassId, refundAmount, originalRef, refundPrefix)) {
            return false;
        }

        String cancelCpSql = "UPDATE class_participants SET status = 'CANCELLED' WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(cancelCpSql)) {
            ps.setInt(1, cpId);
            return ps.executeUpdate() > 0;
        }
    }

    private boolean creditRefundToMemberCard(Connection conn, int userId, String category, int categoryId,
                                             BigDecimal refundAmount, String originalRef, String fallbackPrefix) throws SQLException {
        if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return true;
        }
        int cardId = resolveRefundCardId(conn, userId, category, categoryId);
        if (cardId <= 0) {
            System.out.println("Transaction Error: No membership card found to credit refund for user #" + userId + ".");
            return false;
        }
        String creditSql = "UPDATE membership_card SET balance = balance + ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(creditSql)) {
            ps.setBigDecimal(1, refundAmount);
            ps.setInt(2, cardId);
            if (ps.executeUpdate() == 0) {
                return false;
            }
        }
        return (originalRef != null)
                ? insertPurchaseWithExactRef(conn, cardId, category, categoryId, refundAmount, originalRef, "Refund")
                : insertPurchaseAndUpdateRef(conn, cardId, category, categoryId, refundAmount, fallbackPrefix, "Refund");
    }

    private int resolveRefundCardId(Connection conn, int userId, String category, int categoryId) throws SQLException {
        String activeSql = "SELECT id FROM membership_card WHERE user_id = ? AND status IN ('ACTIVE', 'REPLACED') AND is_archived = 0 ORDER BY id DESC LIMIT 1 FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(activeSql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        String purchaseCardSql = "SELECT ph.membership_card_id FROM purchase_history ph " +
                "JOIN membership_card mc ON ph.membership_card_id = mc.id " +
                "WHERE mc.user_id = ? AND ph.category = ? AND ph.category_id = ? AND ph.status = 'Success' " +
                "ORDER BY ph.id DESC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(purchaseCardSql)) {
            ps.setInt(1, userId);
            ps.setString(2, category);
            ps.setInt(3, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("membership_card_id");
                }
            }
        }
        String anyCardSql = "SELECT id FROM membership_card WHERE user_id = ? AND is_archived = 0 ORDER BY id DESC LIMIT 1 FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(anyCardSql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        return -1;
    }

    private OriginalPurchase resolveOriginalTrainingPurchase(Connection conn, int userId, int personalTrainingId,
                                                             BigDecimal expectedAmount, Timestamp bookingCreatedAt) throws SQLException {
        String sql = "SELECT ph.amount, ph.purchase_reference FROM purchase_history ph " +
                "JOIN membership_card mc ON ph.membership_card_id = mc.id " +
                "WHERE mc.user_id = ? AND ph.category = 'Personal Instructor' AND ph.category_id = ? AND ph.status = 'Success' " +
                "AND NOT EXISTS (SELECT 1 FROM purchase_history r WHERE r.purchase_reference = ph.purchase_reference AND r.status = 'Refund') " +
                "ORDER BY (ph.amount = ?) DESC, ABS(TIMESTAMPDIFF(SECOND, ph.purchase_date, COALESCE(?, NOW()))) ASC, ph.id DESC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, personalTrainingId);
            ps.setBigDecimal(3, expectedAmount != null ? expectedAmount : BigDecimal.ZERO);
            ps.setTimestamp(4, bookingCreatedAt);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new OriginalPurchase(rs.getBigDecimal("amount"), rs.getString("purchase_reference"));
                }
            }
        }
        return null;
    }

    private OriginalPurchase resolveOriginalPurchase(Connection conn, int userId, int fitnessClassId) throws SQLException {
        String sql = "SELECT ph.amount, ph.purchase_reference FROM purchase_history ph " +
                "JOIN membership_card mc ON ph.membership_card_id = mc.id " +
                "WHERE mc.user_id = ? AND ph.category = 'Fitness Class' AND ph.category_id = ? AND ph.status = 'Success' " +
                "ORDER BY ph.id DESC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, fitnessClassId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new OriginalPurchase(rs.getBigDecimal("amount"), rs.getString("purchase_reference"));
                }
            }
        }
        return null;
    }

    private boolean insertPurchaseWithExactRef(Connection conn, int membershipCardId, String category,
                                               int categoryId, BigDecimal amount, String purchaseRef, String status) throws SQLException {
        String purchaseSql = "INSERT INTO purchase_history " +
                "(membership_card_id, purchase_reference, category, category_id, amount, status, purchase_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, NOW())";
        try (PreparedStatement ps = conn.prepareStatement(purchaseSql)) {
            ps.setInt(1, membershipCardId);
            ps.setString(2, purchaseRef);
            ps.setString(3, category);
            ps.setInt(4, categoryId);
            ps.setBigDecimal(5, amount);
            ps.setString(6, status);
            return ps.executeUpdate() > 0;
        }
    }

    private boolean insertPurchaseAndUpdateRef(Connection conn, int membershipCardId, String category,
                                               int categoryId, BigDecimal amount, String prefix, String status) throws SQLException {
        String purchaseSql = "INSERT INTO purchase_history " +
                "(membership_card_id, purchase_reference, category, category_id, amount, status, purchase_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, NOW())";
        String updateRefSql = "UPDATE purchase_history SET purchase_reference = ? WHERE id = ?";
        String tempRef = "TEMP-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();

        try (PreparedStatement ps = conn.prepareStatement(purchaseSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, membershipCardId);
            ps.setString(2, tempRef);
            ps.setString(3, category);
            ps.setInt(4, categoryId);
            ps.setBigDecimal(5, amount);
            ps.setString(6, status);
            if (ps.executeUpdate() == 0) {
                return false;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    String datedRef = String.format("%s%s%03d",
                            prefix, LocalDate.now().format(DateTimeFormatter.ofPattern("MMddyyyy")), id);
                    try (PreparedStatement upd = conn.prepareStatement(updateRefSql)) {
                        upd.setString(1, datedRef);
                        upd.setInt(2, id);
                        upd.executeUpdate();
                    }
                    return true;
                }
            }
        }
        return false;
    }

}
