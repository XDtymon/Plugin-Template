package dev.pewienkot.pluginTemplate.data.hook;

import dev.pewienkot.pluginTemplate.data.DBDialect;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class DBTable {

    // ======================================================= CONSTANTS

    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z_][A-Za-z0-9_]{0,63}");

    // ======================================================= FIELDS

    /** Name of the table **/
    private final String name;
    /** Identifies the key column of the table **/
    private final String keyColumn;


    private final Map<String, ColumnType> columns = new LinkedHashMap<>();

    // ======================================================= INITIALIZATION

    public DBTable(String name, String keyColumn) {
        this.name = requireIdentifier(name);
        this.keyColumn = requireIdentifier(keyColumn);
    }

    public DBTable column(String columnName, ColumnType type) {
        requireIdentifier(columnName);
        if (columnName.equalsIgnoreCase(keyColumn)) {
            throw new IllegalArgumentException("Column '"+columnName+"' is already a key for this table");
        }

        if (columns.containsKey(columnName)) {
            throw new IllegalArgumentException("Column '"+columnName+"' already exists");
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

    public Map<String, ColumnType> getColumns() {
        return columns;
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

    /**
     * Creates a DB {@link java.sql.Statement}, whose task is to create a table if it does not exist
     * @return The DB table creation Statement
     */
    public String createSQL(DBDialect dialect) {
        StringBuilder sql = new StringBuilder("CREATE TABLE IF NOT EXISTS ")
                .append(dialect.quote(name))
                .append(" (")
                .append(dialect.quote(keyColumn)).append(' ')
                .append(dialect.uuid()).append(" PRIMARY KEY");

        columns.forEach((column, type) ->  sql
                .append(", ")
                .append(dialect.quote(column))
                .append(' ')
                .append(type.sql(dialect.getType()))
        );

        return sql.append(')').append(dialect.tableOptions()).toString();
    }

    public String selectSQL(DBDialect dialect) {
        return selectSQL(dialect, columns.keySet());
    }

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


    // ======================================================= UTILITY

    private static String requireIdentifier(String identifier) {
        if (identifier == null || !IDENTIFIER.matcher(identifier).matches()) {
            throw new IllegalArgumentException("Illegal name '" + identifier +"' [Available: small-caps letters, numbers and _, name cannot start with a number");
        }

        return identifier;
    }

}
