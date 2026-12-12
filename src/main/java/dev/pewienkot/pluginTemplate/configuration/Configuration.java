package dev.pewienkot.pluginTemplate.configuration;

import dev.pewienkot.pluginTemplate.messages.Message;
import dev.pewienkot.pluginTemplate.messages.Messages;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

public class Configuration {

    // =================================== FIELDS

    private final ConfigurationSection configurationSection;
    private final Messages messages;

    // =================================== INITIALIZATION

    public Configuration(ConfigurationSection configurationSection, Messages messages) {
        this.configurationSection = configurationSection;
        this.messages = messages;
    }

    public static Configuration of(ConfigurationSection section, Messages messages) {
        return new Configuration(section, messages);
    }

    public static Configuration of(FileConfiguration file, String path, Messages messages) {
        ConfigurationSection c = file.getConfigurationSection(path);
        if (c == null) return null;
        return new Configuration(c, messages);
    }

    // =================================== READ

    public <T> T read(String path, Class<T> type) {
        Object value = configurationSection.get(path);
        return type.isInstance(value) ? type.cast(value) : null;
    }

    // =================================== READ VALUES

    // --- BASIC
    public int readInt(String path, int defaultValue) {
        if (exists(path)) { return read(path, Integer.class); }
        messages.CONFIGURATION_NULL_WARNING.message(Placeholder.unparsed("value", path));
        return defaultValue;
    }

    public String readString(String path, String defaultValue) {
        if (exists(path)) { return read(path, String.class); }
        messages.CONFIGURATION_NULL_WARNING.message(Placeholder.unparsed("value", path));
        return defaultValue;
    }

    public double readLong(String path, long defaultValue) {
        if (exists(path)) { return read(path, Integer.class); }
        messages.CONFIGURATION_NULL_WARNING.message(Placeholder.unparsed("value", path));
        return defaultValue;
    }

    public boolean readBoolean(String path, boolean defaultValue) {
        if (exists(path)) { return read(path, Boolean.class); }
        messages.CONFIGURATION_NULL_WARNING.message(Placeholder.unparsed("value", path));
        return defaultValue;
    }

    // --- COMPLEX
    private Message readMessage(String path, String defaultValue) {
        String value = readString(path, defaultValue);
        return messages.valueOf(value);
    }

    // =================================== UTILITY

    public boolean exists(String path) {
        return configurationSection.get(path) != null;
    }

}
