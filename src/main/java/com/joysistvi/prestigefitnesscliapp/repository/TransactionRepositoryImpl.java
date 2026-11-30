package com.joysistvi.prestigefitnesscliapp.repository;

import com.joysistvi.prestigefitnesscliapp.config.DbConnection;

import java.math.BigDecimal;
import java.sql.*;

public class TransactionRepositoryImpl implements TransactionRepository {

    private final DbConnection dbConnection;

    public TransactionRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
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

            String purchaseSql = "INSERT INTO purchase_history " +
                    "(membership_card_id, purchase_reference, purchase_type, item_id, amount, status, purchase_date) " +
                    "VALUES (?, ?, 'CLASS', ?, ?, 'COMPLETED', NOW())";
            try (PreparedStatement ps = conn.prepareStatement(purchaseSql)) {
                ps.setInt(1, membershipCardId);
                ps.setString(2, purchaseRef);
                ps.setInt(3, fitnessClassId);
                ps.setBigDecimal(4, classFee);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    System.out.println("Transaction Error: Failed to record purchase.");
                    return false;
                }
            }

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

            String purchaseSql = "INSERT INTO purchase_history " +
                    "(membership_card_id, purchase_reference, purchase_type, item_id, amount, status, purchase_date) " +
                    "VALUES (?, ?, 'MEMBERSHIP', ?, ?, 'COMPLETED', NOW())";
            try (PreparedStatement ps = conn.prepareStatement(purchaseSql)) {
                ps.setInt(1, membershipCardId);
                ps.setString(2, purchaseRef);
                ps.setInt(3, membershipPlanId);
                ps.setBigDecimal(4, planPrice);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    System.out.println("Transaction Error: Failed to record purchase.");
                    return false;
                }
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
                                           Time endTime, BigDecimal totalHours, String purchaseRef) {
        Connection conn = null;
        try {
            conn = dbConnection.connect();
            conn.setAutoCommit(false);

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

            String purchaseSql = "INSERT INTO purchase_history " +
                    "(membership_card_id, purchase_reference, purchase_type, item_id, amount, status, purchase_date) " +
                    "VALUES (?, ?, 'PERSONAL_TRAINING', ?, ?, 'COMPLETED', NOW())";
            try (PreparedStatement ps = conn.prepareStatement(purchaseSql)) {
                ps.setInt(1, membershipCardId);
                ps.setString(2, purchaseRef);
                ps.setInt(3, personalTrainingId);
                ps.setBigDecimal(4, totalAmount);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    System.out.println("Transaction Error: Failed to record purchase.");
                    return false;
                }
            }

            String bookSql = "INSERT INTO training_booking " +
                    "(user_id, personal_training_id, booking_date, start_time, end_time, " +
                    "total_hours, total_amount, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, 'CONFIRMED')";
            try (PreparedStatement ps = conn.prepareStatement(bookSql)) {
                ps.setInt(1, userId);
                ps.setInt(2, personalTrainingId);
                ps.setDate(3, bookingDate);
                ps.setTime(4, startTime);
                ps.setTime(5, endTime);
                ps.setBigDecimal(6, totalHours);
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
}
