package dev.pewienkot.pluginTemplate.registry;

import dev.pewienkot.pluginTemplate.PluginTemplate;
import dev.pewienkot.pluginTemplate.registry.types.ItemStackRegistry;

/** Handler for all registries **/
public class RegistriesHandler {

    // ============================================ FIELDS
    // ---- REGISTRIES
    private final ItemStackRegistry itemStackRegistry;

    // ---- OTHER
    private final RefreshHandler refreshHandler;

    // ============================================ INITIALIZATION
    public RegistriesHandler(PluginTemplate plugin) {
        // ---- REGISTRIES
        this.itemStackRegistry = new ItemStackRegistry(plugin);

        // ---- OTHER
        this.refreshHandler = new RefreshHandler(plugin, this);
    }

    // ============================================ ACCESS
    // ---- REGISTRIES
    public ItemStackRegistry itemStackRegistry() {
        return itemStackRegistry;
    }

    // ---- OTHER
    public RefreshHandler refreshHandler() {
        return refreshHandler;
    }

}
