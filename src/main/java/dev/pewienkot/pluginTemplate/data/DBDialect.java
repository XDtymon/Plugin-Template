package dev.pewienkot.pluginTemplate.data;

import dev.pewienkot.pluginTemplate.data.DBConnection;
import dev.pewienkot.pluginTemplate.data.DataBaseType;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Returns the statement syntax for different {@link DataBaseType}s
 * All available databaseTypes need to be defined as enum in {@link DataBaseType} class
 */
public final class DBDialect {

    // ======= FIELDS

    private final DataBaseType type;

    // ======= INITIALIZATION

    public DBDialect(DataBaseType type) {
        this.type = type;
    }

    // ======= ACCESS

    public DataBaseType getType() {
        return type;
    }

    // ===================================================================================== COLUMN TYPES

    /** Auto-incremented numeric primary key column definition. */
    public String autoIncrementPrimaryKey() {
        return switch (type) {
            case MY_SQL -> "INT AUTO_INCREMENT PRIMARY KEY";
            case SQLITE -> "INTEGER PRIMARY KEY AUTOINCREMENT";
        };
    }

    /** Text column that is safe to use as a key/index (e.g. UUID, player name). */
    public String keyText(int length) {
        return switch (type) {
            case MY_SQL -> "VARCHAR(" + length + ")";
            case SQLITE -> "TEXT";
        };
    }

    /** UUID stored as text. */
    public String uuid() {
        return keyText(36);
    }

    public String bool() {
        return switch (type) {
            case MY_SQL -> "TINYINT(1)";
            case SQLITE -> "INTEGER";
        };
    }

    /** Timestamp column with the current time as default. */
    public String timestampDefaultNow() {
        return switch (type) {
            case MY_SQL -> "DATETIME DEFAULT CURRENT_TIMESTAMP";
            case SQLITE -> "TEXT DEFAULT CURRENT_TIMESTAMP";
        };
    }

    // ===================================================================================== TABLE

    /** Suffix appended after the closing bracket of CREATE TABLE. */
    public String tableOptions() {
        return switch (type) {
            case MY_SQL -> " ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
            case SQLITE -> "";
        };
    }

    /** Wraps a table/column name in the correct identifier quotes. */
    public String quote(String identifier) {
        return switch (type) {
            case MY_SQL -> "`" + identifier + "`";
            case SQLITE -> "\"" + identifier + "\"";
        };
    }

    // ===================================================================================== QUERIES

    /** INSERT that silently skips rows that already exist. */
    public String insertIgnore(String table, String... columns) {
        String keyword = switch (type) {
            case MY_SQL -> "INSERT IGNORE INTO ";
            case SQLITE -> "INSERT OR IGNORE INTO ";
        };
        return keyword + quote(table) + " (" + columnList(columns) + ") VALUES (" + placeholders(columns.length) + ")";
    }

    /**
     * INSERT or UPDATE when the key already exists.
     *
     * @param keyColumns columns forming the PRIMARY KEY / UNIQUE constraint
     * @param columns    all columns (key columns first, then the rest)
     */
    public String upsert(String table, List<String> keyColumns, List<String> columns) {
        List<String> updatable = columns.stream()
                .filter(c -> !keyColumns.contains(c))
                .toList();

        String base = "INSERT INTO " + quote(table)
                + " (" + columns.stream().map(this::quote).collect(Collectors.joining(", ")) + ")"
                + " VALUES (" + placeholders(columns.size()) + ")";

        // Only keys, nothing to update -> behave like insert ignore
        if (updatable.isEmpty()) {
            return insertIgnore(table, columns.toArray(String[]::new));
        }

        return switch (type) {
            case MY_SQL -> base + " ON DUPLICATE KEY UPDATE " + updatable.stream()
                    .map(c -> quote(c) + " = VALUES(" + quote(c) + ")")
                    .collect(Collectors.joining(", "));
            case SQLITE -> base + " ON CONFLICT(" + keyColumns.stream().map(this::quote).collect(Collectors.joining(", "))
                    + ") DO UPDATE SET " + updatable.stream()
                    .map(c -> quote(c) + " = excluded." + quote(c))
                    .collect(Collectors.joining(", "));
        };
    }

    /** Current date-time as SQL expression. */
    public String now() {
        return switch (type) {
            case MY_SQL -> "NOW()";
            case SQLITE -> "CURRENT_TIMESTAMP";
        };
    }

    // ===================================================================================== HELPERS

    private String columnList(String... columns) {
        return java.util.Arrays.stream(columns).map(this::quote).collect(Collectors.joining(", "));
    }

    private String placeholders(int count) {
        return String.join(", ", java.util.Collections.nCopies(count, "?"));
    }
}