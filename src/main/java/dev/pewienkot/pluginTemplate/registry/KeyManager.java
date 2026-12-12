package dev.pewienkot.pluginTemplate.registry;

import dev.pewienkot.pluginTemplate.PluginTemplate;
import org.bukkit.NamespacedKey;

/**
 * Class for managing {@link NamespacedKey}s
 */
public class KeyManager {

    // =========================== FIELDS

    /** Key used for Engraving ID of items **/
    public final NamespacedKey ITEM_ID;

    /** Key used for Engraving {@link dev.pewienkot.pluginTemplate.registry.types.ItemStackRegistry.ItemType} into the item **/
    public final NamespacedKey ITEM_TYPE;


    // =========================== REGISTRY

    public KeyManager(PluginTemplate plugin) {
        this.ITEM_ID = new NamespacedKey(plugin, "item_id");
        this.ITEM_TYPE = new NamespacedKey(plugin, "item_type");
    }

}
