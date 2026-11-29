package dev.pewienkot.pluginTemplate.command.pluginTemplate.branches;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.pewienkot.pluginTemplate.PluginTemplate;
import dev.pewienkot.pluginTemplate.command.CommandBase;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;

/**
 * Simple CommandBranch example
 * Used to:
 * <p>- Toggle
 * <p>- Reboot
 * <p>- Save
 * <p>
 * The DataBase
 */
public class DatabaseCommandBranch extends CommandBase {

    public DatabaseCommandBranch(PluginTemplate plugin) {
        super(plugin);
    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("database")

                .then(Commands.literal("reboot")
                        .executes(ctx -> {
                            return reboot(ctx.getSource());
                        })
                )

                .then(Commands.literal("toggle")
                        .executes(ctx -> {
                            return toggle(ctx.getSource());
                        })
                )

                ;


    }

    @Override
    public String viewPermission() {
        return "pluginTemplate.database";
    }

    private int reboot(CommandSourceStack source) {
        CommandSender commandSender = source.getSender();
        plugin.dbManager().reloadDB(commandSender);
        return Command.SINGLE_SUCCESS;
    }

    private int toggle(CommandSourceStack source) {
        CommandSender commandSender = source.getSender();
        switch (plugin.dbManager().toggleDB()) {

            case CONNECTED -> {
                plugin.messages().DATABASE_TOGGLE.message(
                        Placeholder.component("state", Component.text("CONNECTED", NamedTextColor.GREEN))
                ).send(commandSender);
            }

            case DISCONNECTED -> {
                plugin.messages().DATABASE_TOGGLE.message(
                        Placeholder.component("state", Component.text("DISCONNECTED", NamedTextColor.DARK_RED))
                ).send(commandSender);
            }

            case DISABLED -> {
                plugin.messages().DATABASE_TOGGLE.message(
                        Placeholder.component("state", Component.text("DISABLED", NamedTextColor.RED))
                ).send(commandSender);
            }

        }

        return Command.SINGLE_SUCCESS;
    }
}