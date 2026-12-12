package dev.pewienkot.pluginTemplate;

import dev.pewienkot.pluginTemplate.command.pluginTemplate.PluginTemplateCommandTree;
import dev.pewienkot.pluginTemplate.configuration.PluginConfiguration;
import dev.pewienkot.pluginTemplate.data.DBManager;
import dev.pewienkot.pluginTemplate.handler.ListenerHandler;
import dev.pewienkot.pluginTemplate.messages.Messages;
import dev.pewienkot.pluginTemplate.registry.KeyManager;
import dev.pewienkot.pluginTemplate.registry.RegistriesHandler;
import dev.pewienkot.pluginTemplate.task.TaskManager;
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
 * Version: 0.2.2.1v
 * Date: 12.12.2026
 */
public final class PluginTemplate extends JavaPlugin {

    // ------------------------------------------------ FIELDS

    /** Plugin's configuration **/
    private PluginConfiguration configuration;

    /** Plugin's messages **/
    private Messages messages;

    /** Plugin's {@link org.bukkit.NamespacedKey}s **/
    private KeyManager keyManager;

    /** Plugin's DataBase access **/
    private DBManager dbManager;

    /** Plugin's registry **/
    private RegistriesHandler registriesHandler;

    /** Plugin's TaskManger **/
    private TaskManager taskManager;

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

        // --------- CONFIG & MESSAGES
        configuration = new PluginConfiguration(this);
        messages = new Messages(this);

        // --------- NAMESPACED KEYS
        keyManager = new KeyManager(this);

        // --------- COMMANDS
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            event.registrar().register(new PluginTemplateCommandTree(this).create());
        });

        // --------- DATABASE
        dbManager = new DBManager(this);

        // --------- REGISTRY
        registriesHandler = new RegistriesHandler(this);


        // --------- TASK MANAGER
        taskManager = new TaskManager(this);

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
        taskManager.reload();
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

    public KeyManager keyManager() {
        return keyManager;
    }

    public Messages messages() {
        return messages;
    }

    public DBManager dbManager() {
        return dbManager;
    }

    public RegistriesHandler registriesHandler() {
        return registriesHandler;
    }

    public ListenerHandler listenerHandler() {
        return listenerHandler;
    }

    public TaskManager taskManager() {
        return taskManager;
    }
}
