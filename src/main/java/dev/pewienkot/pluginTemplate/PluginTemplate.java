package dev.pewienkot.pluginTemplate;

import dev.pewienkot.pluginTemplate.command.pluginTemplate.PluginTemplateCommandTree;
import dev.pewienkot.pluginTemplate.configuration.PluginConfiguration;
import dev.pewienkot.pluginTemplate.data.DBManager;
import dev.pewienkot.pluginTemplate.handler.ListenerHandler;
import dev.pewienkot.pluginTemplate.messages.Messages;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Minecraft Plugin Template for <b>Paper 26.3</b>
 * Created and Updated
 * by PewienKot_ [JakisNieKot]
 * <p></p>
 * <p></p>
 * Version: 0.1.3v
 * Date: 29.11.2026
 */
public final class PluginTemplate extends JavaPlugin {

    // ------------------------------------------------ FIELDS

    /** Plugin's configuration **/
    private PluginConfiguration configuration;

    /** Plugin's messages **/
    private Messages messages;

    /** Plugin's DataBase access **/
    private DBManager dbManager;

    /** Plugin's listenerHandler **/
    private ListenerHandler listenerHandler;

    // ================================================= STARTUP


    // --------------------------- ENABLE
    @Override
    public void onEnable() {
        initialize();
    }

    // --------------------------- DISABLE
    @Override
    public void onDisable() {

    }

    // ================================================= INITIALIZATION

    public void initialize() {

        // --------_ CONFIG & MESSAGES
        configuration = new PluginConfiguration(this);
        messages = new Messages(this);

        // --------- COMMANDS
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            event.registrar().register(new PluginTemplateCommandTree(this).create());
        });

        // --------- DATABASE
        dbManager = new DBManager(this);

        // --------- LISTENERS
        listenerHandler = new ListenerHandler(this);

        // --------- OTHER
        if (configuration.isDebug()) {
            getComponentLogger().info(Component.text("Plugin launched in debug mode!", NamedTextColor.GOLD));
        }

    }

    // ================================================= RELOAD

    public void reload() {
        configuration.reload();

        messages = new Messages(this);

        dbManager.reloadDB(Bukkit.getConsoleSender());
        listenerHandler.reload();
    }

    // ================================================= UTILITY

    public void fatalErrorStop(Component component) {
        Bukkit.getConsoleSender().sendMessage(component);
        getServer().getPluginManager().disablePlugin(this);
    }

    // ================================================= ACCESS

    public PluginConfiguration configuration() {
        return configuration;
    }

    public Messages messages() {
        return messages;
    }

    public DBManager dbManager() {
        return dbManager;
    }

    public ListenerHandler listenerHandler() {
        return listenerHandler;
    }
}
