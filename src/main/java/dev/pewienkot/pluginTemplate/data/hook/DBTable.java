package dev.pewienkot.pluginTemplate.data.hook;

import dev.pewienkot.pluginTemplate.data.DBDialect;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class DBTable {

    // ======================================================= CONSTANTS

    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z_][A-Za-z0-9_]{0,63}");

    // ======================================================= FIELDS

    /** Name of the table **/
    private final String name;
    /** Identifies the key column of the table, the key is always an UUID stored as text **/
    private final String keyColumn;

    private final Map<String, ColumnType> columns = new LinkedHashMap<>();

    // ======================================================= INITIALIZATION

    public DBTable(String name) {
        this(name, "uuid");
    }

    public DBTable(String name, String keyColumn) {
        this.name = requireIdentifier(name);
        this.keyColumn = requireIdentifier(keyColumn);
    }

    /** Adds a column, call before the table is created */
    public DBTable column(String columnName, ColumnType type) {
        requireIdentifier(columnName);
        if (columnName.equalsIgnoreCase(keyColumn)) {
            throw new IllegalArgumentException("Column '" + columnName + "' is already a key for this table");
        }

        if (columns.containsKey(columnName)) {
            throw new IllegalArgumentException("Column '" + columnName + "' already exists");
        }

        columns.put(columnName, type);
        return this;
    }

    // ======================================================= ACCESS

    public String getName() {
        return name;
    }

    public String getKeyColumn() {
        return keyColumn;
    }

    /** @return Columns without the key, in the order they were added */
    public Map<String, ColumnType> getColumns() {
        return Collections.unmodifiableMap(columns);
    }

    /** @throws IllegalArgumentException if the table has no such column */
    public ColumnType getColumnType(String columnName) {
        ColumnType type = columns.get(columnName);
        if (type == null) {
            throw new IllegalArgumentException("Table '" + name + "' has no column '" + columnName + "'");
        }

        return type;
    }

    // ======================================================= QUERIES

    /** CREATE TABLE in the syntax of the given dialect */
    public String createSQL(DBDialect dialect) {
        StringBuilder sql = new StringBuilder("CREATE TABLE IF NOT EXISTS ")
                .append(dialect.quote(name))
                .append(" (")
                .append(dialect.quote(keyColumn)).append(' ').append(dialect.uuid()).append(" PRIMARY KEY");

        columns.forEach((column, type) -> sql
                .append(", ")
                .append(dialect.quote(column)).append(' ').append(type.sql(dialect.getType())));

        return sql.append(')').append(dialect.tableOptions()).toString();
    }

    /** SELECT of all columns for one key, parameter 1 is the key */
    public String selectSQL(DBDialect dialect) {
        return selectSQL(dialect, columns.keySet());
    }

    /** SELECT of the given columns for one key, parameter 1 is the key */
    public String selectSQL(DBDialect dialect, Collection<String> selected) {
        StringBuilder sql = new StringBuilder("SELECT ");
        if (selected.isEmpty()) {
            // If selected.isEmpty() -> check if the key is present
            sql.append(dialect.quote(keyColumn));
        } else {
            boolean first = true;
            for (String column : selected) {
                // Name validation
                getColumnType(column);
                if (!first) sql.append(", ");
                sql.append(dialect.quote(column));
                first = false;
            }
        }

        return sql.append(" FROM ").append(dialect.quote(name))
                .append(" WHERE ").append(dialect.quote(keyColumn)).append(" = ?")
                .toString();
    }

    /**
     * INSERT or UPDATE of the given columns, parameter 1 is the key,
     * the next parameters are the columns in the given order.
     * With no columns it only makes sure that the row exists.
     */
    public String upsertSQL(DBDialect dialect, Collection<String> selected) {
        List<String> all = new ArrayList<>();
        all.add(keyColumn);

        for (String column : selected) {
            // Name validation
            getColumnType(column);
            all.add(column);
        }

        return dialect.upsert(name, List.of(keyColumn), all);
    }

    /** DELETE of one key, parameter 1 is the key */
    public String deleteSQL(DBDialect dialect) {
        return "DELETE FROM " + dialect.quote(name) + " WHERE " + dialect.quote(keyColumn) + " = ?";
    }

    // ======================================================= UTILITY

    private static String requireIdentifier(String identifier) {
        if (identifier == null || !IDENTIFIER.matcher(identifier).matches()) {
            throw new IllegalArgumentException("Illegal name '" + identifier + "' [Available: letters, numbers and _, name cannot start with a number]");
        }

        return identifier;
    }
}