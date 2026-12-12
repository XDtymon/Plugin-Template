package dev.pewienkot.pluginTemplate.data;

/**
 * All Possible DataBase Types
 */
public enum DataBaseType {

    // ======================= ENUMS

    /** MySql DataBase **/
    MY_SQL(0),
    /** SQLite DataBase **/
    SQLITE(1);

    // ======================= FIELDS

    private final int id;

    // ======================= INITIALIZATION

    DataBaseType(int dbTypeID) {
        this.id = dbTypeID;
    }

    // ======================= ACCESS

    public int id() {
        return id;
    }

}
