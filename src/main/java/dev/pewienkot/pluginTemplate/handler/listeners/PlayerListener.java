package dev.pewienkot.pluginTemplate.handler.listeners;

import dev.pewienkot.pluginTemplate.PluginTemplate;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.checkerframework.common.value.qual.EnumVal;

/**
 * Simple PlayerListener
 */
public class PlayerListener implements Listener {

    // ============== FIELDS

    private final PluginTemplate plugin;

    // ============== INITIALIZATION

    public PlayerListener(PluginTemplate plugin) {
        this.plugin = plugin;
    }

    // ============== LISTENERS

    /**
     * ASYNCHRONOUS
     * Called on User Connection started
     * [clicking on the server, not being on the server, most likely Connecting to the Server... or Encrypting... state]
     */
    @EventHandler
    public void onPlayerLogin(AsyncPlayerPreLoginEvent event) {

    }

    /**
     * Called on Player joining the server
     */
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        // Item refresh...
        plugin.registriesHandler().refreshHandler().itemRefresh(event.getPlayer());

    }

    /**
     * Called on Player leaving the server
     */
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {

    }

}
