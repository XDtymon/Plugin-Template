package dev.pewienkot.pluginTemplate.task;

import dev.pewienkot.pluginTemplate.messages.Message;
import dev.pewienkot.pluginTemplate.util.ColorfulException;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

public class TaskException extends ColorfulException {
    public TaskException(Message message, TagResolver... placeholders) {
        super(message, placeholders);
    }
}
