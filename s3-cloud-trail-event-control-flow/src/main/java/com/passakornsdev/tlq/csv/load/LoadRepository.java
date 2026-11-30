package com.passakornsdev.tlq.csv.load;

import com.passakornsdev.tlq.csv.database.DatabaseConfig;
import com.passakornsdev.tlq.csv.database.PipelineInfoRepository;
import com.passakornsdev.tlq.csv.transform.PaymentRecordSchema;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

final class LoadRepository {
    private static final List<String> COLUMNS = PaymentRecordSchema.databaseColumnNames();

    private final DatabaseConfig databaseConfig;

    LoadRepository(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    boolean loadIfNew(String objectKey, String runId, List<List<String>> records) {
        try (Connection connection = databaseConfig.openConnection()) {
            ensureSchema(connection);
            insertRecords(connection, objectKey, runId, records);
            if (!claimObject(connection, objectKey)) {
                return false;
            }
            return true;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load destination object " + objectKey, exception);
        }
    }

    private void ensureSchema(Connection connection) throws SQLException {
        new PipelineInfoRepository(databaseConfig).ensureSchema(connection);
        try (Statement statement = connection.createStatement()) {
            statement.execute("""
                CREATE TABLE IF NOT EXISTS loaded_destination_objects (
                    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                    object_key_hash BINARY(32) NOT NULL,
                    object_key VARCHAR(1024) NOT NULL,
                    UNIQUE KEY uq_loaded_destination_objects_key_hash (object_key_hash),
                    loaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                )
                """);

            String columns = COLUMNS.stream()
                .map(column -> "`%s` %s".formatted(column, columnType(column)))
                .collect(Collectors.joining(",\n"));
            statement.execute("""
                CREATE TABLE IF NOT EXISTS payments_raw (
                    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                    run_id VARCHAR(1024) NOT NULL,
                    source_object_key VARCHAR(1024) NOT NULL,
                    %s,
                    UNIQUE KEY uq_payments_raw_record_id (recordId),
                    loaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                )
                """.formatted(columns));
        }
        ensureRecordIdColumn(connection);
        ensureRecordIdIndex(connection);
    }

    private String columnType(String column) {
        return switch (column) {
            case "recipientState" -> "VARCHAR(255)";
            case "programYear" -> "VARCHAR(32)";
            case "totalAmountOfPaymentUsdollars" -> "VARCHAR(64)";
            case "recordId" -> "VARCHAR(255)";
            default -> "TEXT";
        };
    }

    private void ensureRecordIdColumn(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
            SELECT data_type, character_maximum_length
            FROM information_schema.columns
            WHERE table_schema = DATABASE()
                AND table_name = 'payments_raw'
                AND column_name = 'recordId'
            """);
             var results = statement.executeQuery()) {
            if (!results.next()) {
                throw new SQLException("payments_raw is missing the recordId column");
            }
            if ("varchar".equalsIgnoreCase(results.getString("data_type"))
                && results.getLong("character_maximum_length") == 255) {
                return;
            }
        }

        try (Statement statement = connection.createStatement()) {
            statement.execute("ALTER TABLE payments_raw MODIFY COLUMN `recordId` VARCHAR(255)");
        }
    }

    private void ensureRecordIdIndex(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
            SELECT 1
            FROM information_schema.statistics
            WHERE table_schema = DATABASE()
                AND table_name = 'payments_raw'
                AND index_name = 'uq_payments_raw_record_id'
            """);
             var results = statement.executeQuery()) {
            if (results.next()) {
                return;
            }
        }

        try (Statement statement = connection.createStatement()) {
            statement.execute(
                "CREATE UNIQUE INDEX uq_payments_raw_record_id ON payments_raw (`recordId`)"
            );
        }
    }

    private boolean claimObject(Connection connection, String objectKey) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
            "INSERT IGNORE INTO loaded_destination_objects (object_key_hash, object_key) VALUES (?, ?)"
        )) {
            statement.setBytes(1, objectKeyHash(objectKey));
            statement.setString(2, objectKey);
            return statement.executeUpdate() == 1;
        }
    }

    private byte[] objectKeyHash(String objectKey) {
        try {
            return MessageDigest.getInstance("SHA-256")
                .digest(objectKey.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private void insertRecords(
        Connection connection,
        String objectKey,
        String runId,
        List<List<String>> records
    ) throws SQLException {
        String columns = COLUMNS.stream().map(column -> "`%s`".formatted(column))
            .collect(Collectors.joining(", "));
        String placeholders = IntStream.range(0, COLUMNS.size() + 2)
            .mapToObj(index -> "?")
            .collect(Collectors.joining(", "));
        String updates = IntStream.range(0, COLUMNS.size() + 2)
            .mapToObj(index -> {
                String column = switch (index) {
                    case 0 -> "run_id";
                    case 1 -> "source_object_key";
                    default -> COLUMNS.get(index - 2);
                };
                return "`%s` = VALUES(`%s`)".formatted(column, column);
            })
            .collect(Collectors.joining(", "));
        String sql = """
            INSERT INTO payments_raw (run_id, source_object_key, %s) VALUES (%s)
            ON DUPLICATE KEY UPDATE %s, loaded_at = CURRENT_TIMESTAMP
            """.formatted(columns, placeholders, updates);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (List<String> values : records) {
                statement.setString(1, runId);
                statement.setString(2, objectKey);
                for (int index = 0; index < values.size(); index++) {
                    statement.setString(index + 3, values.get(index));
                }
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }
}
