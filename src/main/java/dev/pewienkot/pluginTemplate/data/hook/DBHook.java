package dev.pewienkot.pluginTemplate.data.hook;

import dev.pewienkot.pluginTemplate.data.DBDialect;
import dev.pewienkot.pluginTemplate.data.DBManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Base of all table hooks: one subclass per table.
 * It owns the {@link DBTable} and talks to the DataBase of the {@link DBManager},
 * the subclass only describes the table and adds its own typed methods:
 *
 * <pre>{@code
 * public class PlayerDataHook extends DBHook {
 *
 *     public PlayerDataHook(DBManager manager) {
 *         super(manager, new DBTable("player_data")
 *                 .column("name", ColumnType.STRING)
 *                 .column("coins", ColumnType.INT));
 *     }
 *
 *     public int coins(UUID player) throws SQLException {
 *         return get(player, "coins", Integer.class).orElse(0);
 *     }
 * }
 * }</pre>
 * <p>
 * All methods are blocking, do not call them on the main server thread.
 * While the DataBase is locked, reading and writing throws {@link SQLException},
 * so a locked DataBase can never be mistaken for "no data".
 */
public abstract class DBHook {

    // ======================== FIELDS

    protected final DBManager manager;
    private final DBTable table;

    // ======================== INITIALIZATION

    protected DBHook(DBManager manager, DBTable table) {
        this.manager = manager;
        this.table = table;
    }

    // ======================== ACCESS

    public DBTable table() {
        return table;
    }

    /** Dialect of the connected DataBase, for subclasses building their own queries */
    protected DBDialect dialect() {
        return manager.dbDialect();
    }

    /**
     * Live connection, for subclasses running their own queries
     *
     * @throws SQLException if the DataBase is locked or not connected
     */
    protected Connection connection() throws SQLException {
        return requireUsableConnection();
    }

    // ======================== TABLE

    /**
     * Creates the table if it does not exist yet.
     * Needs a live connection, it does not matter whether the DataBase is locked.
     */
    public void createTable() throws SQLException {
        Connection connection = requireConnection();

        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(table.createSQL(dialect()));
        }
    }

    // ======================== READING

    /**
     * Whole row of the key as a map [column -> value], in the order of the table columns.
     * A NULL in the database is present in the map as null.
     *
     * @return empty if there is no row with this key
     * @throws SQLException if the DataBase is locked, disconnected or the query failed
     */
    public Optional<Map<String, Object>> get(UUID key) throws SQLException {
        Connection connection = requireUsableConnection();

        try (PreparedStatement statement = connection.prepareStatement(table.selectSQL(dialect()))) {
            statement.setString(1, key.toString());

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return Optional.empty();

                Map<String, Object> row = new LinkedHashMap<>();
                for (Map.Entry<String, ColumnType> column : table.getColumns().entrySet()) {
                    row.put(column.getKey(), column.getValue().read(result, column.getKey()));
                }

                return Optional.of(row);
            }
        }
    }

    /**
     * Single column of the key.
     * The class has to match the {@link ColumnType#type()} of the column
     * [STRING = String, INT = Integer, LONG = Long, DOUBLE = Double, BOOLEAN = Boolean, BYTES = byte[]]
     *
     * @return empty if there is no row with this key or the value is NULL
     * @throws IllegalArgumentException if the column does not exist or the class does not match
     * @throws SQLException             if the DataBase is locked, disconnected or the query failed
     */
    public <T> Optional<T> get(UUID key, String column, Class<T> type) throws SQLException {
        ColumnType columnType = table.getColumnType(column);
        if (columnType.type() != type) {
            throw new IllegalArgumentException("Column '" + column + "' is " + columnType
                    + " [" + columnType.type().getSimpleName() + "], but " + type.getSimpleName() + " was requested");
        }

        Connection connection = requireUsableConnection();

        try (PreparedStatement statement = connection.prepareStatement(table.selectSQL(dialect(), List.of(column)))) {
            statement.setString(1, key.toString());

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return Optional.empty();
                return Optional.ofNullable(type.cast(columnType.read(result, column)));
            }
        }
    }

    /** @return true if a row with this key exists */
    public boolean exists(UUID key) throws SQLException {
        Connection connection = requireUsableConnection();

        try (PreparedStatement statement = connection.prepareStatement(table.selectSQL(dialect(), List.of()))) {
            statement.setString(1, key.toString());

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    // ======================== WRITING

    /** Writes a single column of the key, creates the row if it does not exist */
    public void set(UUID key, String column, Object value) throws SQLException {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put(column, value);
        set(key, values);
    }

    /**
     * Writes the given columns of the key [column -> value], creates the row if it does not exist.
     * Columns that are not in the map stay untouched, a null value is written as SQL NULL.
     * With an empty map it only makes sure that the row exists.
     *
     * @throws IllegalArgumentException if a column does not exist or a value does not match its type
     * @throws SQLException             if the DataBase is locked, disconnected or the query failed
     */
    public void set(UUID key, Map<String, Object> values) throws SQLException {
        List<String> columns = new ArrayList<>(values.keySet());

        // Validation before touching the DataBase
        for (String column : columns) table.getColumnType(column);

        Connection connection = requireUsableConnection();

        try (PreparedStatement statement = connection.prepareStatement(table.upsertSQL(dialect(), columns))) {
            statement.setString(1, key.toString());

            int index = 2;
            for (String column : columns) {
                table.getColumnType(column).write(statement, index++, values.get(column));
            }

            statement.executeUpdate();
        }
    }

    /** @return true if a row was deleted */
    public boolean delete(UUID key) throws SQLException {
        Connection connection = requireUsableConnection();

        try (PreparedStatement statement = connection.prepareStatement(table.deleteSQL(dialect()))) {
            statement.setString(1, key.toString());
            return statement.executeUpdate() > 0;
        }
    }

    // ======================== UTILITY

    /** Connection of the manager, reconnects if the link was lost */
    private Connection requireConnection() throws SQLException {
        Connection connection = manager.dbConnection().getConnection();
        if (connection == null) throw new SQLException("DataBase is not connected");
        return connection;
    }

    /** Same as {@link #requireConnection()}, but refuses to work while the DataBase is locked */
    private Connection requireUsableConnection() throws SQLException {
        if (manager.isLocked()) throw new SQLException("DataBase is locked");
        return requireConnection();
    }

}