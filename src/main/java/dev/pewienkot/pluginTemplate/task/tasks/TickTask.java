package dev.pewienkot.pluginTemplate.task.tasks;

import dev.pewienkot.pluginTemplate.task.Task;
import dev.pewienkot.pluginTemplate.task.TickException;

/**
 * Simple Task example
 */
public class TickTask extends Task {

    // -------------- FIELDS

    private long time = 0L;

    // -------------- REGISTRY

    public TickTask(int updateTime) {
        super(updateTime, "TickTask");
    }

    // -------------- ON TICK

    @Override
    protected void onTick() throws TickException {
        time++;
    }


}
