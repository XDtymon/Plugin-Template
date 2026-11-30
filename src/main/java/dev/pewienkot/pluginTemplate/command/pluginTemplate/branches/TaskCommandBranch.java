package dev.pewienkot.pluginTemplate.command.pluginTemplate.branches;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.pewienkot.pluginTemplate.PluginTemplate;
import dev.pewienkot.pluginTemplate.command.CommandBase;
import dev.pewienkot.pluginTemplate.command.utility.SetArgument;
import dev.pewienkot.pluginTemplate.task.Task;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.command.CommandSender;

import java.util.Optional;

/**
 * Simple CommandBranch example
 * Used to:
 * <p>- Toggle
 * <p>- Reboot
 * <p>- Save
 * <p>
 * The DataBase
 */
public class TaskCommandBranch extends CommandBase {

    private final PluginTemplate plugin;

    public TaskCommandBranch(PluginTemplate plugin) {
        super(plugin);
        this.plugin = plugin;
    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("task")
                .then(Commands.argument("task", new SetArgument(plugin.taskManager().getTaskIDs()))
                        .suggests(((context, builder) -> {
                            plugin.taskManager().getTaskIDs().forEach(builder::suggest);
                            return builder.buildFuture();
                        }))

                        .then(Commands.literal("toggle")
                                .executes(ctx -> {
                                    return toggle(ctx.getSource(), ctx.getArgument("task", String.class));
                                })
                        )

                );
    }

    @Override
    public String viewPermission() {
        return "pluginTemplate.task-management";
    }

    private int toggle(CommandSourceStack source, String taskID) {
        CommandSender commandSender = source.getSender();
        Optional<Task> taskOptional = plugin.taskManager().getTask(taskID);
        if (taskOptional.isPresent()) {

            Task task = taskOptional.get();
            TagResolver resolver = TagResolver.resolver();

            switch (task.toggleTask()) {
                case RUNNING -> resolver = TagResolver.resolver(Placeholder.component("task_state", Component.text("RUNNING", NamedTextColor.GREEN)));
                case DISABLED -> resolver = TagResolver.resolver(Placeholder.component("task_state", Component.text("DISABLED", NamedTextColor.RED)));
            }

            plugin.messages().TASK_TOGGLE.message(
                    resolver
            ).send(commandSender);

        }

        return Command.SINGLE_SUCCESS;
    }
}