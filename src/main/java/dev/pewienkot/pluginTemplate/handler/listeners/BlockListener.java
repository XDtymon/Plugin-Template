package dev.pewienkot.pluginTemplate.handler.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Simple BlockListener
 */
public class BlockListener implements Listener {

    /**
     * Called on a block being broken
     */
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {

    }

    /**
     * Called on Placement of a block
     */
    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {

    }

}
