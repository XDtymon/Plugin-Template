package dev.pewienkot.pluginTemplate.data.hook;

import dev.pewienkot.pluginTemplate.data.DataBaseType;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;

public enum ColumnType {

    // ======================= ENUMS

    STRING(String.class, List.of("VARCHAR(255)", "TEXT"), Types.VARCHAR),
    INT(Integer.class, List.of("INT", "INTEGER"), Types.INTEGER),
    LONG(Long.class, List.of("BIGINT", "INTEGER"), Types.BIGINT),
    DOUBLE(Double.class, List.of("DOUBLE", "REAL"), Types.DOUBLE),
    BOOLEAN(Boolean.class, List.of("TINYINT(1)", "INTEGER"), Types.BOOLEAN),
    BYTES(byte[].class, List.of("LONGBLOB", "BLOB"), Types.BLOB);

    // ======================= FIELDS

    private final Class<?> type;
    private final List<String> list;
    private final int sqlType;

    /**
     * @param type    Java type, of the class
     * @param list    Should be defined in the order of {@link DataBaseType#id()}:
     *                <p>MySql version</p>
     *                <p>SQLite version</p>
     * @param sqlType {@link Types} constant, used to write NULL values
     */
    ColumnType(Class<?> type, List<String> list, int sqlType) {
        this.type = type;
        this.list = list;
        this.sqlType = sqlType;
    }

    // ======================= ACCESS

    public Class<?> type() {
        return type;
    }

    /** @return SQL type name in the syntax of the given database */
    public String sql(DataBaseType dbType) {
        return list.get(dbType.id());
    }

    /** @return Value of the column, or null if the value in the database is NULL */
    public Object read(ResultSet result, String column) throws SQLException {
        Object value = switch (this) {
            case STRING -> result.getString(column);
            case INT -> result.getInt(column);
            case LONG -> result.getLong(column);
            case DOUBLE -> result.getDouble(column);
            case BOOLEAN -> result.getBoolean(column);
            case BYTES -> result.getBytes(column);
        };

        return result.wasNull() ? null : value;
    }

    /**
     * Binds the value as a parameter of the statement, null is written as SQL NULL
     *
     * @throws IllegalArgumentException if the value is not of {@link #type()}
     */
    public void write(PreparedStatement statement, int index, Object value) throws SQLException {
        if (value == null) {
            statement.setNull(index, sqlType);
            return;
        }

        if (!type.isInstance(value)) {
            throw new IllegalArgumentException("Column type " + this + " expects " + type.getSimpleName()
                    + ", but got " + value.getClass().getSimpleName());
        }

        switch (this) {
            case STRING -> statement.setString(index, (String) value);
            case INT -> statement.setInt(index, (Integer) value);
            case LONG -> statement.setLong(index, (Long) value);
            case DOUBLE -> statement.setDouble(index, (Double) value);
            case BOOLEAN -> statement.setBoolean(index, (Boolean) value);
            case BYTES -> statement.setBytes(index, (byte[]) value);
        }
    }

}