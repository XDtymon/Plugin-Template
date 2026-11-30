package dev.pewienkot.pluginTemplate.task;

import dev.pewienkot.pluginTemplate.messages.Message;
import dev.pewienkot.pluginTemplate.util.ColorfulException;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

/**
 * {@link TickException} is called, when task failed to tick
 * for various reasons
 */
public class TickException extends ColorfulException { public TickException(Message message, TagResolver... placeholders) { super(message, placeholders); } }