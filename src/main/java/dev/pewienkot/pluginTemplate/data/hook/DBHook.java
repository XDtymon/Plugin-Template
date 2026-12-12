package dev.pewienkot.pluginTemplate.data.hook;

import dev.pewienkot.pluginTemplate.data.DBManager;

import javax.print.attribute.standard.OutputBin;
import java.sql.*;
import java.util.*;

/** Connection between the DataBase and the plugin **/
public final class DBHook {

    // ======================== FIELDS

    private final DBManager manager;
    private final DBTable table;

    // ======================== INITIALIZATION

    public DBHook(DBManager manager, DBTable table) {
        this.manager = manager;
        this.table = table;
    }


    // ======================== ACCESS

    public DBTable table() {
        return table;
    }

    // ======================== TABLE

    public void createTable() throws SQLException {
        Connection connection = requireConnection();
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(table.createSQL(manager.dbDialect()));
        }
    }

    // ======================== READING

    /**
     * Whole row of the key as a map [column -> value]
     * @return empty if there's no key
     * @throws SQLException if DB is locked, or it's connection failed
     */
    public Optional<Map<String, Object>> get(UUID key) throws SQLException {
        Connection connection = requireUsableConnection();

        try (PreparedStatement statement = connection.prepareStatement(table.selectSQL(manager.dbDialect()))) {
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
     * Single column of the key
     *
     * @r
     */
    public <T> Optional<T> get(UUID key, String column, Class<T> type) throws SQLException {
        ColumnType columnType = table.getColumnType(column);
        if (columnType.type() != type) {
            throw new IllegalArgumentException("Column '"+column+"' is "+columnType+" ["+columnType.type().getSimpleName()+"], but"+type.getSimpleName()+" was requested");
        }

        Connection connection = requireUsableConnection();

        try (PreparedStatement statement = connection.prepareStatement(table.selectSQL(manager.dbDialect(), List.of(column)))) {
            statement.setString(1, key.toString());

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return Optional.empty();
                return Optional.ofNullable(type.cast(columnType.read(result, column)));
            }
        }
    }

    // ======================== UTILITY

    /** Checks whether DB is connected successfully **/
    private Connection requireConnection() throws SQLException {
        Connection connection = manager.dbConnection().getConnection();
        if (connection == null) throw new SQLException("DataBase is not connected");
        return connection;
    }

    private Connection requireUsableConnection() throws SQLException {
        if (manager.isLocked()) return null;
        return requireConnection();
    }

}
