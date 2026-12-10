package com.wiremit.transfer.repository;

import com.wiremit.transfer.model.Transfer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class TransferRepository {

    private final JdbcTemplate jdbcTemplate;

    public TransferRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Check whether a customer exists
    public boolean customerExists(Integer customerId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM customers WHERE id = ?",
                Integer.class,
                customerId);

        return count != null && count > 0;
    }

    // Check whether a recipient belongs to a customer
    public boolean recipientBelongsToCustomer(
            Integer customerId, Integer recipientId) {

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM recipients WHERE id = ? AND customer_id = ?",
                Integer.class,
                recipientId,
                customerId);

        return count != null && count > 0;
    }

    // Save a new transfer
    public Transfer save(
            Integer customerId,
            Integer recipientId,
            BigDecimal amount,
            BigDecimal fee,
            BigDecimal total) {

        String sql = """
                INSERT INTO transfers
                (customer_id, recipient_id, amount, fee, total, status)
                VALUES (?, ?, ?, ?, ?, 'PENDING')
                RETURNING id, customer_id, recipient_id, amount, fee,
                          total, status, created_at
                """;

        return jdbcTemplate.queryForObject(
                sql,
                transferRowMapper,
                customerId,
                recipientId,
                amount,
                fee,
                total);
    }

    // Find one transfer by ID
    public Optional<Transfer> findById(Integer id) {
        List<Transfer> results = jdbcTemplate.query(
                "SELECT * FROM transfers WHERE id = ?",
                transferRowMapper,
                id);

        return results.stream().findFirst();
    }

    // Get transfers belonging to a customer
    public List<Transfer> findByCustomer(
            Integer customerId, String status) {

        String sql = "SELECT * FROM transfers WHERE customer_id = ?";

        if (status != null && !status.isBlank()) {
            sql += " AND status = ?";
        }

        sql += " ORDER BY created_at DESC";

        if (status != null && !status.isBlank()) {
            return jdbcTemplate.query(
                    sql, transferRowMapper, customerId, status);
        }

        return jdbcTemplate.query(
                sql, transferRowMapper, customerId);
    }

    // Update transfer status
    public int updateStatus(Integer id, String status) {
        return jdbcTemplate.update(
                "UPDATE transfers SET status = ? WHERE id = ?",
                status,
                id);
    }

    // Convert database rows into Transfer objects
    private final RowMapper<Transfer> transferRowMapper = new RowMapper<Transfer>() {

        @Override
        public Transfer mapRow(ResultSet rs, int rowNum)
                throws SQLException {

            return new Transfer(
                    rs.getInt("id"),
                    rs.getInt("customer_id"),
                    rs.getInt("recipient_id"),
                    rs.getBigDecimal("amount"),
                    rs.getBigDecimal("fee"),
                    rs.getBigDecimal("total"),
                    rs.getString("status"),
                    rs.getTimestamp("created_at").toLocalDateTime());
        }
    };
}