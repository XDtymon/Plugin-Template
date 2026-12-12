package dev.pewienkot.pluginTemplate.data.hook;

import dev.pewienkot.pluginTemplate.data.DataBaseType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Available columnTypes for DB usage */
public enum ColumnType {

    // ======================= ENUMS

    STRING(String.class, List.of("VARCHAR(255)", "TEXT")),
    INT(Integer.class, List.of("INT", "INTEGER")),
    LONG(Long.class, List.of("BIGINT", "INTEGER")),
    DOUBLE(Double.class, List.of("DOUBLE", "REAL")),
    BOOLEAN(Boolean.class, List.of("TINYINT(1)", "INTEGER")),
    BYTES(byte[].class, List.of("LONGBLOB", "BLOB"));

    // ======================= FIELDS

    private final Class<?> type;
    private final List<String> list;

    /**
     * @param type Java type, of the class
     * @param list Should be defined in the order of {@link DataBaseType#id()}:
     *             <p>MySql version</p>
     *             <p>SQLite version</p>
     */
    ColumnType(Class<?> type, List<String> list) {
        this.type = type;
        this.list = list;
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

}