package dev.pewienkot.pluginTemplate.registry;

import dev.pewienkot.pluginTemplate.messages.Message;
import dev.pewienkot.pluginTemplate.util.ColorfulException;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

public class ParsingException extends ColorfulException {

    public ParsingException(Message message, TagResolver... placeholders) {
        super(message, placeholders);
    }

}
