package dev.pewienkot.pluginTemplate.task;

import dev.pewienkot.pluginTemplate.PluginTemplate;
import dev.pewienkot.pluginTemplate.task.tasks.TickTask;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Manages Plugin's tasks,
 * Capable of:
 * - Disabling certain tasks
 * -
 */
public class TaskManager {

    // --------------------------------------------------------------------------- FIELDS

    /**
     * {@link Set} of {@link Task}s,
     * contains all Plugin's Tasks
     */
    private Set<Task> tasks;
    private final Set<String> taskList;

    private BukkitRunnable mainTask;

    private final PluginTemplate plugin;

    // --------------------------------------------------------------------------- INITIALIZATION

    // ===================================== CONSTRUCTOR

    public TaskManager(PluginTemplate plugin) {
        this.plugin = plugin;
        this.taskList = new HashSet<>();

        initializeTaskSet();
        initializeMainTask();
        startMainTask();
    }

    // ===================================== TASK SET

    /**
     * Loads all pre-defined tasks
     */
    public void initializeTaskSet() {
        TickTask tickTask = new TickTask(plugin.configuration().updateTime());

        tasks = new HashSet<>(Set.of(
                tickTask
        ));

        for (Task task : tasks) {
            String taskID = task.ID;
            if (!taskList.contains(taskID)) {
                taskList.add(taskID);
            } else {
                task.taskState = TaskState.DISABLED;
            }
        }
    }

    // ===================================== MAIN TASK

    public void initializeMainTask() {
        mainTask = new BukkitRunnable() {
            @Override
            public void run() {
                for (Task task : tasks) {
                    if (!task.canTick()) return;
                    try {
                        task.tick();
                    } catch (TickException e) {
                        plugin.messages().valueOf(e.getMessage()).message(
                                Placeholder.unparsed("task", task.getID())
                        ).console();
                    }
                }
            }
        };
    }

    // --------------------------------------------------------------------------- RELOAD

    /**
     * Reloads all tasks,
     * 1st: stops
     * 2nd: initializes TaskSet & MainTask again
     * 3rd: reboots tasks
     */
    public void reload() {
        stopMainTask();

        initializeTaskSet();
        initializeMainTask();
        startMainTask();
    }

    // --------------------------------------------------------------------------- LIFECYCLE

    /** Starts the MainTask, which controls all other tasks */
    public void startMainTask() {
        mainTask.runTaskTimer(plugin, 1L, 1L);
    }

    /** Stop the MainTask, which stops all other tasks */
    public void stopMainTask() {
        if (mainTask != null) {
            try {
                mainTask.cancel();
            } catch (IllegalStateException ignored) {}
        }
    }

    // --------------------------------------------------------------------------- ACCESS

    public Set<String> getTaskIDs() {
        return taskList;
    }

    public Optional<Task> getTask(String taskID) {
        return tasks.stream()
                .filter(task -> task.getID().equals(taskID))
                .findFirst();
    }


}
