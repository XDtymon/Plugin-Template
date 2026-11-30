package dev.pewienkot.pluginTemplate.command.utility;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Creates an {@link StringArgumentType}, that detects if a certain value is present
 * if not, displays an error
 */
public final class SetArgument implements CustomArgumentType<String, String> {

    // --------------------------------------------------------------------------- FIELDS

    private final Set<String> values;

    // --------------------------------------------------------------------------- INITIALIZATION

    public SetArgument(Set<String> values) {
        this.values = values;
    }

    // --------------------------------------------------------------------------- FEATURE

    @Override
    public String parse(StringReader reader) throws CommandSyntaxException {
        String input = reader.readUnquotedString();
        if (!values.contains(input)) {
            Message message = MessageComponentSerializer.message()
                    .serialize(Component.text("Unknown value: " + input, NamedTextColor.RED));
            throw new SimpleCommandExceptionType(message).create();
        }
        return input;
    }

    @Override
    public ArgumentType<String> getNativeType() {
        return StringArgumentType.word();
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        values.stream()
                .filter(v -> v.startsWith(builder.getRemainingLowerCase()))
                .forEach(builder::suggest);
        return builder.buildFuture();
    }
}