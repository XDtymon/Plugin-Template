package dev.pewienkot.pluginTemplate.handler.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

/**
 * Class listening to Interactions [ex. player clicks a block]
 * or similar stuff
 */
public class InteractionListener implements Listener {

    /**
     * Called on an Interaction with a block
     */
    @EventHandler
    public void onInteraction(PlayerInteractEvent event) {
        switch (event.getAction()) {

            case RIGHT_CLICK_BLOCK -> {

            }

            case LEFT_CLICK_BLOCK -> {

            }

            case RIGHT_CLICK_AIR -> {

            }

            case LEFT_CLICK_AIR -> {

            }

            /*
                Stuff like:
                - Trampling farmland
                - Standing on a pressure plate
                - Triggering tripwire
             */
            case PHYSICAL -> {

            }

        }
    }
}
