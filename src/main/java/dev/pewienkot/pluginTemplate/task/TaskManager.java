package dev.pewienkot.pluginTemplate.task;

import dev.pewienkot.pluginTemplate.PluginTemplate;
import dev.pewienkot.pluginTemplate.messages.Message;
import dev.pewienkot.pluginTemplate.messages.Messages;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TaskManager {

    /**
     *
     */
    private Map<String, Task> tasks;

    private BukkitRunnable mainTask;

    private final PluginTemplate plugin;

    public TaskManager(PluginTemplate plugin) {
        this.plugin = plugin;

        initializeTaskMap();
        initializeMainTask();
        startMainTask();
    }

    public void reload() {
        stopMainTask();

        initializeTaskMap();
        initializeMainTask();
        startMainTask();
    }

    public void initializeTaskMap() {
        TickTask tickTask = new TickTask(plugin.configuration().updateTime());

        tasks = new HashMap<>(Map.of(
                "tick_task", tickTask
        ));

    }

    public void initializeMainTask() {
        mainTask = new BukkitRunnable() {
            @Override
            public void run() {
                for (Map.Entry<String, Task> entry : tasks.entrySet()) {
                    try {
                        entry.getValue().tick();
                    } catch (TickException e) {
                        plugin.messages().valueOf(e.getMessage()).message(
                                Placeholder.unparsed("task", entry.getKey())
                        ).console();
                    }
                }
            }
        };
    }

    public void startMainTask() {
        mainTask.runTaskTimer(plugin, 1L, 1L);
    }

    public void stopMainTask() {
        if (mainTask != null) {
            try {
                mainTask.cancel();
            } catch (IllegalStateException ignored) {}
        }
    }

}
