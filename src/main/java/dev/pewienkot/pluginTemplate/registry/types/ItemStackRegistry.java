package dev.pewienkot.pluginTemplate.registry.types;

import dev.pewienkot.pluginTemplate.PluginTemplate;
import dev.pewienkot.pluginTemplate.messages.Messages;
import dev.pewienkot.pluginTemplate.registry.KeyManager;
import dev.pewienkot.pluginTemplate.registry.ParsingException;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;
import java.util.logging.Level;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class ItemStackRegistry {

    // ================================================================================ FIELDS

    private static final Pattern HEX_PATTERN = Pattern.compile("^#[0-9a-fA-F]{6}$");

    private static final Registry<Enchantment> ENCHANTMENT =
            RegistryAccess.registryAccess()
                    .getRegistry(RegistryKey.ENCHANTMENT);

    // -------------------- ITEM TYPES
    public enum ItemType{
        NONE,
        //CUSTOM_SWORD
    }

    // -------------------- ITEMS
    private volatile Map<String, ItemStack> items = Map.of();

    // -------------------- OTHER
    private final Messages messages;
    private final KeyManager keys;

    // ================================================================================ INITIALIZATION

    public ItemStackRegistry(PluginTemplate plugin) {
        this.messages = plugin.messages();
        this.keys = plugin.keyManager();

        //loadItems(path);
    }

    // ================================================================================ LOADING

    /**
     * Loads all items in the section
     */
    public void loadItems(ConfigurationSection section) {
        Map<String, ItemStack> loaded = new HashMap<>();

        if (section != null) {
            for (String itemID : section.getKeys(false)) {
                ConfigurationSection itemSection = section.getConfigurationSection(itemID);
                if (itemSection == null) continue;

                try {
                    loaded.put(itemID, parse(itemID, itemSection));
                } catch (ParsingException e) {
                    Bukkit.getConsoleSender().sendMessage(e.component());
                } catch (RuntimeException e) {
                    Bukkit.getLogger().log(Level.WARNING, "Failed to load item '" + itemID + "'", e);
                }
            }
        }

        items = Map.copyOf(loaded);
    }


    // ================================================================================ PARSING

    /**
     * Parses a simple ItemStack for ConfigurationSection
     */
    @SuppressWarnings("PatternValidation")
    public ItemStack parse(String id, ConfigurationSection ctx) throws ParsingException {

        // -------------------- MESSAGES
        TagResolver resolver = TagResolver.resolver(
                Placeholder.unparsed("id", id)
        );

        // ------------------------------------------------------------------------- MATERIAL

        String materialID = ctx.getString("material", "none");
        Material material;
        material = Material.matchMaterial(materialID);
        if (material == null || material.isAir() || !material.isItem()) {
            TagResolver newResolver = TagResolver.resolver(resolver, Placeholder.unparsed("material", materialID));
            throw new ParsingException(messages.PARSING_ITEM_INVALID_MATERIAL, newResolver);
        }

        ItemStack itemStack = new ItemStack(material);
        ItemMeta itemMeta = itemStack.getItemMeta();
        PersistentDataContainer pdc = itemMeta.getPersistentDataContainer();

        // ------------------------------------------------------------------------- DISPLAY NAME
        Component displayName = messages.valueOf(ctx.getString("display-name", id)).component();
        itemMeta.displayName(displayName);

        // ------------------------------------------------------------------------- LORE
        List<Component> itemLore = new ArrayList<>();
        List<String> lore = ctx.getStringList("lore");
        lore.forEach(line -> {
            itemLore.add(messages.valueOf(line).component());
        });

        itemMeta.lore(itemLore);

        // ------------------------------------------------------------------------- ID

        pdc.set(
                keys.ITEM_ID,
                PersistentDataType.STRING,
                id
        );

        // ------------------------------------------------------------------------- ITEM TYPE
        ItemType itemType;
        String itemTypeString = ctx.getString("item-type", "NONE");

        try {
            itemType = ItemType.valueOf(itemTypeString.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            TagResolver newResolver = TagResolver.resolver(
                    resolver,
                    Placeholder.unparsed("type", itemTypeString),
                    Placeholder.unparsed("types", Arrays.stream(ItemType.values())
                            .map(ItemType::name).collect(Collectors.joining(", ")))
            );

            throw new ParsingException(messages.PARSING_ITEM_INVALID_TYPE, newResolver);
        }

        pdc.set(
                keys.ITEM_TYPE,
                PersistentDataType.STRING,
                itemType.name()
        );

        // ------------------------------------------------------------------------- MODEL
        String customModelID = ctx.getString("model");

        if (customModelID != null) {
            NamespacedKey key = NamespacedKey.fromString(customModelID);
            if (key != null) {
                itemMeta.setItemModel(key);
            } else {
                TagResolver newResolver = TagResolver.resolver(resolver, Placeholder.unparsed("model", customModelID));
                throw new ParsingException(messages.PARSING_ITEM_INVALID_MODEL, newResolver);
            }
        }

        // ------------------------------------------------------------------------- GLINT
        if (ctx.contains("glint")) itemMeta.setEnchantmentGlintOverride(ctx.getBoolean("glint"));

        // ------------------------------------------------------------------------- MAX STACK
        int maxStack = ctx.getInt("max-stack", material.getMaxStackSize());
        if (maxStack < 1 || maxStack > 99) {
            TagResolver newResolver = TagResolver.resolver(resolver, Placeholder.unparsed("size", String.valueOf(maxStack)));
            throw new ParsingException(messages.PARSING_ITEM_INVALID_STACK_SIZE, newResolver);
        }

        itemMeta.setMaxStackSize(maxStack);

        // ------------------------------------------------------------------------- ENCHANTMENT
        ConfigurationSection enchantments = ctx.getConfigurationSection("enchantments");
        if (enchantments != null) {
            for (String keyString : enchantments.getKeys(false)) {
                int value = enchantments.getInt(keyString);
                NamespacedKey key = NamespacedKey.fromString(keyString.toLowerCase(Locale.ROOT));
                Enchantment enchantment = key == null ? null : ENCHANTMENT.get(TypedKey.create(RegistryKey.ENCHANTMENT, key));

                if (enchantment == null) {
                    messages.PARSING_ITEM_WARNING_INVALID_ENCHANTMENT.message(
                            TagResolver.resolver(resolver,
                                    Placeholder.unparsed("enchantment", keyString)
                            )
                    ).console();
                    continue;
                }

                itemMeta.addEnchant(enchantment, value, true);
            }
        }

        // ============================================================================= PRE-FINISH
        itemStack.setItemMeta(itemMeta);

        // ------------------------------------------------------------------------- COLOR
        String colorID = ctx.getString("color");

        if (colorID != null) {
            if (HEX_PATTERN.matcher(colorID).matches()) {
                Color color = Color.fromRGB(
                        Integer.parseInt(colorID.substring(1), 16)
                );

                itemStack.setData(DataComponentTypes.CUSTOM_MODEL_DATA,
                        CustomModelData.customModelData().addColor(color).build()
                );
            } else {
                messages.PARSING_ITEM_WARNING_INVALID_COLOR.message(
                        TagResolver.resolver(
                                resolver, Placeholder.unparsed("color", colorID)
                        )
                ).console();
            }
        }

        /* ============================================================================= OTHER

            Add your itemType item additions, for example stats of an amulet

         */
        switch (itemType) {
            case NONE -> {}
        }


        // ============================================================================= FINISH
        return itemStack;
    }

    // ============================================================================= ACCESS

    public Optional<ItemStack> getItem(String id) {
        return Optional.ofNullable(items.get(id)).map(ItemStack::clone);
    }

    /** Returns all items with certain {@link ItemStackRegistry.ItemType} **/
    public List<ItemStack> getItemType(ItemType type) {
        List<ItemStack> typedItems = new ArrayList<>();
        for (ItemStack item : items.values()) {
            String stored = item.getPersistentDataContainer().get(keys.ITEM_TYPE, PersistentDataType.STRING);
            if (!type.name().equalsIgnoreCase(stored)) continue;
            typedItems.add(item.clone());
        }
        return typedItems;
    }

}
