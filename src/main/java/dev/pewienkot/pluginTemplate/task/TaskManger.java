package dev.pewienkot.pluginTemplate.task;

import dev.pewienkot.pluginTemplate.PluginTemplate;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class TaskManger {

    private final PluginTemplate plugin;

    private Set<Task> tasks;
    private BukkitRunnable mainTask;

    public TaskManger(PluginTemplate plugin) {
        this.plugin = plugin;
    }

    public void initializeTasks() {
        tasks = new HashSet<>(Set.of(

        ));
    }

    public void initializeMainTask() {
        mainTask = new BukkitRunnable() {
            @Override
            public void run() {

            }
        };
    }


}
