package dev.pewienkot.pluginTemplate.registry;

import dev.pewienkot.pluginTemplate.PluginTemplate;
import dev.pewienkot.pluginTemplate.registry.types.ItemStackRegistry;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.Optional;

public class RefreshHandler {

    // =========================== FIELDS

    private final KeyManager keyManager;
    private final RegistriesHandler registriesHandler;

    public RefreshHandler(PluginTemplate plugin, RegistriesHandler registriesHandler) {
        this.keyManager = plugin.keyManager();
        this.registriesHandler = registriesHandler;
    }

    // =========================== REFRESH

    public void itemRefresh(Player player) {

        var registry = registriesHandler.itemStackRegistry();

        PlayerInventory inv = player.getInventory();

        for (int i = 0; i < inv.getContents().length; i++) {

            ItemStack itemStack = inv.getItem(i);

            if (itemStack == null) continue;
            if (!itemStack.hasItemMeta()) continue;
            String itemID = itemStack.getPersistentDataContainer().get(keyManager.ITEM_ID, PersistentDataType.STRING);
            if (itemID == null) continue;

            ItemMeta itemMeta = itemStack.getItemMeta();
            double ratio = 1;
            if (itemMeta instanceof Damageable damageable) {
                int damage = damageable.getDamage();
                int maxDamage = damageable.getMaxDamage();
                ratio = (double) damage / maxDamage;
            }

            Optional<ItemStack> optional = registry.getItem(itemID);
            if (optional.isEmpty()) continue;
            ItemStack newItem = optional.get();

            ItemMeta newItemMeta = newItem.getItemMeta();
            if (newItemMeta instanceof Damageable damageable) {
                int maxDamage = damageable.getMaxDamage();
                damageable.setDamage((int) Math.round(maxDamage * ratio));
            }

            newItem.setItemMeta(itemMeta);

            inv.setItem(i, newItem);

        }

    }


}
