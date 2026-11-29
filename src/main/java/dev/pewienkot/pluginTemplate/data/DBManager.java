package dev.pewienkot.pluginTemplate.data;

import dev.pewienkot.pluginTemplate.PluginTemplate;
import dev.pewienkot.pluginTemplate.messages.Messages;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

/**
 * Manages the connected DataBase
 */
public class DBManager {

    // ===================================================================================== FIELDS

    /**
     * DataBase states
     */
    public enum DBState {
        CONNECTED,
        DISCONNECTED,
        DISABLED
    }

    private final Messages msg;

    private final DBConnection dbConnection;

    private volatile boolean locked = false;

    // ===================================================================================== INITIALIZATION

    public DBManager(PluginTemplate plugin) {
        this.msg = plugin.messages();

        this.dbConnection = new DBConnection(plugin);

        Bukkit.getScheduler().runTaskLater(plugin, dbConnection::connect, 1L);
    }

    // ===================================================================================== LIFECYCLE

    /**
     * Connects and prepares the tables. Call it in onEnable, AFTER the menu configuration is loaded
     * (ArmoryManager reads the slots from it).
     *
     * @return false if no database could be opened (the plugin can disable itself then)
     */
    public boolean start() {
        if (connectAndInit()) return true;

        locked = true;
        msg.DATABASE_LOCKED.message().console();
        return false;
    }

    public void shutdown() {
        saveAll();
        dbConnection.close();
    }

    private boolean connectAndInit() {
        if (!dbConnection.connect()) return false;
        msg.DATABASE_CONNECTED.message().console();
        return true;
    }

    // ===================================================================================== API

    /**
     * Attempts to save all data,
     * Called on {@link PluginTemplate#onDisable()}
     */
    public void saveAll() {
        if (!dbConnection.isConnected()) return;
        // DATA
    }

    /**
     * Toggles [locks] the DataBase, ON or OFF
     * If the database is locked, all features will not work
     * Use this to prevent error like item loss.
     */
    public DBState toggleDB() {
        if (!locked) {
            saveAll();
            locked = true;
            return getDBState();
        }

        boolean ready;
        if (dbConnection.isConnected()) {
            ready = syncQuietly();
        } else {
            ready = connectAndInit();
        }

        if (ready) {
            locked = false;
        } else {
            msg.DATABASE_STILL_DISCONNECTED.message().console();
        }

        return getDBState();
    }

    /**
     * Saves everything, closes the database and opens it again [reload]
     */
    public void reloadDB(CommandSender sender) {
        boolean wasLocked = locked;
        locked = true;

        saveAll();
        dbConnection.close();

        if (connectAndInit()) {
            locked = wasLocked;
            msg.DATABASE_RELOAD.message().send(sender);
        } else {
            msg.DATABASE_RELOAD_ERROR.message().send(sender);
        }
    }

    public DBState getDBState() {
        if (locked) return DBState.DISABLED;
        return dbConnection.isConnected() ? DBState.CONNECTED : DBState.DISCONNECTED;
    }

    /**
     * True when players may use the mechanics (connected and not locked).
     */
    public boolean isUsable() {
        return getDBState() == DBState.CONNECTED;
    }


    private boolean syncQuietly() {


        return false;
    }

    // ======================================= GETTERS

    public DBConnection dbConnection() {
        return dbConnection;
    }
}
